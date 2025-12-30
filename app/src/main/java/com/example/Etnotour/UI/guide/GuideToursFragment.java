package com.example.Etnotour.UI.guide;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.R;
import com.example.Etnotour.Adapter.GuideTourAdapter;
import com.example.Etnotour.listeners.OnTourActionListener;
import com.example.Etnotour.listeners.OnTourDeleteListener;
import com.example.Etnotour.listeners.OnTourEditListener;
import com.example.Etnotour.listeners.OnTourParticipantsListener;
import com.example.Etnotour.model.Tour;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class GuideToursFragment extends Fragment {

    private RecyclerView recyclerView;
    private GuideTourAdapter tourAdapter;
    private List<Tour> tourList = new ArrayList<>();
    private TextView textNoTours;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_guide_tours, container, false);

        recyclerView = view.findViewById(R.id.recycler_view);
        textNoTours = view.findViewById(R.id.textNoTours);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Три отдельных слушателя
        // 🔥 Создаем ОДИН слушатель
        OnTourActionListener actionListener = new OnTourActionListener() {
            @Override
            public void onEdit(Tour tour) {
                Intent editIntent = new Intent(getContext(), EditTourActivity.class);
                editIntent.putExtra("tour_to_edit", tour);
                startActivity(editIntent);
            }

            @Override
            public void onDelete(Tour tour) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Удаление тура")
                        .setMessage("Вы уверены, что хотите удалить тур \"" + tour.getTitle() + "\"?")
                        .setPositiveButton("Удалить", (dialog, which) -> deleteTour(tour.getId()))
                        .setNegativeButton("Отмена", null)
                        .show();
            }

            @Override
            public void onViewParticipants(Tour tour) {
                Intent participantsIntent = new Intent(getContext(), TourParticipantsActivity.class);
                participantsIntent.putExtra("tour", tour);
                startActivity(participantsIntent);
            }
        };

// 🔥 Передаем ОДИН слушатель
        tourAdapter = new GuideTourAdapter(tourList, requireContext(), true, actionListener);
        recyclerView.setAdapter(tourAdapter);
        // Загружаем туры гида через API /my-tours
        loadMyTours();

        return view;
    }

    // 🔥 НОВЫЙ МЕТОД: Загружаем туры через /api/tours/my-tours
    private void loadMyTours() {
        // Создаем ApiService с авторизацией (как в CreateTourFragment)
        ApiService apiService = createApiServiceWithAuth();

        apiService.getMyTours().enqueue(new Callback<List<Tour>>() {
            @Override
            public void onResponse(Call<List<Tour>> call, Response<List<Tour>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    tourList.clear();
                    tourList.addAll(response.body());
                    tourAdapter.updateList(tourList);

                    if (tourList.isEmpty()) {
                        textNoTours.setVisibility(View.VISIBLE);
                        textNoTours.setText("У вас пока нет созданных туров");
                    } else {
                        textNoTours.setVisibility(View.GONE);
                    }
                } else {
                    Toast.makeText(getContext(), "Ошибка: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Tour>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 🔥 МЕТОД ДЛЯ СОЗДАНИЯ API SERVICE С АВТОРИЗАЦИЕЙ
    private ApiService createApiServiceWithAuth() {
        SharedPreferences prefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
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

    // 🔥 МЕТОД ДЛЯ УДАЛЕНИЯ ТУРА
    private void deleteTour(Long tourId) {
        ApiService apiService = createApiServiceWithAuth();

        apiService.deleteTour(tourId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Тур удален", Toast.LENGTH_SHORT).show();
                    loadMyTours(); // Обновляем список
                } else {
                    Toast.makeText(getContext(), "Ошибка удаления: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}