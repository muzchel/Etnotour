package com.example.Etnotour.UI.admin;

import android.os.Bundle;
import android.util.Log;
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

import com.example.Etnotour.Adapter.AdminBookingAdapter;
import com.example.Etnotour.R;
import com.example.Etnotour.model.Booking;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminBookingsFragment extends Fragment implements AdminBookingAdapter.OnBookingActionListener {

    private RecyclerView recyclerView;
    private AdminBookingAdapter adapter;
    private ProgressBar progressBar;
    private List<Booking> bookingsList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_bookings, container, false);

        recyclerView = view.findViewById(R.id.recyclerAdminBookings);
        progressBar = view.findViewById(R.id.progressBarBookings);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        loadBookings();

        return view;
    }

    private void loadBookings() {
        progressBar.setVisibility(View.VISIBLE);

        ApiService api = RetrofitClient.getClient(getContext()).create(ApiService.class);
        api.getAllBookings().enqueue(new Callback<List<Booking>>() {
            @Override
            public void onResponse(Call<List<Booking>> call, Response<List<Booking>> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    bookingsList = response.body();

                    // 🔥 Отладка: что пришло с сервера
                    Log.d("BOOKINGS_DEBUG", "Получено бронирований: " + bookingsList.size());
                    for (Booking booking : bookingsList) {
                        Log.d("BOOKINGS_DEBUG", booking.toString());
                    }

                    setupAdapter();
                } else {
                    Toast.makeText(getContext(),
                            "Ошибка загрузки: " + response.code(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Booking>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(getContext(),
                        "Ошибка сети: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupAdapter() {
        adapter = new AdminBookingAdapter(bookingsList, this);
        recyclerView.setAdapter(adapter);
    }

    // 🔥 Реализация слушателя действий
    @Override
    public void onDeleteBooking(Long bookingId, int position) {
        // Показать диалог подтверждения
        new android.app.AlertDialog.Builder(getContext())
                .setTitle("Удаление бронирования")
                .setMessage("Вы уверены, что хотите удалить это бронирование?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    deleteBookingFromServer(bookingId, position);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    @Override
    public void onUpdateStatus(Long bookingId, String newStatus, int position) {
        updateBookingStatusOnServer(bookingId, newStatus, position);
    }

    private void deleteBookingFromServer(Long bookingId, int position) {
        ApiService api = RetrofitClient.getClient(getContext()).create(ApiService.class);
        api.deleteBooking(bookingId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    // 🔥 Безопасное удаление из адаптера
                    if (adapter != null) {
                        adapter.removeBooking(position);
                    }
                    Toast.makeText(getContext(), "Бронирование удалено", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(),
                            "Ошибка удаления: " + response.code(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getContext(),
                        "Ошибка сети: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateBookingStatusOnServer(Long bookingId, String newStatus, int position) {
        ApiService api = RetrofitClient.getClient(getContext()).create(ApiService.class);
        api.updateBookingStatus(bookingId, newStatus).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    // 🔥 Безопасное обновление статуса в адаптере
                    if (adapter != null) {
                        adapter.updateBookingStatus(position, newStatus);
                    }
                    Toast.makeText(getContext(), "Статус обновлен", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(),
                            "Ошибка обновления: " + response.code(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getContext(),
                        "Ошибка сети: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}