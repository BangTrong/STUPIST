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
    private final PublicDeckRepository decks;

    public CommunityController(PlayerRepository players, PublicDeckRepository decks) {
        this.players = players;
        this.decks = decks;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    /** Find players by name: GET /api/players?query=al */
    @GetMapping("/players")
    public List<Player> search(@RequestParam(defaultValue = "") String query) {
        return query.isBlank() ? players.findAll() : players.findByNameContainingIgnoreCase(query);
    }

    @GetMapping("/decks/public")
    public List<PublicDeck> publicDecks() {
        return decks.findAll();
    }

    @GetMapping("/leaderboard")
    public List<Player> leaderboard() {
        return players.findTop20ByOrderByRpDesc();
    }
}