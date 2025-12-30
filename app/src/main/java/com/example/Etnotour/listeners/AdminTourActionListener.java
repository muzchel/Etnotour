package com.example.Etnotour.listeners;

import com.example.Etnotour.model.Tour;

public interface AdminTourActionListener {
    void onEdit(Tour tour);
    void onDelete(Tour tour);
    // Без onViewParticipants, так как админу не нужны участники
}