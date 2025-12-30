package com.example.Etnotour.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.R;
import com.example.Etnotour.listeners.AdminTourActionListener;
import com.example.Etnotour.listeners.OnTourActionListener;
import com.example.Etnotour.model.Tour;

import java.util.List;

public class AdminTourAdapter extends RecyclerView.Adapter<AdminTourAdapter.TourViewHolder> {

    private final Context context;
    private final List<Tour> tours;
    private AdminTourActionListener listener;

    public AdminTourAdapter(Context context, List<Tour> tours,
                            AdminTourActionListener listener) { // ✅ Измените тип параметра
        this.context = context;
        this.tours = tours;
        this.listener = listener;
    }
    public List<Tour> getTours() {
        return tours;
    }
    @NonNull
    @Override
    public TourViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_tour, parent, false);
        return new TourViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TourViewHolder holder, int position) {
        Tour tour = tours.get(position);

        holder.textTitle.setText(tour.getTitle());
        holder.textDestination.setText(tour.getDestination());
        holder.textPrice.setText(tour.getPrice() + " ₽");

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(tour));

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Удалить тур")
                    .setMessage("Удалить \"" + tour.getTitle() + "\"?")
                    .setPositiveButton("Да", (dialog, which) -> listener.onDelete(tour))
                    .setNegativeButton("Отмена", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return tours.size();
    }

    public static class TourViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle, textDestination, textPrice;
        ImageButton btnEdit, btnDelete;

        public TourViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textTitle);
            textDestination = itemView.findViewById(R.id.textDestination);
            textPrice = itemView.findViewById(R.id.textPrice);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
