package com.example.Etnotour.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    // 🔥 Поля для связи (только ID)
    @SerializedName("tourId")
    private Long tourId;

    @SerializedName("userId")
    private Long userId;

    // 🔥 Дополнительные поля, которые могут прийти с сервера
    @SerializedName("tourTitle")
    private String tourTitle;

    @SerializedName("userEmail")
    private String userEmail;

    @SerializedName("userName")
    private String userName;

    // Основные поля
    @SerializedName("bookedAt")
    private String bookedAt;

    @SerializedName("status")
    private String status;

    @SerializedName("paymentStatus")
    private String paymentStatus;

    @SerializedName("paymentMethod")
    private String paymentMethod;

    @SerializedName("paymentDate")
    private String paymentDate;

    @SerializedName("transactionId")
    private String transactionId;

    @SerializedName("note")
    private String note;

    // Конструкторы
    public Booking() {}

    public Booking(Long id, Long tourId, Long userId, String tourTitle, String userEmail,
                   String bookedAt, String status) {
        this.id = id;
        this.tourId = tourId;
        this.userId = userId;
        this.tourTitle = tourTitle;
        this.userEmail = userEmail;
        this.bookedAt = bookedAt;
        this.status = status;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTourId() { return tourId; }
    public void setTourId(Long tourId) { this.tourId = tourId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getTourTitle() {
        if (tourTitle != null && !tourTitle.isEmpty()) {
            return tourTitle;
        }
        return "Тур #" + tourId;
    }
    public void setTourTitle(String tourTitle) { this.tourTitle = tourTitle; }

    public String getUserEmail() {
        if (userEmail != null && !userEmail.isEmpty()) {
            return userEmail;
        }
        return "user" + userId + "@example.com";
    }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getUserName() {
        if (userName != null && !userName.isEmpty()) {
            return userName;
        }
        return "Пользователь #" + userId;
    }
    public void setUserName(String userName) { this.userName = userName; }

    public String getBookedAt() { return bookedAt; }
    public void setBookedAt(String bookedAt) { this.bookedAt = bookedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentDate() { return paymentDate; }
    public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    // 🔥 Вспомогательный метод для отладки
    @Override
    public String toString() {
        return "Booking{" +
                "id=" + id +
                ", tourId=" + tourId +
                ", userId=" + userId +
                ", tourTitle='" + tourTitle + '\'' +
                ", userEmail='" + userEmail + '\'' +
                ", bookedAt='" + bookedAt + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}