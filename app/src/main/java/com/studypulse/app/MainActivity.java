package com.studypulse.app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.studypulse.app.databinding.ActivityMainBinding;
import com.studypulse.app.presentation.home.HomeFragment;
import com.studypulse.app.presentation.challenge.BattleFragment;
import com.studypulse.app.presentation.challenge.CommunityFragment;
import com.studypulse.app.presentation.auth.MoreFragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Khởi tạo ViewBinding
        ActivityMainBinding binding =
                ActivityMainBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());

        // Xử lý khi người dùng chọn tab
        binding.bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                openFragment(new HomeFragment());

            } else if (id == R.id.nav_battle) {
                openFragment(new BattleFragment());

            } else if (id == R.id.nav_community) {
                openFragment(new CommunityFragment());

            } else if (id == R.id.nav_more) {
                openFragment(new MoreFragment());

            } else {
                return false;
            }

            return true;
        });

        // Lần đầu mở ứng dụng: hiển thị Home
        if (savedInstanceState == null) {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
    }

    // Thay Fragment trong vùng nội dung chính
    private void openFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}