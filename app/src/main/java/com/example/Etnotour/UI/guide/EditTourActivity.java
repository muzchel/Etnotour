package com.example.Etnotour.UI.guide;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.Etnotour.R;
import com.example.Etnotour.model.Tour;
import com.example.Etnotour.network.ApiService;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class EditTourActivity extends AppCompatActivity {

    private Tour tour;
    private EditText editTitle, editDescription, editPrice, editDestination;
    private EditText editStartDate, editEndDate;
    private Button btnSave, btnCancel;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_tour);

        // Получаем тур из Intent
        tour = (Tour) getIntent().getSerializableExtra("tour_to_edit");

        if (tour == null) {
            Toast.makeText(this, "Ошибка: тур не найден", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Инициализация API сервиса
        apiService = createApiServiceWithAuth();

        // Инициализация views
        initViews();

        // Заполняем поля данными тура
        fillTourData();

        // Настройка кнопок
        setupButtons();
    }

    private void initViews() {
        editTitle = findViewById(R.id.editTitle);
        editDescription = findViewById(R.id.editDescription);
        editPrice = findViewById(R.id.editPrice);
        editDestination = findViewById(R.id.editDestination);
        editStartDate = findViewById(R.id.editStartDate);
        editEndDate = findViewById(R.id.editEndDate);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void fillTourData() {
        editTitle.setText(tour.getTitle());
        editDescription.setText(tour.getDescription());
        editPrice.setText(String.valueOf(tour.getPrice()));
        editDestination.setText(tour.getDestination());
        editStartDate.setText(tour.getStartDate());
        editEndDate.setText(tour.getEndDate());
    }

    private void setupButtons() {
        btnSave.setOnClickListener(v -> saveChanges());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveChanges() {
        // Валидация полей
        if (!validateFields()) {
            return;
        }

        // Обновляем объект тура
        updateTourObject();

        // Отправляем на сервер
        apiService.updateTour(tour.getId(), tour).enqueue(new Callback<Tour>() {
            @Override
            public void onResponse(Call<Tour> call, Response<Tour> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(EditTourActivity.this,
                            "✅ Тур успешно обновлен", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(EditTourActivity.this,
                            "❌ Ошибка обновления: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Tour> call, Throwable t) {
                Toast.makeText(EditTourActivity.this,
                        "❌ Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateFields() {
        String title = editTitle.getText().toString().trim();
        String priceStr = editPrice.getText().toString().trim();
        String startDate = editStartDate.getText().toString().trim();
        String endDate = editEndDate.getText().toString().trim();

        if (title.isEmpty()) {
            editTitle.setError("Введите название тура");
            return false;
        }

        if (priceStr.isEmpty()) {
            editPrice.setError("Введите цену");
            return false;
        }

        try {
            Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            editPrice.setError("Неверный формат цены");
            return false;
        }

        if (startDate.isEmpty()) {
            editStartDate.setError("Введите дату начала");
            return false;
        }

        if (endDate.isEmpty()) {
            editEndDate.setError("Введите дату окончания");
            return false;
        }

        return true;
    }

    private void updateTourObject() {
        tour.setTitle(editTitle.getText().toString().trim());
        tour.setDescription(editDescription.getText().toString().trim());
        tour.setPrice(Double.parseDouble(editPrice.getText().toString().trim()));
        tour.setDestination(editDestination.getText().toString().trim());
        tour.setStartDate(editStartDate.getText().toString().trim());
        tour.setEndDate(editEndDate.getText().toString().trim());
    }

    // 🔥 Метод для создания ApiService с авторизацией (как в CreateTourFragment)
    private ApiService createApiServiceWithAuth() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String token = prefs.getString("auth_token", "");

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    okhttp3.Request original = chain.request();
                    okhttp3.Request.Builder builder = original.newBuilder();

                    if (!token.isEmpty()) {
                        builder.header("Authorization", "Bearer " + token);
                    }

                    return chain.proceed(builder.build());
                })
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://moodily-trusted-katydid.cloudpub.ru/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        return retrofit.create(ApiService.class);
    }
}