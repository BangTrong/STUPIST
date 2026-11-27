package com.studypulse.app.presentation.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;
import com.studypulse.app.MainActivity;
import com.studypulse.app.R;

public class LoginActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "LoginPrefs";
    private static final String KEY_REMEMBER = "remember_me";
    private static final String KEY_EMAIL = "saved_email";
    private static final String KEY_PASSWORD = "saved_password";

    private EditText aemail, apassword;
    private CheckBox cbRemember;
    private FirebaseAuth mAuth;
    private Button login;
    private SharedPreferences sharedPreferences;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_frame);

        mAuth = FirebaseAuth.getInstance();
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        aemail = findViewById(R.id.editTextTextEmailAddress);
        apassword = findViewById(R.id.editTextTextPassword);
        cbRemember = findViewById(R.id.checkBox);
        login = findViewById(R.id.button4);

        Button btnBack = findViewById(R.id.button3);
        View openCreateAccount = findViewById(R.id.openCreateAccount);
        View tvForgot = findViewById(R.id.textViewForgot);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (openCreateAccount != null) {
            openCreateAccount.setOnClickListener(v -> signUpUser());
        }

        if (tvForgot != null) {
            tvForgot.setOnClickListener(v -> {
                Intent intent = new Intent(LoginActivity.this, ForgotActivity.class);
                startActivity(intent);
            });
        }

        boolean isRemembered = sharedPreferences.getBoolean(KEY_REMEMBER, false);
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (isRemembered) {
            String savedEmail = sharedPreferences.getString(KEY_EMAIL, "");
            String savedPassword = sharedPreferences.getString(KEY_PASSWORD, "");
            aemail.setText(savedEmail);
            apassword.setText(savedPassword);
            cbRemember.setChecked(true);

            if (currentUser != null) {
                navigateToMain();
                return;
            }
        }

        login.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        String email = aemail.getText().toString().trim();
        String password = apassword.getText().toString().trim();

        if (email.isEmpty()) {
            aemail.setError("Email is required");
            aemail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            apassword.setError("Password is required");
            apassword.requestFocus();
            return;
        }
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        saveRememberState(email, password);
                        Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_LONG).show();
                        navigateToMain();
                    } else {
                        Exception exception = task.getException();
                        String errMsg = "Kiểm tra lại tài khoản và mật khẩu";
                        if (exception instanceof FirebaseAuthInvalidUserException) {
                            errMsg = "Tài khoản không tồn tại trên hệ thống.";
                        } else if (exception instanceof FirebaseAuthInvalidCredentialsException) {
                            errMsg = "Email hoặc mật khẩu không chính xác.";
                        } else if (exception != null && exception.getMessage() != null && (exception.getMessage().contains("blocked") || exception.getMessage().contains("unusual activity"))) {
                            errMsg = "Đã thử đăng nhập thất bại quá nhiều lần. Thiết bị tạm thời bị khóa, vui lòng thử lại sau!";
                        } else if (exception != null && exception.getMessage() != null) {
                            errMsg = exception.getMessage();
                        }
                        Toast.makeText(LoginActivity.this, "Đăng nhập thất bại: " + errMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void signUpUser() {
        Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
        startActivity(intent);
    }

    private void saveRememberState(String email, String password) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        if (cbRemember.isChecked()) {
            editor.putBoolean(KEY_REMEMBER, true);
            editor.putString(KEY_EMAIL, email);
            editor.putString(KEY_PASSWORD, password);
        } else {
            editor.putBoolean(KEY_REMEMBER, false);
            editor.remove(KEY_EMAIL);
            editor.remove(KEY_PASSWORD);
        }
        editor.apply();
    }

    private void navigateToMain() {
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        finish();
    }
}
