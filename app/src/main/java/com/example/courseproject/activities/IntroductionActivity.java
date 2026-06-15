package com.example.courseproject.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.courseproject.R;

public class IntroductionActivity extends AppCompatActivity {

    private Button btnConnect;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_introduction);

        btnConnect = findViewById(R.id.btnConnect);

        btnConnect.setOnClickListener(v -> {

            Intent intent = new Intent(
                    IntroductionActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
        });
    }
}