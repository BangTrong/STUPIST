package com.studypulse.app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.studypulse.app.databinding.ActivityMainBinding;
import com.studypulse.app.presentation.home.HomeFragment;
import com.studypulse.app.presentation.challenge.BattleFragment;
import com.studypulse.app.presentation.challenge.CommunityFragment;
import com.studypulse.app.presentation.auth.MoreFragment;
import com.studypulse.app.presentation.review.LearnFragment;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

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