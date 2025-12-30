package com.example.Etnotour.Adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.Etnotour.R;

import java.util.List;

public class PhotoPagerAdapter extends RecyclerView.Adapter<PhotoPagerAdapter.ViewHolder> {

    private final Context context;
    private final List<Object> images; // Может содержать String (URL) или Integer (resource id)

    public PhotoPagerAdapter(Context context, List<Object> images) {
        this.context = context;
        this.images = images;
    }
    public void updatePhotos(List<Object> newImages) {
        this.images.clear();
        this.images.addAll(newImages);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // 🔥 Используйте правильный layout
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tour_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Object image = images.get(position);

        if (image instanceof String) {
            // Это URL строкa
            String imageUrl = (String) image;
            Log.d("PHOTO_ADAPTER", "Loading URL: " + imageUrl);

            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_mountain)
                    .error(R.drawable.ic_mountain)
                    .into(holder.imageView);

        } else if (image instanceof Integer) {
            // Это ресурс (R.drawable.ic_mountain)
            int resourceId = (Integer) image;
            Log.d("PHOTO_ADAPTER", "Loading resource: " + resourceId);

            holder.imageView.setImageResource(resourceId);
        }
    }

    @Override
    public int getItemCount() {
        return images != null ? images.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
        }
    }
}