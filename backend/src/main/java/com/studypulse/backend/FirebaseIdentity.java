package com.studypulse.backend;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class FirebaseIdentity {
    private final PlayerRepository players;
    private final FirebaseAuth auth;
    public FirebaseIdentity(PlayerRepository players, @org.springframework.beans.factory.annotation.Value("${firebase.project-id}") String projectId) throws java.io.IOException {
        this.players = players;
        FirebaseOptions options = FirebaseOptions.builder().setCredentials(GoogleCredentials.getApplicationDefault()).setProjectId(projectId).build();
        this.auth = FirebaseAuth.getInstance(FirebaseApp.initializeApp(options));
    }
    public synchronized Player current() {
        var attrs = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        String header = attrs.getRequest().getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        FirebaseToken token;
        try { token = auth.verifyIdToken(header.substring(7)); }
        catch (Exception e) { throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Firebase token"); }
        String name = token.getName();
        if (name == null || name.isBlank()) name = "Player";
        final String display = name.substring(0, Math.min(100, name.length()));
        return players.findByFirebaseUid(token.getUid()).orElseGet(() -> players.save(new Player(token.getUid(), display)));
    }
    public void require(Long id) {
        if (!current().getId().equals(id)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Wrong player");
    }
}
