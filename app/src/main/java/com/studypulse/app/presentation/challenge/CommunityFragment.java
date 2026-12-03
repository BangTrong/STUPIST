package com.studypulse.app.presentation.challenge;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;
import com.studypulse.app.presentation.online.FriendsFragment;
import com.studypulse.app.presentation.online.PublicDecksFragment;

/**
 * TH-04: Community hub. NOTE: in fragment_community.xml the ids are swapped with
 * the labels: id open_decks shows "Friends", id open_friends shows "Decks".
 * We wire by the label the user sees.
 */
public class CommunityFragment extends Fragment {

    public CommunityFragment() {
        super(R.layout.fragment_community);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Card labelled "Friends" (id open_decks)
        view.findViewById(R.id.open_decks).setOnClickListener(v -> open(new FriendsFragment(), "friends"));
        // Card labelled "Decks" (id open_friends)
        view.findViewById(R.id.open_friends).setOnClickListener(v -> open(new PublicDecksFragment(), "public_decks"));
        // "Clubs" card: not part of TH-04, nothing to open yet
    }

    private void open(Fragment f, String name) {
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, f)
                .addToBackStack(name)
                .commit();
    }
}