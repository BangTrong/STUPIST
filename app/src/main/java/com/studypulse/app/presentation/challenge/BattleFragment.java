package com.studypulse.app.presentation.challenge;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;

public class BattleFragment extends Fragment {

    public BattleFragment() {
        super(R.layout.fragment_battle);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        ((android.widget.TextView)view.findViewById(R.id.tv_rank_name)).setText("Demo Ranked");
        ((android.widget.TextView)view.findViewById(R.id.tv_rank_points)).setText("Select a demo player");
        ((android.widget.TextView)view.findViewById(R.id.tv_rank_next)).setText("See current RP in Leaderboard");
        view.findViewById(R.id.progress_rank).setVisibility(View.GONE);
        // Practice: opens the practice quiz
        view.findViewById(R.id.btn_practice).setOnClickListener(v ->
                BattleNav.open(this, new DeckPickerFragment(), "deck_picker"));

        // Ranked: Finding Opponent -> Match Found -> Quiz -> Result.
        // Demo identity selection; matchmaking uses the server.
        view.findViewById(R.id.btn_ranked).setOnClickListener(v ->
                new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Select demo player")
                        .setItems(new String[]{"Alex (1)", "Minh (2)", "Linh (3)", "Sam (4)"},
                                (dialog, which) -> BattleNav.open(this,
                                        FindingOpponentFragment.newInstance(which + 1L), BattleNav.RANKED_FLOW))
                        .setNegativeButton("Cancel", null).show());

        view.findViewById(R.id.btn_leaderboard).setOnClickListener(v ->
                BattleNav.open(this, new LeaderboardFragment(), "leaderboard"));

        view.findViewById(R.id.card_rank).setOnClickListener(v ->
                BattleNav.open(this, new RankTierFragment(), "rank_tier"));
    }
}
