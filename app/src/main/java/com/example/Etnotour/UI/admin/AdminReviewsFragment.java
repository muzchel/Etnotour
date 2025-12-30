package com.example.Etnotour.UI.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.Adapter.AdminReviewAdapter;
import com.example.Etnotour.R;
import com.example.Etnotour.model.Review;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.network.RetrofitClient;
import com.example.Etnotour.utils.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminReviewsFragment extends Fragment {

    private RecyclerView recyclerView;
    private AdminReviewAdapter adapter;
    private ProgressBar progressBar;
    private List<Review> reviewsList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_reviews, container, false);

        recyclerView = view.findViewById(R.id.recyclerAdminReviews);
        progressBar = view.findViewById(R.id.progressBarReviews);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        loadReviews();

        return view;
    }

    private void loadReviews() {
        progressBar.setVisibility(View.VISIBLE);

        // 🔥 Используем RetrofitClient с контекстом
        ApiService api = RetrofitClient.getClient(getContext()).create(ApiService.class);

        // 🔥 Используем правильный метод для админа
        api.getAllReviews().enqueue(new Callback<List<Review>>() {
            @Override
            public void onResponse(Call<List<Review>> call, Response<List<Review>> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    reviewsList = response.body();
                    setupAdapter();
                } else if (response.code() == 401) {
                    Toast.makeText(getContext(), "Требуется авторизация администратора", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Ошибка загрузки отзывов: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Review>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupAdapter() {
        adapter = new AdminReviewAdapter(reviewsList, new AdminReviewAdapter.ReviewActionListener() {
            @Override
            public void onDelete(Review review) {
                // 🔥 Используем метод для администратора
                deleteReviewAdmin(review.getId());
            }

            @Override
            public void onToggleVisibility(Review review) {
                boolean currentVisibility = review.getVisible();
                toggleReviewVisibility(review.getId(), !currentVisibility);
            }

            @Override
            public void onEdit(Review review) {
                showEditReviewDialog(review);
            }
        });
        recyclerView.setAdapter(adapter);
    }

    private void deleteReviewAdmin(Long reviewId) {
        new android.app.AlertDialog.Builder(getContext())
                .setTitle("Удаление отзыва")
                .setMessage("Вы уверены, что хотите удалить этот отзыв?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    ApiService api = RetrofitClient.getClient(getContext()).create(ApiService.class);

                    // 🔥 Используем метод deleteReviewAdmin вместо deleteReview
                    api.deleteReviewAdmin(reviewId).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(getContext(), "Отзыв удален", Toast.LENGTH_SHORT).show();
                                loadReviews();
                            } else if (response.code() == 401) {
                                Toast.makeText(getContext(), "Нет прав для удаления", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(getContext(), "Ошибка удаления: " + response.code(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void toggleReviewVisibility(Long reviewId, boolean isVisible) {
        ApiService api = RetrofitClient.getClient(getContext()).create(ApiService.class);
        api.updateReviewVisibility(reviewId, isVisible).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    String message = isVisible ? "Отзыв опубликован" : "Отзыв скрыт";
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                    loadReviews();
                } else {
                    Toast.makeText(getContext(), "Ошибка обновления: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditReviewDialog(Review review) {
        Toast.makeText(getContext(), "Редактирование отзыва ID: " + review.getId(),
                Toast.LENGTH_SHORT).show();
    }
}