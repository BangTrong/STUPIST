
package com.studypulse.app.presentation.auth;

import android.app.Activity;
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

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        // Nút back
        View btnBack = view.findViewById(R.id.button_myprofile);

        if (btnBack != null) {
            btnBack.setOnClickListener(v ->
                    getParentFragmentManager().popBackStack()
            );
        }

        // Nút Edit Profile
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

        Activity activity = getActivity();

        if (activity == null) {
            return;
        }

        executor.execute(() -> {

            AppDatabase db = AppDatabase.getInstance(context);

            // Lấy deck của tài khoản hiện tại
            List<Deck> userDecks =
                    db.deckDao().getAllDecksByUserId(userId);

            int deckCount = userDecks.size();

            // Đếm card thuộc các deck của tài khoản
            int cardCount = 0;

            for (Deck deck : userDecks) {
                cardCount += db.cardDao()
                        .getCardsByDeckId(deck.getId())
                        .size();
            }

            // Lưu kết quả vào biến final để sử dụng trong lambda
            final int finalDeckCount = deckCount;
            final int finalCardCount = cardCount;

            int streak = StreakManager.getStreak(context);
            String userName = StreakManager.getUserName(context);
            String userBio = StreakManager.getUserBio(context);

            activity.runOnUiThread(() -> {

                View view = getView();

                if (view == null || !isAdded()) {
                    return;
                }

                // Tên người dùng
                TextView tvUserName =
                        view.findViewById(R.id.tvUserName);

                if (tvUserName != null) {
                    tvUserName.setText(userName);
                }

                // Username
                TextView tvUserHandle =
                        view.findViewById(R.id.tvUserHandle);

                if (tvUserHandle != null) {

                    String handle = "@" +
                            (userName != null
                                    ? userName.trim().replaceAll("\\s+", "_")
                                    : "user");

                    tvUserHandle.setText(handle);
                }

                // Avatar
                ImageView ivAvatar =
                        view.findViewById(R.id.ivAvatar);

                if (ivAvatar != null) {
                    StreakManager.loadUserAvatar(context, ivAvatar);
                }

                // Bio
                TextView tvBio =
                        view.findViewById(R.id.tvUserBio);

                if (tvBio != null) {
                    tvBio.setText(userBio);
                }

                // Streak
                TextView tvDayStreak =
                        view.findViewById(R.id.tvDayStreak);

                if (tvDayStreak != null) {
                    tvDayStreak.setText(String.valueOf(streak));
                }

                // Số deck
                TextView tvMyDeck =
                        view.findViewById(R.id.my_deck);

                if (tvMyDeck != null) {
                    tvMyDeck.setText(String.valueOf(finalDeckCount));
                }

                // Số card
                TextView tvLearned =
                        view.findViewById(R.id.learned);

                if (tvLearned != null) {
                    tvLearned.setText(String.valueOf(finalCardCount));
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
