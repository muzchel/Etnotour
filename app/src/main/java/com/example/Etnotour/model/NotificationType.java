package com.example.Etnotour.model;

public enum NotificationType {
    TOUR_REMINDER("tour_reminder", "Напоминание о туре"),
    GUIDE_MESSAGE("guide_message", "Сообщение от гида"),
    NEW_TOUR("new_tour", "Новый тур"),
    SCHEDULE_CHANGE("schedule_change", "Изменение расписания"),
    PERSONAL_MESSAGE("personal_message", "Персональное сообщение"),
    BOOKING_CONFIRMED("booking_confirmed", "Бронирование подтверждено"),
    PAYMENT_SUCCESS("payment_success", "Оплата успешна"),
    TOUR_CANCELLED("tour_cancelled", "Тур отменен"),
    SYSTEM("system", "Системное уведомление");

    private final String code;
    private final String displayName;

    NotificationType(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public String getCode() { return code; }
    public String getDisplayName() { return displayName; }

    public static NotificationType fromCode(String code) {
        for (NotificationType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return SYSTEM;
    }
}