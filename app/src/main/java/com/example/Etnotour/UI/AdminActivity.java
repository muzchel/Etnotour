package com.example.Etnotour.UI;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.Etnotour.R;
import com.example.Etnotour.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // 🔥 Проверка прав администратора
        SessionManager session = new SessionManager(this);
        session.debugPrint(); // Отладка

        if (!session.isAdmin()) {
            Toast.makeText(this,
                    "Доступ запрещен. Ваша роль: " + session.getUserRole(),
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav_admin);

        // Получаем NavHostFragment
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_admin);

        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();

            // Связываем BottomNavigationView с NavController
            NavigationUI.setupWithNavController(bottomNav, navController);

            // Добавляем слушатель для кастомной обработки (если нужно)
            bottomNav.setOnItemSelectedListener(item -> {
                // Можно добавить дополнительную логику здесь
                return NavigationUI.onNavDestinationSelected(item, navController)
                        || super.onOptionsItemSelected(item);
            });
        }
    }
}