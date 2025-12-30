package com.example.Etnotour.UI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.Etnotour.R;

public class ProfileFragment extends Fragment {

    private TextView textFullName, textEmail, textPhone;
    private Button buttonChangePassword, buttonLogout;
    private ImageView imageProfile;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        textFullName = view.findViewById(R.id.textFullName);
        textEmail = view.findViewById(R.id.textEmail);
        textPhone = view.findViewById(R.id.textPhone);
        buttonChangePassword = view.findViewById(R.id.buttonChangePassword);
        buttonLogout = view.findViewById(R.id.buttonLogout);
        imageProfile = view.findViewById(R.id.imageProfile);

        // Загружаем данные из SharedPreferences
        SharedPreferences prefs = requireActivity().getSharedPreferences("user_prefs", getContext().MODE_PRIVATE);
        String fullName = prefs.getString("fullName", "—");
        String email = prefs.getString("email", "—");
        String phone = prefs.getString("phone", "—");

        textFullName.setText(fullName);
        textEmail.setText(email);
        textPhone.setText(phone);

        // Смена пароля (пока просто сообщение)
        buttonChangePassword.setOnClickListener(v ->
                Toast.makeText(getContext(), "Функция изменения пароля в разработке", Toast.LENGTH_SHORT).show()
        );

        // Выход из аккаунта
        buttonLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply(); // очищаем данные
            Intent intent = new Intent(getContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }
}
