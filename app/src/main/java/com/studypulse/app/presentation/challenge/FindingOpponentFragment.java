package com.studypulse.app.presentation.challenge;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.activity.OnBackPressedCallback;
import androidx.fragment.app.Fragment;
import com.studypulse.app.R;
import com.studypulse.app.data.remote.BackendRepository;
import org.json.JSONObject;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FindingOpponentFragment extends Fragment {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final BackendRepository api = new BackendRepository();
    private ExecutorService worker;
    private TextView elapsed;
    private long playerId, started;
    private boolean active, cancelling, matched;
    public FindingOpponentFragment() { super(R.layout.fragment_finding_opponent); }
    public static FindingOpponentFragment newInstance(long id) {
        FindingOpponentFragment f = new FindingOpponentFragment();
        Bundle b = new Bundle(); b.putLong("playerId", id); f.setArguments(b); return f;
    }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view, state);
        playerId = requireArguments().getLong("playerId");
        worker = Executors.newSingleThreadExecutor();
        active = true; cancelling = false; matched = false; started = SystemClock.elapsedRealtime();
        ((TextView)view.findViewById(R.id.tv_header_title)).setText("Ranked - Player " + playerId);
        elapsed = view.findViewById(R.id.tv_elapsed);
        view.findViewById(R.id.btn_back).setOnClickListener(v -> cancel());
        view.findViewById(R.id.btn_cancel_search).setOnClickListener(v -> cancel());
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { cancel(); }
        });
        request(true);
    }
    private void request(boolean queue) {
        if (!active || cancelling || matched) return;
        worker.execute(() -> {
            try {
                JSONObject result = queue ? api.queueRanked(playerId) : api.rankedStatus(playerId);
                handler.post(() -> { if (active && !cancelling && !matched) show(result); });
            } catch (Exception e) { handler.post(() -> { if (active && !cancelling) error(e); }); }
        });
    }
    private void show(JSONObject result) {
        String status = result.optString("status");
        if ("matched".equals(status)) {
            matched = true;
            BattleNav.open(this, OpponentFoundFragment.newOnline(playerId, result.optLong("matchId"),
                    result.optLong("opponentId"), result.optString("opponentName")), null);
        } else if ("waiting".equals(status)) {
            long seconds = (SystemClock.elapsedRealtime() - started) / 1000;
            elapsed.setText(String.format(java.util.Locale.US, "%02d:%02d", seconds / 60, seconds % 60));
            handler.postDelayed(() -> request(false), 1000);
        } else {
            elapsed.setText("Queue ended. Cancel and retry.");
        }
    }
    private void error(Exception e) { android.util.Log.w("RankedSearch", "Request failed", e); elapsed.setText("Cannot connect to server. Cancel to retry."); }
    private void cancel() {
        if (!active || cancelling || matched) return;
        cancelling = true; elapsed.setText("Cancelling...");
        worker.execute(() -> {
            try {
                JSONObject result = api.cancelRanked(playerId);
                handler.post(() -> {
                    if (!active) return;
                    cancelling = false;
                    if ("idle".equals(result.optString("status"))) BattleNav.leaveRankedFlow(this);
                    else show(result);
                });
            } catch (Exception e) { handler.post(() -> { if (active) { cancelling = false; error(e); } }); }
        });
    }
    @Override public void onDestroyView() {
        active = false; handler.removeCallbacksAndMessages(null);
        if (worker != null) {
            if (!matched && !cancelling) worker.execute(() -> { try { api.cancelRanked(playerId); } catch (Exception ignored) {} });
            worker.shutdown();
        }
        super.onDestroyView();
    }
}
