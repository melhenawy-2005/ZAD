package com.example.zad.activities;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.zad.MainActivity;
import com.example.zad.databinding.ActivityVerifyEmailBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class VerifyEmailActivity extends AppCompatActivity {

    private ActivityVerifyEmailBinding binding;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVerifyEmailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        String emailExtra = getIntent().getStringExtra("email");

        if (emailExtra != null && !emailExtra.isEmpty()) {
            binding.tvVerifyEmail.setText(emailExtra);
        } else if (currentUser != null && currentUser.getEmail() != null) {
            binding.tvVerifyEmail.setText(currentUser.getEmail());
        }

        binding.btnResendLink.setOnClickListener(v -> resendVerificationEmail());
        binding.btnVerifiedEmail.setOnClickListener(v -> checkEmailVerification());
        binding.tvBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(VerifyEmailActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void resendVerificationEmail() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "No active user found. Please log in again.", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnResendLink.setEnabled(false);
        user.sendEmailVerification()
                .addOnCompleteListener(task -> {
                    binding.btnResendLink.setEnabled(true);
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Verification link resent to your email.", Toast.LENGTH_SHORT).show();
                    } else {
                        String errorMsg = task.getException() != null ? task.getException().getMessage() : "Failed to resend link.";
                        Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void checkEmailVerification() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "No active user found. Please log in again.", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnVerifiedEmail.setEnabled(false);
        user.reload().addOnCompleteListener(task -> {
            binding.btnVerifiedEmail.setEnabled(true);
            if (task.isSuccessful()) {
                if (user.isEmailVerified()) {
                    Toast.makeText(this, "Email verified successfully!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(VerifyEmailActivity.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Email is not verified yet. Please check your inbox and click the link first.", Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(this, "Failed to refresh account status. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}