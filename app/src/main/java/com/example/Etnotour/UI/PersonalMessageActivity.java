package com.example.Etnotour.UI;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.Adapter.UserAdapter;
import com.example.Etnotour.R;
import com.example.Etnotour.model.AppNotification;
import com.example.Etnotour.model.NotificationType;
import com.example.Etnotour.model.User;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.notifications.TourNotificationManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class PersonalMessageActivity extends AppCompatActivity {

    private EditText editMessage;
    private Button btnSend;
    private RecyclerView recyclerUsers;
    private UserAdapter userAdapter;
    private List<User> users = new ArrayList<>();
    private ApiService apiService;

    // 🔥 КЛЮЧИ ДЛЯ СОХРАНЕНИЯ УВЕДОМЛЕНИЙ (такие же как в NotificationsFragment)
    private static final String PREFS_NOTIFICATIONS = "notifications_prefs";
    private static final String KEY_TEMP_NOTIFICATIONS = "temp_notifications";
    private static final String KEY_NOTIFICATION_IDS = "saved_notification_ids";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_message);

        // Инициализация канала уведомлений
        TourNotificationManager.createNotificationChannel(this);

        // Создаем ApiService
        apiService = createApiServiceWithAuth();

        initViews();
        loadUsersFromServer();
    }

    private void initViews() {
        editMessage = findViewById(R.id.editMessage);
        btnSend = findViewById(R.id.btnSend);
        recyclerUsers = findViewById(R.id.recyclerUsers);

        // Настраиваем RecyclerView для выбора пользователей
        recyclerUsers.setLayoutManager(new LinearLayoutManager(this));
        userAdapter = new UserAdapter(users, true); // true = multi-select
        recyclerUsers.setAdapter(userAdapter);

        btnSend.setOnClickListener(v -> sendPersonalMessages());
    }

    private ApiService createApiServiceWithAuth() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String token = prefs.getString("auth_token", "");

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    okhttp3.Request original = chain.request();
                    okhttp3.Request.Builder builder = original.newBuilder();

                    if (!token.isEmpty()) {
                        builder.header("Authorization", "Bearer " + token);
                    }

                    return chain.proceed(builder.build());
                })
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://moodily-trusted-katydid.cloudpub.ru/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        return retrofit.create(ApiService.class);
    }

    private void loadUsersFromServer() {
        // 🔥 ЗАГРУЗКА ПОЛЬЗОВАТЕЛЕЙ С СЕРВЕРА
        apiService.getAllUsers().enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    users.clear();
                    users.addAll(response.body());
                    userAdapter.setUsers(users);

                    if (users.isEmpty()) {
                        Toast.makeText(PersonalMessageActivity.this,
                                "Пользователи не найдены",
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Если API не работает, используем тестовых пользователей
                    createTestUsers();
                    Toast.makeText(PersonalMessageActivity.this,
                            "Используются тестовые данные",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                Log.e("LOAD_USERS", "Ошибка загрузки пользователей: " + t.getMessage());
                createTestUsers();
                Toast.makeText(PersonalMessageActivity.this,
                        "Ошибка загрузки. Используются тестовые данные",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createTestUsers() {
        users.clear();

        // Тестовые пользователи на основе вашей модели
        for (int i = 1; i <= 5; i++) {
            User user = new User();
            user.setId((long) i);
            user.setUsername("user" + i);
            user.setFullName("Пользователь " + i);
            user.setEmail("user" + i + "@example.com");
            user.setPhone("+7 900 123-45-6" + i);

            // Назначаем роли
            if (i == 1) user.setRole("admin");
            else if (i == 2) user.setRole("guide");
            else user.setRole("user");

            users.add(user);
        }

        userAdapter.setUsers(users);
    }

    private void sendPersonalMessages() {
        String message = editMessage.getText().toString().trim();

        if (message.isEmpty()) {
            Toast.makeText(this, "Введите сообщение", Toast.LENGTH_SHORT).show();
            return;
        }

        List<User> selectedUsers = userAdapter.getSelectedUsers();

        if (selectedUsers.isEmpty()) {
            Toast.makeText(this, "Выберите хотя бы одного получателя", Toast.LENGTH_SHORT).show();
            return;
        }

        // Получаем информацию об отправителе
        String senderName = getCurrentSenderName();
        String senderRole = getCurrentUserRole();
        String currentTime = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date());

        // Отправляем каждому выбранному пользователю
        int sentCount = 0;
        for (User user : selectedUsers) {
            if (sendPersonalNotification(user, senderName, senderRole, message, currentTime)) {
                sentCount++;
            }
        }

        Toast.makeText(this,
                "✅ Личные сообщения отправлены " + sentCount + " из " + selectedUsers.size() + " пользователей\n" +
                        "Уведомление сохранено во вкладке 'Уведомления'",
                Toast.LENGTH_LONG).show();

        // Очищаем форму
        editMessage.setText("");
        userAdapter.clearSelection();
    }
    private void sendMessageToServer(Long receiverId, Long senderId, String message, String senderRole) {
        apiService.sendPersonalMessage(receiverId, message, senderId, senderRole)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (response.isSuccessful()) {
                            Log.d("SERVER_MESSAGE", "Сообщение отправлено на сервер");
                        } else {
                            Log.e("SERVER_MESSAGE", "Ошибка сервера: " + response.code());
                            Toast.makeText(PersonalMessageActivity.this,
                                    "Сообщение сохранено, но не отправлено на сервер",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Log.e("SERVER_MESSAGE", "Ошибка сети: " + t.getMessage());
                        Toast.makeText(PersonalMessageActivity.this,
                                "Ошибка сети. Сообщение сохранено локально",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private boolean sendPersonalNotification(User user, String senderName, String senderRole, String message, String time) {
        try {
            String receiverUsername = user.getUsername();
            String receiverDisplayName = user.getFullName() != null ? user.getFullName() : receiverUsername;

            // Формируем уведомление для ПОЛУЧАТЕЛЯ
            String title = "✉️ ";
            if ("guide".equals(senderRole)) {
                title += "Сообщение от гида " + senderName;
            } else if ("admin".equals(senderRole)) {
                title += "Сообщение от администратора " + senderName;
            } else {
                title += "Сообщение от " + senderName;
            }

            String fullMessage = message +
                    "\n\n👤 От: " + senderName +
                    "\n⏰ Отправлено: " + time;

            // 🔥 СОХРАНЯЕМ ДЛЯ ПОЛУЧАТЕЛЯ
            saveNotificationToPrefs(title, fullMessage, senderName, user, receiverUsername);

            // 🔥 ОТПРАВЛЯЕМ СИСТЕМНОЕ УВЕДОМЛЕНИЕ (симуляция push)
            // На реальном устройстве получателя здесь был бы FCM push
            int notificationId = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
            TourNotificationManager.sendPersonalNotification(
                    this,
                    "✉️ Новое сообщение",
                    "Для " + receiverDisplayName + ": " + message.substring(0, Math.min(50, message.length())) + "...",
                    notificationId
            );

            Log.d("PERSONAL_MESSAGE",
                    "Сообщение сохранено для пользователя " + receiverDisplayName +
                            ": " + message.substring(0, Math.min(50, message.length())) + "...");

            return true;
        } catch (Exception e) {
            Log.e("PERSONAL_MESSAGE", "Ошибка отправки: " + e.getMessage());
            return false;
        }
    }

    // 🔥 СОХРАНИТЬ УВЕДОМЛЕНИЕ В SHAREDPREFERENCES
    // 🔥 СОХРАНИТЬ УВЕДОМЛЕНИЕ В SHAREDPREFERENCES С УКАЗАНИЕМ ПОЛУЧАТЕЛЯ
    private void saveNotificationToPrefs(String title, String message, String senderName, User receiver, String receiverUsername) {
        try {
            // 🔥 КЛЮЧ ДЛЯ КОНКРЕТНОГО ПОЛУЧАТЕЛЯ
            String receiverKey = KEY_TEMP_NOTIFICATIONS + "_" + receiverUsername;

            SharedPreferences prefs = getSharedPreferences(PREFS_NOTIFICATIONS, MODE_PRIVATE);

            // Получаем текущий список уведомлений ДЛЯ ЭТОГО ПОЛУЧАТЕЛЯ
            String tempData = prefs.getString(receiverKey, "");

            // Генерируем уникальный ID
            long notificationId = System.currentTimeMillis();

            // Форматируем
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            String currentTime = sdf.format(new Date());

            // Формат: ID|Title|Message|Type|Read|Date|Sender|Receiver
            String newNotification = notificationId + "|" +
                    title + "|" +
                    message + "|" +
                    NotificationType.PERSONAL_MESSAGE.getCode() + "|" +
                    "false" + "|" +
                    currentTime + "|" +
                    senderName + "|" +
                    receiverUsername + ";";

            // Добавляем в начало
            String updatedData = newNotification + tempData;

            // Ограничиваем количество
            String[] notifications = updatedData.split(";");
            if (notifications.length > 50) {
                StringBuilder limitedData = new StringBuilder();
                for (int i = 0; i < 50 && i < notifications.length; i++) {
                    if (!notifications[i].trim().isEmpty()) {
                        limitedData.append(notifications[i]).append(";");
                    }
                }
                updatedData = limitedData.toString();
            }

            // Сохраняем ДЛЯ КОНКРЕТНОГО ПОЛУЧАТЕЛЯ
            prefs.edit().putString(receiverKey, updatedData).apply();

            // 🔥 ТАКЖЕ СОХРАНЯЕМ ДЛЯ ОТПРАВИТЕЛЯ (чтобы он видел историю отправленных)
            saveNotificationForSender(senderName, title, message, receiverUsername, currentTime);

            Log.d("SAVE_NOTIFICATION", "Уведомление сохранено для " + receiverUsername + ": " + title);

        } catch (Exception e) {
            Log.e("SAVE_NOTIFICATION", "Ошибка сохранения: " + e.getMessage());
        }
    }

    // 🔥 СОХРАНИТЬ УВЕДОМЛЕНИЕ ДЛЯ ОТПРАВИТЕЛЯ
    private void saveNotificationForSender(String senderName, String title, String message, String receiverUsername, String time) {
        try {
            String senderKey = KEY_TEMP_NOTIFICATIONS + "_" + senderName;
            SharedPreferences prefs = getSharedPreferences(PREFS_NOTIFICATIONS, MODE_PRIVATE);
            String tempData = prefs.getString(senderKey, "");

            long notificationId = System.currentTimeMillis() + 1; // другой ID
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

            String senderNotification = notificationId + "|" +
                    "✅ Отправлено: " + receiverUsername + "|" +
                    "Вы отправили: " + message.substring(0, Math.min(50, message.length())) + "...|" +
                    NotificationType.SYSTEM.getCode() + "|" +
                    "true" + "|" +
                    time + "|" +
                    "Вы" + "|" +
                    receiverUsername + ";";

            String updatedData = senderNotification + tempData;

            // Ограничиваем
            String[] notifications = updatedData.split(";");
            if (notifications.length > 50) {
                StringBuilder limitedData = new StringBuilder();
                for (int i = 0; i < 50 && i < notifications.length; i++) {
                    if (!notifications[i].trim().isEmpty()) {
                        limitedData.append(notifications[i]).append(";");
                    }
                }
                updatedData = limitedData.toString();
            }

            prefs.edit().putString(senderKey, updatedData).apply();

        } catch (Exception e) {
            Log.e("SAVE_SENDER_NOTIF", "Ошибка: " + e.getMessage());
        }
    }
    // 🔥 УВЕЛИЧИТЬ СЧЕТЧИК НЕПРОЧИТАННЫХ
    private void incrementUnreadCount() {
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_NOTIFICATIONS, MODE_PRIVATE);
            int count = prefs.getInt("unread_count", 0);
            prefs.edit().putInt("unread_count", count + 1).apply();
            Log.d("UNREAD_COUNT", "Счетчик непрочитанных: " + (count + 1));
        } catch (Exception e) {
            Log.e("UNREAD_COUNT", "Ошибка обновления счетчика: " + e.getMessage());
        }
    }

    // 🔥 СОХРАНИТЬ ID УВЕДОМЛЕНИЯ
    private void saveNotificationId(long id) {
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_NOTIFICATIONS, MODE_PRIVATE);
            Set<String> savedIds = prefs.getStringSet(KEY_NOTIFICATION_IDS, new HashSet<>());

            // Создаем mutable копию
            Set<String> newIds = new HashSet<>(savedIds);
            newIds.add(String.valueOf(id));

            prefs.edit().putStringSet(KEY_NOTIFICATION_IDS, newIds).apply();

        } catch (Exception e) {
            Log.e("SAVE_NOTIFICATION_ID", "Ошибка сохранения ID: " + e.getMessage());
        }
    }

    private String getCurrentSenderName() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String fullName = prefs.getString("user_fullname", "");
        String username = prefs.getString("user_name", "");

        if (fullName != null && !fullName.isEmpty()) {
            return fullName;
        } else if (username != null && !username.isEmpty()) {
            return username;
        }
        return "Отправитель";
    }

    private String getCurrentUserRole() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        return prefs.getString("user_role", "user");
    }
}