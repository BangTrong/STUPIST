package com.studypulse.backend;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerRepository extends JpaRepository<Player, Long> {
    java.util.Optional<Player> findByFirebaseUid(String uid);
    List<Player> findByFirebaseUidIsNotNull();
    List<Player> findByFirebaseUidIsNotNullAndNameContainingIgnoreCase(String name);

    List<Player> findTop20ByFirebaseUidIsNotNullOrderByRpDesc();
}