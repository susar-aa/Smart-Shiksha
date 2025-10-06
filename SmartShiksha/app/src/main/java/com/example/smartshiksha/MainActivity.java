package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    private ImageView appLogo;
    private TextView appName, appTagline;
    private Button getStartedButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        appLogo = findViewById(R.id.appLogo);
        appName = findViewById(R.id.appName);
        appTagline = findViewById(R.id.appTagline);
        getStartedButton = findViewById(R.id.getStartedButton);

        // Hide elements initially to fade them in
        appLogo.setVisibility(View.INVISIBLE);
        appName.setVisibility(View.INVISIBLE);
        appTagline.setVisibility(View.INVISIBLE);
        getStartedButton.setVisibility(View.INVISIBLE);

        startAnimations();

        getStartedButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void startAnimations() {
        // Use a single handler for cleaner code
        Handler handler = new Handler(Looper.getMainLooper());

        // Staggered fade-in animations
        handler.postDelayed(() -> fadeInView(appLogo, 1000), 500);
        handler.postDelayed(() -> fadeInView(appName, 1000), 700);
        handler.postDelayed(() -> fadeInView(appTagline, 1000), 900);
        handler.postDelayed(() -> fadeInView(getStartedButton, 1200), 1200);
    }

    private void fadeInView(View view, long duration) {
        view.setVisibility(View.VISIBLE);
        AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
        fadeIn.setDuration(duration);
        view.startAnimation(fadeIn);
    }
}
