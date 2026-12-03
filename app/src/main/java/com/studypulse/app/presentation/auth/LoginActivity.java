package com.studypulse.app.presentation.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.studypulse.app.MainActivity;
import com.studypulse.app.R;
import com.studypulse.app.data.local.AppDatabase;

import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {
    private EditText aemail, apassword;
    private FirebaseAuth mAuth;
    private Button login;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_frame);

        aemail = (EditText) findViewById(R.id.editTextTextEmailAddress);
        mAuth = FirebaseAuth.getInstance();
        apassword = (EditText) findViewById(R.id.editTextTextPassword);
        login = (Button) findViewById(R.id.button4);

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
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            aemail.setError("Invalid email");
            aemail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            apassword.setError("Password is required");
            apassword.requestFocus();
            return;
        }
        login.setEnabled(false);
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    login.setEnabled(true);
                    if (task.isSuccessful()) {
                        // Clear old local database decks when signing into a account
                        Executors.newSingleThreadExecutor().execute(() -> {
                            AppDatabase.getInstance(getApplicationContext()).clearAllTables();
                        });

                        Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        String errMsg = task.getException() != null
                                ? task.getException().getLocalizedMessage()
                                : "Đăng nhập thất bại, kiểm tra lại tài khoản và mật khẩu";
                        Toast.makeText(LoginActivity.this, errMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }
}
