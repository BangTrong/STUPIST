package com.studypulse.app.presentation.auth;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.studypulse.app.R;
import com.studypulse.app.data.local.AppDatabase;
import com.studypulse.app.data.local.entity.Deck;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileFragment extends Fragment {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Nút back
        view.findViewById(R.id.button_myprofile)
                .setOnClickListener(v ->
                        getParentFragmentManager().popBackStack());

        // Nút Edit Profile chuyển trang
        Button btnEditProfile = view.findViewById(R.id.btnEditProfile);
        if (btnEditProfile != null) {
            btnEditProfile.setOnClickListener(v ->
                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragment_container, new EditProfile())
                            .addToBackStack(null)
                            .commit()
            );
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProfileData();
    }

    private void loadProfileData() {
        Context context = getContext();
        if (getView() == null || context == null) return;
        Context appContext = context.getApplicationContext();

        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(appContext);

            int deckCount = 0;
            int cardCount = 0;

            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            if (currentUser != null) {
                List<Deck> userDecks = db.deckDao().getAllDecksByUserId(currentUser.getUid());
                if (userDecks != null) {
                    deckCount = userDecks.size();
                    for (Deck deck : userDecks) {
                        cardCount += db.cardDao().getCardsByDeckId(deck.getId()).size();
                    }
                }
            }

            int streak = StreakManager.getStreak(appContext);
            String userName = StreakManager.getUserName(appContext);
            String userBio = StreakManager.getUserBio(appContext);

            final int finalDeckCount = deckCount;
            final int finalCardCount = cardCount;

            if (isAdded() && getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    View view = getView();
                    if (view == null || !isAdded()) return;

                    TextView tvUserName = view.findViewById(R.id.tvUserName);
                    if (tvUserName != null) tvUserName.setText(userName);

                    TextView tvUserHandle = view.findViewById(R.id.tvUserHandle);
                    if (tvUserHandle != null) {
                        String handle = "@" + (userName != null ? userName.trim().replaceAll("\\s+", "_") : "user");
                        tvUserHandle.setText(handle);
                    }

                    ImageView ivAvatar = view.findViewById(R.id.ivAvatar);
                    if (ivAvatar != null) {
                        StreakManager.loadUserAvatar(view.getContext(), ivAvatar);
                    }

                    TextView tvBio = view.findViewById(R.id.tvUserBio);
                    if (tvBio != null) tvBio.setText(userBio);

                    TextView tvDayStreak = view.findViewById(R.id.tvDayStreak);
                    if (tvDayStreak != null) tvDayStreak.setText(String.valueOf(streak));

                    TextView tvMyDeck = view.findViewById(R.id.my_deck);
                    if (tvMyDeck != null) tvMyDeck.setText(String.valueOf(finalDeckCount));

                    TextView tvLearned = view.findViewById(R.id.learned);
                    if (tvLearned != null) tvLearned.setText(String.valueOf(finalCardCount));
                });
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}