package com.example.Etnotour.UI;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.Etnotour.R;
import com.example.Etnotour.model.Booking;
import com.example.Etnotour.model.Tour;
import com.example.Etnotour.network.ApiService;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class PaymentActivity extends AppCompatActivity {

    private TextView textTourName, textAmount;
    private RadioGroup radioPaymentMethods;
    private Button buttonConfirm, buttonCancel;

    private Booking booking;
    private Tour tour;
    private ApiService apiService;

    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Инициализация ApiService
        apiService = createApiServiceWithAuth();

        // Инициализация views
        initViews();

        // Получаем данные
        setupData();

        // Настройка слушателей
        setupListeners();
    }

    private void initViews() {
        textTourName = findViewById(R.id.textTourName);
        textAmount = findViewById(R.id.textAmount);
        radioPaymentMethods = findViewById(R.id.radioPaymentMethods);
        buttonConfirm = findViewById(R.id.buttonConfirmPayment);
        buttonCancel = findViewById(R.id.buttonCancelPayment);
    }

    private void setupData() {
        // Получаем данные из Intent
        Long bookingId = getIntent().getLongExtra("booking_id", -1);
        String tourTitle = getIntent().getStringExtra("tour_title");
        Double tourPrice = getIntent().getDoubleExtra("tour_price", 0.0);

        // Создаем объекты
        booking = new Booking();
        booking.setId(bookingId);

        tour = new Tour();
        tour.setTitle(tourTitle != null ? tourTitle : "Неизвестный тур");
        tour.setPrice(tourPrice);

        // Устанавливаем данные в UI
        textTourName.setText(tour.getTitle());
        textAmount.setText(String.format(Locale.getDefault(), "%.0f ₽", tour.getPrice()));
    }

    private void setupListeners() {
        buttonConfirm.setOnClickListener(v -> processPayment());
        buttonCancel.setOnClickListener(v -> finish());
    }

    // 🔥 МЕТОД ДЛЯ ПОКАЗА ДИАЛОГА ЗАГРУЗКИ
    private void showProgressDialog(String message) {
        hideProgressDialog(); // Сначала скрываем старый
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage(message);
        progressDialog.setCancelable(false);
        progressDialog.show();
    }

    private void hideProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    // 🔥 МЕТОД ДЛЯ ЛОКАЛЬНОГО ЗАВЕРШЕНИЯ ОПЛАТЫ
    private void completePaymentLocally(String transactionId, String paymentMethod, String paymentDate) {
        // Сохраняем в SharedPreferences
        SharedPreferences prefs = getSharedPreferences("payments", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        String paymentKey = "booking_" + booking.getId();
        editor.putString(paymentKey + "_status", "оплачено");
        editor.putString(paymentKey + "_method", paymentMethod);
        editor.putString(paymentKey + "_date", paymentDate);
        editor.putString(paymentKey + "_transaction", transactionId);
        editor.apply();

        Log.d("PAYMENT_DEBUG", "✅ Оплата сохранена локально: " + paymentKey);

        // Обновляем объект
        booking.setPaymentStatus("оплачено");
        booking.setPaymentMethod(paymentMethod);
        booking.setPaymentDate(paymentDate);
        booking.setTransactionId(transactionId);
        booking.setStatus("подтверждено");

        // Показываем экран успеха
        showSuccessScreen(transactionId, paymentDate, paymentMethod);
    }

    // 🔥 ОСНОВНОЙ МЕТОД ОПЛАТЫ
    private void processPayment() {
        String paymentMethod = getSelectedPaymentMethod();

        if (paymentMethod == null || paymentMethod.isEmpty()) {
            Toast.makeText(this, "Выберите способ оплаты", Toast.LENGTH_SHORT).show();
            return;
        }

        showProgressDialog("Обработка оплаты...");

        // Логируем
        Log.d("PAYMENT_DEBUG", "Начинаем симуляцию оплаты...");
        Log.d("PAYMENT_DEBUG", "Booking ID: " + booking.getId());
        Log.d("PAYMENT_DEBUG", "Tour: " + tour.getTitle());
        Log.d("PAYMENT_DEBUG", "Amount: " + tour.getPrice() + " ₽");
        Log.d("PAYMENT_DEBUG", "Method: " + paymentMethod);

        // 🔥 СИМУЛЯЦИЯ ОПЛАТЫ (2 секунды)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            hideProgressDialog();

            // Генерируем данные
            String transactionId = "TRX-" + System.currentTimeMillis();
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
            String paymentDate = dateFormat.format(new Date());

            // 🔥 ВАРИАНТ 1: Пробуем обновить на сервере
            if (apiService != null && booking.getId() != null) {
                try {
                    // Пробуем обновить статус бронирования
                    apiService.updateBookingStatus(booking.getId(), "подтверждено").enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                Log.d("PAYMENT_DEBUG", "✅ Статус бронирования обновлен на сервере");
                            } else {
                                Log.e("PAYMENT_DEBUG", "❌ Ошибка сервера при обновлении статуса: " + response.code());
                            }
                            // В любом случае завершаем локально
                            completePaymentLocally(transactionId, paymentMethod, paymentDate);
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Log.e("PAYMENT_DEBUG", "❌ Сетевая ошибка: " + t.getMessage());
                            completePaymentLocally(transactionId, paymentMethod, paymentDate);
                        }
                    });
                } catch (Exception e) {
                    Log.e("PAYMENT_DEBUG", "❌ Ошибка API: " + e.getMessage());
                    completePaymentLocally(transactionId, paymentMethod, paymentDate);
                }
            } else {
                // 🔥 ВАРИАНТ 2: Только локальное сохранение
                completePaymentLocally(transactionId, paymentMethod, paymentDate);
            }
        }, 2000);
    }

    // 🔥 ПОЛУЧЕНИЕ ВЫБРАННОГО СПОСОБА ОПЛАТЫ
    private String getSelectedPaymentMethod() {
        int selectedId = radioPaymentMethods.getCheckedRadioButtonId();

        if (selectedId == -1) {
            return null;
        }

        RadioButton radioButton = findViewById(selectedId);
        return radioButton.getText().toString();
    }

    // 🔥 ЭКРАН УСПЕШНОЙ ОПЛАТЫ
    private void showSuccessScreen(String transactionId, String paymentDate, String paymentMethod) {
        // 🔥 ЛОГИРУЕМ ПЕРЕДАВАЕМЫЕ ДАННЫЕ
        Log.d("PAYMENT_TO_SUCCESS", "=== ПЕРЕДАЧА В SUCCESS ACTIVITY ===");
        Log.d("PAYMENT_TO_SUCCESS", "Tour: " + tour.getTitle());
        Log.d("PAYMENT_TO_SUCCESS", "Amount: " + tour.getPrice());
        Log.d("PAYMENT_TO_SUCCESS", "Transaction: " + transactionId);
        Log.d("PAYMENT_TO_SUCCESS", "Date: " + paymentDate);
        Log.d("PAYMENT_TO_SUCCESS", "Method: " + paymentMethod);
        Log.d("PAYMENT_TO_SUCCESS", "Booking ID: " + booking.getId());

        Intent successIntent = new Intent(this, PaymentSuccessActivity.class);

        // 🔥 ПЕРЕДАЕМ ВСЕ ДАННЫЕ
        successIntent.putExtra("tour_title", tour.getTitle());
        successIntent.putExtra("amount", tour.getPrice());
        successIntent.putExtra("transaction_id", transactionId);
        successIntent.putExtra("payment_date", paymentDate);
        successIntent.putExtra("payment_method", paymentMethod);
        successIntent.putExtra("booking_id", booking.getId());

        startActivity(successIntent);
        finish();
    }

    // 🔥 СОЗДАНИЕ ApiService С АВТОРИЗАЦИЕЙ
    private ApiService createApiServiceWithAuth() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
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