package com.studypulse.app.presentation.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.studypulse.app.R;

public class ForgotPasswordActivity extends AppCompatActivity {
    private EditText etEmail;
    private Button btnSendReset;
    private View btnBack, tvBackToLogin;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.forgot_frame);

        mAuth = FirebaseAuth.getInstance();
        etEmail = findViewById(R.id.email);
        btnSendReset = findViewById(R.id.button1);
        btnBack = findViewById(R.id.button3);
        tvBackToLogin = findViewById(R.id.button2);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
        if (tvBackToLogin != null) {
            tvBackToLogin.setOnClickListener(v -> finish());
        }
        if (btnSendReset != null) {
            btnSendReset.setOnClickListener(v -> sendResetEmail());
        }
    }

    private void sendResetEmail() {
        if (etEmail == null) {
            return;
        }
        String email = etEmail.getText().toString().trim();

        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Invalid email");
            etEmail.requestFocus();
            return;
        }

        btnSendReset.setEnabled(false);
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(this, task -> {
                    btnSendReset.setEnabled(true);
                    if (task.isSuccessful()) {
                        Toast.makeText(
                                ForgotPasswordActivity.this,
                                "Đã gửi link đặt lại mật khẩu, hãy kiểm tra hộp thư!",
                                Toast.LENGTH_LONG
                        ).show();
                        finish();
                    } else {
                        String errMsg = task.getException() != null
                                ? task.getException().getLocalizedMessage()
                                : "Không gửi được email đặt lại mật khẩu";
                        Toast.makeText(ForgotPasswordActivity.this, errMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }
}