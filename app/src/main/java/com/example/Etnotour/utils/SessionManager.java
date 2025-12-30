package com.example.Etnotour.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class SessionManager {
    // 🔥 ИСПОЛЬЗУЕМ ТОТ ЖЕ ФАЙЛ, ЧТО И В LoginActivity!
    private static final String PREF_NAME = "user_prefs";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_EMAIL = "email"; // 🔥 ИМЯ ИЗ LoginActivity!
    private static final String KEY_USER_ROLE = "role";   // 🔥 ИМЯ ИЗ LoginActivity!
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_NAME = "fullName"; // 🔥 ИМЯ ИЗ LoginActivity!
    private static final String KEY_USER_PHONE = "phone";   // 🔥 ИМЯ ИЗ LoginActivity!

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    // 🔥 Создание сессии (альтернативный метод)
    public void createSession(String token, Long userId, String email, String role, String name) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_TOKEN, token);
        editor.putLong(KEY_USER_ID, userId);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_USER_ROLE, role);
        editor.putString(KEY_USER_NAME, name);
        editor.commit();
    }

    // 🔥 Проверка логина (используем уже сохраненные данные)
    public boolean isLoggedIn() {
        boolean loggedIn = pref.getBoolean(KEY_IS_LOGGED_IN, false);
        String token = getAuthToken();

        // Если не нашли стандартный способ, проверяем данные из LoginActivity
        if (!loggedIn || token == null) {
            return checkLoginFromLegacyPrefs();
        }

        return loggedIn && token != null;
    }

    // 🔥 Проверка данных сохраненных LoginActivity
    private boolean checkLoginFromLegacyPrefs() {
        String token = pref.getString(KEY_TOKEN, null);
        Long userId = pref.getLong("user_id", -1); // Прямое обращение к ключам из LoginActivity

        if (token != null && userId != -1) {
            // Если нашли данные, создаем сессию
            editor.putBoolean(KEY_IS_LOGGED_IN, true);
            editor.commit();
            return true;
        }
        return false;
    }

    // 🔥 Получение токена
    public String getAuthToken() {
        String token = pref.getString(KEY_TOKEN, null);

        // Если не нашли, попробуем получить по старому ключу
        if (token == null) {
            token = pref.getString("auth_token", null); // Прямой ключ из LoginActivity
        }

        return token;
    }

    // 🔥 Получение ID пользователя
    public Long getUserId() {
        Long id = pref.getLong(KEY_USER_ID, -1);
        if (id == -1) {
            id = pref.getLong("user_id", -1); // Прямой ключ из LoginActivity
        }
        return id;
    }

    // 🔥 Получение роли пользователя
    public String getUserRole() {
        String role = pref.getString(KEY_USER_ROLE, null);
        if (role == null) {
            role = pref.getString("role", "USER"); // Прямой ключ из LoginActivity
        }
        return role != null ? role.toUpperCase() : "USER";
    }

    // 🔥 Проверка, является ли пользователь администратором
    public boolean isAdmin() {
        String role = getUserRole();
        return "ADMIN".equalsIgnoreCase(role) || "ADMINISTRATOR".equalsIgnoreCase(role);
    }

    // 🔥 Проверка, является ли пользователь гидом
    public boolean isGuide() {
        String role = getUserRole();
        return "GUIDE".equalsIgnoreCase(role);
    }

    // 🔥 Получение email
    public String getUserEmail() {
        String email = pref.getString(KEY_USER_EMAIL, null);
        if (email == null) {
            email = pref.getString("email", null); // Прямой ключ из LoginActivity
        }
        return email;
    }

    // 🔥 Получение имени
    public String getUserName() {
        String name = pref.getString(KEY_USER_NAME, null);
        if (name == null) {
            name = pref.getString("fullName", null); // Прямой ключ из LoginActivity
        }
        return name;
    }

    // 🔥 Выход из системы
    public void logout() {
        editor.clear();
        editor.commit();
    }

    // 🔥 Обновление токена
    public void updateToken(String newToken) {
        editor.putString(KEY_TOKEN, newToken);
        editor.putString("auth_token", newToken); // Обновляем и старый ключ
        editor.commit();
    }

    // 🔥 Проверим что сохранилось (для отладки)
    public void debugPrint() {
        Log.d("SESSION_DEBUG", "=== SessionManager Debug ===");
        Log.d("SESSION_DEBUG", "Token: " +
                (getAuthToken() != null ? getAuthToken().substring(0, Math.min(20, getAuthToken().length())) + "..." : "null"));
        Log.d("SESSION_DEBUG", "User ID: " + getUserId());
        Log.d("SESSION_DEBUG", "Role: " + getUserRole());
        Log.d("SESSION_DEBUG", "Email: " + getUserEmail());
        Log.d("SESSION_DEBUG", "Name: " + getUserName());
        Log.d("SESSION_DEBUG", "isAdmin: " + isAdmin());
        Log.d("SESSION_DEBUG", "isLoggedIn: " + isLoggedIn());
    }
}