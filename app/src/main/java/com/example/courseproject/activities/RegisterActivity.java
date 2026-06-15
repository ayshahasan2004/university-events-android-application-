package com.example.courseproject.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.courseproject.R;
import java.util.regex.Pattern;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtFirstName, edtLastName, edtEmail, edtPassword, edtConfirmPassword;
    private Button btnSignUp;
    private TextView txtBackToLogin;

    // Strict Password Regex pattern matching: 1 Upper, 1 Lower, 1 Special Char, min 8 lengths
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_])(?=\\S+$).{8,}$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Bind layouts elements
        edtFirstName = findViewById(R.id.edt_register_firstname);
        edtLastName = findViewById(R.id.edt_register_lastname);
        edtEmail = findViewById(R.id.edt_register_email);
        edtPassword = findViewById(R.id.edt_register_password);
        edtConfirmPassword = findViewById(R.id.edt_register_confirm_password);
        btnSignUp = findViewById(R.id.btn_signup);
        txtBackToLogin = findViewById(R.id.txt_back_to_login);

        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateAndRegister();
            }
        });

        txtBackToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Pops back to Login screen seamlessly
            }
        });
    }

    private void validateAndRegister() {
        String firstName = edtFirstName.getText().toString().trim();
        String lastName = edtLastName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String confirmPassword = edtConfirmPassword.getText().toString().trim();

        //validation for Names length
        if (firstName.length() < 3 || firstName.length() > 20) {
            edtFirstName.setError("First name must be between 3 and 20 characters");
            edtFirstName.requestFocus();
            return;
        }

        if (lastName.length() < 3 || lastName.length() > 20) {
            edtLastName.setError("Last name must be between 3 and 20 characters");
            edtLastName.requestFocus();
            return;
        }
        //validation for Email Standard
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Please enter a valid email address");
            edtEmail.requestFocus();
            return;
        }

        //validation for Password Rules Complexity
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            edtPassword.setError("Password must have 8+ chars, 1 uppercase, 1 lowercase, and 1 special symbol");
            edtPassword.requestFocus();
            return;
        }

        //validation for Matching Confirmation Entry
        if (!password.equals(confirmPassword)) {
            edtConfirmPassword.setError("Passwords do not match");
            edtConfirmPassword.requestFocus();
            return;
        }

        // Temporary successful submission feedback before adding SQLite database processing
        Toast.makeText(this, "Registration Successful!", Toast.LENGTH_SHORT).show();

        // Pass details back or proceed straight into login view flow
        finish();
    }
}