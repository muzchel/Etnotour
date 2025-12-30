package com.example.Etnotour.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.Etnotour.R;
import com.example.Etnotour.model.Review;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private List<Review> reviews;
    private OnReviewClickListener listener;

    public interface OnReviewClickListener {
        void onReviewClick(Review review);
        void onUserClick(Long userId);
        void onReplyClick(Review review);
    }

    public ReviewAdapter(List<Review> reviews) {
        this.reviews = reviews;
    }

    public void setReviews(List<Review> reviews) {
        this.reviews = reviews;
        notifyDataSetChanged();
    }

    public void setOnReviewClickListener(OnReviewClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = reviews.get(position);
        holder.bind(review);

        // Обработка кликов
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onReviewClick(review);
        });

        if (review.getUsername() != null) {
            holder.textUserName.setOnClickListener(v -> {
                if (listener != null && review.getUserId() != null) {
                    listener.onUserClick(review.getUserId());
                }
            });
        }

        holder.btnReply.setVisibility(View.GONE); // временно скрываем
    }

    @Override
    public int getItemCount() {
        return reviews != null ? reviews.size() : 0;
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {

        private TextView textUserName;
        private TextView textDate;
        private RatingBar ratingBar;
        private TextView textComment;
        private TextView textGuideReply;
        private TextView textReplyDate;
        private ImageView imgVerified;
        private View btnReply;
        private View layoutGuideReply;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);

            textUserName = itemView.findViewById(R.id.textUserName);
            textDate = itemView.findViewById(R.id.textDate);
            ratingBar = itemView.findViewById(R.id.ratingBar);
            textComment = itemView.findViewById(R.id.textComment);
            textGuideReply = itemView.findViewById(R.id.textGuideReply);
            textReplyDate = itemView.findViewById(R.id.textReplyDate);
            imgVerified = itemView.findViewById(R.id.imgVerified);
            btnReply = itemView.findViewById(R.id.btnReply);
            layoutGuideReply = itemView.findViewById(R.id.layoutGuideReply);
        }

        public void bind(Review review) {
            textUserName.setText(review.getUsername() != null ?
                    review.getUsername() : "Анонимный пользователь");

            // Безопасное форматирование даты
            textDate.setText(formatDate(review.getCreatedAt()));

            ratingBar.setRating(review.getRating());
            textComment.setText(review.getComment());

            imgVerified.setVisibility(review.isVerified() ? View.VISIBLE : View.GONE);

            if (review.hasGuideReply()) {
                layoutGuideReply.setVisibility(View.VISIBLE);
                textGuideReply.setText(review.getGuideReply());
                if (review.getGuideReplyDate() != null) {
                    textReplyDate.setText("Ответ гида: " + formatDate(review.getGuideReplyDate()));
                }
            } else {
                layoutGuideReply.setVisibility(View.GONE);
            }
        }

        private String formatDate(String dateStr) {
            if (dateStr == null || dateStr.isEmpty()) return "—";
            try {
                // Попробуем ISO-8601 формат
                SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                Date date = parser.parse(dateStr);
                SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
                return formatter.format(date);
            } catch (ParseException e) {
                // Если не получилось — вернём как есть
                return dateStr;
            }
        }
    }
}
