
package com.example.zad.activities;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.content.Intent;
import android.view.animation.DecelerateInterpolator;
import android.widget.ProgressBar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.zad.MainActivity;
import com.example.zad.R;

public class SplashActivity extends AppCompatActivity {

    private static final int PROGRESS_DURATION_MS = 2500;
    private ObjectAnimator progressAnimator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        WindowInsetsControllerCompat insetsController =
                new WindowInsetsControllerCompat(
                        getWindow(),
                        getWindow().getDecorView()
                );

        insetsController.setAppearanceLightStatusBars(false);
        insetsController.setAppearanceLightNavigationBars(false);

        ProgressBar pbLoading = findViewById(R.id.pbLoading);

        if (pbLoading != null) {

            progressAnimator = ObjectAnimator.ofInt(
                    pbLoading, "progress", 0, 100
            );

            progressAnimator.setDuration(PROGRESS_DURATION_MS);
            progressAnimator.setInterpolator(new DecelerateInterpolator());

            // الانتقال إلى الشاشة الرئيسية بعد انتهاء التحميل
            progressAnimator.addListener(
                    new android.animation.Animator.AnimatorListener() {

                        @Override
                        public void onAnimationStart(android.animation.Animator animation) {
                        }

                        @Override
                        public void onAnimationEnd(android.animation.Animator animation) {
                            if (!isFinishing() && !isDestroyed()) {
                                Intent intent = new Intent(
                                        SplashActivity.this,
                                        MainActivity.class
                                );

                                startActivity(intent);
                                finish();
                            }
                        }

                        @Override
                        public void onAnimationCancel(android.animation.Animator animation) {
                        }

                        @Override
                        public void onAnimationRepeat(android.animation.Animator animation) {
                        }
                    });

            progressAnimator.start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (progressAnimator != null) {
            progressAnimator.cancel();
        }
    }
}
