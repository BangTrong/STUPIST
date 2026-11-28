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

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ((TextView) view.findViewById(R.id.tv_header_title)).setText(R.string.found_title);
        view.findViewById(R.id.btn_back).setOnClickListener(v -> BattleNav.leaveRankedFlow(this));

        TextView tvCountdown = view.findViewById(R.id.tv_countdown);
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
