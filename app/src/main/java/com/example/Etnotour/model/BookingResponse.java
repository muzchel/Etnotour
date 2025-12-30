package com.example.Etnotour.model;

import com.google.gson.annotations.SerializedName;

public class BookingResponse {
    @SerializedName("id")
    private Long id;

    @SerializedName("bookedAt")
    private String bookedAt;

    @SerializedName("status")
    private String status;

    @SerializedName("note")
    private String note;

    @SerializedName("tourId")
    private Long tourId;

    @SerializedName("userId")
    private Long userId;

    @SerializedName("tourTitle")
    private String tourTitle;

    // 🔥 ДОБАВЬТЕ ЭТИ ПОЛЯ
    @SerializedName("userName")
    private String userName;

    @SerializedName("userEmail")
    private String userEmail;

    @SerializedName("userPhone")
    private String userPhone;

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBookedAt() { return bookedAt; }
    public void setBookedAt(String bookedAt) { this.bookedAt = bookedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public Long getTourId() { return tourId; }
    public void setTourId(Long tourId) { this.tourId = tourId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getTourTitle() { return tourTitle; }
    public void setTourTitle(String tourTitle) { this.tourTitle = tourTitle; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getUserPhone() { return userPhone; }
    public void setUserPhone(String userPhone) { this.userPhone = userPhone; }
}