package com.example.Etnotour.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.Etnotour.R;
import com.example.Etnotour.model.BookingResponse;
import java.util.List;

public class ParticipantAdapter extends RecyclerView.Adapter<ParticipantAdapter.ViewHolder> {
    private final List<BookingResponse> participants;

    public ParticipantAdapter(List<BookingResponse> participants) {
        this.participants = participants;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_participant, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingResponse participant = participants.get(position);

        // 🔥 УБЕДИТЕСЬ ЧТО ИСПОЛЬЗУЕТЕ ПРАВИЛЬНЫЕ ID ИЗ item_participant.xml
        holder.textParticipantName.setText("👤 " + (participant.getUserName() != null ?
                participant.getUserName() : "Неизвестный пользователь"));

        holder.textParticipantEmail.setText("✉️ " + (participant.getUserEmail() != null ?
                participant.getUserEmail() : "Нет почты"));

        holder.textParticipantPhone.setText("📞 " + (participant.getUserPhone() != null ?
                participant.getUserPhone() : "Нет телефона"));

        holder.textBookingDate.setText("📅 Дата брони: " +
                (participant.getBookedAt() != null ? participant.getBookedAt() : "—"));

        holder.textBookingStatus.setText("💬 Статус: " +
                (participant.getStatus() != null ? participant.getStatus() : "не указан"));

        // 🔥 КНОПКИ ДЛЯ ИЗМЕНЕНИЯ СТАТУСА
        holder.btnConfirm.setOnClickListener(v -> {
            // Здесь можно вызвать метод для подтверждения бронирования
            if (onStatusChangeListener != null) {
                onStatusChangeListener.onConfirmBooking(participant.getId());
            }
        });

        holder.btnCancel.setOnClickListener(v -> {
            // Здесь можно вызвать метод для отмены бронирования
            if (onStatusChangeListener != null) {
                onStatusChangeListener.onCancelBooking(participant.getId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return participants.size();
    }

    // 🔥 ИНТЕРФЕЙС ДЛЯ ОБРАБОТКИ ИЗМЕНЕНИЙ СТАТУСА
    public interface OnStatusChangeListener {
        void onConfirmBooking(Long bookingId);
        void onCancelBooking(Long bookingId);
    }

    private OnStatusChangeListener onStatusChangeListener;

    public void setOnStatusChangeListener(OnStatusChangeListener listener) {
        this.onStatusChangeListener = listener;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textParticipantName, textParticipantEmail, textParticipantPhone,
                textBookingDate, textBookingStatus;
        Button btnConfirm, btnCancel;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            // 🔥 УБЕДИТЕСЬ ЧТО ID СОВПАДАЮТ С item_participant.xml
            textParticipantName = itemView.findViewById(R.id.textParticipantName);
            textParticipantEmail = itemView.findViewById(R.id.textParticipantEmail);
            textParticipantPhone = itemView.findViewById(R.id.textParticipantPhone);
            textBookingDate = itemView.findViewById(R.id.textBookingDate);
            textBookingStatus = itemView.findViewById(R.id.textBookingStatus);
            btnConfirm = itemView.findViewById(R.id.btnConfirm);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}