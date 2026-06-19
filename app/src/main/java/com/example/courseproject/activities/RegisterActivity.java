package com.example.courseproject.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.courseproject.R;
import com.example.courseproject.database.DatabaseHelper;

import java.util.regex.Pattern;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtFirstName, edtLastName, edtEmail, edtPhone, edtPassword, edtConfirmPassword;
    private Spinner spnGender, spnMajor;
    private Button btnSignUp;
    private TextView txtBackToLogin;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Create Account");
        }

        dbHelper = new DatabaseHelper(this);

        edtFirstName = findViewById(R.id.edt_register_firstname);
        edtLastName = findViewById(R.id.edt_register_lastname);
        edtEmail = findViewById(R.id.edt_register_email);
        edtPhone = findViewById(R.id.edt_register_phone);
        edtPassword = findViewById(R.id.edt_register_password);
        edtConfirmPassword = findViewById(R.id.edt_register_confirm_password);
        spnGender = findViewById(R.id.spn_gender);
        spnMajor = findViewById(R.id.spn_major);
        btnSignUp = findViewById(R.id.btn_signup);
        txtBackToLogin = findViewById(R.id.txt_back_to_login);

        setupSpinners();

        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateInputs()) {
                    String email = edtEmail.getText().toString().trim();
                    String fName = edtFirstName.getText().toString().trim();
                    String lName = edtLastName.getText().toString().trim();
                    String phone = edtPhone.getText().toString().trim();
                    String pass = edtPassword.getText().toString().trim();
                    String gender = spnGender.getSelectedItem().toString();
                    String major = spnMajor.getSelectedItem().toString();

                    String encryptedPassword = encryptPassword(pass);

                    if (dbHelper.insertUser(email, fName, lName, encryptedPassword, gender, major, phone)) {
                        Toast.makeText(RegisterActivity.this, "Registration Successful!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(RegisterActivity.this, "User already exists!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        txtBackToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void setupSpinners() {
        String[] genders = {"Select Gender", "Male", "Female"};
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genders);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnGender.setAdapter(genderAdapter);

        String[] majors = {"Select Major", "Computer Science", "Engineering", "Business", "Art"};
        ArrayAdapter<String> majorAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, majors);
        majorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnMajor.setAdapter(majorAdapter);
    }

    private boolean validateInputs() {
        String email = edtEmail.getText().toString().trim();
        String fName = edtFirstName.getText().toString().trim();
        String lName = edtLastName.getText().toString().trim();
        String pass = edtPassword.getText().toString().trim();
        String confirmPass = edtConfirmPassword.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();

        if (fName.length() < 3) {
            edtFirstName.setError("Minimum 3 characters");
            return false;
        }
        if (lName.length() < 3) {
            edtLastName.setError("Minimum 3 characters");
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Invalid email format");
            return false;
        }
        if (TextUtils.isEmpty(phone)) {
            edtPhone.setError("Phone is required");
            return false;
        }

        Pattern passwordPattern = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{6,}$");
        if (!passwordPattern.matcher(pass).matches()) {
            edtPassword.setError("Must contain letter, number, and at least 6 characters");
            return false;
        }

        if (!pass.equals(confirmPass)) {
            edtConfirmPassword.setError("Passwords do not match");
            return false;
        }

        if (spnGender.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (spnMajor.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select major", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private String encryptPassword(String password) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return password;
        }
    }
}