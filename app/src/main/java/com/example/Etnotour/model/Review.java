package com.example.Etnotour.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Review implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("id")
    private Long id;
    private boolean visible;
    @SerializedName("tourId")
    private Long tourId;   // только ID тура, без вложенного объекта Tour

    @SerializedName("userId")
    private Long userId;

    @SerializedName("username")
    private String username;

    @SerializedName("userAvatar")
    private String userAvatar;

    @SerializedName("rating")
    private int rating;

    @SerializedName("comment")
    private String comment;

    @SerializedName("isVerified")
    private boolean isVerified;

    @SerializedName("guideReply")
    private String guideReply;

    @SerializedName("guideReplyDate")
    private String guideReplyDate; // строка вместо Date

    @SerializedName("createdAt")
    private String createdAt; // строка вместо Date

    @SerializedName("photos")
    private List<String> photos;

    // 🔥 ВАЖНО: Если сервер присылает полный объект Tour, нужно игнорировать его
    @SerializedName("tour")
    private transient Tour tour; // Используем transient

    // Конструктор
    public Review() {
        this.isVerified = false;
    }

    // Геттеры
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTourId() {
        return tourId;
    }

    public void setTourId(Long tourId) {
        this.tourId = tourId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserAvatar() {
        return userAvatar;
    }

    public void setUserAvatar(String userAvatar) {
        this.userAvatar = userAvatar;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        if (rating < 1) rating = 1;
        if (rating > 5) rating = 5;
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean verified) {
        isVerified = verified;
    }

    public String getGuideReply() {
        return guideReply;
    }

    public void setGuideReply(String guideReply) {
        this.guideReply = guideReply;
    }

    public String getGuideReplyDate() {
        return guideReplyDate;
    }

    public void setGuideReplyDate(String guideReplyDate) {
        this.guideReplyDate = guideReplyDate;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public List<String> getPhotos() {
        return photos != null ? photos : new ArrayList<>();
    }

    public void setPhotos(List<String> photos) {
        this.photos = photos;
    }

    public Tour getTour() {
        return tour;
    }

    public void setTour(Tour tour) {
        this.tour = tour;
    }

    // Вспомогательные методы
    public boolean hasGuideReply() {
        return guideReply != null && !guideReply.isEmpty();
    }

    public boolean hasPhotos() {
        return photos != null && !photos.isEmpty();
    }

    @Override
    public String toString() {
        return "Review{" +
                "id=" + id +
                ", tourId=" + tourId +
                ", rating=" + rating +
                ", username='" + username + '\'' +
                ", comment='" + comment + '\'' +
                '}';
    }
    public boolean isVisible() {
        return visible;
    }

    public boolean getVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }
}