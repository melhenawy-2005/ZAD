package com.example.zad.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.zad.R;
import com.example.zad.databinding.ItemBookCardBinding;
import com.example.zad.models.Book;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    private final List<Book> bookList;
    private final OnBookActionListener listener;

    public interface OnBookActionListener {
        void onBookEditClick(Book book);
    }

    public BookAdapter(List<Book> bookList, OnBookActionListener listener) {
        this.bookList = bookList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book_card, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = bookList.get(position);

        holder.binding.tvBookTitle.setText(
                book.getTitle() != null ? book.getTitle() : "Untitled Book"
        );

        holder.binding.tvCourseCode.setText(
                book.getCourseCode() != null ? book.getCourseCode() : "No Course"
        );

        if (book.isFree()) {
            holder.binding.tvBookBadge.setText("FREE");
        } else {
            holder.binding.tvBookBadge.setText(
                    "For Sale • ₪ " + book.getPrice()
            );
        }

        Glide.with(holder.itemView.getContext())
                .load(book.getCoverImageUrl())
                .placeholder(R.drawable.bg_book_cover_placeholder)
                .error(R.drawable.bg_book_cover_placeholder)
                .centerCrop()
                .into(holder.binding.ivBookCover);

        // إظهار زر التعديل فقط إذا كان المستخدم الحالي هو صاحب الكتاب
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String currentUserId = currentUser != null ? currentUser.getUid() : "";

        if (book.getSellerId() != null && book.getSellerId().equals(currentUserId)) {
            holder.binding.btnEditBook.setVisibility(View.VISIBLE);
            holder.binding.btnEditBook.setOnClickListener(v -> {
                if (listener != null) listener.onBookEditClick(book);
            });
        } else {
            holder.binding.btnEditBook.setVisibility(View.GONE);
            holder.binding.btnEditBook.setOnClickListener(null);
        }
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }

    public void updateBooks(List<Book> newBooks) {
        bookList.clear();
        if (newBooks != null) {
            bookList.addAll(newBooks);
        }
        notifyDataSetChanged();
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        ItemBookCardBinding binding;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            binding = ItemBookCardBinding.bind(itemView);
        }
    }
}