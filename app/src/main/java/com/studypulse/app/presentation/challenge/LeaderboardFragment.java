package com.studypulse.app.presentation.challenge;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.core.content.ContextCompat;
import com.studypulse.app.R;
import com.studypulse.app.data.remote.BackendRepository;
import org.json.JSONArray;
import org.json.JSONObject;

public class LeaderboardFragment extends Fragment {
    private final Handler main = new Handler(Looper.getMainLooper());
    public LeaderboardFragment() { super(R.layout.fragment_leaderboard); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view, state);
        ((TextView)view.findViewById(R.id.tv_header_title)).setText("Server leaderboard");
        view.findViewById(R.id.btn_back).setOnClickListener(v -> getParentFragmentManager().popBackStack());
        view.findViewById(R.id.tab_week).setVisibility(View.GONE);
        view.findViewById(R.id.tab_season).setVisibility(View.GONE);
        view.findViewById(R.id.tab_friends).setVisibility(View.GONE);
        ((android.widget.TextView) view.findViewById(R.id.tv_your_rank)).setText("All-time RP (demo players)");
        LinearLayout rows = view.findViewById(R.id.container_rows);
        TextView message = new TextView(requireContext());
        message.setText("Loading...");
        rows.addView(message);
        new Thread(() -> {
            try {
                JSONArray data = new BackendRepository().getLeaderboard();
                main.post(() -> {
                    if (getView() != view || !isAdded()) return;
                    rows.removeAllViews();
                    if (data.length() == 0) { message.setText("No players"); rows.addView(message); }
                    for (int i = 0; i < data.length(); i++) {
                        JSONObject player = data.optJSONObject(i);
                        if (player == null) continue;
                        String name = player.optString("name", "Player");
                        View row = getLayoutInflater().inflate(R.layout.item_leaderboard_row, rows, false);
                        TextView rank = row.findViewById(R.id.tv_lb_rank);
                        rank.setText(String.valueOf(i + 1));
                        int color = i == 0 ? R.color.battle_amber : i == 1 ? R.color.battle_silver : i == 2 ? R.color.battle_bronze : R.color.battle_muted;
                        rank.setTextColor(ContextCompat.getColor(requireContext(), color));
                        ((TextView)row.findViewById(R.id.tv_lb_avatar)).setText(name.isEmpty() ? "?" : name.substring(0, 1));
                        ((TextView)row.findViewById(R.id.tv_lb_name)).setText(name);
                        ((TextView)row.findViewById(R.id.tv_lb_points)).setText(player.optInt("rp") + " RP");
                        rows.addView(row);
                    }
                });
            } catch (Exception e) {
                android.util.Log.w("StudyPulseAPI", "Leaderboard failed", e);
                main.post(() -> { if (getView() == view) message.setText("Cannot load leaderboard. Reopen to retry."); });
            }
        }).start();
    }
}
