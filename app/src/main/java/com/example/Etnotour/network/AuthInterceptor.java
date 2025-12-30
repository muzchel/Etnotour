package com.example.Etnotour.network;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager; // 🔥 Измени эту строку
import android.util.Log;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {
    private Context context;

    public AuthInterceptor(Context context) {
        this.context = context;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();

        // Получаем токен из SharedPreferences
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        String token = prefs.getString("auth_token", null);

        Request.Builder requestBuilder = originalRequest.newBuilder();

        // Если токен есть, добавляем его в заголовок
        if (token != null && !token.isEmpty()) {
            Log.d("AUTH", "Добавляем токен в заголовок: " +
                    (token.length() > 20 ? token.substring(0, 20) + "..." : token));
            requestBuilder.header("Authorization", "Bearer " + token);
        } else {
            Log.d("AUTH", "Токен не найден в SharedPreferences!");
        }

        Request newRequest = requestBuilder.build();
        return chain.proceed(newRequest);
    }
}