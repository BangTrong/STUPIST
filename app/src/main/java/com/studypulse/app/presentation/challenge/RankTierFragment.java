package com.studypulse.app.presentation.challenge;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import android.content.res.ColorStateList;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;

/** Figma: rank tier ("Rank & Leagues"). */
public class RankTierFragment extends Fragment {

    private static final int[] NAMES = {
            R.string.tier_bronze, R.string.tier_silver, R.string.tier_gold,
            R.string.tier_platinum, R.string.tier_diamond};
    private static final int[] RANGES = {
            R.string.tier_bronze_range, R.string.tier_silver_range, R.string.tier_gold_range,
            R.string.tier_platinum_range, R.string.tier_diamond_range};
    private static final int[] COLORS = {
            R.color.battle_bronze, R.color.battle_silver, R.color.battle_gold,
            R.color.battle_teal, R.color.battle_primary};

    /** SAMPLE: current tier index (1 = Silver). Later read from the user's rank points. */
    private static final int CURRENT_TIER = 1;

    public RankTierFragment() {
        super(R.layout.fragment_rank_tier);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ((TextView) view.findViewById(R.id.tv_header_title)).setText(R.string.rank_title);
        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                getParentFragmentManager().popBackStack());

        LinearLayout container = view.findViewById(R.id.container_tiers);
        LayoutInflater inflater = getLayoutInflater();
        for (int i = 0; i < NAMES.length; i++) {
            View row = inflater.inflate(R.layout.item_rank_tier, container, false);
            ((TextView) row.findViewById(R.id.tv_tier_name)).setText(NAMES[i]);
            ((TextView) row.findViewById(R.id.tv_tier_range)).setText(RANGES[i]);

            ImageView icon = row.findViewById(R.id.iv_tier_icon);
            ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), COLORS[i])));

            if (i == CURRENT_TIER) {
                row.findViewById(R.id.tier_emblem)
                        .setBackgroundResource(R.drawable.bg_battle_emblem_blue);
                row.findViewById(R.id.tv_tier_current).setVisibility(View.VISIBLE);
            }
            container.addView(row);
        }
    }
}
