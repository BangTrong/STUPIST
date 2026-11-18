package com.studypulse.app.presentation.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.studypulse.app.MainActivity;
import com.studypulse.app.R;

public class singupFragment extends AppCompatActivity {
    private EditText aemail, apassword,userName;
    private FirebaseAuth mAuth;
    private Button singup;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signup_frame);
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
                                        Toast.makeText(singupFragment.this, "Đăng ký thành công!", Toast.LENGTH_LONG).show();
                                        startActivity(new Intent(singupFragment.this, MainActivity.class));
                                        finish();
                                    });
                        }
                    } else {
                        String errMsg = task.getException() != null ? task.getException().getMessage() : "Lỗi đăng ký";
                        Toast.makeText(singupFragment.this, "Đăng ký thất bại: " + errMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }
}
