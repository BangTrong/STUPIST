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

        ((android.widget.TextView)view.findViewById(R.id.tv_rank_name)).setText("Ranked");
        ((android.widget.TextView)view.findViewById(R.id.tv_rank_points)).setText("Play with your account");
        ((android.widget.TextView)view.findViewById(R.id.tv_rank_next)).setText("See current RP in Leaderboard");
        view.findViewById(R.id.progress_rank).setVisibility(View.GONE);
        // Practice: opens the practice quiz
        view.findViewById(R.id.btn_practice).setOnClickListener(v ->
                BattleNav.open(this, new DeckPickerFragment(), "deck_picker"));

        // Ranked: Finding Opponent -> Match Found -> Quiz -> Result.
        view.findViewById(R.id.btn_ranked).setOnClickListener(v -> {
            v.setEnabled(false);
            new Thread(() -> {
                try {
                    long id = new com.studypulse.app.data.remote.BackendRepository().currentPlayer().getLong("id");
                    v.post(() -> {
                        v.setEnabled(true);
                        if (isAdded() && getView() == view) BattleNav.open(this, FindingOpponentFragment.newInstance(id), BattleNav.RANKED_FLOW);
                    });
                } catch (Exception e) {
                    v.post(() -> { v.setEnabled(true); if (isAdded()) android.widget.Toast.makeText(requireContext(), "Cannot sign in to Ranked server", android.widget.Toast.LENGTH_LONG).show(); });
                }
            }).start();
        });

        view.findViewById(R.id.btn_leaderboard).setOnClickListener(v ->
                BattleNav.open(this, new LeaderboardFragment(), "leaderboard"));

        view.findViewById(R.id.card_rank).setOnClickListener(v ->
                BattleNav.open(this, new RankTierFragment(), "rank_tier"));
    }
}
