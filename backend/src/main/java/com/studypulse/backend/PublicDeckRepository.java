package com.studypulse.backend;


import org.springframework.data.jpa.repository.JpaRepository;

public interface PublicDeckRepository extends JpaRepository<PublicDeck, Long> {
}