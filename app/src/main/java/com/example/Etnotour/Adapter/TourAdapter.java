package com.example.Etnotour.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.Etnotour.R;
import com.example.Etnotour.UI.TourDetailActivity;
import com.example.Etnotour.model.Tour;

import java.util.List;

public class TourAdapter extends RecyclerView.Adapter<TourAdapter.TourViewHolder> {

    private List<Tour> tourList;
    private final Context context;

    public TourAdapter(List<Tour> tourList, Context context) {
        this.tourList = tourList;
        this.context = context;
    }

    @NonNull
    @Override
    public TourViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tour, parent, false);
        return new TourViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TourViewHolder holder, int position) {
        Tour tour = tourList.get(position);

        holder.textTitle.setText(tour.getDestination());
        holder.textPrice.setText("Цена: " + tour.getPrice() + "₽");
        holder.textDates.setText(tour.getStartDate() + " — " + tour.getEndDate());

        // 🔥 ФОТО из imageUrls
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

        // 🔥 Переход на детали
        holder.buttonMore.setOnClickListener(v -> {
            Intent intent = new Intent(context, TourDetailActivity.class);
            intent.putExtra("tour", tour); // Работает, т.к. Tour implements Serializable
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

    static class TourViewHolder extends RecyclerView.ViewHolder {

        ImageView imageTour;
        TextView textTitle, textPrice, textDates;
        Button buttonMore;

        public TourViewHolder(@NonNull View itemView) {
            super(itemView);
            imageTour = itemView.findViewById(R.id.imageTour);
            textTitle = itemView.findViewById(R.id.textTitle);
            textPrice = itemView.findViewById(R.id.textPrice);
            textDates = itemView.findViewById(R.id.textDates);
            buttonMore = itemView.findViewById(R.id.buttonMore);
        }
    }
}
