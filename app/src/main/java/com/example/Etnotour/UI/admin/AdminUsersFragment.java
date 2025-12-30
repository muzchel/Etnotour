package com.example.Etnotour.UI.admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.Adapter.AdminUserAdapter;
import com.example.Etnotour.R;
import com.example.Etnotour.model.User;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.network.RetrofitClient;

import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminUsersFragment extends Fragment {
    private RecyclerView recyclerView;
    private AdminUserAdapter adapter;
    private ProgressBar progressBar;
    private List<User> usersList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_users, container, false);

        recyclerView = view.findViewById(R.id.recyclerAdminUsers);
        progressBar = view.findViewById(R.id.progressBarUsers);

        // Проверка, что ProgressBar найден
        if (progressBar == null) {
            // Если ProgressBar не найден, создаем временный
            progressBar = new ProgressBar(getContext());
            Toast.makeText(getContext(), "ProgressBar не найден в layout", Toast.LENGTH_SHORT).show();
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        loadUsers();
        return view;
    }

    private void loadUsers() {
        // Проверяем, что progressBar существует
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }

        ApiService api = RetrofitClient.getClient().create(ApiService.class);
        api.getAllUsers().enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (progressBar != null) {
                    progressBar.setVisibility(View.GONE);
                }

                if (response.isSuccessful() && response.body() != null) {
                    usersList = response.body();
                    setupAdapter();
                } else {
                    Toast.makeText(getContext(), "Ошибка загрузки пользователей", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                if (progressBar != null) {
                    progressBar.setVisibility(View.GONE);
                }
                Toast.makeText(getContext(), "Ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupAdapter() {
        // Используем простой адаптер без listener для начала
        adapter = new AdminUserAdapter(usersList);
        recyclerView.setAdapter(adapter);

        // Или с listener, если адаптер поддерживает
        /*
        adapter = new AdminUserAdapter(usersList, new AdminUserAdapter.UserActionListener() {
            @Override
            public void onChangeRole(User user) {
                showRoleChangeDialog(user);
            }

            @Override
            public void onToggleStatus(User user) {
                // Реализация
            }

            @Override
            public void onDelete(User user) {
                showDeleteUserDialog(user);
            }
        });
        recyclerView.setAdapter(adapter);
        */
    }

    // ... остальные методы остаются без изменений
}