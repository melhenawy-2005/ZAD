package com.example.zad;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.zad.activities.EditBookActivity;
import com.example.zad.activities.LoginActivity;
import com.example.zad.activities.PostNewBookActivity;
import com.example.zad.adapters.BookAdapter;
import com.example.zad.databinding.ActivityMainBinding;
import com.example.zad.models.Book;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private BookAdapter adapter;
    private final List<Book> bookList = new ArrayList<>();
    private String currentUid = "";
    private boolean showingMyListings = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        // ✅ Auth Guard — قبل binding.inflate
        if (user == null || !user.isEmailVerified()) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        currentUid = user.getUid();
        db = FirebaseFirestore.getInstance();

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupRecyclerView();
        setupListeners();
        updateTabUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBooks();
    }

    private void setupRecyclerView() {
        adapter = new BookAdapter(bookList, new BookAdapter.OnBookActionListener() {
            @Override
            public void onBookEditClick(Book book) {
                Intent intent = new Intent(MainActivity.this, EditBookActivity.class);
                intent.putExtra(EditBookActivity.EXTRA_BOOK_ID, book.getBookId());
                startActivity(intent);
            }
        });

        binding.rvBooks.setLayoutManager(new LinearLayoutManager(this));
        binding.rvBooks.setAdapter(adapter);
    }

    private void setupListeners() {
        binding.fabAddBook.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, PostNewBookActivity.class);
            startActivity(intent);
        });

        binding.btnTabAllBooks.setOnClickListener(v -> {
            if (!showingMyListings) {
                return;
            }
            showingMyListings = false;
            updateTabUI();
            loadBooks();
        });

        binding.btnTabMyListings.setOnClickListener(v -> {
            if (showingMyListings) {
                return;
            }
            showingMyListings = true;
            updateTabUI();
            loadBooks();
        });
    }

    private void updateTabUI() {
        if (showingMyListings) {
            binding.btnTabMyListings.setBackgroundResource(R.drawable.bg_toggle_sell_active);
            binding.btnTabMyListings.setTextColor(
                    ContextCompat.getColor(this, R.color.zad_white)
            );

            binding.btnTabAllBooks.setBackground(null);
            binding.btnTabAllBooks.setTextColor(
                    ContextCompat.getColor(this, R.color.zad_navy_dark)
            );

            binding.tvSectionTitle.setText("My Listings");
            binding.tvSectionSubtitle.setText("Manage your posted books");

        } else {
            binding.btnTabAllBooks.setBackgroundResource(R.drawable.bg_toggle_sell_active);
            binding.btnTabAllBooks.setTextColor(
                    ContextCompat.getColor(this, R.color.zad_white)
            );

            binding.btnTabMyListings.setBackground(null);
            binding.btnTabMyListings.setTextColor(
                    ContextCompat.getColor(this, R.color.zad_navy_dark)
            );

            binding.tvSectionTitle.setText("All Books");
            binding.tvSectionSubtitle.setText("Browse available student books");
        }
    }

    private void loadBooks() {
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();
            return;
        }

        currentUid = currentUser.getUid();

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.tvEmptyState.setVisibility(View.GONE);

        Query query;

        if (showingMyListings) {
            query = db.collection("books")
                    .whereEqualTo("sellerId", currentUid);
        } else {
            query = db.collection("books");
        }

        query.get()
                .addOnSuccessListener(querySnapshot -> {
                    binding.progressBar.setVisibility(View.GONE);

                    List<Book> loadedBooks = new ArrayList<>();

                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Book book = doc.toObject(Book.class);

                        if (book != null) {
                            if (book.getBookId() == null || book.getBookId().isEmpty()) {
                                book.setBookId(doc.getId());
                            }
                            loadedBooks.add(book);
                        }
                    }

                    adapter.updateBooks(loadedBooks);

                    binding.tvEmptyState.setVisibility(
                            loadedBooks.isEmpty() ? View.VISIBLE : View.GONE
                    );
                })
                .addOnFailureListener(e -> {
                    binding.progressBar.setVisibility(View.GONE);

                    Toast.makeText(
                            MainActivity.this,
                            "Failed to load books: " + e.getMessage(),
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }
}