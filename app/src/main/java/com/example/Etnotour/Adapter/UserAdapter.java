package com.example.Etnotour.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.R;
import com.example.Etnotour.model.User;

import java.util.ArrayList;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    private List<User> users;
    private List<User> selectedUsers = new ArrayList<>();
    private boolean isMultiSelect;

    public UserAdapter(List<User> users, boolean isMultiSelect) {
        this.users = users != null ? users : new ArrayList<>();
        this.isMultiSelect = isMultiSelect;
    }

    public void setUsers(List<User> users) {
        this.users = users != null ? users : new ArrayList<>();
        notifyDataSetChanged();
    }

    public List<User> getSelectedUsers() {
        return selectedUsers;
    }

    public void clearSelection() {
        selectedUsers.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = users.get(position);
        holder.bind(user);

        // Обработка выбора
        holder.checkBox.setChecked(selectedUsers.contains(user));

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!selectedUsers.contains(user)) {
                    selectedUsers.add(user);
                }
            } else {
                selectedUsers.remove(user);
            }
        });

        // Клик по всему элементу
        holder.itemView.setOnClickListener(v -> {
            holder.checkBox.setChecked(!holder.checkBox.isChecked());
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private TextView textUserName;
        private TextView textUserEmail;
        private TextView textUserPhone;
        private TextView textUserRole;
        private CheckBox checkBox;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textUserName = itemView.findViewById(R.id.textUserName);
            textUserEmail = itemView.findViewById(R.id.textUserEmail);
            textUserPhone = itemView.findViewById(R.id.textUserPhone);
            textUserRole = itemView.findViewById(R.id.textUserRole);
            checkBox = itemView.findViewById(R.id.checkBox);
        }

        public void bind(User user) {
            // Используем fullName из вашей модели
            String displayName = user.getFullName();
            if (displayName == null || displayName.isEmpty()) {
                displayName = user.getUsername(); // Если нет fullName, используем username
            }
            textUserName.setText(displayName);

            textUserEmail.setText(user.getEmail() != null ? user.getEmail() : "Нет email");
            textUserPhone.setText(user.getPhone() != null ? user.getPhone() : "Нет телефона");

            // Отображаем роль пользователя
            String role = user.getRole();
            if (role != null) {
                switch (role.toLowerCase()) {
                    case "guide":
                        textUserRole.setText("🧭 Гид");
                        break;
                    case "admin":
                        textUserRole.setText("👑 Админ");
                        break;
                    default:
                        textUserRole.setText("👤 Пользователь");
                        break;
                }
            } else {
                textUserRole.setText("👤 Пользователь");
            }
        }
    }
}