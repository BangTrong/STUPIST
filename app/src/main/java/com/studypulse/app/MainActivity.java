package com.studypulse.app;

import android.os.Bundle;
import android.text.TextUtils;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.studypulse.app.databinding.ActivityMainBinding;
import com.studypulse.app.presentation.auth.StreakManager;
import com.studypulse.app.presentation.home.HomeFragment;
import com.studypulse.app.presentation.challenge.CommunityFragment;
import com.studypulse.app.presentation.auth.MoreFragment;
import com.studypulse.app.presentation.home.HomeFragment;


public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        updateHeaderUserName();


        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment fragment;

            int id = item.getItemId();
            if (id == R.id.nav_home) {
                fragment = new HomeFragment();

            } else if (id == R.id.nav_community) {
                fragment = new CommunityFragment();

            } else if (id == R.id.nav_more) {
                fragment = new MoreFragment();

            } else {
                return false;
            }
            openFragment(fragment);
            return true;
        });

        // Lần đầu mở ứng dụng: hiển thị Home
        if (savedInstanceState == null) {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_home);

        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateHeaderUserName();
    }

    private void updateHeaderUserName() {
        if (binding == null || binding.sharedHeader == null || binding.sharedHeader.userName == null) {
            return;
        }

        String displayName = resolveDisplayName();
        binding.sharedHeader.userName.setText(displayName);
    }

    private String resolveDisplayName() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            if (!TextUtils.isEmpty(currentUser.getDisplayName())) {
                return currentUser.getDisplayName().trim();
            }
            String email = currentUser.getEmail();
            if (!TextUtils.isEmpty(email) && email.contains("@")) {
                return email.substring(0, email.indexOf('@')).trim();
            }
        }

        StreakManager streakManager = new StreakManager();
        String savedName = streakManager.getUserName(this);
        if (!TextUtils.isEmpty(savedName)) {
            return savedName.trim();
        }

        return getString(R.string.header_sign_in);
    }

    // Thay Fragment trong vùng nội dung chính
    private void openFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}