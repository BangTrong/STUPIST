package com.studypulse.app.presentation.challenge;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;

/** Figma: finding opponent. DEMO: finds a sample opponent after a few seconds (no server yet). */
public class FindingOpponentFragment extends Fragment {

    private static final int DEMO_SECONDS_TO_FIND = 4;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView tvElapsed;
    private int seconds = 0;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!isAdded()) {
                return;
            }
            tvElapsed.setText(getString(R.string.finding_elapsed,
                    String.format("%02d:%02d", seconds / 60, seconds % 60)));
            if (seconds >= DEMO_SECONDS_TO_FIND) {
                // TODO(TH-05): replace this demo with the real matchmaking result from the server.
                BattleNav.open(FindingOpponentFragment.this, new OpponentFoundFragment(), null);
                return;
            }
            seconds++;
            handler.postDelayed(this, 1000);
        }
    };

    public FindingOpponentFragment() {
        super(R.layout.fragment_finding_opponent);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ((TextView) view.findViewById(R.id.tv_header_title)).setText(R.string.finding_title);
        tvElapsed = view.findViewById(R.id.tv_elapsed);

        view.findViewById(R.id.btn_back).setOnClickListener(v -> BattleNav.leaveRankedFlow(this));
        view.findViewById(R.id.btn_cancel_search).setOnClickListener(v -> BattleNav.leaveRankedFlow(this));

        handler.post(tick);
    }

    @Override
    public void onDestroyView() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroyView();
    }
}
