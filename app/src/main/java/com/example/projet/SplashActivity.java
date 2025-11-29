package com.example.projet;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // === Récupération des TextView (points animés) ===
        TextView dot1 = findViewById(R.id.dot1);
        TextView dot2 = findViewById(R.id.dot2);
        TextView dot3 = findViewById(R.id.dot3);

        // === Animation des trois points (loader moderne) ===
        Handler handler = new Handler(Looper.getMainLooper());
        Runnable animation = new Runnable() {
            int step = 0;

            @Override
            public void run() {

                // Animation : un point lumineux à chaque étape
                dot1.setAlpha(step == 0 ? 1f : 0.3f);
                dot2.setAlpha(step == 1 ? 1f : 0.3f);
                dot3.setAlpha(step == 2 ? 1f : 0.3f);

                step = (step + 1) % 3;

                handler.postDelayed(this, 350); // vitesse animation
            }
        };

        handler.post(animation);

        // === Passage automatique au MainActivity après 2.5 secondes ===
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
        }, 2500);
    }
}
