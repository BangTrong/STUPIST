package com.studypulse.app.data.remote;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * TH-05: calls the Spring Boot backend (folder backend/). Plain HttpURLConnection,
 * no extra libraries. ALL methods block: call them from a background thread only.
 */
public class BackendRepository {

    /** Configurable with -PbackendUrl; default uses adb reverse. */
    public static final String BASE_URL = com.studypulse.app.BuildConfig.BACKEND_URL;

    private static final int TIMEOUT_MS = 15000;

    public boolean isServerUp() {
        try {
            JSONObject o = new JSONObject(get("/api/health"));
            return "ok".equals(o.optString("status"));
        } catch (Exception e) {
            return false;
        }
    }

    public JSONArray searchPlayers(String query) throws Exception {
        return new JSONArray(get("/api/players?query=" + URLEncoder.encode(query, "UTF-8")));
    }

    public JSONArray getPublicDecks() throws Exception {
        return new JSONArray(get("/api/decks/public"));
    }

    public JSONArray getLeaderboard() throws Exception {
        return new JSONArray(get("/api/leaderboard"));
    }

    public JSONObject queueRanked(long playerId) throws Exception {
        return new JSONObject(post("/api/ranked/queue", "{\"playerId\":" + playerId + "}"));
    }

    public JSONObject cancelRanked(long playerId) throws Exception {
        return new JSONObject(post("/api/ranked/cancel", "{\"playerId\":" + playerId + "}"));
    }

    public JSONObject rankedStatus(long playerId) throws Exception {
        return new JSONObject(get("/api/ranked/status?playerId=" + playerId));
    }

    public JSONArray rankedQuestions(long matchId, long playerId) throws Exception {
        return new JSONObject(get("/api/ranked/questions?matchId=" + matchId + "&playerId=" + playerId)).getJSONArray("questions");
    }
    public JSONObject rankedAnswers(long matchId, long playerId, JSONArray answers) throws Exception {
        JSONObject body = new JSONObject();
        body.put("matchId", matchId); body.put("playerId", playerId); body.put("answers", answers);
        return new JSONObject(post("/api/ranked/answers", body.toString()));
    }
    public JSONObject rankedResult(long matchId, long playerId) throws Exception {
        return new JSONObject(get("/api/ranked/result?matchId=" + matchId + "&playerId=" + playerId));
    }

    public JSONObject leaveRanked(long matchId, long playerId) throws Exception {
        JSONObject body = new JSONObject();
        body.put("matchId", matchId); body.put("playerId", playerId);
        return new JSONObject(post("/api/ranked/leave", body.toString()));
    }

    public JSONObject currentPlayer() throws Exception { return new JSONObject(get("/api/me")); }
    private void authorize(HttpURLConnection c, String path) throws Exception {
        c.setInstanceFollowRedirects(false);
        if (path.equals("/api/health")) return;
        URL url = c.getURL();
        if (!"https".equalsIgnoreCase(url.getProtocol()) &&
                !(com.studypulse.app.BuildConfig.DEBUG && "http".equalsIgnoreCase(url.getProtocol()) &&
                  ("127.0.0.1".equals(url.getHost()) || "10.0.2.2".equals(url.getHost())))) {
            throw new IllegalStateException("HTTPS required for Firebase credentials");
        }
        com.google.firebase.auth.FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) throw new IllegalStateException("Sign in required");
        String token = com.google.android.gms.tasks.Tasks.await(user.getIdToken(false), 15, java.util.concurrent.TimeUnit.SECONDS).getToken();
        if (token == null) throw new IllegalStateException("Missing Firebase token");
        c.setRequestProperty("Authorization", "Bearer " + token);
    }
    private String get(String path) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + path).openConnection(java.net.Proxy.NO_PROXY);
        authorize(c, path);
        c.setConnectTimeout(TIMEOUT_MS);
        c.setReadTimeout(TIMEOUT_MS);
        c.setRequestMethod("GET");
        return read(c);
    }

    private String post(String path, String json) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + path).openConnection(java.net.Proxy.NO_PROXY);
        authorize(c, path);
        c.setConnectTimeout(TIMEOUT_MS);
        c.setReadTimeout(TIMEOUT_MS);
        c.setRequestMethod("POST");
        c.setRequestProperty("Content-Type", "application/json");
        c.setDoOutput(true);
        try (OutputStream os = c.getOutputStream()) {
            os.write(json.getBytes(StandardCharsets.UTF_8));
        }
        return read(c);
    }

    private String read(HttpURLConnection c) throws Exception {
        int code = c.getResponseCode();
        BufferedReader r = new BufferedReader(new InputStreamReader(
                code >= 400 ? c.getErrorStream() : c.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) sb.append(line);
        r.close();
        c.disconnect();
        if (code < 200 || code >= 300) throw new Exception("HTTP " + code + ": " + sb);
        return sb.toString();
    }
}
