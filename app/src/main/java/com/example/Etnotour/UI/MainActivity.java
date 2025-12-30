package com.example.Etnotour.UI;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.Etnotour.R;
import com.example.Etnotour.notifications.TourNotificationManager;
import com.example.Etnotour.services.NotificationService;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private NavController navController;
    private static final int REQ_NOTIF = 1234;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ✅ Проверка авторизации
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String email = prefs.getString("email", null);
        if (email == null) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        // ✅ Инициализация канала уведомлений
        TourNotificationManager.createNotificationChannel(this);

        // ✅ Проверка разрешений на уведомления
        requestNotificationPermissionIfNeeded();

        // ✅ Настройка навигации
        bottomNav = findViewById(R.id.bottom_nav);
        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        navController = navHostFragment.getNavController();
        NavigationUI.setupWithNavController(bottomNav, navController);

        // 🔥 ПРОВЕРКА: ОТКРЫТЬ УВЕДОМЛЕНИЯ ПРИ КЛИКЕ НА УВЕДОМЛЕНИЕ
        if (getIntent().hasExtra("open_notifications") &&
                getIntent().getBooleanExtra("open_notifications", false)) {

            // Открываем вкладку уведомлений
            if (bottomNav != null) {
                // Ждем пока навигация настроится
                bottomNav.postDelayed(() -> {
                    bottomNav.setSelectedItemId(R.id.navigation_notifications);
                    // Обновляем бейдж
                    updateNotificationBadge();
                }, 300);
            }

            // Очищаем флаг
            getIntent().removeExtra("open_notifications");

            // 🔥 Также показываем тост для пользователя
            Toast.makeText(this,
                    "Открыты уведомления",
                    Toast.LENGTH_SHORT).show();
        }

        // ✅ Сохраняем вкладку при повороте экрана
        if (savedInstanceState != null) {
            int selectedItemId = savedInstanceState.getInt("SELECTED_ITEM_ID", R.id.nav_home);
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(selectedItemId);
            }
        }

        // ✅ Современная обработка кнопки "Назад"
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (navController.getCurrentDestination() != null &&
                        navController.getCurrentDestination().getId() != R.id.nav_home) {
                    navController.navigate(R.id.nav_home);
                } else {
                    // если уже на главной — закрываем приложение
                    finish();
                }
            }
        });

        // ✅ Проверка уведомлений при запуске
        checkForNotifications();

        // ✅ Обновляем бейдж уведомлений
        updateNotificationBadge();
    }

    private void checkForNotifications() {
        // Здесь можно проверить новые уведомления с сервера
        // Или показать локальные напоминания

        // Пример: показываем приветственное уведомление
        if (isFirstLaunch()) {
            // 🔥 Используем новый улучшенный метод
            TourNotificationManager.sendSystemNotification(
                    this,
                    "Добро пожаловать в EtnoTour!",
                    "Теперь вы будете получать уведомления:\n• О бронированиях\n• От гидов\n• Напоминания о турах",
                    NotificationService.generateNotificationId()
            );
        }
    }

    private boolean isFirstLaunch() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean firstLaunch = prefs.getBoolean("first_launch", true);
        if (firstLaunch) {
            prefs.edit().putBoolean("first_launch", false).apply();
        }
        return firstLaunch;
    }

    // 🔥 ОБНОВЛЕНИЕ БАДЖА С УВЕДОМЛЕНИЯМИ
    private void updateNotificationBadge() {
        if (bottomNav != null) {
            int unreadCount = NotificationService.getUnreadCount(this);
            BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.navigation_notifications);
            badge.setVisible(unreadCount > 0);
            badge.setNumber(unreadCount);

            // 🔥 Также обновляем если есть непрочитанные уведомления
            if (unreadCount > 0) {
                badge.setBackgroundColor(getResources().getColor(R.color.red));
            }
        }
    }

    // 🔥 ОБРАБОТКА НОВОГО УВЕДОМЛЕНИЯ ИЗВНЕ
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);

        // 🔥 Проверяем если пришли с уведомления
        if (intent.hasExtra("open_notifications") &&
                intent.getBooleanExtra("open_notifications", false)) {

            if (bottomNav != null) {
                bottomNav.postDelayed(() -> {
                    bottomNav.setSelectedItemId(R.id.navigation_notifications);
                    updateNotificationBadge();
                }, 300);
            }

            intent.removeExtra("open_notifications");
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (bottomNav != null) {
            outState.putInt("SELECTED_ITEM_ID", bottomNav.getSelectedItemId());
        }
    }

    private void requestNotificationPermissionIfNeeded() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQ_NOTIF);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_NOTIF) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // разрешение получено — всё ок
                Toast.makeText(this,
                        "✅ Разрешение на уведомления получено",
                        Toast.LENGTH_SHORT).show();
            } else {
                // пользователь отказал — можно показать подсказку
                Toast.makeText(this,
                        "⚠️ Уведомления отключены. Чтобы получать напоминания, разрешите уведомления в настройках.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    // 🔥 ОБНОВЛЕНИЕ БАДЖА ПРИ ВОЗВРАТЕ НА ГЛАВНЫЙ ЭКРАН
    @Override
    protected void onResume() {
        super.onResume();
        updateNotificationBadge();
    }
}