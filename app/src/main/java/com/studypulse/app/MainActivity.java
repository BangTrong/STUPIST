package com.studypulse.app;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.studypulse.app.databinding.ActivityMainBinding;
import com.studypulse.app.presentation.auth.StreakManager;
import com.studypulse.app.presentation.auth.ThemeManager;
import com.studypulse.app.presentation.home.HomeFragment;
import com.studypulse.app.presentation.challenge.BattleFragment;
import com.studypulse.app.presentation.challenge.CommunityFragment;
import com.studypulse.app.presentation.auth.MoreFragment;



public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        ThemeManager.applySavedTheme(this);
        setContentView(binding.getRoot());

        refreshHeader();


        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment fragment;

            int id = item.getItemId();
            if (id == R.id.nav_home) {
                fragment = new HomeFragment();

            } else if (id == R.id.nav_battle) {
                fragment = new BattleFragment();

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
        refreshHeader();
    }

    public void refreshHeader() {
        if (binding == null || binding.sharedHeader == null) {
            return;
        }

        if (binding.sharedHeader.userName != null) {
            binding.sharedHeader.userName.setText(resolveDisplayName());
        }

        if (binding.sharedHeader.avatar != null) {
            StreakManager.loadUserAvatar(this, binding.sharedHeader.avatar);
        }
    }

    private String resolveDisplayName() {
        String savedName = StreakManager.getUserName(this);
        if (!TextUtils.isEmpty(savedName)) {
            return savedName.trim();
        }
        return getString(R.string.header_sign_in);
    }

    // Thay Fragment trong vùng nội dung chính
    private void openFragment(Fragment fragment) {
        getSupportFragmentManager().popBackStackImmediate(null,
                androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}