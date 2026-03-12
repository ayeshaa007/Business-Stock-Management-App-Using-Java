package com.ayesha.stockwise.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.ayesha.stockwise.R;
import com.ayesha.stockwise.utils.PinManager;


public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 2500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            PinManager pinManager = new PinManager(this);

            Intent intent;

            if (pinManager.isPinSet()) {

                intent = new Intent(SplashActivity.this, PinActivity.class);

            } else {

                intent = new Intent(SplashActivity.this, MainActivity.class);
            }

            startActivity(intent);
            finish();;
        }, SPLASH_DURATION);
    }
}
