package com.example.zad.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.zad.MainActivity;
import com.example.zad.R;
import com.example.zad.databinding.ActivityEditBookBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditBookActivity extends AppCompatActivity {

    public static final String EXTRA_BOOK_ID = "bookId";

    private ActivityEditBookBinding binding;
    private DocumentReference bookRef;
    private boolean isDonation = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditBookBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.ivBack.setOnClickListener(v -> finish());
        binding.btnTypeSell.setOnClickListener(v -> setListingType(false));
        binding.btnTypeDonation.setOnClickListener(v -> setListingType(true));
        binding.btnSaveChanges.setOnClickListener(v -> saveChanges());

        // لا حفظ قبل تحميل البيانات
        binding.btnSaveChanges.setEnabled(false);

        String bookId = getIntent().getStringExtra(EXTRA_BOOK_ID);
        if (bookId == null || bookId.isEmpty()) {
            showMessage("Book not found");
            finish();
            return;
        }
        bookRef = FirebaseFirestore.getInstance().collection("books").document(bookId);
        loadBook();
    }

    private void loadBook() {
        bookRef.get()
                .addOnSuccessListener(this::fillForm)
                .addOnFailureListener(e -> showMessage("Failed to load: " + e.getMessage()));
    }

    private void fillForm(DocumentSnapshot doc) {
        if (!doc.exists()) {
            showMessage("Book not found");
            finish();
            return;
        }

        String sellerId = doc.getString("sellerId");
        String uid = FirebaseAuth.getInstance().getUid();
        if (sellerId != null && !sellerId.equals(uid)) {
            showMessage("You can only edit your own books");
            finish();
            return;
        }

        String title = doc.getString("title");
        String courseCode = doc.getString("courseCode");
        Object price = doc.get("price");

        binding.etBookTitle.setText(title);
        binding.etCourseCode.setText(courseCode);
        binding.etDescription.setText(doc.getString("description"));
        binding.etPrice.setText(price == null ? "" : String.valueOf(price));

        @SuppressWarnings("unchecked")
        ArrayAdapter<CharSequence> adapter =
                (ArrayAdapter<CharSequence>) binding.spCondition.getAdapter();
        int position = adapter.getPosition(doc.getString("condition"));
        if (position >= 0) {
            binding.spCondition.setSelection(position);
        }

        setListingType(Boolean.TRUE.equals(doc.getBoolean("free")));

        binding.tvCardTitle.setText(title);
        binding.tvCardCourse.setText(courseCode);
        binding.tvCardStatus.setText(isDonation ? "Free Donation" : "For Sale");
        binding.tvCardPrice.setText(isDonation || price == null ? "Free" : "₪ " + price);

        String imageUrl = doc.getString("coverImageUrl");
        if (imageUrl != null && !imageUrl.isEmpty()) {
            binding.ivBookCover.setPadding(0, 0, 0, 0);
            Glide.with(this).load(imageUrl).centerCrop().into(binding.ivBookCover);
        }

        binding.btnSaveChanges.setEnabled(true);
    }

    private void setListingType(boolean donation) {
        isDonation = donation;
        binding.etPrice.setEnabled(!donation);
        binding.layoutPriceBox.setAlpha(donation ? 0.5f : 1f);

        if (donation) {
            binding.etPrice.setText("0");
            binding.tvCardStatus.setText("Free Donation");
            binding.tvCardPrice.setText("Free");
        } else {
            if ("0".equals(binding.etPrice.getText().toString().trim())
                    || "0.0".equals(binding.etPrice.getText().toString().trim())) {
                binding.etPrice.setText("");
            }
            binding.tvCardStatus.setText("For Sale");
            String currentPrice = binding.etPrice.getText().toString().trim();
            binding.tvCardPrice.setText(currentPrice.isEmpty() ? "₪ 0" : "₪ " + currentPrice);
        }

        int white = ContextCompat.getColor(this, R.color.zad_white);
        int navy = ContextCompat.getColor(this, R.color.zad_navy_primary);

        binding.btnTypeSell.setBackgroundResource(donation ? 0 : R.drawable.bg_toggle_sell_active);
        binding.btnTypeDonation.setBackgroundResource(donation ? R.drawable.bg_toggle_sell_active : 0);
        binding.tvSell.setTextColor(donation ? navy : white);
        binding.ivSellIcon.setColorFilter(donation ? navy : white);
        binding.tvDonation.setTextColor(donation ? white : navy);
        binding.ivDonationIcon.setColorFilter(donation ? white : navy);
    }
    private void saveChanges() {
        String title = binding.etBookTitle.getText().toString().trim();
        String courseCode = binding.etCourseCode.getText().toString().trim().toUpperCase();
        String description = binding.etDescription.getText().toString().trim();

        if (title.isEmpty()) {
            binding.etBookTitle.setError("Title is required");
            return;
        }
        if (courseCode.isEmpty()) {
            binding.etCourseCode.setError("Course code is required");
            return;
        }

        double price = 0;
        if (!isDonation) {
            try {
                price = Double.parseDouble(binding.etPrice.getText().toString().trim());
            } catch (NumberFormatException e) {
                price = -1;
            }
            if (price <= 0) {
                binding.etPrice.setError("Enter a valid price");
                return;
            }
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("title", title);
        updates.put("courseCode", courseCode);
        updates.put("description", description);
        updates.put("condition", binding.spCondition.getSelectedItem().toString());
        updates.put("free", isDonation);
        updates.put("price", price);
        updates.put("updatedAt", System.currentTimeMillis());

        binding.btnSaveChanges.setEnabled(false);
        bookRef.update(updates)
                .addOnSuccessListener(unused -> {
                    showMessage("Book details updated successfully!");
                    setResult(RESULT_OK);
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    binding.btnSaveChanges.setEnabled(true);
                    showMessage("Failed to update: " + e.getMessage());
                });
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}