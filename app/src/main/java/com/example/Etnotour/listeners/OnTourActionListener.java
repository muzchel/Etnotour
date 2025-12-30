package com.example.Etnotour.listeners;

import com.example.Etnotour.model.Tour;

public interface OnTourActionListener {
    void onEdit(Tour tour);
    void onDelete(Tour tour);
    void onViewParticipants(Tour tour);
}