package com.studypulse.app.presentation.challenge;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;

/** Figma: Victory / Defeat result. One layout, content depends on who scored more. */
public class BattleResultFragment extends Fragment {

    private static final String ARG_MY_SCORE = "my_score";
    private static final String ARG_OPP_SCORE = "opp_score";

    // SAMPLE rank point change from Figma (+24 / -12). TH-05 will get this from the server.
    private static final int SAMPLE_RP_GAIN = 24;
    private static final int SAMPLE_RP_LOSS = 12;

    public static BattleResultFragment newInstance(int myScore, int opponentScore) {
        BattleResultFragment fragment = new BattleResultFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_MY_SCORE, myScore);
        args.putInt(ARG_OPP_SCORE, opponentScore);
        fragment.setArguments(args);
        return fragment;
    }

    public BattleResultFragment() {
        super(R.layout.fragment_battle_result);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = getArguments();
        int mine = args != null ? args.getInt(ARG_MY_SCORE) : 0;
        int theirs = args != null ? args.getInt(ARG_OPP_SCORE) : 0;
        boolean win = mine > theirs;

        ((TextView) view.findViewById(R.id.tv_header_title)).setText(R.string.result_title);
        view.findViewById(R.id.btn_back).setOnClickListener(v -> BattleNav.leaveRankedFlow(this));
        view.findViewById(R.id.btn_back_to_battle).setOnClickListener(v -> BattleNav.leaveRankedFlow(this));

        ((TextView) view.findViewById(R.id.tv_result_you)).setText(String.valueOf(mine));
        ((TextView) view.findViewById(R.id.tv_result_opp)).setText(String.valueOf(theirs));

        ImageView icon = view.findViewById(R.id.iv_result_icon);
        TextView rp = view.findViewById(R.id.tv_result_rp);

        if (win) {
            view.findViewById(R.id.result_emblem).setBackgroundResource(R.drawable.bg_battle_circle_gold);
            icon.setImageResource(R.drawable.ic_battle_star);
            tint(icon, R.color.battle_amber);
            ((TextView) view.findViewById(R.id.tv_result_title)).setText(R.string.result_victory);
            ((TextView) view.findViewById(R.id.tv_result_subtitle)).setText(R.string.result_victory_desc);
            rp.setText(getString(R.string.result_rp_gain, SAMPLE_RP_GAIN));
            rp.setTextColor(ContextCompat.getColor(requireContext(), R.color.battle_teal));
        } else {
            view.findViewById(R.id.result_emblem).setBackgroundResource(R.drawable.bg_battle_circle_blue);
            icon.setImageResource(R.drawable.ic_battle_diamond_outline);
            tint(icon, R.color.battle_primary);
            ((TextView) view.findViewById(R.id.tv_result_title)).setText(R.string.result_defeat);
            ((TextView) view.findViewById(R.id.tv_result_subtitle)).setText(R.string.result_defeat_desc);
            rp.setText(getString(R.string.result_rp_loss, SAMPLE_RP_LOSS));
            rp.setTextColor(ContextCompat.getColor(requireContext(), R.color.battle_red));
        }
    }

    private void tint(ImageView icon, int colorRes) {
        ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), colorRes)));
    }
}
