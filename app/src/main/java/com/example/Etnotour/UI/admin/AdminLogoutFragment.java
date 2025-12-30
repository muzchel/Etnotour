package com.example.Etnotour.UI.admin;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.Etnotour.R;
import com.example.Etnotour.UI.LoginActivity;
import com.google.android.material.button.MaterialButton;

public class AdminLogoutFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_logout, container, false);

        MaterialButton btnLogout = view.findViewById(R.id.btnLogout);

        btnLogout.setOnClickListener(v -> {
            // Очистка данных пользователя
            SharedPreferences prefs = requireActivity().getSharedPreferences("user_prefs", requireContext().MODE_PRIVATE);
            prefs.edit().clear().apply();

            Toast.makeText(requireContext(), "Вы вышли из системы", Toast.LENGTH_SHORT).show();

            // Переход на экран входа
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }
}
