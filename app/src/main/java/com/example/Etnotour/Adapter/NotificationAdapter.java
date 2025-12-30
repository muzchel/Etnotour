package com.example.Etnotour.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.R;
import com.example.Etnotour.model.AppNotification;
import com.example.Etnotour.model.NotificationType;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private List<AppNotification> notifications;
    private OnItemClickListener onItemClickListener;

    public interface OnItemClickListener {
        void onItemClick(AppNotification notification);
    }

    public NotificationAdapter(List<AppNotification> notifications) {
        this.notifications = notifications;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    public void setNotifications(List<AppNotification> notifications) {
        this.notifications = notifications;
        notifyDataSetChanged();
    }

    public void clearAll() {
        notifications.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AppNotification notification = notifications.get(position);

        // Заполняем данные
        holder.bind(notification);

        // Обработка клика
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(notification);
            }
        });
    }

    @Override
    public int getItemCount() {
        return notifications != null ? notifications.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private CardView cardNotification;
        private ImageView iconType;
        private TextView textTitle;
        private TextView textMessage;
        private TextView textTime;
        private View indicatorUnread;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            cardNotification = itemView.findViewById(R.id.cardNotification);
            iconType = itemView.findViewById(R.id.iconType);
            textTitle = itemView.findViewById(R.id.textTitle);
            textMessage = itemView.findViewById(R.id.textMessage);
            textTime = itemView.findViewById(R.id.textTime);
            indicatorUnread = itemView.findViewById(R.id.indicatorUnread);
        }

        public void bind(AppNotification notification) {
            // Заголовок и сообщение
            textTitle.setText(notification.getTitle());
            textMessage.setText(notification.getMessage());

            // Иконка в зависимости от типа
            setIconForType(notification.getType());

            // Время
            if (notification.getCreatedAt() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
                textTime.setText(sdf.format(notification.getCreatedAt()));
            }

            // Индикатор непрочитанного
            indicatorUnread.setVisibility(notification.isRead() ? View.GONE : View.VISIBLE);

            // Прозрачность для прочитанных
            itemView.setAlpha(notification.isRead() ? 0.7f : 1.0f);
        }

        private void setIconForType(NotificationType type) {
            int iconRes;

            switch (type) {
                case TOUR_REMINDER:
                    iconRes = R.drawable.ic_notification;
                    break;
                case GUIDE_MESSAGE:
                    iconRes = R.drawable.ic_guide;
                    break;
                case NEW_TOUR:
                    iconRes = R.drawable.ic_new;
                    break;
                case SCHEDULE_CHANGE:
                    iconRes = R.drawable.ic_schedule;
                    break;
                case PERSONAL_MESSAGE:
                    iconRes = R.drawable.ic_email;
                    break;
                case BOOKING_CONFIRMED:
                    iconRes = R.drawable.ic_check;
                    break;
                case PAYMENT_SUCCESS:
                    iconRes = R.drawable.ic_payment;
                    break;
                default:
                    iconRes = R.drawable.ic_notification;
                    break;
            }

            iconType.setImageResource(iconRes);
        }
    }
}