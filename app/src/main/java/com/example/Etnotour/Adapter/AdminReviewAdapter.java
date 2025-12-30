package com.example.Etnotour.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.R;
import com.example.Etnotour.model.Review;

import java.util.List;

public class AdminReviewAdapter extends RecyclerView.Adapter<AdminReviewAdapter.ViewHolder> {

    private List<Review> reviews;
    private ReviewActionListener listener;

    public interface ReviewActionListener {
        void onDelete(Review review);
        void onToggleVisibility(Review review);
        void onEdit(Review review);
    }

    public AdminReviewAdapter(List<Review> reviews, ReviewActionListener listener) {
        this.reviews = reviews;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_review, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Review review = reviews.get(position);

        // Автор (username может быть null)
        String author = review.getUsername() != null ?
                review.getUsername() : "Пользователь #" + review.getUserId();
        holder.tvAuthor.setText("Автор: " + author);

        // Тур (используем ID или название)
        String tourInfo;
        if (review.getTour() != null && review.getTour().getTitle() != null) {
            tourInfo = review.getTour().getTitle();
        } else {
            tourInfo = "Тур #" + review.getTourId();
        }
        holder.tvTour.setText("Тур: " + tourInfo);

        // Рейтинг
        holder.tvRating.setText(review.getRating() + "/5");

        // Комментарий
        String comment = review.getComment() != null ?
                review.getComment() : "Без комментария";
        holder.tvComment.setText(comment);

        // Дата
        String date = review.getCreatedAt() != null ?
                review.getCreatedAt() : "Дата не указана";
        holder.tvDate.setText("Дата: " + date);

        // Статус видимости
        boolean isVisible = review.getVisible();
        if (isVisible) {
            holder.tvStatus.setText("Статус: Опубликован");
            holder.tvStatus.setTextColor(0xFF4CAF50); // Зеленый
            holder.btnToggle.setText("Скрыть");
        } else {
            holder.tvStatus.setText("Статус: Скрыт");
            holder.tvStatus.setTextColor(0xFFF44336); // Красный
            holder.btnToggle.setText("Показать");
        }

        // Верификация
        if (review.isVerified()) {
            holder.tvVerified.setText("✓ Верифицирован");
            holder.tvVerified.setTextColor(0xFF2196F3); // Синий
        } else {
            holder.tvVerified.setText("✗ Не верифицирован");
            holder.tvVerified.setTextColor(0xFF757575); // Серый
        }

        // Ответ гида
        if (review.getGuideReply() != null && !review.getGuideReply().isEmpty()) {
            holder.tvGuideReply.setText("Ответ гида: " + review.getGuideReply());
            holder.tvGuideReply.setVisibility(View.VISIBLE);
        } else {
            holder.tvGuideReply.setVisibility(View.GONE);
        }

        // Обработчики кликов
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(review);
        });

        holder.btnToggle.setOnClickListener(v -> {
            if (listener != null) listener.onToggleVisibility(review);
        });

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(review);
        });
    }

    @Override
    public int getItemCount() {
        return reviews != null ? reviews.size() : 0;
    }

    public void updateList(List<Review> newList) {
        this.reviews = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAuthor, tvTour, tvRating, tvComment, tvDate, tvStatus, tvVerified, tvGuideReply;
        Button btnDelete, btnToggle, btnEdit;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Инициализация всех View
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvTour = itemView.findViewById(R.id.tvTour);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvComment = itemView.findViewById(R.id.tvComment);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvVerified = itemView.findViewById(R.id.tvVerified);
            tvGuideReply = itemView.findViewById(R.id.tvGuideReply);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnToggle = itemView.findViewById(R.id.btnToggle);
            btnEdit = itemView.findViewById(R.id.btnEdit);

            // Проверка, что все View найдены (для отладки)
            checkViews();
        }

        private void checkViews() {
            if (tvAuthor == null) throw new RuntimeException("tvAuthor not found");
            if (tvTour == null) throw new RuntimeException("tvTour not found");
            if (tvRating == null) throw new RuntimeException("tvRating not found");
            if (tvComment == null) throw new RuntimeException("tvComment not found");
            if (tvDate == null) throw new RuntimeException("tvDate not found");
            if (tvStatus == null) throw new RuntimeException("tvStatus not found");
            if (tvVerified == null) throw new RuntimeException("tvVerified not found");
            if (tvGuideReply == null) throw new RuntimeException("tvGuideReply not found");
            if (btnDelete == null) throw new RuntimeException("btnDelete not found");
            if (btnToggle == null) throw new RuntimeException("btnToggle not found");
            if (btnEdit == null) throw new RuntimeException("btnEdit not found");
        }
    }
}