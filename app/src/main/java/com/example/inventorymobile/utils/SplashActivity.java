package com.example.inventorymobile.utils;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.inventorymobile.R;
import com.example.inventorymobile.auth.LoginActivity;

public class SplashActivity extends AppCompatActivity {

    private ImageView logoImageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        logoImageView = findViewById(R.id.logoImageView);

        // Start animation after a short delay
        logoImageView.postDelayed(this::startAnimation, 500);
    }

    private void startAnimation() {
        // Scale animation
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(logoImageView, View.SCALE_X, 0.8f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(logoImageView, View.SCALE_Y, 0.8f, 1f);

        // Fade in animation
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(logoImageView, View.ALPHA, 0f, 1f);

        // Combine animations
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(scaleX, scaleY, fadeIn);
        animatorSet.setDuration(1000);
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());

        animatorSet.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {}

            @Override
            public void onAnimationEnd(Animator animation) {
                // Start main activity after animation
                startMainActivity();
            }

            @Override
            public void onAnimationCancel(Animator animation) {}

            @Override
            public void onAnimationRepeat(Animator animation) {}
        });

        animatorSet.start();
    }

    private void startMainActivity() {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);

        // Add custom transition
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish();
    }

//    private void startMainActivity() {
//        Intent intent = new Intent(this, MainActivity.class);
//        startActivity(intent);
//
//        // Add custom transition
//        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
//        finish();
//    }
}