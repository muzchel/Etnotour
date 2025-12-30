package com.example.Etnotour.UI;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.Etnotour.R;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.imageLogo);
        TextView appName = findViewById(R.id.textAppName);
        TextView appSlogan = findViewById(R.id.textAppSlogan);

        Log.d("SPLASH_DEBUG", "Splash loaded successfully");

        // 🌿 Анимация плавного появления
        Animation fadeIn = new AlphaAnimation(0, 1);
        fadeIn.setDuration(1500);

        // 🌿 Анимация плавного сдвига вверх
        Animation slideUp = new TranslateAnimation(0, 0, 100, 0);
        slideUp.setDuration(1500);

        logo.startAnimation(fadeIn);
        appName.startAnimation(fadeIn);
        appSlogan.startAnimation(slideUp);

        // 🌿 Через 2 секунды — переход на LoginActivity
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }, 2000);
    }
}
