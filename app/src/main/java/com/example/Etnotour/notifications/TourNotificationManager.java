package com.example.Etnotour.notifications;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.example.Etnotour.R;
import com.example.Etnotour.UI.MainActivity;
import com.example.Etnotour.UI.NotificationsFragment;

public class TourNotificationManager {

    private static final String CHANNEL_ID = "etnotour_notifications";
    private static final String CHANNEL_NAME = "Уведомления EtnoTour";
    private static final String TAG = "TourNotificationManager";

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Уведомления о турах и событиях");
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 500, 250, 500});
            channel.enableLights(true);
            channel.setLightColor(android.graphics.Color.GREEN);
            channel.setLockscreenVisibility(NotificationCompat.VISIBILITY_PUBLIC);

            NotificationManager notificationManager = getNotificationManager(context);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
                Log.d(TAG, "Канал уведомлений создан: " + CHANNEL_NAME);
            }
        }
    }

    // 🔥 УВЕДОМЛЕНИЕ О ТУРЕ
    public static void sendTourNotification(Context context, String title, String message, int notificationId) {
        try {
            Intent intent = new Intent(context, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            intent.putExtra("open_notifications", true); // 🔥 Флаг для открытия уведомлений

            PendingIntent pendingIntent = PendingIntent.getActivity(
                    context,
                    notificationId,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            NotificationCompat.Builder builder = createBaseBuilder(context)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setContentIntent(pendingIntent)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_EVENT)
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(message));

            showNotification(context, builder, notificationId, "Тур");

        } catch (Exception e) {
            Log.e(TAG, "Ошибка отправки уведомления о туре: " + e.getMessage());
        }
    }

    // 🔥 УЛУЧШЕННОЕ УВЕДОМЛЕНИЕ ОТ ГИДА
    public static void sendGuideNotification(Context context, String guideName, String message, int notificationId) {
        try {
            Intent intent = new Intent(context, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            intent.putExtra("open_notifications", true);

            PendingIntent pendingIntent = PendingIntent.getActivity(
                    context,
                    notificationId,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            // 🔥 УЛУЧШЕННЫЙ БИЛДЕР ДЛЯ СООБЩЕНИЙ ОТ ГИДА
            NotificationCompat.Builder builder = createBaseBuilder(context)
                    .setSmallIcon(R.drawable.ic_guide) // Убедитесь что эта иконка есть
                    .setContentTitle("📢 " + guideName)
                    .setContentText(message)
                    .setContentIntent(pendingIntent)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .bigText(message)
                            .setBigContentTitle("📢 Сообщение от гида")
                            .setSummaryText("Гид: " + guideName))
                    .setAutoCancel(true)
                    .setVibrate(new long[]{0, 500, 250, 500}) // Вибрация: пауза, вибро, пауза, вибро
                    .setLights(0xFF00FF00, 1000, 1000); // Зеленый светодиод

            showNotification(context, builder, notificationId, "Гид");

        } catch (Exception e) {
            Log.e(TAG, "Ошибка отправки уведомления от гида: " + e.getMessage());
        }
    }

    // 🔥 СИСТЕМНОЕ УВЕДОМЛЕНИЕ
    public static void sendSystemNotification(Context context, String title, String message, int notificationId) {
        try {
            NotificationCompat.Builder builder = createBaseBuilder(context)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setCategory(NotificationCompat.CATEGORY_STATUS)
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(message));

            showNotification(context, builder, notificationId, "Система");

        } catch (Exception e) {
            Log.e(TAG, "Ошибка отправки системного уведомления: " + e.getMessage());
        }
    }

    // 🔥 УВЕДОМЛЕНИЕ О ПЕРСОНАЛЬНОМ СООБЩЕНИИ
    public static void sendPersonalNotification(Context context, String senderName, String message, int notificationId) {
        try {
            Intent intent = new Intent(context, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            intent.putExtra("open_notifications", true);

            PendingIntent pendingIntent = PendingIntent.getActivity(
                    context,
                    notificationId,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            NotificationCompat.Builder builder = createBaseBuilder(context)
                    .setSmallIcon(R.drawable.ic_email) // Иконка для сообщений
                    .setContentTitle("✉️ Сообщение от " + senderName)
                    .setContentText(message)
                    .setContentIntent(pendingIntent)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .bigText(message)
                            .setBigContentTitle("✉️ Личное сообщение")
                            .setSummaryText("От: " + senderName))
                    .setAutoCancel(true)
                    .setVibrate(new long[]{0, 300, 100, 300});

            showNotification(context, builder, notificationId, "Личное");

        } catch (Exception e) {
            Log.e(TAG, "Ошибка отправки персонального уведомления: " + e.getMessage());
        }
    }

    // 🔥 БАЗОВЫЙ БИЛДЕР С ОБЩИМИ НАСТРОЙКАМИ
    private static NotificationCompat.Builder createBaseBuilder(Context context) {
        return new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification) // Базовая иконка
                .setAutoCancel(true)
                .setDefaults(NotificationCompat.DEFAULT_ALL) // Звук, вибрация, свет по умолчанию
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC);
    }

    // 🔥 МЕТОД ДЛЯ ПОКАЗА УВЕДОМЛЕНИЯ С ПРОВЕРКАМИ
    private static void showNotification(Context context, NotificationCompat.Builder builder,
                                         int notificationId, String type) {
        try {
            NotificationManager notificationManager = getNotificationManager(context);
            if (notificationManager != null) {
                // Проверяем разрешение на уведомления
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    NotificationChannel channel = notificationManager.getNotificationChannel(CHANNEL_ID);
                    if (channel == null || channel.getImportance() == NotificationManager.IMPORTANCE_NONE) {
                        Log.w(TAG, "Канал уведомлений отключен или не существует");
                        createNotificationChannel(context); // Пытаемся создать заново
                    }
                }

                notificationManager.notify(notificationId, builder.build());
                Log.d(TAG, "Уведомление отправлено: " + type + " (ID: " + notificationId + ")");

            } else {
                Log.e(TAG, "NotificationManager не доступен");
            }
        } catch (SecurityException e) {
            Log.e(TAG, "Нет разрешения на отправку уведомлений: " + e.getMessage());
        } catch (Exception e) {
            Log.e(TAG, "Ошибка показа уведомления: " + e.getMessage());
        }
    }

    // 🔥 ПОЛУЧИТЬ МЕНЕДЖЕР УВЕДОМЛЕНИЙ
    private static NotificationManager getNotificationManager(Context context) {
        try {
            return (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        } catch (Exception e) {
            Log.e(TAG, "Ошибка получения NotificationManager: " + e.getMessage());
            return null;
        }
    }

    // 🔥 ПРОВЕРИТЬ РАЗРЕШЕНИЕ НА УВЕДОМЛЕНИЯ
    public static boolean areNotificationsEnabled(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = getNotificationManager(context);
            if (manager != null) {
                NotificationChannel channel = manager.getNotificationChannel(CHANNEL_ID);
                return channel != null && channel.getImportance() != NotificationManager.IMPORTANCE_NONE;
            }
        }
        return true; // Для старых версий Android
    }

    // 🔥 ОЧИСТИТЬ ВСЕ УВЕДОМЛЕНИЯ
    public static void clearAllNotifications(Context context) {
        try {
            NotificationManager manager = getNotificationManager(context);
            if (manager != null) {
                manager.cancelAll();
                Log.d(TAG, "Все уведомления очищены");
            }
        } catch (Exception e) {
            Log.e(TAG, "Ошибка очистки уведомлений: " + e.getMessage());
        }
    }
}