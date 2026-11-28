package com.studypulse.app.presentation.challenge;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;

/** Figma: leaderboard. Uses SAMPLE data until the server (TH-05) provides real rankings. */
public class LeaderboardFragment extends Fragment {

    // SAMPLE DATA from Figma
    private static final String[] NAMES = {"Mai Tran", "Alex Nguyen", "Khoa Le", "Thuy Pham", "Minh Vo"};
    private static final String[] POINTS = {"2,880 RP", "2,660 RP", "2,430 RP", "2,290 RP", "2,120 RP"};
    private static final int[] RANK_COLORS = {
            R.color.battle_amber, R.color.battle_silver, R.color.battle_bronze,
            R.color.battle_muted, R.color.battle_muted};
    private static final int SAMPLE_MY_RANK = 28;

    private TextView[] tabs;

    public LeaderboardFragment() {
        super(R.layout.fragment_leaderboard);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ((TextView) view.findViewById(R.id.tv_header_title)).setText(R.string.lb_title);
        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                getParentFragmentManager().popBackStack());

        tabs = new TextView[]{
                view.findViewById(R.id.tab_week),
                view.findViewById(R.id.tab_season),
                view.findViewById(R.id.tab_friends)
        };
        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            tabs[i].setOnClickListener(v -> selectTab(index));
        }
        selectTab(0);

        ((TextView) view.findViewById(R.id.tv_your_rank))
                .setText(getString(R.string.lb_your_rank, SAMPLE_MY_RANK));

        LinearLayout container = view.findViewById(R.id.container_rows);
        LayoutInflater inflater = getLayoutInflater();
        for (int i = 0; i < NAMES.length; i++) {
            View row = inflater.inflate(R.layout.item_leaderboard_row, container, false);
            TextView rank = row.findViewById(R.id.tv_lb_rank);
            rank.setText(String.format("%02d", i + 1));
            rank.setTextColor(ContextCompat.getColor(requireContext(), RANK_COLORS[i]));
            ((TextView) row.findViewById(R.id.tv_lb_avatar)).setText(NAMES[i].substring(0, 1));
            ((TextView) row.findViewById(R.id.tv_lb_name)).setText(NAMES[i]);
            ((TextView) row.findViewById(R.id.tv_lb_points)).setText(POINTS[i]);
            container.addView(row);
        }
    }

    /** Tabs only change their look for now; all tabs show the same sample list. */
    private void selectTab(int selected) {
        for (int i = 0; i < tabs.length; i++) {
            boolean on = i == selected;
            tabs[i].setBackgroundResource(on ? R.drawable.bg_battle_tab_on : R.drawable.bg_battle_tab_off);
            tabs[i].setTextColor(ContextCompat.getColor(requireContext(),
                    on ? R.color.battle_primary : R.color.battle_muted));
        }
    }
}
