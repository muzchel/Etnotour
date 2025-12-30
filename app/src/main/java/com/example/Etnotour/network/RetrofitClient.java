package com.example.Etnotour.network;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    // 🔥 ИЗМЕНИТЕ С private НА public
    public static final String BASE_URL = "https://moodily-trusted-katydid.cloudpub.ru/";
    private static Retrofit retrofit;
    private static OkHttpClient okHttpClient;

    // Имя файла SharedPreferences
    private static final String PREF_NAME = "EtnoTourSession";
    private static final String KEY_TOKEN = "auth_token";

    // 🔥 Основной метод получения клиента
    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(getOkHttpClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    // 🔥 Метод с передачей контекста (для получения токена)
    public static Retrofit getClient(Context context) {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(getOkHttpClient(context))
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    private static OkHttpClient getOkHttpClient() {
        return getOkHttpClient(null);
    }

    private static OkHttpClient getOkHttpClient(Context context) {
        if (okHttpClient == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient.Builder builder = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .readTimeout(120, TimeUnit.SECONDS)
                    .connectTimeout(120, TimeUnit.SECONDS)
                    .writeTimeout(120, TimeUnit.SECONDS);

            // 🔥 ДОБАВЛЯЕМ ИНТЕРЦЕПТОР ДЛЯ АВТОРИЗАЦИИ
            builder.addInterceptor(chain -> {
                Request original = chain.request();
                Request.Builder requestBuilder = original.newBuilder();

                // Получаем токен
                String token = null;
                if (context != null) {
                    token = getAuthToken(context);
                }

                // Если токен есть, добавляем в заголовок
                if (token != null && !token.isEmpty()) {
                    requestBuilder.header("Authorization", "Bearer " + token);
                }

                return chain.proceed(requestBuilder.build());
            });

            okHttpClient = builder.build();
        }
        return okHttpClient;
    }

    // 🔥 Метод для получения токена из SharedPreferences
    private static String getAuthToken(Context context) {
        try {
            SharedPreferences pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            return pref.getString(KEY_TOKEN, null);
        } catch (Exception e) {
            return null;
        }
    }

    // 🔥 Метод для получения ApiService
    public static ApiService getApiService() {
        return getClient().create(ApiService.class);
    }

    // 🔥 Метод для получения ApiService с контекстом
    public static ApiService getApiService(Context context) {
        return getClient(context).create(ApiService.class);
    }
}