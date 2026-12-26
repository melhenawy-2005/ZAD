package com.example.zad.activities;


import android.os.Bundle;
import android.text.InputType;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.zad.R;
import com.example.zad.databinding.ActivityRegisterBinding;
import com.example.zad.models.User;
import com.example.zad.utils.ValidationUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import android.content.Intent;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowInsetsControllerCompat insetsController =
                new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        insetsController.setAppearanceLightStatusBars(true);
        insetsController.setAppearanceLightNavigationBars(true);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        binding.btnBack.setOnClickListener(v -> finish());

        binding.ivTogglePassword.setOnClickListener(v -> {
            isPasswordVisible = !isPasswordVisible;
            if (isPasswordVisible) {
                binding.etPassword.setInputType(
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                );
                binding.ivTogglePassword.setImageResource(R.drawable.ic_eye_on);
            } else {
                binding.etPassword.setInputType(
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
                );
                binding.ivTogglePassword.setImageResource(R.drawable.ic_eye_off);
            }
            binding.etPassword.setSelection(binding.etPassword.getText().length());
        });

        binding.btnCreateAccount.setOnClickListener(v -> registerStudent());

        binding.tvLogIn.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void registerStudent() {
        String fullName = binding.etFullName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim().toLowerCase();
        String phone = binding.etPhone.getText().toString().trim();
        String password = binding.etPassword.getText().toString();

        if (fullName.isEmpty()) {
            binding.etFullName.setError("Please enter your full name");
            binding.etFullName.requestFocus();
            return;
        }

        if (!ValidationUtils.isValidUcasEmail(email) || !ValidationUtils.isValidPassword(password)) {
            Toast.makeText(this,
                    "Please use a valid @smail.ucas.edu.ps email and a password of at least 6 characters",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (!ValidationUtils.isValidPhone(phone)) {
            binding.etPhone.setError("Please enter a valid WhatsApp number");
            binding.etPhone.requestFocus();
            return;
        }

        binding.btnCreateAccount.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = mAuth.getCurrentUser();
                        if (firebaseUser != null) {
                            firebaseUser.sendEmailVerification();
                            saveUserToFirestore(firebaseUser.getUid(), fullName, email, phone);
                        }
                    } else {
                        binding.btnCreateAccount.setEnabled(true);
                        if (task.getException() instanceof FirebaseAuthUserCollisionException) {
                            Toast.makeText(this, "This email is already registered", Toast.LENGTH_LONG).show();
                        } else {
                            String msg = task.getException() != null ? task.getException().getMessage() : "Registration failed";
                            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void saveUserToFirestore(String uid, String fullName, String email, String phone) {
        User user = new User(uid, fullName, email, phone, "", System.currentTimeMillis());

        db.collection("users")
                .document(uid)
                .set(user)
                .addOnSuccessListener(unused -> {
                    binding.btnCreateAccount.setEnabled(true);
                    Toast.makeText(this,
                            "Account created! Verification email sent to your UCAS inbox.",
                            Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> {
                    binding.btnCreateAccount.setEnabled(true);
                    Toast.makeText(this, "Failed to save profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}