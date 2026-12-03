package com.studypulse.app.presentation.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.studypulse.app.MainActivity;
import com.studypulse.app.R;
import com.studypulse.app.data.local.AppDatabase;

import java.util.concurrent.Executors;

public class SignupActivity extends AppCompatActivity {
    private EditText aemail, apassword,userName;
    private FirebaseAuth mAuth;
    private Button singup;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.create_frame);
        aemail = findViewById(R.id.etEmail);
        userName = findViewById(R.id.etFullName);
        mAuth = FirebaseAuth.getInstance();
        apassword = findViewById(R.id.etPassword);
        singup = findViewById(R.id.btnSignUp);
        singup.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String email = aemail.getText().toString().trim();
        String password = apassword.getText().toString().trim();
        String fullname=userName.getText().toString().trim();
        if (fullname.isEmpty()) {
            userName.setError("Name is required");
            userName.requestFocus();
            return;
        }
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
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            aemail.setError("Invalid email");
            aemail.requestFocus();
            return;
        }
        if (password.length() < 6) {
            apassword.setError("Use at least 6 characters");
            apassword.requestFocus();
            return;
        }

        singup.setEnabled(false);
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (!task.isSuccessful()) {
                        singup.setEnabled(true);
                        String errMsg = task.getException() != null
                                ? task.getException().getLocalizedMessage()
                                : "Lỗi đăng ký";
                        Toast.makeText(SignupActivity.this, "Đăng ký thất bại: " + errMsg, Toast.LENGTH_LONG).show();
                        return;
                    }

                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                .setDisplayName(fullname)
                                .build();
                        user.updateProfile(profileUpdates)
                                .addOnCompleteListener(profileTask -> {
                                    // Clear old local database decks when creating a new account
                                    Executors.newSingleThreadExecutor().execute(() -> {
                                        AppDatabase.getInstance(getApplicationContext()).clearAllTables();
                                    });

                                    singup.setEnabled(true);
                                    Toast.makeText(SignupActivity.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(SignupActivity.this, MainActivity.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                    finish();
                                });
                    } else {
                        singup.setEnabled(true);
                        Toast.makeText(SignupActivity.this, "Không lấy được thông tin tài khoản", Toast.LENGTH_LONG).show();
                    }
                });
    }
}
