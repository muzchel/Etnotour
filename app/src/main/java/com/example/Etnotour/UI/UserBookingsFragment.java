package com.example.Etnotour.UI;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.Adapter.UserBookingAdapter;
import com.example.Etnotour.R;
import com.example.Etnotour.Adapter.AdminBookingAdapter;
import com.example.Etnotour.model.Booking;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.network.RetrofitClient;
import com.google.gson.Gson;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserBookingsFragment extends Fragment {

    private RecyclerView recyclerView;
    private UserBookingAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user_bookings, container, false);

        recyclerView = view.findViewById(R.id.recyclerBookings);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        loadUserBookings();

        return view;
    }

    private void loadUserBookings() {
        // ✅ Читаем user_id, который мы сохранили при логине
        SharedPreferences prefs = requireActivity().getSharedPreferences("user_prefs", getContext().MODE_PRIVATE);
        long userId = prefs.getLong("user_id", -1);

        if (userId == -1) {
            Toast.makeText(getContext(), "Ошибка: пользователь не найден (ID отсутствует)", Toast.LENGTH_SHORT).show();
            return;
        }
        Log.d("USER_ID_DEBUG", "user_id = " + userId);
        // ✅ Получаем бронирования конкретного пользователя
        ApiService api = RetrofitClient.getClient().create(ApiService.class);
        api.getBookingsByUser(userId).enqueue(new Callback<List<Booking>>() {
            @Override
            public void onResponse(Call<List<Booking>> call, Response<List<Booking>> response) {
                Log.d("BOOKINGS_DEBUG", "Ответ сервера: " + new Gson().toJson(response.body()));
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    adapter = new UserBookingAdapter(response.body());
                    recyclerView.setAdapter(adapter);
                } else {
                    Toast.makeText(getContext(), "У вас пока нет бронирований", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Booking>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка загрузки: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
