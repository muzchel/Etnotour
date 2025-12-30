package com.example.Etnotour.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.R;
import com.example.Etnotour.model.Booking;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminBookingAdapter extends RecyclerView.Adapter<AdminBookingAdapter.BookingViewHolder> {

    private final List<Booking> bookingList;
    private final OnBookingActionListener listener;

    public interface OnBookingActionListener {
        void onDeleteBooking(Long bookingId, int position);
        void onUpdateStatus(Long bookingId, String newStatus, int position);
    }

    public AdminBookingAdapter(List<Booking> bookingList, OnBookingActionListener listener) {
        this.bookingList = bookingList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookingList.get(position);

        // 🔥 Используем tourTitle из модели Booking (добавьте это поле в модель)
        String tourInfo = booking.getTourTitle() != null ?
                booking.getTourTitle() : "Тур ID: " + booking.getTourId();

        // 🔥 Если нужно имя пользователя, но его нет в Booking,
        // можно загрузить отдельно или показать ID
        String userInfo = "Пользователь ID: " + booking.getUserId();

        // 🔥 Если в Booking есть email пользователя (добавьте поле userEmail в модель)
        if (booking.getUserEmail() != null) {
            userInfo = booking.getUserEmail();
        }

        holder.textUser.setText("Пользователь: " + userInfo);
        holder.textTour.setText("Тур: " + tourInfo);
        holder.textDate.setText("Дата: " + booking.getBookedAt());
        holder.textStatus.setText("Статус: " + booking.getStatus());

        // 🔥 Кнопка подтверждения
        holder.btnConfirm.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUpdateStatus(booking.getId(), "подтверждено", position);
            }
        });

        // 🔥 Кнопка удаления
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteBooking(booking.getId(), position);
            }
        });
    }

    // 🔥 Метод для безопасного обновления списка
    public void removeBooking(int position) {
        if (position >= 0 && position < bookingList.size()) {
            bookingList.remove(position);
            notifyItemRemoved(position);
        }
    }

    // 🔥 Метод для обновления статуса в списке
    public void updateBookingStatus(int position, String newStatus) {
        if (position >= 0 && position < bookingList.size()) {
            Booking booking = bookingList.get(position);
            booking.setStatus(newStatus);
            notifyItemChanged(position);
        }
    }

    @Override
    public int getItemCount() {
        return bookingList != null ? bookingList.size() : 0;
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView textUser, textTour, textDate, textStatus;
        Button btnConfirm, btnDelete;

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            textUser = itemView.findViewById(R.id.textBookingUser);
            textTour = itemView.findViewById(R.id.textBookingTour);
            textDate = itemView.findViewById(R.id.textBookingDate);
            textStatus = itemView.findViewById(R.id.textBookingStatus);
            btnConfirm = itemView.findViewById(R.id.btnConfirm);
            btnDelete = itemView.findViewById(R.id.btnDeleteBooking);
        }
    }
}