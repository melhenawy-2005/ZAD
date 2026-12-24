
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

import java.util.ArrayList;
import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    private List<Book> bookList;

    public BookAdapter(List<Book> bookList) {
        this.bookList = bookList;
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

        holder.binding.tvBookTitle.setText(book.getTitle());

        holder.binding.tvCourseCode.setText(book.getCourseCode());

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

    public class BookViewHolder extends RecyclerView.ViewHolder {

        ItemBookCardBinding binding;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);

            binding = ItemBookCardBinding.bind(itemView);
        }
    }
}
