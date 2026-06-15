package com.example.courseproject.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.courseproject.R;

public class LoginActivity extends AppCompatActivity {

    private EditText edtEmail, edtPassword;
    private Button btnLogin;
    private TextView txtGoToRegister;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize SharedPreferences according to EXP 6
        sharedPreferences = getSharedPreferences("BZU_EVENTS_PREFS", Context.MODE_PRIVATE);

        // Hook UI Elements
        edtEmail = findViewById(R.id.edt_login_email);
        edtPassword = findViewById(R.id.edt_login_password);
        btnLogin = findViewById(R.id.btn_login);
        txtGoToRegister = findViewById(R.id.txt_go_to_register);

        // Login Button Click Listener
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = edtEmail.getText().toString().trim();
                String password = edtPassword.getText().toString().trim();

                // Validation Checks
                if (TextUtils.isEmpty(email)) {
                    Toast.makeText(LoginActivity.this, "Please enter your email", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (TextUtils.isEmpty(password)) {
                    Toast.makeText(LoginActivity.this, "Please enter your password", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Temporary Authentication simulation (Will be connected to SQLite/API later)
                if (email.equals("admin@bzu.edu") && password.equals("123456")) {

                    // Save Login Status in SharedPreferences (EXP 6 requirement)
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putBoolean("IS_LOGGED_IN", true);
                    editor.putString("USER_EMAIL", email);
                    editor.apply();

                    Toast.makeText(LoginActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();

                    // Navigate to Home/MainActivity (Placeholder for now)
                    // Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    // startActivity(intent);
                    // finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Invalid credentials! Try admin@bzu.edu / 123456", Toast.LENGTH_LONG).show();
                }
            }
        });

        // Redirect to Register Screen Layout
        txtGoToRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }
}