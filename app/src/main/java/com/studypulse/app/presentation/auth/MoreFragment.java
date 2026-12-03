
package com.studypulse.app.presentation.auth;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.studypulse.app.MainActivity;
import com.studypulse.app.R;
import com.studypulse.app.data.local.AppDatabase;
import com.studypulse.app.data.local.entity.Deck;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MoreFragment extends Fragment {

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    public MoreFragment() {
        super(R.layout.fragment_more);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        View viewProfile = view.findViewById(R.id.tvViewProfile);

        if (viewProfile != null) {
            viewProfile.setOnClickListener(v ->
                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragment_container, new ProfileFragment())
                            .addToBackStack(null)
                            .commit()
            );
        }

        View itemEditProfile = view.findViewById(R.id.itemEditProfile);

        if (itemEditProfile != null) {
            itemEditProfile.setOnClickListener(v ->
                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragment_container, new EditProfile())
                            .addToBackStack(null)
                            .commit()
            );
        }

        View itemSettings = view.findViewById(R.id.itemSettings);

        if (itemSettings != null) {
            itemSettings.setOnClickListener(v ->
                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragment_container, new SettingFragment())
                            .addToBackStack(null)
                            .commit()
            );
        }

        View btnLogout = view.findViewById(R.id.btnLogout);

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {

                FirebaseAuth.getInstance().signOut();

                requireContext()
                        .getSharedPreferences(
                                "LoginPrefs",
                                Context.MODE_PRIVATE
                        )
                        .edit()
                        .clear()
                        .apply();

                Intent intent = new Intent(
                        requireActivity(),
                        WelcomeActivity.class
                );

                intent.setFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK |
                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                );

                startActivity(intent);
                requireActivity().finish();
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserData();
    }

    private void loadUserData() {

        if (getView() == null || getContext() == null) {
            return;
        }

        FirebaseUser currentUser =
                FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            return;
        }

        String userId = currentUser.getUid();

        Context context = requireContext().getApplicationContext();

        executor.execute(() -> {

            AppDatabase db = AppDatabase.getInstance(context);

            // Lấy deck của tài khoản hiện tại
            List<Deck> userDecks =
                    db.deckDao().getAllDecksByUserId(userId);

            int deckCount = userDecks.size();

            // Chỉ đếm card thuộc các deck của tài khoản hiện tại
            int cardCount = 0;

            for (Deck deck : userDecks) {
                cardCount += db.cardDao()
                        .getCardsByDeckId(deck.getId())
                        .size();
            }

            final int finalCardCount = cardCount;

            int streak = StreakManager.updateAndGetStreak(context);

            String userName = StreakManager.getUserName(context);

            if (!isAdded()) {
                return;
            }

            requireActivity().runOnUiThread(() -> {

                View view = getView();

                if (view == null || !isAdded()) {
                    return;
                }

                TextView tvDayStreak =
                        view.findViewById(R.id.tvDayStreak);

                if (tvDayStreak != null) {
                    tvDayStreak.setText(String.valueOf(streak));
                }

                TextView tvDecksCount =
                        view.findViewById(R.id.tvDecksCount);

                if (tvDecksCount != null) {
                    tvDecksCount.setText(String.valueOf(deckCount));
                }

                TextView tvCardsCount =
                        view.findViewById(R.id.tvCardsCount);

                if (tvCardsCount != null) {
                    tvCardsCount.setText(String.valueOf(finalCardCount));
                }

                TextView tvUserName =
                        view.findViewById(R.id.tvUserName);

                if (tvUserName != null) {
                    tvUserName.setText(userName);
                }

                TextView tvUserHandle =
                        view.findViewById(R.id.tvUserHandle);

                if (tvUserHandle != null) {

                    String handle = "@" +
                            (userName != null
                                    ? userName.trim().replaceAll("\\s+", "_")
                                    : "user");

                    tvUserHandle.setText(handle);
                }

                ImageView ivAvatar =
                        view.findViewById(R.id.ivAvatar);

                if (ivAvatar != null) {
                    StreakManager.loadUserAvatar(
                            requireContext(),
                            ivAvatar
                    );
                }

                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).refreshHeader();
                }
            });
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
