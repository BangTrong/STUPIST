package com.studypulse.app.data.remote;

import android.content.SharedPreferences;
import android.os.SystemClock;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;

/** Local demo transport. No HTTP calls; RP is isolated by Firebase UID. */
public class BackendRepository {
    private static final Object LOCK = new Object();
    private static final Map<String, Match> matches = new HashMap<>();
    private static final Random random = new Random();
    private static long nextId = System.currentTimeMillis();
    private static final String[][] QUESTIONS = {
        {"What does CPU stand for?", "Central Processing Unit", "Computer Power Unit", "Control Program Utility", "Central Print Unit"},
        {"Which protocol resolves domain names?", "FTP", "DNS", "SMTP", "SSH"},
        {"What is the opposite of hot?", "Warm", "Fast", "Cold", "Tall"},
        {"Which is a relational database language?", "HTML", "CSS", "XML", "SQL"},
        {"Which memory is volatile?", "RAM", "SSD", "ROM", "HDD"}
    };
    private static final int[] CORRECT = {0,1,2,3,0};
    private static class Match {
        final long id = ++nextId;
        final long ready = SystemClock.elapsedRealtime() + 2500;
        final int botScore;
        JSONObject result;
        Match() { int score=0; for(int i=0;i<5;i++) if(random.nextInt(100)<60) score+=100; botScore=score; }
    }
    private FirebaseUser user() {
        FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();
        if(u==null) throw new IllegalStateException("Sign in required");
        return u;
    }
    private SharedPreferences prefs() {
        return FirebaseApp.getInstance().getApplicationContext().getSharedPreferences("ranked_offline_demo", 0);
    }
    private String name(FirebaseUser u) { return u.getDisplayName()==null || u.getDisplayName().trim().isEmpty() ? "You" : u.getDisplayName(); }
    private JSONObject player(long id,String name,int rp) throws Exception {
        return new JSONObject().put("id",id).put("name",name).put("rp",rp).put("level",1);
    }
    private JSONObject status(String value) throws Exception { return new JSONObject().put("status",value); }
    private JSONObject matchStatus(Match m) throws Exception {
        if(m==null) return status("idle");
        if(SystemClock.elapsedRealtime()<m.ready) return status("waiting");
        return status("matched").put("matchId",m.id).put("opponentId",2).put("opponentName","Study Bot");
    }
    private Match requireMatch(String uid,long id,long player) {
        Match m=matches.get(uid);
        if(player!=1 || m==null || m.id!=id) throw new IllegalStateException("Demo match expired");
        return m;
    }
    public boolean isServerUp() { return true; }
    public JSONObject currentPlayer() throws Exception { FirebaseUser u=user(); return player(1,name(u),prefs().getInt(u.getUid(),0)); }
    public JSONObject queueRanked(long playerId) throws Exception {
        synchronized(LOCK) { String uid=user().getUid(); Match m=new Match(); matches.put(uid,m); return matchStatus(m); }
    }
    public JSONObject rankedStatus(long playerId) throws Exception { synchronized(LOCK) { return matchStatus(matches.get(user().getUid())); } }
    public JSONObject cancelRanked(long playerId) throws Exception { synchronized(LOCK) { matches.remove(user().getUid()); return status("idle"); } }
    public JSONArray rankedQuestions(long matchId,long playerId) throws Exception {
        synchronized(LOCK) { requireMatch(user().getUid(),matchId,playerId); JSONArray result=new JSONArray();
            for(String[] q:QUESTIONS) { JSONArray opts=new JSONArray(); for(int i=1;i<q.length;i++) opts.put(q[i]); result.put(new JSONObject().put("prompt",q[0]).put("options",opts)); } return result; }
    }
    public JSONObject rankedAnswers(long matchId,long playerId,JSONArray answers) throws Exception {
        synchronized(LOCK) { String uid=user().getUid(); Match m=requireMatch(uid,matchId,playerId); if(m.result!=null) return m.result;
            if(answers.length()!=CORRECT.length) throw new IllegalArgumentException("Invalid answer count");
            int score=0; for(int i=0;i<CORRECT.length;i++) { int a=answers.getInt(i); if(a<0 || a>3) throw new IllegalArgumentException("Invalid answer"); if(a==CORRECT[i]) score+=100; }
            int old=prefs().getInt(uid,0), delta=score>m.botScore?24:score<m.botScore?-12:0, rp=Math.max(0,old+delta);
            JSONObject result=status("finished").put("yourScore",score).put("opponentScore",m.botScore).put("yourRpChange",rp-old);
            if(!prefs().edit().putInt(uid,rp).commit()) throw new IllegalStateException("Cannot save RP");
            m.result=result; return result; }
    }
    public JSONObject rankedResult(long matchId,long playerId) throws Exception { synchronized(LOCK) { Match m=requireMatch(user().getUid(),matchId,playerId); return m.result==null?status("waiting_for_opponent"):m.result; } }
    public JSONObject leaveRanked(long matchId,long playerId) throws Exception { synchronized(LOCK) { String uid=user().getUid(); Match m=requireMatch(uid,matchId,playerId); if(m.result!=null) return m.result; matches.remove(uid); return status("cancelled"); } }
    public JSONArray getLeaderboard() throws Exception {
        List<JSONObject> rows=new ArrayList<>(); rows.add(currentPlayer()); rows.add(player(2,"Alex (Bot)",120)); rows.add(player(3,"Minh (Bot)",72)); rows.add(player(4,"Linh (Bot)",24));
        rows.sort((a,b)->Integer.compare(b.optInt("rp"),a.optInt("rp"))); JSONArray out=new JSONArray(); for(JSONObject row:rows) out.put(row); return out;
    }
    public JSONArray searchPlayers(String query) throws Exception { JSONArray out=new JSONArray(); JSONArray rows=getLeaderboard(); for(int i=0;i<rows.length();i++){ JSONObject row=rows.getJSONObject(i); if(row.optLong("id")!=1 && row.optString("name").toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) out.put(row); } return out; }
    public JSONArray getPublicDecks() throws Exception { return new JSONArray().put(deck(1,"English Vocabulary","Alex (Demo)",120)).put(deck(2,"IT & Programming Terms","Minh (Demo)",80)).put(deck(3,"Fruits (EN-VI)","Linh (Demo)",24)); }
    private JSONObject deck(int id,String name,String owner,int count) throws Exception { return new JSONObject().put("id",id).put("name",name).put("ownerName",owner).put("cardCount",count); }
}
