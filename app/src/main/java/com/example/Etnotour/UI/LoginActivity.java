package com.example.Etnotour.UI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.Etnotour.R;
import com.example.Etnotour.UI.guide.GuideActivity;
import com.example.Etnotour.model.User;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.network.RetrofitClient;
import com.example.Etnotour.utils.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText editEmail, editPassword;
    private Button btnLogin;
    private TextView btnGoRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);

        btnGoRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        btnLogin.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Введите email и пароль", Toast.LENGTH_SHORT).show();
            return;
        }

        User loginRequest = new User();
        loginRequest.setEmail(email);
        loginRequest.setPassword(password);

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.login(loginRequest).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    Toast.makeText(LoginActivity.this, "Успешный вход", Toast.LENGTH_SHORT).show();

                    // 🔥 Получаем токен из заголовков
                    String authHeader = response.headers().get("Authorization");
                    String token = null;

                    if (authHeader != null && authHeader.startsWith("Bearer ")) {
                        token = authHeader.substring(7);
                    }
                    // Если нет в заголовках, проверяем поле password
                    else if (user.getPassword() != null && user.getPassword().length() > 100) {
                        token = user.getPassword();
                    }

                    // 🔥 Используем SessionManager
                    SessionManager session = new SessionManager(LoginActivity.this);

                    if (token != null) {
                        session.createSession(token, user.getId(), user.getEmail(),
                                user.getRole(), user.getFullName());
                        Log.d("LOGIN_DEBUG", "✅ Session created via SessionManager");
                    } else {
                        // Сохраняем в SharedPreferences как раньше (обратная совместимость)
                        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putLong("user_id", user.getId());
                        editor.putString("email", user.getEmail());
                        editor.putString("phone", user.getPhone());
                        editor.putString("role", user.getRole());
                        editor.putString("fullName", user.getFullName());
                        editor.apply();
                        Log.d("LOGIN_DEBUG", "✅ Data saved to SharedPreferences");
                    }

                    // 🔥 Отладка
                    session.debugPrint();

                    // ✅ Переход в зависимости от роли
                    String userRole = user.getRole();
                    if (userRole == null) userRole = "USER";

                    Intent intent;
                    if ("ADMIN".equalsIgnoreCase(userRole)) {
                        intent = new Intent(LoginActivity.this, com.example.Etnotour.UI.AdminActivity.class);
                    } else if ("GUIDE".equalsIgnoreCase(userRole)) {
                        intent = new Intent(LoginActivity.this, GuideActivity.class);
                    } else {
                        intent = new Intent(LoginActivity.this, com.example.Etnotour.UI.MainActivity.class);
                    }

                    startActivity(intent);
                    finish();

                } else {
                    Toast.makeText(LoginActivity.this, "Неверные данные", Toast.LENGTH_SHORT).show();
                    Log.e("LOGIN_DEBUG", "Ошибка " + response.code() + ": " + response.message());
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("LOGIN_DEBUG", "Ошибка сети", t);
            }
        });
    }

}