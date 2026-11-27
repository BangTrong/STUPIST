package com.studypulse.app.presentation.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.studypulse.app.MainActivity;
import com.studypulse.app.R;

public class WelcomeActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private Button btnLogin, btnCreateAccount;
    private View btnGuest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mAuth = FirebaseAuth.getInstance();

        // Nếu đã đăng nhập Firebase thì vào thẳng MainActivity
        if (mAuth.getCurrentUser() != null) {
            enterMainApp();
            return;
        }

        setContentView(R.layout.welcome_frame);

        btnLogin = findViewById(R.id.button);
        btnCreateAccount = findViewById(R.id.button2);
        btnGuest = findViewById(R.id.buntton_guest);

        if (btnLogin != null) {
            btnLogin.setOnClickListener(v ->
                    startActivity(new Intent(WelcomeActivity.this, LoginActivity.class)));
        }
        if (btnCreateAccount != null) {
            btnCreateAccount.setOnClickListener(v ->
                    startActivity(new Intent(WelcomeActivity.this, SignupActivity.class)));
        }
        if (btnGuest != null) {
            btnGuest.setOnClickListener(v -> enterMainApp());
        }
    }

    private void enterMainApp() {
        Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}