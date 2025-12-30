package com.example.Etnotour.UI.guide;

import android.content.ContentResolver;
import android.content.Intent;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.preference.PreferenceManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.example.Etnotour.R;
import com.example.Etnotour.model.Tour;
import com.example.Etnotour.network.ApiService;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class CreateTourFragment extends Fragment {

    private static final int PICK_IMAGES_REQUEST = 1001;
    private static final String BASE_URL = "https://moodily-trusted-katydid.cloudpub.ru/";

    private EditText editTitle, editDescription, editPrice, editDestination;
    private EditText editStartDate, editEndDate;
    private Button btnCreate, btnAddPhotos;
    private LinearLayout photosLayout;

    private List<Uri> selectedImageUris = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_create_tour_with_photos, container, false);

        editTitle = view.findViewById(R.id.editTitle);
        editDescription = view.findViewById(R.id.editDescription);
        editPrice = view.findViewById(R.id.editPrice);
        editDestination = view.findViewById(R.id.editDestination);
        editStartDate = view.findViewById(R.id.editStartDate);
        editEndDate = view.findViewById(R.id.editEndDate);
        btnCreate = view.findViewById(R.id.btnCreate);
        btnAddPhotos = view.findViewById(R.id.btnAddPhotos);
        photosLayout = view.findViewById(R.id.photosLayout);

        btnAddPhotos.setOnClickListener(v -> pickImages());
        btnCreate.setOnClickListener(v -> createTour());

        return view;
    }

    // 🔥 МЕТОД ДЛЯ СОЗДАНИЯ API SERVICE С ТОКОНОМ
    private ApiService createApiServiceWithAuth() {
        // 🔥 ИСПОЛЬЗУЕМ ТОТ ЖЕ КЛЮЧ КАК В LoginActivity
        SharedPreferences prefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String token = prefs.getString("auth_token", "");

        Log.d("AUTH_DEBUG", "Токен из user_prefs: " +
                (token.isEmpty() ? "ПУСТОЙ!" : token.substring(0, Math.min(20, token.length()))));

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    okhttp3.Request original = chain.request();
                    okhttp3.Request.Builder builder = original.newBuilder();

                    if (!token.isEmpty()) {
                        builder.header("Authorization", "Bearer " + token);
                        Log.d("AUTH_DEBUG", "✅ Токен добавлен в заголовок");
                    } else {
                        Log.d("AUTH_DEBUG", "❌ Токен пустой!");
                    }

                    return chain.proceed(builder.build());
                })
                .readTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
                .connectTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        return retrofit.create(ApiService.class);
    }

    private void pickImages() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Выберите фото"), PICK_IMAGES_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGES_REQUEST && resultCode == getActivity().RESULT_OK) {
            if (data != null) {
                selectedImageUris.clear();
                photosLayout.removeAllViews();

                if (data.getClipData() != null) {
                    int count = data.getClipData().getItemCount();
                    for (int i = 0; i < count; i++) {
                        Uri imageUri = data.getClipData().getItemAt(i).getUri();
                        selectedImageUris.add(imageUri);
                        addPhotoThumbnail(imageUri);
                    }
                } else if (data.getData() != null) {
                    Uri imageUri = data.getData();
                    selectedImageUris.add(imageUri);
                    addPhotoThumbnail(imageUri);
                }

                Toast.makeText(getContext(), "Выбрано фото: " + selectedImageUris.size(), Toast.LENGTH_SHORT).show();
            }
        }
    }
    private byte[] compressImage(byte[] imageBytes, int maxSizeKB) throws IOException {
        Log.d("UPLOAD_DEBUG", "Сжимаем изображение...");
        Log.d("UPLOAD_DEBUG", "Исходный размер: " + imageBytes.length + " bytes (" +
                (imageBytes.length / 1024) + " KB)");

        if (imageBytes.length <= maxSizeKB * 1024) {
            Log.d("UPLOAD_DEBUG", "Изображение уже меньше " + maxSizeKB + " KB, пропускаем сжатие");
            return imageBytes;
        }

        // Декодируем Bitmap
        Bitmap originalBitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
        if (originalBitmap == null) {
            Log.e("UPLOAD_DEBUG", "Не удалось декодировать Bitmap");
            return imageBytes;
        }

        int quality = 90; // Начальное качество
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        byte[] resultBytes = imageBytes; // По умолчанию возвращаем оригинал

        try {
            // Пробуем уменьшить качество пока размер не станет приемлемым
            while (quality > 10) {
                outputStream.reset(); // Очищаем поток

                // Также можно уменьшить размер
                int newWidth = originalBitmap.getWidth();
                int newHeight = originalBitmap.getHeight();

                if (originalBitmap.getWidth() > 1024 || originalBitmap.getHeight() > 1024) {
                    // Уменьшаем размер если слишком большой
                    float scale = Math.min(1024f / originalBitmap.getWidth(), 1024f / originalBitmap.getHeight());
                    newWidth = (int) (originalBitmap.getWidth() * scale);
                    newHeight = (int) (originalBitmap.getHeight() * scale);

                    Bitmap scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, newWidth, newHeight, true);
                    scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream);
                    scaledBitmap.recycle();
                } else {
                    originalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream);
                }

                resultBytes = outputStream.toByteArray();

                // Проверяем размер
                if (resultBytes.length <= maxSizeKB * 1024) {
                    break; // Размер подходит
                }

                quality -= 20; // Уменьшаем качество
            }

            Log.d("UPLOAD_DEBUG", "Сжатый размер: " + resultBytes.length + " bytes (" +
                    (resultBytes.length / 1024) + " KB), качество: " + quality + "%");

        } finally {
            outputStream.close();
            originalBitmap.recycle();
        }

        return resultBytes;
    }
    private void addPhotoThumbnail(Uri imageUri) {
        ImageView imageView = new ImageView(getContext());
        imageView.setImageURI(imageUri);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(150, 150));
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setPadding(8, 8, 8, 8);
        photosLayout.addView(imageView);
    }

    private void createTour() {
        String title = editTitle.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String priceStr = editPrice.getText().toString().trim();
        String destination = editDestination.getText().toString().trim();
        String startDate = editStartDate.getText().toString().trim();
        String endDate = editEndDate.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty() || priceStr.isEmpty() ||
                destination.isEmpty() || startDate.isEmpty() || endDate.isEmpty()) {
            Toast.makeText(getContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);

            Tour tour = new Tour();
            tour.setTitle(title);
            tour.setDescription(description);
            tour.setPrice(price);
            tour.setDestination(destination);
            tour.setStartDate(startDate);
            tour.setEndDate(endDate);

            Log.d("CREATE_TOUR", "Создаю тур: " + title);

            // 🔥 ИСПОЛЬЗУЕМ НАШ МЕТОД С АВТОРИЗАЦИЕЙ
            ApiService apiService = createApiServiceWithAuth();

            apiService.createTour(tour).enqueue(new Callback<Tour>() {
                @Override
                public void onResponse(Call<Tour> call, Response<Tour> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Long createdTourId = response.body().getId();
                        Log.d("CREATE_TOUR", "Тур создан, ID: " + createdTourId);

                        if (!selectedImageUris.isEmpty()) {
                            Toast.makeText(getContext(), "Тур создан! Загружаем фото...", Toast.LENGTH_SHORT).show();

                            // 🔥 Передаем Uri напрямую
                            uploadPhotos(createdTourId);
                        } else {
                            Toast.makeText(getContext(), "✅ Тур создан!", Toast.LENGTH_SHORT).show();
                            clearForm();
                        }
                    } else {
                        Log.e("CREATE_TOUR", "Ошибка: " + response.code());
                        Toast.makeText(getContext(), "Ошибка: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Tour> call, Throwable t) {
                    Log.e("CREATE_TOUR", "Ошибка сети", t);
                    Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                }
            });

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Неверный формат цены", Toast.LENGTH_SHORT).show();
        }
    }

    private void uploadPhotos(Long tourId) {
        int totalPhotos = selectedImageUris.size();
        final int[] uploadedCount = {0};

        Log.d("UPLOAD_DEBUG", "Начинаем загрузку " + totalPhotos + " фото");

        for (Uri imageUri : selectedImageUris) {
            // 🔥 Передаем Uri напрямую
            uploadSinglePhoto(tourId, imageUri, totalPhotos, uploadedCount);
        }
    }

    private void uploadSinglePhoto(Long tourId, Uri imageUri, int totalPhotos, int[] uploadedCount) {
        try {
            Log.d("UPLOAD_DEBUG", "=== STARTING UPLOAD ===");
            Log.d("UPLOAD_DEBUG", "Tour ID: " + tourId);
            Log.d("UPLOAD_DEBUG", "Image URI: " + imageUri.toString());

            // 1. Получаем информацию о файле
            String fileName = getFileNameFromMediaStore(imageUri);
            if (fileName == null) {
                fileName = "image_" + System.currentTimeMillis() + ".jpg";
            }

            // 2. Читаем файл
            InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);
            if (inputStream == null) {
                throw new IOException("Cannot open InputStream from URI");
            }

            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                byteArrayOutputStream.write(buffer, 0, bytesRead);
            }

            inputStream.close();

            byte[] originalBytes = byteArrayOutputStream.toByteArray();
            byteArrayOutputStream.close();

            Log.d("UPLOAD_DEBUG", "Оригинальный размер: " + originalBytes.length + " bytes");

            // 3. 🔥 СЖИМАЕМ ИЗОБРАЖЕНИЕ (максимум 500KB)
            byte[] compressedBytes = compressImage(originalBytes, 500);

            Log.d("UPLOAD_DEBUG", "После сжатия: " + compressedBytes.length + " bytes");

            // 4. Создаем RequestBody
            RequestBody requestFile = RequestBody.create(
                    MediaType.parse("image/jpeg"),
                    compressedBytes
            );

            MultipartBody.Part body = MultipartBody.Part.createFormData(
                    "file",
                    fileName,
                    requestFile
            );

            // 5. Отправляем на сервер
            ApiService apiService = createApiServiceWithAuth();

            apiService.uploadTourPhoto(tourId, body).enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                    uploadedCount[0]++;

                    Log.d("UPLOAD_DEBUG", "Response code: " + response.code());

                    if (response.isSuccessful()) {
                        Map<String, String> result = response.body();
                        if (result != null) {
                            String url = result.get("url");
                            Log.d("UPLOAD_DEBUG", "✅ Успешно! URL: " + url);
                        }
                    } else {
                        Log.e("UPLOAD_DEBUG", "❌ Ошибка сервера: " + response.code());
                    }

                    checkAllUploaded(totalPhotos, uploadedCount[0]);
                }

                @Override
                public void onFailure(Call<Map<String, String>> call, Throwable t) {
                    uploadedCount[0]++;
                    Log.e("UPLOAD_DEBUG", "❌ Сетевая ошибка: " + t.getMessage());
                    checkAllUploaded(totalPhotos, uploadedCount[0]);
                }
            });

        } catch (Exception e) {
            Log.e("UPLOAD_DEBUG", "❌ Общая ошибка: " + e.getMessage());
            e.printStackTrace();
            uploadedCount[0]++;
            checkAllUploaded(totalPhotos, uploadedCount[0]);
        }
    }

    // 🔥 Получаем имя файла через MediaStore
    private String getFileNameFromMediaStore(Uri uri) {
        String fileName = null;
        Cursor cursor = null;

        try {
            String[] projection = {MediaStore.Images.Media.DISPLAY_NAME};
            cursor = requireContext().getContentResolver().query(uri, projection, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                if (nameIndex != -1) {
                    fileName = cursor.getString(nameIndex);
                }
            }
        } catch (Exception e) {
            Log.e("FILE_NAME", "Ошибка получения имени файла", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return fileName;
    }

    // 🔥 Получаем MIME type
    private String getMimeTypeFromUri(Uri uri) {
        String mimeType = null;

        if (requireContext().getContentResolver() != null) {
            mimeType = requireContext().getContentResolver().getType(uri);
        }

        return mimeType != null ? mimeType : "image/jpeg";
    }

    private String getRealPathFromURI(Uri contentUri) {
        // 🔥 Для Android 10+ просто возвращаем null - будем работать с Uri
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return null;
        }

        // Старый способ только для Android < 10
        try {
            String[] proj = { MediaStore.Images.Media.DATA };
            Cursor cursor = getActivity().getContentResolver().query(contentUri, proj, null, null, null);
            if (cursor == null) return null;

            int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            String path = cursor.getString(column_index);
            cursor.close();
            return path;
        } catch (Exception e) {
            Log.e("GET_PATH", "Ошибка получения пути", e);
            return null;
        }
    }

    private void checkAllUploaded(int totalPhotos, int uploadedCount) {
        if (uploadedCount == totalPhotos) {
            getActivity().runOnUiThread(() -> {
                Toast.makeText(getContext(), "✅ Все фото загружены!", Toast.LENGTH_SHORT).show();
                clearForm();
            });
        }
    }

    private void clearForm() {
        editTitle.setText("");
        editDescription.setText("");
        editPrice.setText("");
        editDestination.setText("");
        editStartDate.setText("");
        editEndDate.setText("");
        selectedImageUris.clear();
        photosLayout.removeAllViews();
    }
}