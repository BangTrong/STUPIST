package com.studypulse.app.presentation.challenge;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;
import com.studypulse.app.presentation.review.LearnFragment;

public class CommunityFragment extends Fragment {

    public CommunityFragment() {
        super(R.layout.fragment_community);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        View btnDecks = view.findViewById(R.id.open_decks);
        if (btnDecks != null) {
            btnDecks.setOnClickListener(v -> {
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new LearnFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }
    }
}
