package com.example.courseproject.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.courseproject.MainActivity; // 🛠️ إضافة الـ Import لكلاس الـ MainActivity
import com.example.courseproject.R;

public class SplashActivity extends AppCompatActivity {

    private static final int DELAY_TIME = 3500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView splashLogo = findViewById(R.id.splash_logo);

        Animation fadeInAnim = AnimationUtils.loadAnimation(this, R.anim.splash_fade_in);
        splashLogo.startAnimation(fadeInAnim);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        }, DELAY_TIME);
    }
}