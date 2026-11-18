package com.studypulse.app.presentation.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.studypulse.app.MainActivity;
import com.studypulse.app.R;

public class loginFragment extends AppCompatActivity {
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
        if (password.isEmpty()) {
            apassword.setError("Password is required");
            apassword.requestFocus();
            return;
        }
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this , task -> {
                            if (task.isSuccessful()){
                                Toast.makeText(loginFragment.this, "Đăng nhập thành công!", Toast.LENGTH_LONG).show();
                                startActivity(new Intent(loginFragment.this, MainActivity.class));
                            }
                            else {
                                Toast.makeText(loginFragment.this, "Đăng nhập thất bại, kiểm tra lại tài khoản v mật khẩu", Toast.LENGTH_LONG).show();
                            }
                        }
                );
    }
}
