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

        // Practice: opens the practice quiz
        view.findViewById(R.id.btn_practice).setOnClickListener(v ->
                BattleNav.open(this, new DeckPickerFragment(), "deck_picker"));

        // Ranked: Finding Opponent -> Match Found -> Quiz -> Result.
        // Demo flow with sample opponent until the Spring Boot server (TH-05) is ready.
        view.findViewById(R.id.btn_ranked).setOnClickListener(v ->
                BattleNav.open(this, new FindingOpponentFragment(), BattleNav.RANKED_FLOW));

        view.findViewById(R.id.btn_leaderboard).setOnClickListener(v ->
                BattleNav.open(this, new LeaderboardFragment(), "leaderboard"));

        view.findViewById(R.id.card_rank).setOnClickListener(v ->
                BattleNav.open(this, new RankTierFragment(), "rank_tier"));
    }
}
