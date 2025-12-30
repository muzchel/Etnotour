package com.example.Etnotour.services;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.Etnotour.model.AppNotification;
import com.example.Etnotour.model.NotificationType;
import com.example.Etnotour.model.Tour;
import com.example.Etnotour.notifications.TourNotificationManager;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class NotificationService {

    private static final String PREFS_NOTIFICATIONS = "notifications_prefs";
    private static final String KEY_NOTIFICATIONS_COUNT = "unread_count";

    // 🔥 ГЕНЕРАЦИЯ ID
    public static int generateNotificationId() {
        return (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
    }

    // 🔥 СОЗДАТЬ ТЕСТОВЫЙ ТУР
    private static Tour createTestTour() {
        Tour tour = new Tour();
        tour.setTitle("Тестовый тур по Кавказу");
        tour.setStartDate("2025-06-01");
        tour.setEndDate("2025-06-10");
        tour.setPrice(15000.0); // Используем Double вместо String
        return tour;
    }

    // 🔥 ОТПРАВИТЬ УВЕДОМЛЕНИЕ О ПРЕДСТОЯЩЕМ СОБЫТИИ
    public static void sendTourReminder(Context context, Tour tour, int daysBefore) {
        String title = "🔔 Напоминание о туре";
        String priceStr = (tour.getPrice() != null) ? String.valueOf(tour.getPrice()) : "0";

        String message = String.format(
                "До начала тура \"%s\" осталось %d %s!\nДата: %s\nЦена: %s ₽",
                tour.getTitle(),
                daysBefore,
                getDayWord(daysBefore),
                tour.getStartDate(),
                priceStr
        );

        TourNotificationManager.sendTourNotification(
                context,
                title,
                message,
                generateNotificationId()
        );

        Log.d("NOTIFICATION", "Отправлено напоминание о туре: " + tour.getTitle());
    }

    // 🔥 ОТПРАВИТЬ СООБЩЕНИЕ ОТ ГИДА
    public static void sendGuideMessage(Context context, String guideName, String message, Long tourId) {
        TourNotificationManager.sendGuideNotification(
                context,
                guideName,
                message,
                generateNotificationId()
        );

        // Сохраняем в историю
        saveNotificationToHistory(context, createGuideNotification(guideName, message, tourId));
    }

    // 🔥 ОТПРАВИТЬ УВЕДОМЛЕНИЕ О НОВОМ ТУРЕ
    public static void sendNewTourNotification(Context context, Tour tour) {
        String title = "🎉 Новый тур доступен!";
        String priceStr = (tour.getPrice() != null) ? String.valueOf(tour.getPrice()) : "0";

        String message = String.format(
                "Появился новый тур \"%s\"\n%s - %s\nЦена: %s ₽",
                tour.getTitle(),
                tour.getStartDate(),
                tour.getEndDate(),
                priceStr
        );

        TourNotificationManager.sendTourNotification(
                context,
                title,
                message,
                generateNotificationId()
        );
    }

    // 🔥 ОТПРАВИТЬ УВЕДОМЛЕНИЕ ОБ ИЗМЕНЕНИИ РАСПИСАНИЯ
    public static void sendScheduleChangeNotification(Context context, Tour tour, String changeDetails) {
        String title = "🔄 Изменение расписания";
        String message = String.format(
                "В туре \"%s\" произошли изменения:\n%s",
                tour.getTitle(),
                changeDetails
        );

        TourNotificationManager.sendSystemNotification(
                context,
                title,
                message,
                generateNotificationId()
        );
    }

    // 🔥 ОТПРАВИТЬ ПЕРСОНАЛЬНОЕ СООБЩЕНИЕ
    public static void sendPersonalMessage(Context context, String senderName, String message) {
        String title = "✉️ Сообщение от " + senderName;

        TourNotificationManager.sendSystemNotification(
                context,
                title,
                message,
                generateNotificationId()
        );
    }

    // 🔥 УВЕДОМЛЕНИЕ О ПОДТВЕРЖДЕНИИ БРОНИРОВАНИЯ
    public static void sendBookingConfirmation(Context context, Tour tour) {
        String title = "✅ Бронирование подтверждено!";
        String priceStr = (tour.getPrice() != null) ? String.valueOf(tour.getPrice()) : "0";

        String message = String.format(
                "Ваше бронирование тура \"%s\" подтверждено.\nДата: %s\nЦена: %s ₽\nУдачного путешествия!",
                tour.getTitle(),
                tour.getStartDate(),
                priceStr
        );

        TourNotificationManager.sendSystemNotification(
                context,
                title,
                message,
                generateNotificationId()
        );
    }

    // 🔥 УВЕДОМЛЕНИЕ ОБ УСПЕШНОЙ ОПЛАТЕ
    public static void sendPaymentSuccess(Context context, Tour tour) {
        String title = "💳 Оплата успешна!";
        String priceStr = (tour.getPrice() != null) ? String.valueOf(tour.getPrice()) : "0";

        String message = String.format(
                "Оплата тура \"%s\" прошла успешно.\nСумма: %s ₽\nЖдем вас на туре!",
                tour.getTitle(),
                priceStr
        );

        TourNotificationManager.sendSystemNotification(
                context,
                title,
                message,
                generateNotificationId()
        );
    }

    // 🔥 ПЛАНИРОВАТЬ ВСЕ НАПОМИНАНИЯ О ТУРЕ
    public static void scheduleAllTourReminders(Context context, Tour tour) {
        try {
            if (tour.getStartDate() == null) return;

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date startDate = sdf.parse(tour.getStartDate());

            if (startDate == null) return;

            Calendar today = Calendar.getInstance();
            Calendar tourDate = Calendar.getInstance();
            tourDate.setTime(startDate);

            // Разница в днях
            long diff = tourDate.getTimeInMillis() - today.getTimeInMillis();
            int daysDiff = (int) (diff / (1000 * 60 * 60 * 24));

            // За 7 дней
            if (daysDiff >= 7) {
                sendTourReminder(context, tour, 7);
            }

            // За 3 дня
            if (daysDiff >= 3) {
                sendTourReminder(context, tour, 3);
            }

            // За 1 день
            if (daysDiff >= 1) {
                sendTourReminder(context, tour, 1);
            }

            // В день тура
            if (daysDiff == 0) {
                String title = "🎉 Тур начинается сегодня!";
                String message = String.format(
                        "Тур \"%s\" начинается сегодня!\nНе забудьте подготовиться.",
                        tour.getTitle()
                );

                TourNotificationManager.sendTourNotification(
                        context,
                        title,
                        message,
                        generateNotificationId()
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔥 БЫСТРЫЙ ТЕСТ ВСЕХ УВЕДОМЛЕНИЙ
    public static void testAllNotifications(Context context) {
        Tour testTour = createTestTour();

        // Отправляем все типы уведомлений
        sendTourReminder(context, testTour, 3);
        sendGuideMessage(context, "Тестовый гид", "Это тестовое сообщение от гида", 1L);
        sendNewTourNotification(context, testTour);
        sendScheduleChangeNotification(context, testTour, "Время сбора изменено на 9:00");
        sendPersonalMessage(context, "Администратор", "Добро пожаловать в приложение!");
        sendBookingConfirmation(context, testTour);
        sendPaymentSuccess(context, testTour);

        Log.d("NOTIFICATION_TEST", "Все тестовые уведомления отправлены");
    }

    // 🔥 УВЕДОМЛЕНИЕ О НОВОМ ТУРЕ ДЛЯ ВСЕХ ПОЛЬЗОВАТЕЛЕЙ
    public static void notifyAllAboutNewTour(Context context, Tour newTour) {
        sendNewTourNotification(context, newTour);
        // Здесь можно добавить отправку на сервер для всех пользователей
    }

    // 🔥 УВЕДОМЛЕНИЕ ОБ ИЗМЕНЕНИИ ТУРА
    public static void notifyTourParticipants(Context context, Tour tour, String changeType, String details) {
        String title = "📢 Обновление тура";
        String message = String.format(
                "В туре \"%s\" произошли изменения:\nТип: %s\nДетали: %s",
                tour.getTitle(),
                changeType,
                details
        );

        TourNotificationManager.sendSystemNotification(
                context,
                title,
                message,
                generateNotificationId()
        );
    }

    // 🔥 УВЕЛИЧИТЬ СЧЕТЧИК НЕПРОЧИТАННЫХ
    public static void incrementUnreadCount(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NOTIFICATIONS, Context.MODE_PRIVATE);
        int count = prefs.getInt(KEY_NOTIFICATIONS_COUNT, 0);
        prefs.edit().putInt(KEY_NOTIFICATIONS_COUNT, count + 1).apply();
    }

    // 🔥 ПОЛУЧИТЬ КОЛИЧЕСТВО НЕПРОЧИТАННЫХ
    public static int getUnreadCount(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NOTIFICATIONS, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_NOTIFICATIONS_COUNT, 0);
    }

    // 🔥 СБРОСИТЬ СЧЕТЧИК
    public static void resetUnreadCount(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NOTIFICATIONS, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_NOTIFICATIONS_COUNT, 0).apply();
    }

    // 🔥 СОХРАНИТЬ УВЕДОМЛЕНИЕ В ИСТОРИЮ
    private static void saveNotificationToHistory(Context context, AppNotification notification) {
        incrementUnreadCount(context);
        Log.d("NOTIFICATION_HISTORY", "Сохранено уведомление: " + notification.getTitle());
    }

    // 🔥 СОЗДАТЬ ОБЪЕКТ УВЕДОМЛЕНИЯ ОТ ГИДА
    private static AppNotification createGuideNotification(String guideName, String message, Long tourId) {
        AppNotification notification = new AppNotification();
        notification.setTitle("Сообщение от гида: " + guideName);
        notification.setMessage(message);
        notification.setType(NotificationType.GUIDE_MESSAGE);
        notification.setRelatedTourId(tourId);
        notification.setCreatedAt(new Date());
        notification.setRead(false);
        return notification;
    }

    // 🔥 ПОЛУЧИТЬ ПРАВИЛЬНОЕ СКЛОНЕНИЕ
    private static String getDayWord(int days) {
        if (days % 10 == 1 && days % 100 != 11) {
            return "день";
        } else if (days % 10 >= 2 && days % 10 <= 4 && (days % 100 < 10 || days % 100 >= 20)) {
            return "дня";
        } else {
            return "дней";
        }
    }
}