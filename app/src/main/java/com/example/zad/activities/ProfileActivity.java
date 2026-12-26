package com.example.zad.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.zad.databinding.ActivityProfileBinding;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private final List<String> subscribedCourses = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        setupListeners();
        loadUserProfile();
    }

    private void setupListeners() {
        binding.ivBack.setOnClickListener(v -> finish());

        // زر الإعدادات (اربطه بـ SettingsActivity إذا كانت جاهزة)
        binding.ivSettings.setOnClickListener(v ->
                Toast.makeText(this, "Settings screen coming soon.", Toast.LENGTH_SHORT).show()
        );

        // تفعيل التركيز والكتابة عند الضغط على أيقونة القلم في كل حقل
        setupEditIconFocus(binding.tilFullName, binding.etFullName);
        setupEditIconFocus(binding.tilMajor, binding.etMajor);
        setupEditIconFocus(binding.tilWhatsapp, binding.etWhatsapp);

        // حقل الإيميل الجامعي غير قابل للتعديل
        binding.etEmail.setEnabled(false);
        binding.tilEmail.setEndIconOnClickListener(v ->
                Toast.makeText(this, "University email cannot be changed.", Toast.LENGTH_SHORT).show()
        );

        binding.btnAddCourse.setOnClickListener(v -> showAddCourseDialog());
        binding.btnSaveChanges.setOnClickListener(v -> saveProfileChanges());
        binding.btnLogOut.setOnClickListener(v -> performLogout());
    }

    private void setupEditIconFocus(TextInputLayout layout, TextInputEditText editText) {
        layout.setEndIconOnClickListener(v -> {
            editText.setEnabled(true);
            editText.requestFocus();
            if (editText.getText() != null) {
                editText.setSelection(editText.getText().length());
            }
        });
    }

    private void loadUserProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "No active user found.", Toast.LENGTH_SHORT).show();
            return;
        }

        String email = currentUser.getEmail() != null ? currentUser.getEmail() : "";
        binding.tvStudentEmailTop.setText(email);
        binding.etEmail.setText(email);

        String uid = currentUser.getUid();
        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String fullName = documentSnapshot.getString("fullName");
                        String major = documentSnapshot.getString("major");
                        String whatsapp = documentSnapshot.getString("whatsappNumber");


                        if (fullName != null) {
                            binding.etFullName.setText(fullName);
                            binding.tvAvatarInitials.setText(getInitials(fullName));
                        }
                        if (major != null) {
                            binding.etMajor.setText(major);
                        }
                        if (whatsapp != null) {
                            binding.etWhatsapp.setText(whatsapp);
                        }

                        subscribedCourses.clear();
                        Object coursesObj = documentSnapshot.get("subscribedCourses");
                        if (coursesObj instanceof List<?>) {
                            for (Object item : (List<?>) coursesObj) {
                                if (item instanceof String) {
                                    subscribedCourses.add((String) item);
                                }
                            }
                        }
                        renderCourseChips();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load profile: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void renderCourseChips() {
        binding.chipGroupCourses.removeAllViews();
        for (String courseCode : subscribedCourses) {
            Chip chip = new Chip(this);
            chip.setText(courseCode);
            chip.setCloseIconVisible(true);
            chip.setOnCloseIconClickListener(v -> {
                subscribedCourses.remove(courseCode);
                binding.chipGroupCourses.removeView(chip);
            });
            binding.chipGroupCourses.addView(chip);
        }
    }

    private void showAddCourseDialog() {
        EditText input = new EditText(this);
        input.setHint("e.g. COMP231");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);

        new AlertDialog.Builder(this)
                .setTitle("Add Course Alert")
                .setMessage("Enter the course code to receive alerts:")
                .setView(input)
                .setPositiveButton("Add", (dialog, which) -> {
                    String course = input.getText().toString().trim().toUpperCase();
                    if (TextUtils.isEmpty(course)) {
                        return;
                    }
                    if (!subscribedCourses.contains(course)) {
                        subscribedCourses.add(course);
                        renderCourseChips();
                    } else {
                        Toast.makeText(this, "Course already added.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveProfileChanges() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            return;
        }

        String fullName = binding.etFullName.getText() != null ? binding.etFullName.getText().toString().trim() : "";
        String major = binding.etMajor.getText() != null ? binding.etMajor.getText().toString().trim() : "";
        String whatsapp = binding.etWhatsapp.getText() != null ? binding.etWhatsapp.getText().toString().trim() : "";

        if (TextUtils.isEmpty(fullName)) {
            binding.tilFullName.setError("Full name is required");
            return;
        }
        binding.tilFullName.setError(null);

        Map<String, Object> updates = new HashMap<>();
        updates.put("email", currentUser.getEmail());
        updates.put("fullName", fullName);
        updates.put("major", major);
        updates.put("whatsappNumber", whatsapp);
        updates.put("subscribedCourses", subscribedCourses);

        binding.btnSaveChanges.setEnabled(false);
        DocumentReference userRef = db.collection("users").document(currentUser.getUid());
        userRef.set(updates, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    binding.btnSaveChanges.setEnabled(true);
                    binding.tvAvatarInitials.setText(getInitials(fullName));
                    Toast.makeText(this, "Profile updated successfully.", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    binding.btnSaveChanges.setEnabled(true);
                    Toast.makeText(this, "Failed to update profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void performLogout() {
        mAuth.signOut();
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String getInitials(String name) {
        if (TextUtils.isEmpty(name)) {
            return "";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (String.valueOf(parts[0].charAt(0)) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }
}