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
            if (decks.count() == 0) {
                decks.save(new PublicDeck("English Vocabulary", "Alex", 120));
                decks.save(new PublicDeck("IT & Programming Terms", "Minh", 80));
                decks.save(new PublicDeck("Fruits (EN-VI)", "Linh", 24));
            }
        };
    }
}