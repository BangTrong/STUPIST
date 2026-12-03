package com.studypulse.app.presentation.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.studypulse.app.MainActivity;
import com.studypulse.app.R;

public class SignupActivity extends AppCompatActivity {
    private EditText aemail, apassword, confirmPassword, userName;
    private CheckBox cbTerms;
    private FirebaseAuth mAuth;
    private Button singup;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        ThemeManager.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signup_frame);

        mAuth = FirebaseAuth.getInstance();

        aemail = findViewById(R.id.etEmail);
        userName = findViewById(R.id.etFullName);
        apassword = findViewById(R.id.etPassword);
        confirmPassword = findViewById(R.id.etConfirmPassword);
        cbTerms = findViewById(R.id.cbTerms);
        singup = findViewById(R.id.btnSignUp);

        Button btnBack = findViewById(R.id.btnBack);
        TextView tvLogin = findViewById(R.id.tvLogin);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (tvLogin != null) {
            tvLogin.setOnClickListener(v -> {
                startActivity(new Intent(SignupActivity.this, LoginActivity.class));
                finish();
            });
        }

        singup.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String fullname = userName.getText().toString().trim();
        String email = aemail.getText().toString().trim();
        String password = apassword.getText().toString().trim();
        String confirmPwd = confirmPassword.getText().toString().trim();

        if (fullname.isEmpty()) {
            userName.setError("Họ và tên không được để trống");
            userName.requestFocus();
            return;
        }
        if (email.isEmpty()) {
            aemail.setError("Email không được để trống");
            aemail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            apassword.setError("Mật khẩu không được để trống");
            apassword.requestFocus();
            return;
        }
        if (password.length() < 6) {
            apassword.setError("Mật khẩu phải có ít nhất 6 ký tự");
            apassword.requestFocus();
            return;
        }
        if (confirmPwd.isEmpty()) {
            confirmPassword.setError("Vui lòng xác nhận lại mật khẩu");
            confirmPassword.requestFocus();
            return;
        }
        if (!password.equals(confirmPwd)) {
            confirmPassword.setError("Mật khẩu xác nhận không khớp");
            confirmPassword.requestFocus();
            return;
        }
        if (cbTerms != null && !cbTerms.isChecked()) {
            Toast.makeText(this, "Vui lòng đồng ý với điều khoản sử dụng", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                    .setDisplayName(fullname)
                                    .build();
                            user.updateProfile(profileUpdates)
                                    .addOnCompleteListener(profileTask -> {
                                        StreakManager.resetNewUser(SignupActivity.this, fullname);
                                        Toast.makeText(SignupActivity.this, "Đăng ký thành công!", Toast.LENGTH_LONG).show();
                                        startActivity(new Intent(SignupActivity.this, MainActivity.class));
                                        finish();
                                    });
                        }
                    } else {
                        String errMsg = task.getException() != null ? task.getException().getMessage() : "Lỗi đăng ký";
                        Toast.makeText(SignupActivity.this, "Đăng ký thất bại: " + errMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }
}
