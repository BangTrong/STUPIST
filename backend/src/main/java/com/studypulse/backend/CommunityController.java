package com.studypulse.backend;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CommunityController {

    private final PlayerRepository players;
    private final FirebaseIdentity identity;
    private final PublicDeckRepository decks;

    public CommunityController(PlayerRepository players, PublicDeckRepository decks, FirebaseIdentity identity) {
        this.players = players;
        this.identity = identity;
        this.decks = decks;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @GetMapping("/me")
    public Player me() { return identity.current(); }

    /** Find players by name: GET /api/players?query=al */
    @GetMapping("/players")
    public List<Player> search(@RequestParam(defaultValue = "") String query) {
        identity.current();
        return query.isBlank() ? players.findByFirebaseUidIsNotNull() : players.findByFirebaseUidIsNotNullAndNameContainingIgnoreCase(query);
    }

    @GetMapping("/decks/public")
    public List<PublicDeck> publicDecks() {
        identity.current();
        return decks.findAll();
    }

    @GetMapping("/leaderboard")
    public List<Player> leaderboard() {
        identity.current();
        return players.findTop20ByFirebaseUidIsNotNullOrderByRpDesc();
    }
}