package com.example.zad.activities;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.zad.MainActivity;
import com.example.zad.R;
import com.example.zad.databinding.ActivityDialogForgotPasswordBinding;
import com.example.zad.databinding.ActivityLoginBinding;
import com.example.zad.utils.ValidationUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private FirebaseAuth mAuth;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();

        WindowInsetsControllerCompat insetsController =
                new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        insetsController.setAppearanceLightStatusBars(false);
        insetsController.setAppearanceLightNavigationBars(true);

        binding.ivTogglePassword.setOnClickListener(v -> togglePasswordVisibility());

        binding.btnLogin.setOnClickListener(v -> loginUser());

        binding.tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());



        binding.tvRegisterLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible;
        if (isPasswordVisible) {
            binding.etLoginPassword.setInputType(
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            );
            binding.ivTogglePassword.setImageResource(R.drawable.ic_eye_on);
        } else {
            binding.etLoginPassword.setInputType(
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
            );
            binding.ivTogglePassword.setImageResource(R.drawable.ic_eye_off);
        }
        if (binding.etLoginPassword.getText() != null) {
            binding.etLoginPassword.setSelection(binding.etLoginPassword.getText().length());
        }
    }

    private void loginUser() {
        String email = binding.etLoginEmail.getText().toString().trim();
        String password = binding.etLoginPassword.getText().toString().trim();

        if (!ValidationUtils.isValidUcasEmail(email)) {
            binding.etLoginEmail.setError("Please enter a valid @smail.ucas.edu.ps email");
            binding.etLoginEmail.requestFocus();
            return;
        }

        if (!ValidationUtils.isValidPassword(password)) {
            binding.etLoginPassword.setError("Password must be at least 6 characters");
            binding.etLoginPassword.requestFocus();
            return;
        }

        binding.btnLogin.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    binding.btnLogin.setEnabled(true);

                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();

                        if (user != null && user.isEmailVerified()) {
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            mAuth.signOut();
                            Toast.makeText(
                                    LoginActivity.this,
                                    "Please verify your email before logging in",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    } else {
                        Toast.makeText(
                                LoginActivity.this,
                                "Incorrect email or password",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void showForgotPasswordDialog() {
        ActivityDialogForgotPasswordBinding dialogBinding =
                ActivityDialogForgotPasswordBinding.inflate(getLayoutInflater());

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogBinding.getRoot())
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        dialogBinding.btnSendReset.setOnClickListener(v -> {
            String resetEmail = dialogBinding.etResetEmail.getText().toString().trim();

            if (!ValidationUtils.isValidUcasEmail(resetEmail)) {
                dialogBinding.etResetEmail.setError("Please enter a valid @smail.ucas.edu.ps email");
                dialogBinding.etResetEmail.requestFocus();
                return;
            }

            dialogBinding.btnSendReset.setEnabled(false);

            mAuth.sendPasswordResetEmail(resetEmail)
                    .addOnCompleteListener(task -> {
                        dialogBinding.btnSendReset.setEnabled(true);
                        Toast.makeText(
                                LoginActivity.this,
                                "If this email is registered, you will receive password reset instructions.",
                                Toast.LENGTH_LONG
                        ).show();
                        dialog.dismiss();
                    });
        });

        dialogBinding.tvBackToLogin.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
}