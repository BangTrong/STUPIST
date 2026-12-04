package com.studypulse.app.presentation.challenge;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;

/** Figma: opponent found. Counts 3, 2, 1 then starts the ranked quiz. */
public class OpponentFoundFragment extends Fragment {

    private CountDownTimer timer;

    public OpponentFoundFragment() {
        super(R.layout.fragment_opponent_found);
    }

    public static OpponentFoundFragment newOnline(long player, long match, long opponent, String name) {
        OpponentFoundFragment f = new OpponentFoundFragment();
        Bundle b = new Bundle();
        b.putLong("playerId", player); b.putLong("matchId", match);
        b.putLong("opponentId", opponent); b.putString("opponentName", name);
        f.setArguments(b); return f;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ((TextView) view.findViewById(R.id.tv_header_title)).setText(R.string.found_title);
        view.findViewById(R.id.btn_back).setOnClickListener(v -> BattleNav.leaveRankedFlow(this));

        TextView tvCountdown = view.findViewById(R.id.tv_countdown);
        if (getArguments() != null && getArguments().containsKey("matchId")) {
            Bundle b = getArguments();
            String name = b.getString("opponentName", "Opponent");
            ((TextView)view.findViewById(R.id.tv_online_opponent)).setText(name);
            ((TextView)view.findViewById(R.id.tv_online_initial)).setText(name.isEmpty() ? "?" : name.substring(0, 1));
            tvCountdown.setText("#" + b.getLong("matchId"));
            ((TextView)view.findViewById(R.id.tv_online_starting)).setText("Matched - starting quiz");
            ((TextView)view.findViewById(R.id.tv_online_info)).setText("Player " + b.getLong("playerId") + " vs " + b.getLong("opponentId") + "");
            timer = new CountDownTimer(3000, 1000) {
                public void onTick(long ms) { tvCountdown.setText("#" + b.getLong("matchId") + " · " + ((ms + 999) / 1000)); }
                public void onFinish() {
                    if (isAdded() && getView() != null && !getParentFragmentManager().isStateSaved())
                        BattleNav.open(OpponentFoundFragment.this, RankedQuizFragment.create(b), null);
                }
            }.start();
            return;
        }
        timer = new CountDownTimer(3000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvCountdown.setText(String.valueOf((int) Math.ceil(millisUntilFinished / 1000.0)));
            }

            @Override
            public void onFinish() {
                if (isAdded()) {
                    BattleNav.open(OpponentFoundFragment.this, PracticeFragment.newRanked(), null);
                }
            }
        }.start();
    }

    @Override
    public void onDestroyView() {
        if (timer != null) {
            timer.cancel();
        }
        super.onDestroyView();
    }
}
