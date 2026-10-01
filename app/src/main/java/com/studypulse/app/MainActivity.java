package com.studypulse.app;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.studypulse.app.presentation.home.HomeFragment;
import com.studypulse.app.presentation.review.LearnFragment;
import com.studypulse.app.presentation.challenge.BattleHomeFragment;
import com.studypulse.app.presentation.challenge.CommunityFragment;
import com.studypulse.app.presentation.auth.ProfileFragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) { showRootFragment(new HomeFragment()); return true; }
            if (id == R.id.nav_learn) { showRootFragment(new LearnFragment()); return true; }
            if (id == R.id.nav_battle) { showRootFragment(new BattleHomeFragment()); return true; }
            if (id == R.id.nav_community) { showRootFragment(new CommunityFragment()); return true; }
            if (id == R.id.nav_profile) { showRootFragment(new ProfileFragment()); return true; }
            return false;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    private void showRootFragment(Fragment fragment) {
        FragmentManager fm = getSupportFragmentManager();
        fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        fm.beginTransaction().replace(R.id.fragment_container, fragment).commit();
    }

    public void navigateTo(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }

    public void goBack() {
        getSupportFragmentManager().popBackStack();
    }
}