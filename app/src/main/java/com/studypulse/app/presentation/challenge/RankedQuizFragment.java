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
    private final android.os.Handler poll = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable pollResult = this::refresh;
    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }
    private String playerName() {
        String[] names = {"Alex", "Minh", "Linh", "Sam"};
        return player >= 1 && player <= names.length ? names[(int)player-1] : "Player " + player;
    }
    private void resultCard(String label, int score) {
        TextView t = new TextView(requireContext());
        t.setText(label + "\n" + score + " pts\n" + (score / 100) + " / " + questions.length() + " correct");
        t.setTextSize(20); t.setGravity(Gravity.CENTER); t.setPadding(dp(16),dp(20),dp(16),dp(20));
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(0xffeaf0ff); bg.setCornerRadius(dp(16)); t.setBackground(bg); t.setTextColor(0xff172554);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(12); panel.addView(t,lp);
    }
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
    @Override public void onViewCreated(View view, Bundle state) {
        super.onViewCreated(view, state);
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
            new androidx.activity.OnBackPressedCallback(true) {
                @Override public void handleOnBackPressed() { if (!busy) confirmLeave(); }
            });
    }
    private void confirmLeave() {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setMessage("Leave this match?")
            .setNegativeButton("Stay", null)
            .setPositiveButton("Leave", (d,w) -> leave()).show();
    }
    private void leave() {
        poll.removeCallbacks(pollResult);
        screen("Leaving match...");
        work(() -> api.leaveRanked(match,player), () -> BattleNav.leaveRankedFlow(this), this::leave);
    }
    @Override public void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); out.putString("answers", answers.toString()); }
    @Override public void onDestroyView() { poll.removeCallbacksAndMessages(null); generation++; panel = null; busy = false; super.onDestroyView(); }
    private void text(String value, int size) { TextView t = new TextView(requireContext()); t.setText(value); t.setTextSize(size); t.setPadding(0,12,0,12); panel.addView(t); }
    private void button(String label, Runnable action) { Button b = new Button(requireContext()); b.setText(label); b.setOnClickListener(v -> action.run()); panel.addView(b); }
    private void screen(String title) { panel.removeAllViews(); text("Ranked · Match #" + match, 18); text(title, 22); }
    private interface Job { void run() throws Exception; }
    private void work(Job job, Runnable success, Runnable retry) {
        if (busy) return; busy = true; final int token = generation;
        android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        new Thread(() -> {
            try { job.run(); main.post(() -> { if (panel == null || token != generation) return; busy=false; success.run(); }); }
            catch (Exception e) { main.post(() -> { if (panel == null || token != generation) return; busy=false; screen("Connection or server error"); android.util.Log.w("RankedQuiz", "Request failed", e); text("Check the server and connection, then retry. If the server restarted, the old match may no longer exist.",16); button("Retry",retry); button("Leave match", this::confirmLeave); button("Return locally (server may retain match)", () -> BattleNav.leaveRankedFlow(this)); }); }
        }).start();
    }
    private void load() { screen("Loading questions..."); work(() -> questions=api.rankedQuestions(match,player), this::showQuestion, this::load); }
    private void showQuestion() {
        if (answers.length() >= questions.length()) { submit(); return; }
        int index=answers.length(); JSONObject q=questions.optJSONObject(index);
        screen("Question " + (index+1) + " / " + questions.length()); text(q.optString("prompt"),20);
        button("Leave match", this::confirmLeave);
        JSONArray options=q.optJSONArray("options");
        for(int i=0;i<options.length();i++){ final int choice=i; button(options.optString(i), () -> { if (answers.length()!=index) return; answers.put(choice); showQuestion(); }); }
    }
    private void submit() { screen("Submitting answers..."); final JSONObject[] result={null}; work(() -> result[0]=api.rankedAnswers(match,player,answers), () -> showResult(result[0]), this::submit); }
    private void refresh() { poll.removeCallbacks(pollResult); if (panel == null || busy) return; screen("Checking result..."); final JSONObject[] result={null}; work(() -> result[0]=api.rankedResult(match,player), () -> showResult(result[0]), this::refresh); }
    private void showResult(JSONObject result) {
        poll.removeCallbacks(pollResult);
        if ("cancelled".equals(result.optString("status"))) {
            screen("Match cancelled"); text("No RP change.",18); button("Back to Battle", () -> BattleNav.leaveRankedFlow(this)); return;
        }
        if ("finished".equals(result.optString("status"))) {
            if (!result.has("yourScore") || !result.has("opponentScore")) {
                screen("Update the backend and retry"); button("Refresh result", this::refresh); return;
            }
            int mine = result.optInt("yourScore"), other = result.optInt("opponentScore"), rp = result.optInt("yourRpChange");
            screen(mine > other ? "Victory!" : mine < other ? "Defeat" : "Draw");
            resultCard(playerName() + " (You)", mine);
            resultCard(requireArguments().getString("opponentName", "Opponent"), other);
            text("RP change: " + (rp > 0 ? "+" : "") + rp, 24);
            button("Play Again", () -> {
                androidx.fragment.app.FragmentManager fm = getParentFragmentManager();
                if (fm.isStateSaved()) return;
                fm.popBackStackImmediate(BattleNav.RANKED_FLOW, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
                fm.beginTransaction().replace(com.studypulse.app.R.id.fragment_container, FindingOpponentFragment.newInstance(player)).addToBackStack(BattleNav.RANKED_FLOW).commit();
            });
            button("Back to Battle", () -> BattleNav.leaveRankedFlow(this));
        } else if ("waiting_for_opponent".equals(result.optString("status"))) {
            screen("Waiting for opponent"); text("Answers submitted. Checking automatically...", 16);
            button("Leave match", this::confirmLeave); button("Refresh result", this::refresh); poll.postDelayed(pollResult, 2000);
        } else { screen("Unexpected match status"); button("Refresh result", this::refresh); }
    }
}
