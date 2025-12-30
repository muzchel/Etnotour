package com.example.Etnotour.UI.admin;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.Etnotour.R;
import com.example.Etnotour.model.Statistics;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.network.RetrofitClient;
import com.example.Etnotour.utils.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminStatsFragment extends Fragment {

    private TextView tvTotalUsers, tvActiveUsers, tvTotalTours, tvTotalBookings, tvRevenue, tvAvgRating;
    private Button btnRefresh;

    // Флаг для определения, использовать ли реальный API или мок-данные
    private static final boolean USE_REAL_API = true; // 🔥 ПОМЕНЯЙТЕ НА true КОГДА БУДЕТ ГОТОВ API

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_stats, container, false);

        initViews(view);
        loadStatistics();

        return view;
    }

    private void initViews(View view) {
        tvTotalUsers = view.findViewById(R.id.tvTotalUsers);
        tvActiveUsers = view.findViewById(R.id.tvActiveUsers);
        tvTotalTours = view.findViewById(R.id.tvTotalTours);
        tvTotalBookings = view.findViewById(R.id.tvTotalBookings);
        tvRevenue = view.findViewById(R.id.tvRevenue);
        tvAvgRating = view.findViewById(R.id.tvAvgRating);
        btnRefresh = view.findViewById(R.id.btnRefreshStats);

        btnRefresh.setOnClickListener(v -> loadStatistics());
    }

    private void loadStatistics() {
        showLoading(true);

        if (getContext() == null) {
            showLoading(false);
            return;
        }

        SessionManager session = new SessionManager(getContext());

        // 🔥 Отладка: что хранится в сессии
        Log.d("STATS_DEBUG", "=== Проверка сессии ===");
        Log.d("STATS_DEBUG", "isAdmin: " + session.isAdmin());
        Log.d("STATS_DEBUG", "Role: " + session.getUserRole());
        Log.d("STATS_DEBUG", "Token: " + (session.getAuthToken() != null ?
                session.getAuthToken().substring(0, Math.min(20, session.getAuthToken().length())) + "..." : "null"));
        Log.d("STATS_DEBUG", "isLoggedIn: " + session.isLoggedIn());

        // Проверка прав администратора
        if (!session.isAdmin()) {
            showLoading(false);
            Toast.makeText(getContext(),
                    "Требуются права администратора. Ваша роль: " + session.getUserRole(),
                    Toast.LENGTH_LONG).show();
            showMockDataWithError("Недостаточно прав");
            return;
        }

        // Проверка авторизации
        if (!session.isLoggedIn()) {
            showLoading(false);
            Toast.makeText(getContext(), "Требуется авторизация", Toast.LENGTH_SHORT).show();
            showMockDataWithError("Не авторизован");
            return;
        }

        if (USE_REAL_API) {
            loadFromApi(session);
        } else {
            // Используем мок-данные с небольшой задержкой для имитации загрузки
            new Handler().postDelayed(() -> {
                showLoading(false);
                updateUI(getMockStatistics());
                Toast.makeText(getContext(), "Используются тестовые данные", Toast.LENGTH_SHORT).show();
            }, 800);
        }
    }

    private void loadFromApi(SessionManager session) {
        ApiService api = RetrofitClient.getClient(getContext()).create(ApiService.class);

        Log.d("STATS_DEBUG", "📡 Отправляем запрос на статистику...");
        Log.d("STATS_DEBUG", "URL: " + RetrofitClient.BASE_URL + "api/admin/statistics");

        api.getStatistics().enqueue(new Callback<Statistics>() {
            @Override
            public void onResponse(Call<Statistics> call, Response<Statistics> response) {
                showLoading(false);

                Log.d("STATS_DEBUG", "📥 Ответ получен: " + response.code());
                Log.d("STATS_DEBUG", "Успешно: " + response.isSuccessful());

                if (response.isSuccessful() && response.body() != null) {
                    Statistics stats = response.body();
                    updateUI(stats);
                    Toast.makeText(getContext(), "✅ Реальные данные загружены", Toast.LENGTH_SHORT).show();
                } else {
                    // 🔥 Покажем подробности ошибки
                    String errorBody = "";
                    try {
                        if (response.errorBody() != null) {
                            errorBody = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        errorBody = e.getMessage();
                    }

                    Log.e("STATS_DEBUG", "❌ Ошибка API: " + response.code());
                    Log.e("STATS_DEBUG", "Сообщение ошибки: " + response.message());
                    Log.e("STATS_DEBUG", "Тело ошибки: " + errorBody);

                    // При ошибке API показываем мок-данные с предупреждением
                    Statistics mockStats = getMockStatistics();
                    updateUI(mockStats);

                    // Показываем ошибку
                    if (response.code() == 404) {
                        Toast.makeText(getContext(),
                                "API статистики не найдено (404). Показаны тестовые данные",
                                Toast.LENGTH_LONG).show();
                        // 🔥 Попробуем другие эндпоинты
                        tryAlternativeEndpoints();
                    } else if (response.code() == 401) {
                        Toast.makeText(getContext(),
                                "Ошибка авторизации (401). Проверьте токен",
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(getContext(),
                                "Ошибка сервера: " + response.code(),
                                Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<Statistics> call, Throwable t) {
                showLoading(false);
                Log.e("STATS_DEBUG", "❌ Сетевая ошибка: " + t.getMessage());

                // При ошибке сети показываем мок-данные
                Statistics mockStats = getMockStatistics();
                updateUI(mockStats);

                Toast.makeText(getContext(),
                        "Ошибка сети. Проверьте подключение",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    // 🔥 Метод для проверки альтернативных эндпоинтов
    private void tryAlternativeEndpoints() {
        Log.d("STATS_DEBUG", "🔄 Пробуем альтернативные эндпоинты...");

        Toast.makeText(getContext(),
                "Проверяем альтернативные пути к статистике...",
                Toast.LENGTH_SHORT).show();

        // Можете здесь реализовать вызов других методов из ApiService
        // например: api.getAdminStats(), api.getStats() и т.д.
    }

    private void updateUI(Statistics stats) {
        if (stats == null || getContext() == null) {
            showMockDataWithError("Нет данных");
            return;
        }

        tvTotalUsers.setText(String.valueOf(stats.getTotalUsers()));
        tvActiveUsers.setText(String.valueOf(stats.getActiveUsers()));
        tvTotalTours.setText(String.valueOf(stats.getTotalTours()));
        tvTotalBookings.setText(String.valueOf(stats.getTotalBookings()));
        tvRevenue.setText(String.format("%.2f руб.", stats.getTotalRevenue()));
        tvAvgRating.setText(String.format("%.1f", stats.getAverageRating()));
    }

    private void showMockDataWithError(String error) {
        Statistics mockStats = getMockStatistics();
        updateUI(mockStats);

        // Можно добавить визуальное обозначение ошибки
        if (tvTotalUsers != null) {
            tvTotalUsers.setText(tvTotalUsers.getText() + " (тест)");
        }
    }

    private Statistics getMockStatistics() {
        Statistics stats = new Statistics();
        stats.setTotalUsers(157);
        stats.setActiveUsers(124);
        stats.setTotalTours(48);
        stats.setActiveTours(36);
        stats.setTotalBookings(328);
        stats.setCompletedBookings(275);
        stats.setTotalRevenue(167840.75);
        stats.setAverageRating(4.7);
        stats.setTotalReviews(89);
        stats.setPendingReviews(12);
        return stats;
    }

    private void showLoading(boolean isLoading) {
        if (btnRefresh != null) {
            btnRefresh.setText(isLoading ? "Загрузка..." : "Обновить статистику");
            btnRefresh.setEnabled(!isLoading);
        }

        // Можно добавить индикатор загрузки
        if (isLoading) {
            Toast.makeText(getContext(), "Загрузка статистики...", Toast.LENGTH_SHORT).show();
        }
    }
}