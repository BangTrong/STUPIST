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

    public JSONObject submitResult(long matchId, long playerId, int score) throws Exception {
        String body = "{\"matchId\":" + matchId + ",\"playerId\":" + playerId + ",\"score\":" + score + "}";
        return new JSONObject(post("/api/ranked/result", body));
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

    private String get(String path) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + path).openConnection(java.net.Proxy.NO_PROXY);
        c.setConnectTimeout(TIMEOUT_MS);
        c.setReadTimeout(TIMEOUT_MS);
        c.setRequestMethod("GET");
        return read(c);
    }

    private String post(String path, String json) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + path).openConnection(java.net.Proxy.NO_PROXY);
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
        if (code >= 400) throw new Exception("HTTP " + code + ": " + sb);
        return sb.toString();
    }
}
