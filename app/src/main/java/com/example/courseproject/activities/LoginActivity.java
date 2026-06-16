package com.example.courseproject.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.courseproject.R;
import com.example.courseproject.database.DatabaseHelper;

public class LoginActivity extends AppCompatActivity {

    private EditText edtEmail, edtPassword;
    private Button btnLogin;
    private CheckBox chkRememberMe;
    private TextView txtGoToRegister;
    private SharedPreferences sharedPreferences;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("BZU_EVENTS_PREFS", Context.MODE_PRIVATE);

        edtEmail = findViewById(R.id.edt_login_email);
        edtPassword = findViewById(R.id.edt_login_password);
        chkRememberMe = findViewById(R.id.chk_remember_me);
        btnLogin = findViewById(R.id.btn_login);
        txtGoToRegister = findViewById(R.id.txt_go_to_register);

        String savedEmail = sharedPreferences.getString("REMEMBERED_EMAIL", "");
        if (!TextUtils.isEmpty(savedEmail)) {
            edtEmail.setText(savedEmail);
            chkRememberMe.setChecked(true);
        }

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = edtEmail.getText().toString().trim();
                String password = edtPassword.getText().toString().trim();

                if (TextUtils.isEmpty(email)) {
                    edtEmail.setError("Email is required");
                    return;
                }
                if (TextUtils.isEmpty(password)) {
                    edtPassword.setError("Password is required");
                    return;
                }

                if (dbHelper.checkUserCredentials(email, password)) {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putBoolean("IS_LOGGED_IN", true);
                    editor.putString("USER_EMAIL", email);

                    if (chkRememberMe.isChecked()) {
                        editor.putString("REMEMBERED_EMAIL", email);
                    } else {
                        editor.remove("REMEMBERED_EMAIL");
                    }
                    editor.apply();

                    Toast.makeText(LoginActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(LoginActivity.this, "Invalid Email or Password!", Toast.LENGTH_LONG).show();
                }
            }
        });

        txtGoToRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }
}
