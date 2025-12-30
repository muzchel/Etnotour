package com.example.Etnotour.UI;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.Adapter.NotificationAdapter;
import com.example.Etnotour.R;
import com.example.Etnotour.model.AppNotification;
import com.example.Etnotour.model.NotificationType;
import com.example.Etnotour.notifications.TourNotificationManager;
import com.example.Etnotour.services.NotificationService;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class NotificationsFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView textEmpty;
    private Button btnTestAll, btnClearAll;
    private NotificationAdapter adapter;
    private List<AppNotification> notifications = new ArrayList<>();

    // 🔥 КЛЮЧИ ДЛЯ СОХРАНЕНИЯ СОСТОЯНИЯ
    private static final String PREFS_NOTIFICATIONS = "notifications_prefs";
    private static final String KEY_FIRST_TIME = "first_time_loaded";
    private static final String KEY_NOTIFICATION_IDS = "saved_notification_ids";
    private static final String KEY_TEMP_NOTIFICATIONS = "temp_notifications";
    private static final String KEY_CURRENT_USER = "current_user_notifications";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notifications, container, false);

        // Инициализация канала уведомлений
        if (getActivity() != null) {
            TourNotificationManager.createNotificationChannel(getActivity());
        }

        // Находим элементы
        recyclerView = view.findViewById(R.id.recyclerNotifications);
        textEmpty = view.findViewById(R.id.textNoNotifications);
        btnTestAll = view.findViewById(R.id.btnTestAll);
        btnClearAll = view.findViewById(R.id.btnClearAll);

        // Проверяем что элементы найдены
        if (recyclerView == null) throw new RuntimeException("recyclerNotifications не найден!");
        if (textEmpty == null) throw new RuntimeException("textNoNotifications не найден!");
        if (btnTestAll == null) throw new RuntimeException("btnTestAll не найден!");
        if (btnClearAll == null) throw new RuntimeException("btnClearAll не найден!");

        // Настраиваем RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NotificationAdapter(notifications);
        recyclerView.setAdapter(adapter);

        // Загружаем уведомления (ИСПРАВЛЕННЫЙ МЕТОД)
        loadNotifications();

        // Обработчики кнопок
        btnTestAll.setOnClickListener(v -> testAllNotifications());
        btnClearAll.setOnClickListener(v -> clearAllNotifications());

        // Обработчик клика по уведомлению
        adapter.setOnItemClickListener(notification -> {
            notification.setRead(true);
            adapter.notifyDataSetChanged();
            saveNotificationsState(); // 🔥 Сохраняем состояние после изменения
            Toast.makeText(getContext(), "Уведомление прочитано", Toast.LENGTH_SHORT).show();
        });

        return view;
    }

    // 🔥 ИСПРАВЛЕННЫЙ МЕТОД ЗАГРРУЗКИ УВЕДОМЛЕНИЙ ДЛЯ ТЕКУЩЕГО ПОЛЬЗОВАТЕЛЯ
    private void loadNotifications() {
        notifications.clear();

        // 🔥 ПОЛУЧАЕМ ИМЯ ТЕКУЩЕГО ПОЛЬЗОВАТЕЛЯ
        String currentUsername = getCurrentUsername();

        if (currentUsername == null || currentUsername.isEmpty()) {
            textEmpty.setText("Войдите в систему для просмотра уведомлений");
            updateUI();
            return;
        }

        Log.d("NOTIFICATIONS_LOAD", "Загружаем уведомления для пользователя: " + currentUsername);

        // 🔥 ЗАГРУЗКА УВЕДОМЛЕНИЙ ДЛЯ КОНКРЕТНОГО ПОЛЬЗОВАТЕЛЯ
        List<AppNotification> userNotifications = loadUserNotifications(currentUsername);

        if (userNotifications.isEmpty()) {
            // Если нет уведомлений для этого пользователя, проверяем первый запуск
            boolean firstTime = isFirstTimeLoading();

            if (firstTime) {
                // Первый раз - добавляем тестовые уведомления ДЛЯ ЭТОГО ПОЛЬЗОВАТЕЛЯ
                addSampleNotifications(currentUsername);
                markAsLoaded(); // Помечаем как загруженные
                saveNotificationsState(currentUsername); // Сохраняем состояние для этого пользователя
            } else {
                // Может есть общие тестовые уведомления?
                List<AppNotification> tempNotifications = loadTempNotifications();
                if (!tempNotifications.isEmpty()) {
                    notifications.addAll(tempNotifications);
                }
            }
        } else {
            // Есть уведомления для этого пользователя - загружаем их
            notifications.addAll(userNotifications);
        }

        updateUI();
    }

    // 🔥 ПОЛУЧИТЬ ИМЯ ТЕКУЩЕГО ПОЛЬЗОВАТЕЛЯ
    private String getCurrentUsername() {
        if (getContext() == null) return "";
        SharedPreferences prefs = getContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String username = prefs.getString("user_name", "");
        String fullName = prefs.getString("user_fullname", "");
        return !username.isEmpty() ? username : (!fullName.isEmpty() ? fullName : "");
    }

    // 🔥 ЗАГРУЗИТЬ УВЕДОМЛЕНИЯ ДЛЯ КОНКРЕТНОГО ПОЛЬЗОВАТЕЛЯ
    private List<AppNotification> loadUserNotifications(String username) {
        List<AppNotification> userNotifications = new ArrayList<>();

        if (getContext() == null || username == null || username.isEmpty()) {
            return userNotifications;
        }

        try {
            SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NOTIFICATIONS, Context.MODE_PRIVATE);

            // 🔥 КЛЮЧ ДЛЯ КОНКРЕТНОГО ПОЛЬЗОВАТЕЛЯ
            String userKey = KEY_TEMP_NOTIFICATIONS + "_" + username;
            String tempData = prefs.getString(userKey, "");

            Log.d("LOAD_USER_NOTIF", "Ключ: " + userKey + ", данные: " + (tempData.isEmpty() ? "пусто" : "есть"));

            if (!tempData.isEmpty()) {
                String[] items = tempData.split(";");
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

                for (String item : items) {
                    if (!item.trim().isEmpty()) {
                        String[] parts = item.split("\\|");
                        if (parts.length >= 6) {
                            AppNotification notif = new AppNotification();
                            notif.setId(Long.parseLong(parts[0]));
                            notif.setTitle(parts[1]);
                            notif.setMessage(parts[2]);
                            notif.setType(NotificationType.fromCode(parts[3]));
                            notif.setRead(Boolean.parseBoolean(parts[4]));
                            try {
                                notif.setCreatedAt(sdf.parse(parts[5]));
                            } catch (Exception e) {
                                notif.setCreatedAt(new Date());
                            }
                            userNotifications.add(notif);
                        }
                    }
                }
            }

        } catch (Exception e) {
            Log.e("USER_NOTIFICATIONS_LOAD", "Ошибка загрузки: " + e.getMessage());
        }

        Log.d("LOAD_USER_NOTIF", "Загружено уведомлений: " + userNotifications.size() + " для " + username);
        return userNotifications;
    }

    // 🔥 ПРОВЕРКА ПЕРВОГО ЗАПУСКА
    private boolean isFirstTimeLoading() {
        if (getContext() == null) return true;
        SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NOTIFICATIONS, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_FIRST_TIME, true);
    }

    // 🔥 ПОМЕТИТЬ КАК ЗАГРУЖЕННЫЕ
    private void markAsLoaded() {
        if (getContext() == null) return;
        SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NOTIFICATIONS, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_FIRST_TIME, false).apply();
    }

    // 🔥 СОХРАНИТЬ СОСТОЯНИЕ УВЕДОМЛЕНИЙ ДЛЯ ПОЛЬЗОВАТЕЛЯ
    private void saveNotificationsState(String username) {
        if (getContext() == null || notifications.isEmpty() || username == null) return;

        try {
            SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NOTIFICATIONS, Context.MODE_PRIVATE);

            // 🔥 КЛЮЧ ДЛЯ КОНКРЕТНОГО ПОЛЬЗОВАТЕЛЯ
            String userKey = KEY_TEMP_NOTIFICATIONS + "_" + username;

            // Сохраняем уведомления для этого пользователя
            StringBuilder builder = new StringBuilder();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

            for (AppNotification notif : notifications) {
                builder.append(notif.getId()).append("|")
                        .append(notif.getTitle()).append("|")
                        .append(notif.getMessage()).append("|")
                        .append(notif.getType().getCode()).append("|")
                        .append(notif.isRead()).append("|")
                        .append(sdf.format(notif.getCreatedAt())).append(";");
            }

            SharedPreferences.Editor editor = prefs.edit();
            editor.putString(userKey, builder.toString());
            editor.apply();

            Log.d("SAVE_USER_NOTIF", "Сохранено " + notifications.size() + " уведомлений для " + username);

        } catch (Exception e) {
            Log.e("USER_NOTIFICATIONS_SAVE", "Ошибка сохранения: " + e.getMessage());
        }
    }

    // 🔥 Перегрузка метода для совместимости
    private void saveNotificationsState() {
        String username = getCurrentUsername();
        if (username != null && !username.isEmpty()) {
            saveNotificationsState(username);
        }
    }

    // 🔥 СОХРАНИТЬ ВРЕМЕННЫЕ УВЕДОМЛЕНИЯ
    private void saveTempNotifications() {
        if (getContext() == null || notifications.isEmpty()) return;

        try {
            String username = getCurrentUsername();
            if (username != null && !username.isEmpty()) {
                saveNotificationsState(username);
            }

        } catch (Exception e) {
            Log.e("TEMP_NOTIFICATIONS_SAVE", "Ошибка: " + e.getMessage());
        }
    }

    // 🔥 ЗАГРУЗИТЬ СОХРАНЕННЫЕ УВЕДОМЛЕНИЯ (старый метод для совместимости)
    private List<AppNotification> loadSavedNotifications() {
        String username = getCurrentUsername();
        if (username != null && !username.isEmpty()) {
            return loadUserNotifications(username);
        }
        return new ArrayList<>();
    }

    // 🔥 ЗАГРУЗИТЬ ВРЕМЕННЫЕ УВЕДОМЛЕНИЯ
    private List<AppNotification> loadTempNotifications() {
        return loadSavedNotifications(); // Используем тот же метод
    }

    // 🔥 ПРОВЕРИТЬ СУЩЕСТВУЕТ ЛИ УВЕДОМЛЕНИЕ
    private boolean notificationExists(Long id) {
        if (getContext() == null || id == null) return false;

        SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NOTIFICATIONS, Context.MODE_PRIVATE);
        Set<String> savedIds = prefs.getStringSet(KEY_NOTIFICATION_IDS, new HashSet<>());

        return savedIds.contains(String.valueOf(id));
    }

    // 🔥 ДОБАВИТЬ ТЕСТОВЫЕ УВЕДОМЛЕНИЯ ДЛЯ КОНКРЕТНОГО ПОЛЬЗОВАТЕЛЯ
    private void addSampleNotifications(String username) {
        Log.d("ADD_SAMPLE_NOTIF", "Добавляем тестовые уведомления для " + username);

        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

        // 1. Напоминание о туре
        AppNotification notif1 = new AppNotification();
        notif1.setId(1L);
        notif1.setTitle("🔔 Напоминание о туре");
        notif1.setMessage("До начала тура 'Горы Кавказа' осталось 3 дня");
        notif1.setType(NotificationType.TOUR_REMINDER);
        notif1.setCreatedAt(new Date());
        notif1.setRead(false);
        notif1.setRelatedTourId(123L);
        notifications.add(notif1);

        // 2. Сообщение от гида
        AppNotification notif2 = new AppNotification();
        notif2.setId(2L);
        notif2.setTitle("📢 Сообщение от гида Ивана");
        notif2.setMessage("Сбор участников в 8:00 у гостиницы 'Восток'. Не забудьте паспорт!");
        notif2.setType(NotificationType.GUIDE_MESSAGE);
        notif2.setCreatedAt(new Date(System.currentTimeMillis() - 3600000));
        notif2.setRead(false);
        notif2.setRelatedTourId(123L);
        notifications.add(notif2);

        // 3. Новый тур
        AppNotification notif3 = new AppNotification();
        notif3.setId(3L);
        notif3.setTitle("🎉 Новый тур доступен!");
        notif3.setMessage("Появился тур 'Байкальское приключение'. Цена: 35 000 ₽");
        notif3.setType(NotificationType.NEW_TOUR);
        notif3.setCreatedAt(new Date(System.currentTimeMillis() - 86400000));
        notif3.setRead(true);
        notifications.add(notif3);

        // 4. Изменение расписания
        AppNotification notif4 = new AppNotification();
        notif4.setId(4L);
        notif4.setTitle("🔄 Изменение расписания");
        notif4.setMessage("В туре 'Алтайские приключения' изменено время отправления");
        notif4.setType(NotificationType.SCHEDULE_CHANGE);
        notif4.setCreatedAt(new Date(System.currentTimeMillis() - 172800000));
        notif4.setRead(true);
        notif4.setRelatedTourId(456L);
        notifications.add(notif4);

        // 5. Персональное сообщение
        AppNotification notif5 = new AppNotification();
        notif5.setId(5L);
        notif5.setTitle("✉️ Персональное сообщение");
        notif5.setMessage("Добро пожаловать в приложение, " + username + "!");
        notif5.setType(NotificationType.PERSONAL_MESSAGE);
        notif5.setCreatedAt(new Date(System.currentTimeMillis() - 259200000));
        notif5.setRead(true);
        notifications.add(notif5);
    }

    // 🔥 ПОЛУЧИТЬ ID СУЩЕСТВУЮЩИХ УВЕДОМЛЕНИЙ
    private List<Long> getExistingNotificationIds() {
        List<Long> ids = new ArrayList<>();

        if (getContext() == null) return ids;

        SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NOTIFICATIONS, Context.MODE_PRIVATE);
        Set<String> savedIds = prefs.getStringSet(KEY_NOTIFICATION_IDS, new HashSet<>());

        for (String idStr : savedIds) {
            try {
                ids.add(Long.parseLong(idStr));
            } catch (NumberFormatException e) {
                // Пропускаем некорректные ID
            }
        }

        return ids;
    }

    private void updateUI() {
        if (notifications.isEmpty()) {
            textEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            textEmpty.setText("Нет уведомлений");
        } else {
            textEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter.notifyDataSetChanged();
        }
    }

    // 🔥 ИСПРАВЛЕННЫЙ МЕТОД ТЕСТИРОВАНИЯ ВСЕХ УВЕДОМЛЕНИЙ
    private void testAllNotifications() {
        if (getActivity() == null) return;

        // Тестируем все типы уведомлений через NotificationService
        NotificationService.testAllNotifications(getActivity());

        // 🔥 Создаем новые тестовые уведомления с уникальными ID
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
        long baseId = System.currentTimeMillis() / 1000;

        // 1. Напоминание о туре
        AppNotification notif1 = new AppNotification();
        notif1.setId(baseId + 1);
        notif1.setTitle("🔔 Тестовое напоминание");
        notif1.setMessage("Тест: До начала тура 'Горы Кавказа' осталось 3 дня");
        notif1.setType(NotificationType.TOUR_REMINDER);
        notif1.setCreatedAt(new Date());
        notif1.setRead(false);
        notifications.add(notif1);

        // 2. Сообщение от гида
        AppNotification notif2 = new AppNotification();
        notif2.setId(baseId + 2);
        notif2.setTitle("📢 Тестовое сообщение от гида");
        notif2.setMessage("Тест: Сбор участников в 8:00 у гостиницы");
        notif2.setType(NotificationType.GUIDE_MESSAGE);
        notif2.setCreatedAt(new Date());
        notif2.setRead(false);
        notifications.add(notif2);

        // 3. Новый тур
        AppNotification notif3 = new AppNotification();
        notif3.setId(baseId + 3);
        notif3.setTitle("🎉 Тестовый новый тур");
        notif3.setMessage("Тест: Появился новый тур 'Тестовый тур'. Цена: 10 000 ₽");
        notif3.setType(NotificationType.NEW_TOUR);
        notif3.setCreatedAt(new Date());
        notif3.setRead(true);
        notifications.add(notif3);

        // 4. Изменение расписания
        AppNotification notif4 = new AppNotification();
        notif4.setId(baseId + 4);
        notif4.setTitle("🔄 Тестовое изменение расписания");
        notif4.setMessage("Тест: В туре изменено время отправления на 9:30");
        notif4.setType(NotificationType.SCHEDULE_CHANGE);
        notif4.setCreatedAt(new Date());
        notif4.setRead(true);
        notifications.add(notif4);

        // 5. Персональное сообщение
        AppNotification notif5 = new AppNotification();
        notif5.setId(baseId + 5);
        notif5.setTitle("✉️ Тестовое персональное сообщение");
        notif5.setMessage("Тест: Это тестовое сообщение для проверки системы уведомлений");
        notif5.setType(NotificationType.PERSONAL_MESSAGE);
        notif5.setCreatedAt(new Date());
        notif5.setRead(true);
        notifications.add(notif5);

        updateUI();
        saveNotificationsState();

        Toast.makeText(getActivity(),
                "✅ Тестовые уведомления отправлены и добавлены в список!\n" +
                        "Проверьте шторку уведомлений Android.",
                Toast.LENGTH_LONG).show();
    }

    // 🔥 ИСПРАВЛЕННЫЙ МЕТОД ОЧИСТКИ ВСЕХ УВЕДОМЛЕНИЙ ДЛЯ ТЕКУЩЕГО ПОЛЬЗОВАТЕЛЯ
    private void clearAllNotifications() {
        new android.app.AlertDialog.Builder(getContext())
                .setTitle("Очистка уведомлений")
                .setMessage("Вы уверены, что хотите удалить ВСЕ уведомления?\n\n" +
                        "Это удалит уведомления только для текущего пользователя.")
                .setPositiveButton("Очистить все", (dialog, which) -> {
                    performClearAll();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void performClearAll() {
        String username = getCurrentUsername();

        notifications.clear();
        adapter.notifyDataSetChanged();
        updateUI();

        // 🔥 ОЧИЩАЕМ ДАННЫЕ ТОЛЬКО ДЛЯ ТЕКУЩЕГО ПОЛЬЗОВАТЕЛЯ
        if (getContext() != null && username != null && !username.isEmpty()) {
            SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NOTIFICATIONS, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();

            // Удаляем уведомления для этого пользователя
            String userKey = KEY_TEMP_NOTIFICATIONS + "_" + username;
            editor.remove(userKey);

            // Также удаляем общие тестовые уведомления
            editor.remove(KEY_TEMP_NOTIFICATIONS);

            editor.apply();

            Log.d("CLEAR_NOTIF", "Очищены уведомления для пользователя: " + username);
        }

        Toast.makeText(getContext(),
                "✅ Все уведомления очищены для текущего пользователя",
                Toast.LENGTH_LONG).show();
    }

    // Метод для обновления списка извне
    public void updateNotifications(List<AppNotification> newNotifications) {
        notifications.clear();
        notifications.addAll(newNotifications);
        updateUI();
        saveNotificationsState();
    }
}