package com.studypulse.backend;


import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Demo data so the API returns something on first run. */
@Configuration
public class SeedData {

    @Bean
    CommandLineRunner seed(PlayerRepository players, PublicDeckRepository decks) {
        return args -> {
            if (players.count() == 0) {
                players.save(new Player("Alex", 12, 2480));
                players.save(new Player("Minh", 11, 2310));
                players.save(new Player("Linh", 10, 2105));
                players.save(new Player("Sam", 9, 1960));
                players.save(new Player("Hana", 8, 1840));
                players.save(new Player("Bao", 7, 1722));
                players.save(new Player("Kai", 6, 1650));
                players.save(new Player("Mai", 5, 1590));
            }
            if (decks.count() == 0) {
                decks.save(new PublicDeck("English Vocabulary", "Alex", 120));
                decks.save(new PublicDeck("IT & Programming Terms", "Minh", 80));
                decks.save(new PublicDeck("Fruits (EN-VI)", "Linh", 24));
            }
        };
    }
}