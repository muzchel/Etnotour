package com.example.Etnotour.model;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class AppNotification implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String title;
    private String message;
    private NotificationType type;
    private Date createdAt;
    private boolean isRead;
    private Long relatedTourId;
    private Long senderId;
    private Long receiverId;
    private Map<String, String> metadata = new HashMap<>(); // Дополнительные данные

    // Конструкторы
    public AppNotification() {
        this.createdAt = new Date();
        this.isRead = false;
        this.type = NotificationType.SYSTEM;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public NotificationType getType() { return type; }
    public void setType(NotificationType type) { this.type = type; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public Long getRelatedTourId() { return relatedTourId; }
    public void setRelatedTourId(Long relatedTourId) { this.relatedTourId = relatedTourId; }

    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }

    public Long getReceiverId() { return receiverId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }

    public Map<String, String> getMetadata() { return metadata; }
    public void setMetadata(Map<String, String> metadata) { this.metadata = metadata; }

    // Методы для удобства
    public boolean isTourReminder() {
        return type == NotificationType.TOUR_REMINDER;
    }

    public boolean isGuideMessage() {
        return type == NotificationType.GUIDE_MESSAGE;
    }

    @Override
    public String toString() {
        return "AppNotification{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", type=" + type +
                ", isRead=" + isRead +
                '}';
    }
}