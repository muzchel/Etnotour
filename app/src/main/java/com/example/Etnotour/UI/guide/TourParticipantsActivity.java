package com.example.Etnotour.UI.guide;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.Adapter.ParticipantAdapter;
import com.example.Etnotour.R;
import com.example.Etnotour.model.BookingResponse;
import com.example.Etnotour.model.Tour;
import com.example.Etnotour.network.ApiService;

import java.util.ArrayList;
import java.util.List;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class TourParticipantsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView textTitle, textNoParticipants;
    private Button btnSendNotification, btnExport;
    private ParticipantAdapter participantAdapter;
    private List<BookingResponse> participants = new ArrayList<>();
    private Tour tour;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tour_participants);

        textTitle = findViewById(R.id.textTitle);
        textNoParticipants = findViewById(R.id.textNoParticipants);
        btnSendNotification = findViewById(R.id.btnSendNotification);
        btnExport = findViewById(R.id.btnExport);
        recyclerView = findViewById(R.id.recycler_view);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 🔥 ИНИЦИАЛИЗИРУЕМ АДАПТЕР
        participantAdapter = new ParticipantAdapter(participants);

        // 🔥 ДОБАВЛЯЕМ ОБРАБОТЧИК ИЗМЕНЕНИЯ СТАТУСА
        participantAdapter.setOnStatusChangeListener(new ParticipantAdapter.OnStatusChangeListener() {
            @Override
            public void onConfirmBooking(Long bookingId) {
                updateBookingStatus(bookingId, "подтверждено");
            }

            @Override
            public void onCancelBooking(Long bookingId) {
                updateBookingStatus(bookingId, "отменено");
            }
        });

        recyclerView.setAdapter(participantAdapter);

        tour = (Tour) getIntent().getSerializableExtra("tour");
        if (tour != null) {
            textTitle.setText("Участники тура: " + tour.getTitle());
            loadParticipants(tour.getId());
        }

        btnSendNotification.setOnClickListener(v -> sendNotification());
        btnExport.setOnClickListener(v -> exportToCSV());
    }

    // 🔥 ЗАГРУЖАЕМ УЧАСТНИКОВ ИЗ BookingResponse
    private void loadParticipants(Long tourId) {
        ApiService apiService = createApiServiceWithAuth();

        Call<List<BookingResponse>> call = apiService.getTourParticipants(tourId);

        call.enqueue(new Callback<List<BookingResponse>>() {
            @Override
            public void onResponse(Call<List<BookingResponse>> call, Response<List<BookingResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    participants.clear();
                    participants.addAll(response.body());

                    // 🔥 ЛОГИРУЕМ ДЛЯ ПРОВЕРКИ
                    Log.d("PARTICIPANTS_DEBUG", "Получено участников: " + participants.size());
                    for (BookingResponse participant : participants) {
                        Log.d("PARTICIPANTS_DEBUG",
                                "Участник ID: " + participant.getId() +
                                        ", Имя: " + participant.getUserName() +
                                        ", Email: " + participant.getUserEmail() +
                                        ", Телефон: " + participant.getUserPhone() +
                                        ", Статус: " + participant.getStatus());
                    }

                    updateUI();
                } else {
                    String error = "Ошибка загрузки: " + response.code();
                    if (response.errorBody() != null) {
                        try {
                            error += " - " + response.errorBody().string();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(TourParticipantsActivity.this, error, Toast.LENGTH_LONG).show();
                    Log.e("PARTICIPANTS_DEBUG", error);
                }
            }

            @Override
            public void onFailure(Call<List<BookingResponse>> call, Throwable t) {
                String error = "Ошибка сети: " + t.getMessage();
                Toast.makeText(TourParticipantsActivity.this, error, Toast.LENGTH_SHORT).show();
                Log.e("PARTICIPANTS_DEBUG", error);
            }
        });
    }

    // 🔥 ОБНОВЛЕНИЕ СТАТУСА БРОНИРОВАНИЯ
    private void updateBookingStatus(Long bookingId, String newStatus) {
        ApiService apiService = createApiServiceWithAuth();

        Call<Void> call = apiService.updateBookingStatus(bookingId, newStatus);

        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(TourParticipantsActivity.this,
                            "Статус изменен на: " + newStatus, Toast.LENGTH_SHORT).show();
                    loadParticipants(tour.getId()); // Обновляем список
                } else {
                    Toast.makeText(TourParticipantsActivity.this,
                            "Ошибка: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(TourParticipantsActivity.this,
                        "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendNotification() {
        Toast.makeText(this, "Уведомления отправлены", Toast.LENGTH_SHORT).show();
    }

    private void exportToCSV() {
        Toast.makeText(this, "Экспортировано " + participants.size() + " записей", Toast.LENGTH_SHORT).show();
    }

    private void updateUI() {
        if (participants.isEmpty()) {
            textNoParticipants.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            btnSendNotification.setEnabled(false);
            btnExport.setEnabled(false);
        } else {
            textNoParticipants.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            btnSendNotification.setEnabled(true);
            btnExport.setEnabled(true);
            participantAdapter.notifyDataSetChanged();
        }
    }

    // 🔥 МЕТОД ДЛЯ СОЗДАНИЯ API SERVICE С АВТОРИЗАЦИЕЙ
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