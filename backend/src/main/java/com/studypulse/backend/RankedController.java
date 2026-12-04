package com.studypulse.backend;


import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Minimal Ranked matchmaking, in memory (resets when the server restarts).
 * Flow: POST /api/ranked/queue -> poll GET /api/ranked/status -> POST /api/ranked/result.
 * Scoring is decided on the server from the two submitted scores.
 */
@RestController
@RequestMapping("/api/ranked")
public class RankedController {

    public record QueueRequest(Long playerId) {}

    public record ResultRequest(Long matchId, Long playerId, int score) {}

    public record Match(long id, long playerA, long playerB, Integer scoreA, Integer scoreB) {}

    private final PlayerRepository players;
    private final FirebaseIdentity identity;
    private final AtomicLong nextMatchId = new AtomicLong(System.currentTimeMillis());
    private final Deque<Long> waiting = new ArrayDeque<>();
    private final java.util.Set<Long> abandoned = ConcurrentHashMap.newKeySet();
    private final Map<Long, Match> matches = new ConcurrentHashMap<>();
    private final Map<Long, Long> matchOfPlayer = new ConcurrentHashMap<>();

    public RankedController(PlayerRepository players, FirebaseIdentity identity) {
        this.players = players;
        this.identity = identity;
    }

    @PostMapping("/queue")
    public synchronized Map<String, Object> queue(@RequestBody QueueRequest req) {
        Long me = req.playerId();
        validatePlayer(me);
        if (matchOfPlayer.containsKey(me)) return status(me);
        if (waiting.contains(me)) return Map.of("status", "waiting");
        Long other = waiting.pollFirst();
        if (other == null || other.equals(me)) {
            if (!waiting.contains(me)) waiting.addLast(me);
            return Map.of("status", "waiting");
        }
        Match m = new Match(nextMatchId.getAndIncrement(), other, me, null, null);
        matches.put(m.id(), m);
        matchOfPlayer.put(other, m.id());
        matchOfPlayer.put(me, m.id());
        return status(me);
    }

    @GetMapping("/status")
    public synchronized Map<String, Object> status(@RequestParam Long playerId) {
        validatePlayer(playerId);
        Long matchId = matchOfPlayer.get(playerId);
        if (matchId == null) {
            return Map.of("status", waiting.contains(playerId) ? "waiting" : "idle");
        }
        Match m = matches.get(matchId);
        long opp = m.playerA() == playerId ? m.playerB() : m.playerA();
        String oppName = players.findById(opp).map(Player::getName).orElse("Player " + opp);
        return Map.of("status", "matched", "matchId", matchId, "opponentId", opp, "opponentName", oppName);
    }

    private void validatePlayer(Long id) {
        identity.require(id);
        if (id == null || !players.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid playerId");
        }
    }

    @PostMapping("/cancel")
    public synchronized Map<String, Object> cancel(@RequestBody QueueRequest req) {
        validatePlayer(req.playerId());
        if (matchOfPlayer.containsKey(req.playerId())) return status(req.playerId());
        waiting.remove(req.playerId());
        return Map.of("status", "idle");
    }

    public record LeaveRequest(Long matchId, Long playerId) {}
    @PostMapping("/leave")
    public synchronized Map<String, Object> leave(@RequestBody LeaveRequest req) {
        Match m = requireMatch(req.matchId(), req.playerId());
        if (m.scoreA() != null && m.scoreB() != null) return resultView(m, req.playerId());
        abandoned.add(m.id());
        matchOfPlayer.remove(m.playerA(), m.id());
        matchOfPlayer.remove(m.playerB(), m.id());
        return Map.of("status", "cancelled");
    }

    private Match requireMatch(Long matchId, Long playerId) {
        validatePlayer(playerId);
        Match m = matchId == null ? null : matches.get(matchId);
        if (m == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown match");
        if (m.playerA() != playerId && m.playerB() != playerId)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a participant");
        return m;
    }

    @GetMapping("/result")
    public synchronized Map<String, Object> getResult(@RequestParam Long matchId,
                                                     @RequestParam Long playerId) {
        return resultView(requireMatch(matchId, playerId), playerId);
    }

    private Map<String, Object> result(ResultRequest req) {
        Match m = requireMatch(req.matchId(), req.playerId());
        if (abandoned.contains(m.id())) return Map.of("status", "cancelled");
        if (req.score() < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Negative score");
        boolean isA = m.playerA() == req.playerId();
        Integer previous = isA ? m.scoreA() : m.scoreB();
        if (previous != null) {
            if (previous != req.score()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Score already submitted");
            return resultView(m, req.playerId());
        }
        Match updated = new Match(m.id(), m.playerA(), m.playerB(),
                isA ? Integer.valueOf(req.score()) : m.scoreA(),
                isA ? m.scoreB() : Integer.valueOf(req.score()));
        if (updated.scoreA() != null && updated.scoreB() != null) {
            int cmp = Integer.compare(updated.scoreA(), updated.scoreB());
            applyRp(updated.playerA(), cmp > 0 ? 24 : cmp < 0 ? -12 : 0);
            applyRp(updated.playerB(), cmp < 0 ? 24 : cmp > 0 ? -12 : 0);
            matchOfPlayer.remove(updated.playerA(), updated.id());
            matchOfPlayer.remove(updated.playerB(), updated.id());
        }
        matches.put(updated.id(), updated);
        return resultView(updated, req.playerId());
    }

    private Map<String, Object> resultView(Match m, long playerId) {
        if (abandoned.contains(m.id())) return Map.of("status", "cancelled");
        if (m.scoreA() == null || m.scoreB() == null) {
            return Map.of("status", "waiting_for_opponent");
        }
        int cmp = Integer.compare(m.scoreA(), m.scoreB());
        int myCmp = m.playerA() == playerId ? cmp : -cmp;
        return Map.of("status", "finished", "scoreA", m.scoreA(), "scoreB", m.scoreB(),
                "yourRpChange", myCmp > 0 ? 24 : myCmp < 0 ? -12 : 0,
                "yourScore", m.playerA() == playerId ? m.scoreA() : m.scoreB(),
                "opponentScore", m.playerA() == playerId ? m.scoreB() : m.scoreA());
    }

    private record Question(String prompt, java.util.List<String> options, int correct) {}
    private static final java.util.List<Question> QUESTIONS = java.util.List.of(
        new Question("What does CPU stand for?", java.util.List.of("Central Processing Unit", "Computer Power Unit", "Control Program Utility", "Central Print Unit"), 0),
        new Question("Which protocol resolves domain names?", java.util.List.of("FTP", "DNS", "SMTP", "SSH"), 1),
        new Question("What is the opposite of hot?", java.util.List.of("Warm", "Fast", "Cold", "Tall"), 2),
        new Question("Which is a relational database language?", java.util.List.of("HTML", "CSS", "XML", "SQL"), 3),
        new Question("Which memory is volatile?", java.util.List.of("RAM", "SSD", "ROM", "HDD"), 0)
    );
    public record AnswersRequest(Long matchId, Long playerId, java.util.List<Integer> answers) {}

    @GetMapping("/questions")
    public synchronized Map<String, Object> questions(@RequestParam Long matchId, @RequestParam Long playerId) {
        requireMatch(matchId, playerId);
        return Map.of("questions", QUESTIONS.stream().map(q -> Map.of("prompt", q.prompt(), "options", q.options())).toList());
    }

    @PostMapping("/answers")
    public synchronized Map<String, Object> answers(@RequestBody AnswersRequest req) {
        requireMatch(req.matchId(), req.playerId());
        if (req.answers() == null || req.answers().size() != QUESTIONS.size())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid answer count");
        int score = 0;
        for (int i = 0; i < QUESTIONS.size(); i++) {
            Integer answer = req.answers().get(i);
            if (answer == null || answer < 0 || answer >= QUESTIONS.get(i).options().size())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid answer index");
            if (answer == QUESTIONS.get(i).correct()) score += 100;
        }
        return result(new ResultRequest(req.matchId(), req.playerId(), score));
    }

    private void applyRp(long playerId, int delta) {
        players.findById(playerId).ifPresent(p -> {
            p.setRp(Math.max(0, p.getRp() + delta));
            players.save(p);
        });
    }
}
