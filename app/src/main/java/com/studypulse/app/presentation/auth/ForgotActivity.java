package com.studypulse.app.presentation.auth;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.studypulse.app.R;

public class ForgotActivity extends AppCompatActivity {

    private EditText etEmail;
    private Button btnSend;
    private Button btnBackToLogin;
    private Button btnBack;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.forgot_frame);

        mAuth = FirebaseAuth.getInstance();

        etEmail = findViewById(R.id.email);
        btnSend = findViewById(R.id.button1);
        btnBackToLogin = findViewById(R.id.button2);
        btnBack = findViewById(R.id.button3);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnBackToLogin != null) {
            btnBackToLogin.setOnClickListener(v -> finish());
        }

        if (btnSend != null) {
            btnSend.setOnClickListener(v -> resetPassword());
        }
    }

    private void resetPassword() {
        if (etEmail == null) return;
        String email = etEmail.getText().toString().trim();

        if (email.isEmpty()) {
            etEmail.setError("Vui lòng nhập Email");
            etEmail.requestFocus();
            return;
        }

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(ForgotActivity.this, "Đã gửi email khôi phục mật khẩu. Vui lòng kiểm tra hộp thư!", Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        String errMsg = task.getException() != null ? task.getException().getMessage() : "Gửi thất bại";
                        Toast.makeText(ForgotActivity.this, "Lỗi: " + errMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }
}
