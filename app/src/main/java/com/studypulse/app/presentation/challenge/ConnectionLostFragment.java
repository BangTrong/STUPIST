package com.studypulse.app.presentation.challenge;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;

/**
 * Figma: connection interrupted. UI only. TH-05 opens it when the server connection drops
 * and calls retry logic from the "Try Again" button.
 */
public class ConnectionLostFragment extends Fragment {

    public ConnectionLostFragment() {
        super(R.layout.fragment_connection_lost);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ((TextView) view.findViewById(R.id.tv_header_title)).setText(R.string.conn_title);
        view.findViewById(R.id.btn_back).setOnClickListener(v -> BattleNav.leaveRankedFlow(this));
        view.findViewById(R.id.btn_leave_match).setOnClickListener(v -> BattleNav.leaveRankedFlow(this));

        // TODO(TH-05): reconnect to the match.
        view.findViewById(R.id.btn_try_again).setOnClickListener(v ->
                getParentFragmentManager().popBackStack());
    }
}
