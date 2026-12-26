package com.example.zad.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.WindowInsetsControllerCompat;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.example.zad.MainActivity;
import com.example.zad.R;
import com.example.zad.databinding.ActivityPostNewBookBinding;
import com.example.zad.models.Book;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class PostNewBookActivity extends AppCompatActivity {

    private static final String CLOUD_NAME = "zbpdckwk";
    private static final String UPLOAD_PRESET = "zad_books";

    private ActivityPostNewBookBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private boolean isFreeDonation = false;

    private Uri selectedImageUri = null;
    private Uri cameraImageUri = null;

    private ActivityResultLauncher<String> pickImageLauncher;
    private ActivityResultLauncher<Uri> takePictureLauncher;
    private ActivityResultLauncher<String> requestCameraPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityPostNewBookBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowInsetsControllerCompat insetsController =
                new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        insetsController.setAppearanceLightStatusBars(false);
        insetsController.setAppearanceLightNavigationBars(true);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // تهيئة Cloudinary مرة واحدة فقط
        initCloudinary();

        // 1. مشغّل اختيار صورة من المعرض/الألبوم
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        showCoverPreview(uri);
                        Toast.makeText(this, "Cover photo selected successfully!", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // 2. مشغّل التقاط صورة بالكاميرا
        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success && cameraImageUri != null) {
                        selectedImageUri = cameraImageUri;
                        showCoverPreview(cameraImageUri);
                        Toast.makeText(this, "Photo captured and saved successfully!", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // 3. مشغّل طلب صلاحية الكاميرا
        requestCameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        openCamera();
                    } else {
                        Toast.makeText(this, "Camera permission is required to take a photo", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // زر الرجوع: يرجع المستخدم إلى MainActivity
        binding.ivBack.setOnClickListener(v -> {
            Intent intent = new Intent(PostNewBookActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        // التبديل بين البيع والتبرع المجاني
        binding.btnTypeSell.setOnClickListener(v -> setListingType(false));
        binding.btnTypeDonation.setOnClickListener(v -> setListingType(true));

        // اختيار حالة الكتاب
        binding.layoutCondition.setOnClickListener(v -> showConditionMenu());

        // إظهار خيارين (كاميرا أو معرض) عند الضغط على مربع صورة الغلاف
        binding.layoutCoverUpload.setOnClickListener(v -> showImageSourceDialog());

        // زر نشر الإعلان
        binding.btnPublishListing.setOnClickListener(v -> validateAndPublishBook());

        // الحالة الافتراضية: بيع
        setListingType(false);
    }

    private void showCoverPreview(Uri imageUri) {
        binding.ivCoverPreview.setImageURI(null);
        binding.ivCoverPreview.setImageURI(imageUri);
        binding.ivCoverPreview.setVisibility(View.VISIBLE);
        binding.layoutUploadPlaceholder.setVisibility(View.GONE);
    }

    private void initCloudinary() {
        try {
            MediaManager.get();
        } catch (IllegalStateException e) {
            Map<String, Object> config = new HashMap<>();
            config.put("cloud_name", CLOUD_NAME);
            MediaManager.init(this, config);
        }
    }

    private void showImageSourceDialog() {
        String[] options = {"Take Photo (Camera)", "Choose from Gallery (Albums)"};
        new AlertDialog.Builder(this)
                .setTitle("Book Cover Photo")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                                == PackageManager.PERMISSION_GRANTED) {
                            openCamera();
                        } else {
                            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
                        }
                    } else {
                        pickImageLauncher.launch("image/*");
                    }
                })
                .show();
    }

    private void openCamera() {
        try {
            File photoFile = File.createTempFile("book_cover_", ".jpg", getCacheDir());
            cameraImageUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    photoFile
            );
            takePictureLauncher.launch(cameraImageUri);
        } catch (IOException e) {
            Toast.makeText(this, "Error creating image file", Toast.LENGTH_SHORT).show();
        }
    }

    private void setListingType(boolean isFree) {
        isFreeDonation = isFree;

        int white = ContextCompat.getColor(this, R.color.zad_white);
        int navy = ContextCompat.getColor(this, R.color.zad_navy_primary);

        if (isFree) {
            binding.btnTypeDonation.setBackgroundResource(R.drawable.bg_toggle_sell_active);
            binding.ivDonationIcon.setColorFilter(white);
            binding.tvDonation.setTextColor(white);

            binding.btnTypeSell.setBackground(null);
            binding.ivSellIcon.setColorFilter(navy);
            binding.tvSell.setTextColor(navy);

            binding.etPrice.setText("0");
            binding.etPrice.setEnabled(false);
            binding.tvNisBadge.setText("Free");
            binding.layoutPriceBox.setAlpha(0.6f);
        } else {
            binding.btnTypeSell.setBackgroundResource(R.drawable.bg_toggle_sell_active);
            binding.ivSellIcon.setColorFilter(white);
            binding.tvSell.setTextColor(white);

            binding.btnTypeDonation.setBackground(null);
            binding.ivDonationIcon.setColorFilter(navy);
            binding.tvDonation.setTextColor(navy);

            binding.etPrice.setEnabled(true);
            binding.tvNisBadge.setText("NIS");
            binding.layoutPriceBox.setAlpha(1.0f);
            if (binding.etPrice.getText().toString().equals("0")) {
                binding.etPrice.setText("");
            }
        }
    }

    private void showConditionMenu() {
        PopupMenu popupMenu = new PopupMenu(this, binding.layoutCondition);
        popupMenu.getMenu().add("New");
        popupMenu.getMenu().add("Like New");
        popupMenu.getMenu().add("Good");
        popupMenu.getMenu().add("Fair");

        popupMenu.setOnMenuItemClickListener(item -> {
            binding.tvConditionValue.setText(item.getTitle());
            return true;
        });
        popupMenu.show();
    }

    private void validateAndPublishBook() {
        String title = binding.etBookTitle.getText().toString().trim();
        String courseCode = binding.etCourseCode.getText().toString().trim().toUpperCase();
        String condition = binding.tvConditionValue.getText().toString().trim();
        String description = binding.etDescription.getText().toString().trim();
        String priceStr = binding.etPrice.getText().toString().trim();

        if (title.isEmpty()) {
            binding.etBookTitle.setError("Please enter the book title");
            binding.etBookTitle.requestFocus();
            return;
        }

        if (courseCode.isEmpty()) {
            binding.etCourseCode.setError("Please enter the course code");
            binding.etCourseCode.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            binding.etDescription.setError("Please enter a description");
            binding.etDescription.requestFocus();
            return;
        }

        double price = 0.0;
        if (!isFreeDonation) {
            if (priceStr.isEmpty()) {
                binding.etPrice.setError("Please enter a price");
                binding.etPrice.requestFocus();
                return;
            }
            try {
                price = Double.parseDouble(priceStr);
                if (price <= 0) {
                    binding.etPrice.setError("Price must be greater than 0");
                    binding.etPrice.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                binding.etPrice.setError("Invalid price");
                binding.etPrice.requestFocus();
                return;
            }
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please log in first to publish a book", Toast.LENGTH_LONG).show();
            return;
        }

        binding.btnPublishListing.setEnabled(false);
        String sellerId = currentUser.getUid();
        String sellerEmail = currentUser.getEmail() != null ? currentUser.getEmail() : "";
        final double finalPrice = price;

        db.collection("users")
                .document(sellerId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    String sellerPhone = "";
                    if (documentSnapshot.exists() && documentSnapshot.getString("whatsappNumber") != null) {
                        sellerPhone = documentSnapshot.getString("whatsappNumber");
                    }
                    uploadImageAndSaveBook(title, courseCode, condition, description, finalPrice, sellerId, sellerEmail, sellerPhone);
                })
                .addOnFailureListener(e ->
                        uploadImageAndSaveBook(title, courseCode, condition, description, finalPrice, sellerId, sellerEmail, "")
                );
    }

    private void uploadImageAndSaveBook(String title, String courseCode, String condition,
                                        String description, double price, String sellerId,
                                        String sellerEmail, String sellerPhone) {
        if (selectedImageUri == null) {
            saveBookToFirestore(title, courseCode, condition, description, price, "", sellerId, sellerEmail, sellerPhone);
            return;
        }

        Toast.makeText(this, "Uploading cover photo...", Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            try {
                MediaManager.get().upload(selectedImageUri)
                        .unsigned(UPLOAD_PRESET)
                        .option("folder", "zad_books")
                        .callback(new UploadCallback() {
                            @Override
                            public void onStart(String requestId) {}

                            @Override
                            public void onProgress(String requestId, long bytes, long totalBytes) {}

                            @Override
                            public void onSuccess(String requestId, Map resultData) {
                                String imageUrl = resultData != null ? (String) resultData.get("secure_url") : "";
                                runOnUiThread(() -> saveBookToFirestore(
                                        title, courseCode, condition, description, price,
                                        imageUrl != null ? imageUrl : "",
                                        sellerId, sellerEmail, sellerPhone
                                ));
                            }

                            @Override
                            public void onError(String requestId, ErrorInfo error) {
                                runOnUiThread(() -> {
                                    binding.btnPublishListing.setEnabled(true);
                                    Toast.makeText(PostNewBookActivity.this,
                                            "Image upload failed: " + error.getDescription(),
                                            Toast.LENGTH_LONG).show();
                                });
                            }

                            @Override
                            public void onReschedule(String requestId, ErrorInfo error) {}
                        })
                        .dispatch();
            } catch (Exception e) {
                runOnUiThread(() -> {
                    binding.btnPublishListing.setEnabled(true);
                    Toast.makeText(PostNewBookActivity.this,
                            "Upload error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void saveBookToFirestore(String title, String courseCode, String condition,
                                     String description, double price, String coverImageUrl,
                                     String sellerId, String sellerEmail, String sellerPhone) {
        String bookId = db.collection("books").document().getId();

        Book book = new Book(
                bookId,
                title,
                courseCode,
                condition,
                description,
                price,
                isFreeDonation,
                coverImageUrl,
                sellerId,
                sellerEmail,
                sellerPhone,
                System.currentTimeMillis()
        );

        db.collection("books")
                .document(bookId)
                .set(book)
                .addOnSuccessListener(unused -> {
                    binding.btnPublishListing.setEnabled(true);
                    Toast.makeText(this, "Book listing published successfully!", Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    binding.btnPublishListing.setEnabled(true);
                    Toast.makeText(this, "Failed to publish book: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}