package com.example.Etnotour.UI;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.Etnotour.R;
import com.example.Etnotour.model.Review;
import com.example.Etnotour.network.ApiService;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.Locale;

public class WriteReviewActivity extends AppCompatActivity {

    private RatingBar ratingBar;
    private EditText editComment;
    private Button btnSubmit;
    private TextView ratingText, textTourTitle;
    private Long tourId;
    private String tourTitle;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_write_review);

        // Получаем данные из Intent
        tourId = getIntent().getLongExtra("tourId", -1);
        tourTitle = getIntent().getStringExtra("tourTitle");

        if (tourId == -1) {
            Toast.makeText(this, "Ошибка: не указан тур", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupApiService();
        setupTourInfo();
    }

    private void initViews() {
        ratingBar = findViewById(R.id.ratingBar);
        editComment = findViewById(R.id.editComment);
        btnSubmit = findViewById(R.id.btnSubmit);
        ratingText = findViewById(R.id.ratingText);
        textTourTitle = findViewById(R.id.textTourTitle);

        // Подсказки по рейтингу
        ratingBar.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> {
            String[] hints = {"Ужасно", "Плохо", "Нормально", "Хорошо", "Отлично"};
            int index = (int) rating - 1;
            if (index >= 0 && index < hints.length) {
                ratingText.setText(hints[index]);
            }
        });

        // Обработчик кнопки отправки
        btnSubmit.setOnClickListener(v -> submitReview());
    }

    private void setupTourInfo() {
        if (tourTitle != null && !tourTitle.isEmpty()) {
            textTourTitle.setText("Тур: " + tourTitle);
        }
    }

    private void setupApiService() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String token = prefs.getString("auth_token", "");

        Log.d("REVIEW_API", "Токен из SharedPreferences: " + (token.isEmpty() ? "пустой" : "есть"));

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    okhttp3.Request original = chain.request();
                    okhttp3.Request.Builder builder = original.newBuilder();

                    Log.d("REVIEW_API", "URL запроса: " + original.url());

                    if (!token.isEmpty()) {
                        builder.header("Authorization", "Bearer " + token);
                        Log.d("REVIEW_API", "Добавлен заголовок Authorization");
                    } else {
                        Log.d("REVIEW_API", "Токен пустой, заголовок не добавлен");
                    }

                    return chain.proceed(builder.build());
                })
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://moodily-trusted-katydid.cloudpub.ru/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);
    }

    private void submitReview() {
        int rating = (int) ratingBar.getRating();
        String comment = editComment.getText().toString().trim();

        // Валидация
        if (rating == 0) {
            Toast.makeText(this, "Поставьте оценку", Toast.LENGTH_SHORT).show();
            ratingBar.requestFocus();
            return;
        }

        if (comment.isEmpty()) {
            Toast.makeText(this, "Напишите комментарий", Toast.LENGTH_SHORT).show();
            editComment.requestFocus();
            return;
        }

        if (comment.length() < 10) {
            Toast.makeText(this, "Комментарий должен быть не менее 10 символов", Toast.LENGTH_SHORT).show();
            editComment.requestFocus();
            return;
        }

        Log.d("REVIEW_API", "Отправка отзыва: турId=" + tourId + ", рейтинг=" + rating + ", коммент длина=" + comment.length());

        // Блокируем кнопку
        btnSubmit.setEnabled(false);
        btnSubmit.setText("Отправка...");

        // 🔥 ВАРИАНТ 1: Используем @FormUrlEncoded метод (лучший вариант)
        // Позвони, чтобы увидеть работает ли этот метод в ApiService
        callApiMethod1(rating, comment);

        // 🔥 ВАРИАНТ 2: Используем @Body метод с Review объектом
        // callApiMethod2(rating, comment);
    }

    // 🔥 ВАРИАНТ 1: Используем @FormUrlEncoded метод
    private void callApiMethod1(int rating, String comment) {
        // Этот метод работает если в ApiService есть:
        // @POST("api/reviews")
        // @FormUrlEncoded
        // Call<Review> createReview(
        //     @Field("tourId") Long tourId,
        //     @Field("rating") Integer rating,
        //     @Field("comment") String comment
        // );

        apiService.createReview(tourId, rating, comment)
                .enqueue(new Callback<Review>() {
                    @Override
                    public void onResponse(Call<Review> call, Response<Review> response) {
                        handleResponse(response);
                    }

                    @Override
                    public void onFailure(Call<Review> call, Throwable t) {
                        handleFailure(t);
                    }
                });
    }

    // 🔥 ВАРИАНТ 2: Используем @Body метод
    private void callApiMethod2(int rating, String comment) {
        // Создаем объект отзыва БЕЗ поля createdAt
        Review review = new Review();
        review.setTourId(tourId);
        review.setRating(rating);
        review.setComment(comment);

        // ⚠️ ВАЖНО: Не устанавливаем createdAt, чтобы сервер сам установил дату

        // 🔥 ИСПОЛЬЗУЕМ ПРАВИЛЬНЫЙ МЕТОД С 3 ПАРАМЕТРАМИ
        apiService.createReview(tourId, rating, comment)
                .enqueue(new Callback<Review>() {
                    @Override
                    public void onResponse(Call<Review> call, Response<Review> response) {
                        handleResponse(response);
                    }

                    @Override
                    public void onFailure(Call<Review> call, Throwable t) {
                        handleFailure(t);
                    }
                });
    }

    private void handleResponse(Response<Review> response) {
        btnSubmit.setEnabled(true);
        btnSubmit.setText("Отправить отзыв");

        Log.d("REVIEW_API", "Ответ от сервера: код=" + response.code() + ", успешно=" + response.isSuccessful());

        if (response.isSuccessful()) {
            Log.d("REVIEW_API", "Отзыв успешно создан");

            Toast.makeText(WriteReviewActivity.this,
                    "✅ Отзыв успешно отправлен!",
                    Toast.LENGTH_LONG).show();

            // Возвращаем успешный результат
            setResult(RESULT_OK);
            finish();

        } else {
            String errorMessage = "Ошибка сервера";
            try {
                if (response.errorBody() != null) {
                    errorMessage = response.errorBody().string();
                }
            } catch (Exception e) {
                Log.e("REVIEW_API", "Ошибка чтения errorBody", e);
            }

            Log.d("REVIEW_API", "Ошибка: " + response.code() + " - " + errorMessage);

            Toast.makeText(WriteReviewActivity.this,
                    "Ошибка: " + response.code() + "\n" + getErrorMessage(response.code()),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void handleFailure(Throwable t) {
        btnSubmit.setEnabled(true);
        btnSubmit.setText("Отправить отзыв");

        Log.e("REVIEW_API", "Ошибка сети: " + t.getMessage(), t);

        Toast.makeText(WriteReviewActivity.this,
                "Ошибка сети. Проверьте подключение к интернету.",
                Toast.LENGTH_SHORT).show();
    }

    private String getErrorMessage(int code) {
        switch (code) {
            case 400:
                return "Некорректные данные";
            case 401:
                return "Не авторизован";
            case 403:
                return "Доступ запрещен";
            case 404:
                return "Тур не найден";
            case 409:
                return "Вы уже оставляли отзыв на этот тур";
            case 500:
                return "Ошибка сервера";
            default:
                return "Неизвестная ошибка";
        }
    }

}