package com.studypulse.app.presentation.challenge;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.fragment.app.Fragment;
import com.studypulse.app.data.remote.BackendRepository;
import org.json.*;

public class RankedQuizFragment extends Fragment {
    private final BackendRepository api = new BackendRepository();
    private JSONArray questions, answers = new JSONArray();
    private LinearLayout panel;
    private long match, player;
    private boolean busy;
    private int generation;
    public static RankedQuizFragment create(Bundle args) {
        RankedQuizFragment f = new RankedQuizFragment(); f.setArguments(new Bundle(args)); return f;
    }
    @Override public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle state) {
        match = requireArguments().getLong("matchId"); player = requireArguments().getLong("playerId");
        if (state != null) try { answers = new JSONArray(state.getString("answers", "[]")); } catch (JSONException ignored) {}
        ScrollView scroll = new ScrollView(requireContext());
        panel = new LinearLayout(requireContext()); panel.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(24 * getResources().getDisplayMetrics().density); panel.setPadding(pad,pad,pad,pad);
        scroll.addView(panel); load(); return scroll;
    }
    @Override public void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); out.putString("answers", answers.toString()); }
    @Override public void onDestroyView() { generation++; panel = null; busy = false; super.onDestroyView(); }
    private void text(String value, int size) { TextView t = new TextView(requireContext()); t.setText(value); t.setTextSize(size); t.setPadding(0,12,0,12); panel.addView(t); }
    private void button(String label, Runnable action) { Button b = new Button(requireContext()); b.setText(label); b.setOnClickListener(v -> action.run()); panel.addView(b); }
    private void screen(String title) { panel.removeAllViews(); text("Ranked · Match #" + match, 18); text(title, 22); }
    private interface Job { void run() throws Exception; }
    private void work(Job job, Runnable success, Runnable retry) {
        if (busy) return; busy = true; final int token = generation;
        android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        new Thread(() -> {
            try { job.run(); main.post(() -> { if (panel == null || token != generation) return; busy=false; success.run(); }); }
            catch (Exception e) { main.post(() -> { if (panel == null || token != generation) return; busy=false; screen("Connection or server error"); text(e.toString(),14); button("Retry",retry); button("Back to Battle", () -> BattleNav.leaveRankedFlow(this)); }); }
        }).start();
    }
    private void load() { screen("Loading questions..."); work(() -> questions=api.rankedQuestions(match,player), this::showQuestion, this::load); }
    private void showQuestion() {
        if (answers.length() >= questions.length()) { submit(); return; }
        int index=answers.length(); JSONObject q=questions.optJSONObject(index);
        screen("Question " + (index+1) + " / " + questions.length()); text(q.optString("prompt"),20);
        JSONArray options=q.optJSONArray("options");
        for(int i=0;i<options.length();i++){ final int choice=i; button(options.optString(i), () -> { if (answers.length()!=index) return; answers.put(choice); showQuestion(); }); }
    }
    private void submit() { screen("Submitting answers..."); final JSONObject[] result={null}; work(() -> result[0]=api.rankedAnswers(match,player,answers), () -> showResult(result[0]), this::submit); }
    private void refresh() { screen("Checking result..."); final JSONObject[] result={null}; work(() -> result[0]=api.rankedResult(match,player), () -> showResult(result[0]), this::refresh); }
    private void showResult(JSONObject result) {
        if ("finished".equals(result.optString("status"))) {
            screen("Match finished"); text("Score A: " + result.optInt("scoreA") + " / Score B: " + result.optInt("scoreB"),20); text("RP change: " + result.optInt("yourRpChange"),20); button("Back to Battle", () -> BattleNav.leaveRankedFlow(this));
        } else { screen("Waiting for opponent"); button("Refresh result",this::refresh); }
    }
}
