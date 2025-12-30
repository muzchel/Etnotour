package com.example.Etnotour.Adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.R;
import com.example.Etnotour.model.Booking;

import java.util.List;

public class UserBookingAdapter extends RecyclerView.Adapter<UserBookingAdapter.ViewHolder> {
    private final List<Booking> bookings;

    public UserBookingAdapter(List<Booking> bookings) {
        this.bookings = bookings;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user_booking, parent, false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Booking booking = bookings.get(position);

        String tourName = booking.getTourTitle() != null
                ? booking.getTourTitle()
                : "Неизвестный тур";

        holder.textTourTitle.setText("🌍 Тур: " + tourName);

        // Также исправьте date (если нужно):
        holder.textDate.setText("📅 Дата: " + (booking.getBookedAt() != null ? booking.getBookedAt() : "—"));

        holder.textStatus.setText("💬 Статус: " + booking.getStatus());

        String status = booking.getStatus().toLowerCase();
        if (status.contains("подтвержден")) {
            holder.textStatus.setTextColor(Color.parseColor("#388E3C")); // зелёный
        } else if (status.contains("ожидает")) {
            holder.textStatus.setTextColor(Color.parseColor("#FBC02D")); // жёлтый
        } else if (status.contains("отмен")) {
            holder.textStatus.setTextColor(Color.parseColor("#D32F2F")); // красный
        } else {
            holder.textStatus.setTextColor(Color.parseColor("#2E7D32")); // тёмно-зелёный
        }
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textTourTitle, textDate, textStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textTourTitle = itemView.findViewById(R.id.textTourTitle);
            textDate = itemView.findViewById(R.id.textBookingDate);
            textStatus = itemView.findViewById(R.id.textBookingStatus);
        }
    }
}
