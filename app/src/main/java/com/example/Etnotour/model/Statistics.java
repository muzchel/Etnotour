package com.example.Etnotour.model;

public class Statistics {
    private int totalUsers;
    private int activeUsers;
    private int totalTours;
    private int activeTours;
    private int totalBookings;
    private int completedBookings;
    private double totalRevenue;
    private double averageRating;
    private int totalReviews;
    private int pendingReviews;

    // Конструкторы
    public Statistics() {}

    public Statistics(int totalUsers, int activeUsers, int totalTours, int activeTours,
                      int totalBookings, int completedBookings, double totalRevenue,
                      double averageRating, int totalReviews, int pendingReviews) {
        this.totalUsers = totalUsers;
        this.activeUsers = activeUsers;
        this.totalTours = totalTours;
        this.activeTours = activeTours;
        this.totalBookings = totalBookings;
        this.completedBookings = completedBookings;
        this.totalRevenue = totalRevenue;
        this.averageRating = averageRating;
        this.totalReviews = totalReviews;
        this.pendingReviews = pendingReviews;
    }

    // Геттеры и сеттеры
    public int getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(int totalUsers) {
        this.totalUsers = totalUsers;
    }

    public int getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(int activeUsers) {
        this.activeUsers = activeUsers;
    }

    public int getTotalTours() {
        return totalTours;
    }

    public void setTotalTours(int totalTours) {
        this.totalTours = totalTours;
    }

    public int getActiveTours() {
        return activeTours;
    }

    public void setActiveTours(int activeTours) {
        this.activeTours = activeTours;
    }

    public int getTotalBookings() {
        return totalBookings;
    }

    public void setTotalBookings(int totalBookings) {
        this.totalBookings = totalBookings;
    }

    public int getCompletedBookings() {
        return completedBookings;
    }

    public void setCompletedBookings(int completedBookings) {
        this.completedBookings = completedBookings;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public int getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(int totalReviews) {
        this.totalReviews = totalReviews;
    }

    public int getPendingReviews() {
        return pendingReviews;
    }

    public void setPendingReviews(int pendingReviews) {
        this.pendingReviews = pendingReviews;
    }
}