package com.example.Etnotour.Adapter;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.R;
import com.example.Etnotour.model.User;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.network.RetrofitClient;
import com.example.Etnotour.utils.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.UserViewHolder> {

    private List<User> userList;
    private UserActionListener listener;

    public interface UserActionListener {
        void onChangeRole(User user);
        void onToggleStatus(User user);
        void onDelete(User user);
    }

    public AdminUserAdapter(List<User> userList) {
        this.userList = userList;
    }

    public AdminUserAdapter(List<User> userList, UserActionListener listener) {
        this.userList = userList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);

        holder.textName.setText(user.getFullName() != null ? user.getFullName() : "Без имени");
        holder.textEmail.setText(user.getEmail());
        holder.textPhone.setText(user.getPhone() != null ? user.getPhone() : "—");
        holder.textRole.setText("Роль: " + (user.getRole() != null ? user.getRole() : "USER"));

        // Статус активности
        updateStatusUI(holder, user);

        // 🔥 КНОПКА ИЗМЕНЕНИЯ РОЛИ
        holder.btnChangeRole.setOnClickListener(v -> {
            if (listener != null) {
                listener.onChangeRole(user);
            } else {
                showRoleChangeDialog(holder, user, position);
            }
        });

        // 🔥 КНОПКА ИЗМЕНЕНИЯ СТАТУСА
        holder.btnToggleStatus.setOnClickListener(v -> {
            if (listener != null) {
                listener.onToggleStatus(user);
            } else {
                toggleUserStatus(holder, user, position);
            }
        });

        // КНОПКА УДАЛЕНИЯ
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(user);
            } else {
                confirmDelete(holder, user, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    private void updateStatusUI(UserViewHolder holder, User user) {
        if (user.isActive()) {
            holder.textStatus.setText("Статус: Активен");
            holder.textStatus.setTextColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.holo_green_dark));
            holder.btnToggleStatus.setText("Заблокировать");
            holder.btnToggleStatus.setBackgroundColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.holo_red_dark));
        } else {
            holder.textStatus.setText("Статус: Заблокирован");
            holder.textStatus.setTextColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.holo_red_dark));
            holder.btnToggleStatus.setText("Активировать");
            holder.btnToggleStatus.setBackgroundColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.holo_green_dark));
        }
    }

    private void toggleUserStatus(UserViewHolder holder, User user, int position) {
        boolean newStatus = !user.isActive();

        // Обновляем локально
        user.setActive(newStatus);
        notifyItemChanged(position);

        // 🔥 Отправляем на сервер
        updateUserStatusOnServer(holder, user.getId(), newStatus, position);
    }

    // 🔥 ДИАЛОГ ИЗМЕНЕНИЯ РОЛИ
    // 🔥 ИСПРАВЛЕННЫЙ ДИАЛОГ ИЗМЕНЕНИЯ РОЛИ
    // 🔥 ВАРИАНТ 2: СПИСОК С КНОПКАМИ (самый понятный)
    private void showRoleChangeDialog(UserViewHolder holder, User user, int position) {
        String currentRole = user.getRole() != null ? user.getRole() : "USER";

        // Создаем кастомный диалог с кнопками
        View dialogView = LayoutInflater.from(holder.itemView.getContext())
                .inflate(R.layout.dialog_change_role, null);

        TextView tvCurrentRole = dialogView.findViewById(R.id.tvCurrentRole);
        Button btnUser = dialogView.findViewById(R.id.btnRoleUser);
        Button btnGuide = dialogView.findViewById(R.id.btnRoleGuide);
        Button btnAdmin = dialogView.findViewById(R.id.btnRoleAdmin);

        tvCurrentRole.setText("Текущая роль: " + currentRole);

        AlertDialog dialog = new AlertDialog.Builder(holder.itemView.getContext())
                .setTitle("Изменить роль для: " + user.getEmail())
                .setView(dialogView)
                .setNegativeButton("Отмена", null)
                .create();

        btnUser.setOnClickListener(v -> {
            confirmRoleChange(holder, user, "USER", currentRole, position, dialog);
        });

        btnGuide.setOnClickListener(v -> {
            confirmRoleChange(holder, user, "GUIDE", currentRole, position, dialog);
        });

        btnAdmin.setOnClickListener(v -> {
            confirmRoleChange(holder, user, "ADMIN", currentRole, position, dialog);
        });

        dialog.show();
    }

    // 🔥 МЕТОД ПОДТВЕРЖДЕНИЯ
    private void confirmRoleChange(UserViewHolder holder, User user, String newRole,
                                   String currentRole, int position, AlertDialog parentDialog) {
        new AlertDialog.Builder(holder.itemView.getContext())
                .setTitle("Подтверждение")
                .setMessage("Изменить роль пользователя:\n" +
                        user.getEmail() + "\n\n" +
                        "С '" + currentRole + "' на '" + newRole + "'?")
                .setPositiveButton("Да, изменить", (dialog, which) -> {
                    updateUserRoleOnServer(holder, user, newRole, position);
                    parentDialog.dismiss();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
    // 🔥 ОБНОВЛЕНИЕ РОЛИ НА СЕРВЕРЕ
    private void updateUserRoleOnServer(UserViewHolder holder, User user, String newRole, int position) {
        // Сохраняем старую роль на случай ошибки
        String oldRole = user.getRole();

        // 🔥 Сначала обновляем локально для быстрого отклика
        user.setRole(newRole);
        holder.textRole.setText("Роль: " + newRole);

        Toast.makeText(holder.itemView.getContext(),
                "Меняем роль...",
                Toast.LENGTH_SHORT).show();

        // 🔥 Отправляем запрос на сервер
        ApiService api = RetrofitClient.getClient(holder.itemView.getContext()).create(ApiService.class);

        // 🔥 Пробуем admin метод
        api.updateUserRoleAdmin(user.getId(), newRole).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(holder.itemView.getContext(),
                            "✅ Роль изменена на: " + newRole,
                            Toast.LENGTH_SHORT).show();
                } else {
                    // 🔥 Если admin метод не работает, пробуем обычный
                    tryRegularMethod(api, user.getId(), newRole, holder, oldRole, position);
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                // Возвращаем старую роль при ошибке
                user.setRole(oldRole);
                notifyItemChanged(position);

                Toast.makeText(holder.itemView.getContext(),
                        "❌ Ошибка сети: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 🔥 РЕЗЕРВНЫЙ МЕТОД - обычный эндпоинт
    private void tryRegularMethod(ApiService api, Long userId, String newRole,
                                  UserViewHolder holder, String oldRole, int position) {
        api.updateUserRole(userId, newRole).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(holder.itemView.getContext(),
                            "✅ Роль изменена (обычный метод)",
                            Toast.LENGTH_SHORT).show();
                } else {
                    // Ошибка - возвращаем старую роль
                    User user = userList.get(position);
                    user.setRole(oldRole);
                    notifyItemChanged(position);

                    Toast.makeText(holder.itemView.getContext(),
                            "❌ Ошибка: " + response.code() + " - " + response.message(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(holder.itemView.getContext(),
                        "❌ Ошибка сети (обычный метод): " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 🔥 ОБНОВЛЕНИЕ СТАТУСА НА СЕРВЕРЕ
    private void updateUserStatusOnServer(UserViewHolder holder, Long userId, boolean newStatus, int position) {
        ApiService api = RetrofitClient.getClient(holder.itemView.getContext()).create(ApiService.class);

        // 🔥 Если нет метода updateUserStatus, используем updateUser
        User user = userList.get(position);
        user.setActive(newStatus);

        api.updateUser(userId, user).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful()) {
                    updateStatusUI(holder, user);
                    Toast.makeText(holder.itemView.getContext(),
                            newStatus ? "✅ Пользователь активирован" : "✅ Пользователь заблокирован",
                            Toast.LENGTH_SHORT).show();
                } else {
                    // Откатываем изменение
                    user.setActive(!newStatus);
                    notifyItemChanged(position);
                    Toast.makeText(holder.itemView.getContext(),
                            "❌ Ошибка изменения статуса: " + response.code(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                // Откатываем изменение
                user.setActive(!newStatus);
                notifyItemChanged(position);
                Toast.makeText(holder.itemView.getContext(),
                        "❌ Ошибка сети: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDelete(UserViewHolder holder, User user, int position) {
        new AlertDialog.Builder(holder.itemView.getContext())
                .setTitle("Удалить пользователя?")
                .setMessage("Вы уверены, что хотите удалить пользователя: " + user.getEmail() + "?")
                .setPositiveButton("Да", (dialog, which) -> deleteUser(holder, user, position))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void deleteUser(UserViewHolder holder, User user, int position) {
        ApiService api = RetrofitClient.getClient(holder.itemView.getContext()).create(ApiService.class);

        // 🔥 Пробуем admin метод
        api.deleteUserAdmin(user.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    userList.remove(position);
                    notifyItemRemoved(position);
                    Toast.makeText(holder.itemView.getContext(), "✅ Пользователь удалён", Toast.LENGTH_SHORT).show();
                } else {
                    // Пробуем обычный метод
                    api.deleteUser(user.getId()).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                userList.remove(position);
                                notifyItemRemoved(position);
                                Toast.makeText(holder.itemView.getContext(), "✅ Пользователь удалён", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(holder.itemView.getContext(),
                                        "❌ Ошибка при удалении: " + response.code(),
                                        Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(holder.itemView.getContext(),
                                    "❌ Ошибка сети: " + t.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(holder.itemView.getContext(),
                        "❌ Ошибка сети: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView textName, textEmail, textPhone, textRole, textStatus;
        Button btnChangeRole, btnToggleStatus, btnDelete;

        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textUserName);
            textEmail = itemView.findViewById(R.id.textUserEmail);
            textPhone = itemView.findViewById(R.id.textUserPhone);
            textRole = itemView.findViewById(R.id.textUserRole);
            textStatus = itemView.findViewById(R.id.textUserStatus);
            btnChangeRole = itemView.findViewById(R.id.btnChangeRole);
            btnToggleStatus = itemView.findViewById(R.id.btnToggleStatus);
            btnDelete = itemView.findViewById(R.id.btnDeleteUser);
        }
    }
}