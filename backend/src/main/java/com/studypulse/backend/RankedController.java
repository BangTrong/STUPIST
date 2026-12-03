package com.studypulse.backend;


import org.springframework.http.HttpStatus;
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
    private final AtomicLong nextMatchId = new AtomicLong(1);
    private final Deque<Long> waiting = new ArrayDeque<>();
    private final Map<Long, Match> matches = new ConcurrentHashMap<>();
    private final Map<Long, Long> matchOfPlayer = new ConcurrentHashMap<>();

    public RankedController(PlayerRepository players) {
        this.players = players;
    }

    @PostMapping("/queue")
    public synchronized Map<String, Object> queue(@RequestBody QueueRequest req) {
        Long me = req.playerId();
        if (matchOfPlayer.containsKey(me)) return status(me);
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
        Long matchId = matchOfPlayer.get(playerId);
        if (matchId == null) {
            return Map.of("status", waiting.contains(playerId) ? "waiting" : "idle");
        }
        Match m = matches.get(matchId);
        long opp = m.playerA() == playerId ? m.playerB() : m.playerA();
        String oppName = players.findById(opp).map(Player::getName).orElse("Player " + opp);
        return Map.of("status", "matched", "matchId", matchId, "opponentId", opp, "opponentName", oppName);
    }

    @PostMapping("/result")
    @ResponseStatus(HttpStatus.OK)
    public synchronized Map<String, Object> result(@RequestBody ResultRequest req) {
        Match m = matches.get(req.matchId());
        if (m == null) return Map.of("status", "unknown_match");
        boolean isA = m.playerA() == req.playerId();
        Match updated = new Match(m.id(), m.playerA(), m.playerB(),
                isA ? Integer.valueOf(req.score()) : m.scoreA(),
                isA ? m.scoreB() : Integer.valueOf(req.score()));
        matches.put(m.id(), updated);
        if (updated.scoreA() == null || updated.scoreB() == null) {
            return Map.of("status", "waiting_for_opponent");
        }
        int diff = updated.scoreA() - updated.scoreB();
        int deltaA = diff > 0 ? 24 : diff < 0 ? -12 : 0;
        int deltaB = diff > 0 ? -12 : diff < 0 ? 24 : 0;
        applyRp(updated.playerA(), deltaA);
        applyRp(updated.playerB(), deltaB);
        matchOfPlayer.remove(updated.playerA());
        matchOfPlayer.remove(updated.playerB());
        int myDelta = isA ? deltaA : deltaB;
        return Map.of("status", "finished", "scoreA", updated.scoreA(), "scoreB", updated.scoreB(),
                "yourRpChange", myDelta);
    }

    private void applyRp(long playerId, int delta) {
        players.findById(playerId).ifPresent(p -> {
            p.setRp(Math.max(0, p.getRp() + delta));
            players.save(p);
        });
    }
}