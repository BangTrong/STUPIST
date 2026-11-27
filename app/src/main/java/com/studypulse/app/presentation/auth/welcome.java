package com.studypulse.app.presentation.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.studypulse.app.MainActivity;
import com.studypulse.app.R;

public class welcome extends AppCompatActivity {

    private static final String PREFS_NAME = "LoginPrefs";
    private static final String KEY_REMEMBER = "remember_me";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isRemembered = sharedPreferences.getBoolean(KEY_REMEMBER, false);
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (isRemembered && currentUser != null) {
            startActivity(new Intent(welcome.this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.welcome_fragment);

        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnCreateAccount = findViewById(R.id.btnCreateAccount);
        Button btnContinueGuest = findViewById(R.id.btnContinueGuest);

        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> {
                Intent intent = new Intent(welcome.this, loginFragment.class);
                startActivity(intent);
            });
        }

        if (btnCreateAccount != null) {
            btnCreateAccount.setOnClickListener(v -> {
                Intent intent = new Intent(welcome.this, singupFragment.class);
                startActivity(intent);
            });
        }

        if (btnContinueGuest != null) {
            btnContinueGuest.setOnClickListener(v -> {
                Intent intent = new Intent(welcome.this, MainActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
