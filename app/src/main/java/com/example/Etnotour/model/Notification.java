// Notification.java
package com.example.Etnotour.model;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

public class Notification implements Serializable {
    private Long id;
    private User sender; // null для системных
    private User receiver;
    private String title;
    private String message;
    private String type; // "system", "guide", "reminder", "tour_update", "personal"
    private Date createdAt;
    private boolean read;
    private Long relatedTourId; // ID связанного тура
    private Map<String, String> metadata; // Дополнительные данные

    // Конструкторы
    public Notification() {
        this.createdAt = new Date();
        this.read = false;
    }

    public Notification(String title, String message, String type) {
        this();
        this.title = title;
        this.message = message;
        this.type = type;
    }

    // 🔥 ФАБРИЧНЫЕ МЕТОДЫ ДЛЯ СОЗДАНИЯ УВЕДОМЛЕНИЙ
    public static Notification createGuideMessage(User guide, String message, Long tourId) {
        Notification notification = new Notification();
        notification.setSender(guide);
        notification.setTitle("Сообщение от гида " + (guide != null ? guide.getUsername() : ""));
        notification.setMessage(message);
        notification.setType("guide_message");
        notification.setRelatedTourId(tourId);
        return notification;
    }

    public static Notification createTourReminder(Tour tour, int daysBefore) {
        Notification notification = new Notification();
        notification.setTitle("Напоминание о туре");
        notification.setMessage("Через " + daysBefore + " дней начинается тур: " + tour.getTitle());
        notification.setType("tour_reminder");
        notification.setRelatedTourId(tour.getId());
        return notification;
    }

    public static Notification createSystemNotification(String title, String message) {
        Notification notification = new Notification();
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType("system");
        return notification;
    }

    public static Notification createBookingConfirmation(Tour tour) {
        Notification notification = new Notification();
        notification.setTitle("Бронирование подтверждено");
        notification.setMessage("Вы успешно забронировали тур: " + tour.getTitle());
        notification.setType("booking_confirmed");
        notification.setRelatedTourId(tour.getId());
        return notification;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getSender() { return sender; }
    public void setSender(User sender) { this.sender = sender; }

    public User getReceiver() { return receiver; }
    public void setReceiver(User receiver) { this.receiver = receiver; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public Long getRelatedTourId() { return relatedTourId; }
    public void setRelatedTourId(Long relatedTourId) { this.relatedTourId = relatedTourId; }

    public Map<String, String> getMetadata() { return metadata; }
    public void setMetadata(Map<String, String> metadata) { this.metadata = metadata; }

    // Вспомогательные методы
    public boolean isGuideMessage() {
        return "guide_message".equals(type);
    }

    public boolean isTourReminder() {
        return "tour_reminder".equals(type);
    }

    public boolean isSystemNotification() {
        return "system".equals(type);
    }

    public String getSenderName() {
        return sender != null ? sender.getUsername() : "Система";
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", type='" + type + '\'' +
                ", read=" + read +
                '}';
    }
}