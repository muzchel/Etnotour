package com.example.Etnotour.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.Etnotour.R;
import com.example.Etnotour.UI.TourDetailActivity;
import com.example.Etnotour.UI.guide.TourParticipantsActivity;
import com.example.Etnotour.listeners.OnTourActionListener;
import com.example.Etnotour.model.Tour;

import java.util.List;

public class GuideTourAdapter extends RecyclerView.Adapter<GuideTourAdapter.GuideTourViewHolder> {

    private List<Tour> tourList;
    private final Context context;
    private boolean isGuideMode = false;
    private OnTourActionListener actionListener; // ✅ ОДИН слушатель

    // Конструктор без режима гида
    public GuideTourAdapter(List<Tour> tourList, Context context) {
        this.tourList = tourList;
        this.context = context;
    }

    // 🔥 КОНСТРУКТОР С ОДНИМ СЛУШАТЕЛЕМ
    public GuideTourAdapter(List<Tour> tourList, Context context, boolean isGuideMode,
                            OnTourActionListener actionListener) {
        this.tourList = tourList;
        this.context = context;
        this.isGuideMode = isGuideMode;
        this.actionListener = actionListener;
    }

    @NonNull
    @Override
    public GuideTourViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tour, parent, false);
        return new GuideTourViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GuideTourViewHolder holder, int position) {
        Tour tour = tourList.get(position);

        holder.textTitle.setText(tour.getDestination());
        holder.textPrice.setText("Цена: " + tour.getPrice() + "₽");
        holder.textDates.setText(tour.getStartDate() + " — " + tour.getEndDate());

        // Загрузка изображения
        List<String> photos = tour.getImageUrls();
        if (photos != null && !photos.isEmpty()) {
            String url = photos.get(0);
            if (!url.startsWith("http")) {
                url = "https://moodily-trusted-katydid.cloudpub.ru/" + url;
            }
            Glide.with(context)
                    .load(url)
                    .placeholder(R.drawable.ic_mountain)
                    .into(holder.imageTour);
        } else {
            holder.imageTour.setImageResource(R.drawable.ic_mountain);
        }

        // Настройка в зависимости от режима
        if (isGuideMode) {
            setupGuideMode(holder, tour);
        } else {
            setupUserMode(holder, tour);
        }
    }

    private void setupUserMode(GuideTourViewHolder holder, Tour tour) {
        holder.buttonMore.setText("Подробнее");
        holder.guideButtonsLayout.setVisibility(View.GONE);

        holder.buttonMore.setOnClickListener(v -> {
            Intent intent = new Intent(context, TourDetailActivity.class);
            intent.putExtra("tour", tour);
            context.startActivity(intent);
        });
    }

    private void setupGuideMode(GuideTourViewHolder holder, Tour tour) {
        holder.buttonMore.setText("Управлять");
        holder.guideButtonsLayout.setVisibility(View.VISIBLE);

        // 🔥 ВСЕ КНОПКИ ИСПОЛЬЗУЮТ ОДИН И ТОТ ЖЕ actionListener
        holder.buttonParticipants.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onViewParticipants(tour);
            }
        });

        holder.buttonEdit.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onEdit(tour);
            }
        });

        holder.buttonDelete.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onDelete(tour);
            }
        });

        // Основная кнопка "Управлять"
        holder.buttonMore.setOnClickListener(v -> {
            Intent intent = new Intent(context, TourDetailActivity.class);
            intent.putExtra("tour", tour);
            intent.putExtra("is_guide_mode", true);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return tourList != null ? tourList.size() : 0;
    }

    public void updateList(List<Tour> newList) {
        this.tourList = newList;
        notifyDataSetChanged();
    }

    static class GuideTourViewHolder extends RecyclerView.ViewHolder {
        ImageView imageTour;
        TextView textTitle, textPrice, textDates;
        Button buttonMore;
        LinearLayout guideButtonsLayout;
        Button buttonParticipants, buttonEdit, buttonDelete;

        public GuideTourViewHolder(@NonNull View itemView) {
            super(itemView);
            imageTour = itemView.findViewById(R.id.imageTour);
            textTitle = itemView.findViewById(R.id.textTitle);
            textPrice = itemView.findViewById(R.id.textPrice);
            textDates = itemView.findViewById(R.id.textDates);
            buttonMore = itemView.findViewById(R.id.buttonMore);

            guideButtonsLayout = itemView.findViewById(R.id.guideButtonsLayout);
            buttonParticipants = itemView.findViewById(R.id.buttonParticipants);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}