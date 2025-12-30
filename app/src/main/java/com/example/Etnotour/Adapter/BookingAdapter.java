package com.example.Etnotour.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.R;
import com.example.Etnotour.model.Booking;

import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private final List<Booking> bookingList;

    public BookingAdapter(List<Booking> bookingList) {
        this.bookingList = bookingList;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookingList.get(position);

        if (booking != null) {
            // 🔥 ИСПРАВЛЕНО: используем правильные ID из item_booking.xml
            // Имя пользователя
            String userName = booking.getUserName() != null ?
                    booking.getUserName() : "Пользователь #" + booking.getUserId();
            holder.textName.setText("Имя: " + userName);

            // Email пользователя
            String userEmail = booking.getUserEmail() != null ?
                    booking.getUserEmail() : "Не указан";
            holder.textEmail.setText("Email: " + userEmail);

            // 🔥 Телефон - если нет в модели, можно скрыть или оставить пустым
            // holder.textPhone.setText("Телефон: " + (booking.getPhone() != null ? booking.getPhone() : "Не указан"));

            // 🔥 Тур - нужно добавить TextView с ID textTour в item_booking.xml или убрать эту строку
            // String tourTitle = booking.getTourTitle() != null ?
            //         booking.getTourTitle() : "Тур #" + booking.getTourId();
            // holder.textTour.setText("Тур: " + tourTitle);

            // Дата бронирования
            if (booking.getBookedAt() != null) {
                holder.textDate.setText("Забронировано: " + booking.getBookedAt());
            }

            // Статус
            if (booking.getStatus() != null) {
                holder.textStatus.setText("Статус: " + booking.getStatus());
            }

            // 🔥 Уберите или добавьте textPaymentStatus в layout
            // if (booking.getPaymentStatus() != null) {
            //     holder.textPaymentStatus.setText("Оплата: " + booking.getPaymentStatus());
            // }

            // 🔥 Кнопка изменения статуса - если нужна
            holder.btnChangeStatus.setOnClickListener(v -> {
                // Действие при нажатии
            });
        }
    }

    @Override
    public int getItemCount() {
        return bookingList != null ? bookingList.size() : 0;
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        // 🔥 ИСПРАВЛЕНО: используем правильные ID из item_booking.xml
        TextView textName, textEmail, textPhone, textDate, textStatus;
        Button btnChangeStatus;
        // TextView textTour, textPaymentStatus; // если добавлены в layout

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            // 🔥 ИСПРАВЛЕНО: правильные findViewById
            textName = itemView.findViewById(R.id.textName);
            textEmail = itemView.findViewById(R.id.textEmail);
            textPhone = itemView.findViewById(R.id.textPhone); // есть в layout
            textDate = itemView.findViewById(R.id.textDate);
            textStatus = itemView.findViewById(R.id.textStatus);
            btnChangeStatus = itemView.findViewById(R.id.btnChangeStatus);

            // Если нужно, раскомментируйте и добавьте в layout:
            // textTour = itemView.findViewById(R.id.textTour);
            // textPaymentStatus = itemView.findViewById(R.id.textPaymentStatus);
        }
    }
}