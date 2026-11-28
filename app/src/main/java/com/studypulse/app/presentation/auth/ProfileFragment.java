package com.studypulse.app.presentation.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;
import com.studypulse.app.data.local.AppDatabase;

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
        if (getView() == null || getContext() == null) return;

        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext());
            int deckCount = db.deckDao().getAllDecks().size();
            int cardCount = db.cardDao().getAllCards().size();
            int streak = StreakManager.getStreak(requireContext());
            String userName = StreakManager.getUserName(requireContext());
            String userBio = StreakManager.getUserBio(requireContext());

            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    View view = getView();
                    if (view == null) return;

                    TextView tvUserName = view.findViewById(R.id.tvUserName);
                    if (tvUserName != null) tvUserName.setText(userName);

                    TextView tvUserHandle = view.findViewById(R.id.tvUserHandle);
                    if (tvUserHandle != null) {
                        String handle = "@" + (userName != null ? userName.trim().replaceAll("\\s+", "_") : "user");
                        tvUserHandle.setText(handle);
                    }

                    android.widget.ImageView ivAvatar = view.findViewById(R.id.ivAvatar);
                    if (ivAvatar != null) {
                        StreakManager.loadUserAvatar(requireContext(), ivAvatar);
                    }

                    TextView tvBio = view.findViewById(R.id.tvUserBio);
                    if (tvBio != null) tvBio.setText(userBio);

                    TextView tvDayStreak = view.findViewById(R.id.tvDayStreak);
                    if (tvDayStreak != null) tvDayStreak.setText(String.valueOf(streak));

                    TextView tvMyDeck = view.findViewById(R.id.my_deck);
                    if (tvMyDeck != null) tvMyDeck.setText(String.valueOf(deckCount));

                    TextView tvLearned = view.findViewById(R.id.learned);
                    if (tvLearned != null) tvLearned.setText(String.valueOf(cardCount));
                });
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
