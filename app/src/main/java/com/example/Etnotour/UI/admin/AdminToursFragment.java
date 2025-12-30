package com.example.Etnotour.UI.admin;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.example.Etnotour.Adapter.AdminTourAdapter;
import com.example.Etnotour.Adapter.PhotoPagerAdapter;
import com.example.Etnotour.R;
import com.example.Etnotour.listeners.AdminTourActionListener;
import com.example.Etnotour.listeners.OnTourActionListener;
import com.example.Etnotour.model.Tour;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.network.RetrofitClient;
import com.example.Etnotour.utils.FileUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminToursFragment extends Fragment {

    private static final int PICK_IMAGE = 1001;

    private List<Uri> selectedImages = new ArrayList<>();

    private RecyclerView recyclerView;
    private Button btnAddTour;
    private AdminTourAdapter tourAdapter;

    private ViewPager2 imagePager;
    private PhotoPagerAdapter pagerAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_tours, container, false);

        recyclerView = view.findViewById(R.id.recyclerAdminTours);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        btnAddTour = view.findViewById(R.id.btnAddTour);
        btnAddTour.setOnClickListener(v -> showAddTourDialog());

        loadTours();
        return view;
    }

    // ==================== Загрузка туров ====================
    private void loadTours() {
        ApiService api = RetrofitClient.getClient().create(ApiService.class);

        api.getTours().enqueue(new Callback<List<Tour>>() {
            @Override
            public void onResponse(Call<List<Tour>> call, Response<List<Tour>> response) {
                if (response.isSuccessful() && response.body() != null) {

                    tourAdapter = new AdminTourAdapter(
                            getContext(),
                            response.body(),
                            new AdminTourActionListener() {
                                @Override
                                public void onEdit(Tour tour) {
                                    showEditTourDialog(tour);
                                }

                                @Override
                                public void onDelete(Tour tour) {
                                    deleteTour(tour.getId());
                                }
                            }
                    );

                    recyclerView.setAdapter(tourAdapter);

                } else {
                    Toast.makeText(getContext(), "Ошибка загрузки туров", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Tour>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ==================== Добавление ====================
    private void showAddTourDialog() {

        selectedImages.clear();

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_tour, null);

        EditText title = dialogView.findViewById(R.id.editTitle);
        EditText dest = dialogView.findViewById(R.id.editDestination);
        EditText price = dialogView.findViewById(R.id.editPrice);
        EditText start = dialogView.findViewById(R.id.editStartDate);
        EditText end = dialogView.findViewById(R.id.editEndDate);
        EditText desc = dialogView.findViewById(R.id.editDescription);

        imagePager = dialogView.findViewById(R.id.imagePager);
        pagerAdapter = new PhotoPagerAdapter(getContext(), new ArrayList<>());
        imagePager.setAdapter(pagerAdapter);

        Button btnPickImage = dialogView.findViewById(R.id.btnPickImage);
        btnPickImage.setOnClickListener(v -> chooseImages());

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setTitle("Добавить тур")
                .setView(dialogView)
                .setPositiveButton("Сохранить", null)
                .setNegativeButton("Отмена", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            save.setOnClickListener(v -> {

                double p = 0;
                try { p = Double.parseDouble(price.getText().toString().trim()); } catch (Exception ignored) {}

                Tour newTour = new Tour();
                newTour.setTitle(title.getText().toString().trim());
                newTour.setDestination(dest.getText().toString().trim());
                newTour.setPrice(p);
                newTour.setStartDate(start.getText().toString().trim());
                newTour.setEndDate(end.getText().toString().trim());
                newTour.setDescription(desc.getText().toString().trim());

                saveTour(newTour, dialog::dismiss);
            });
        });

        dialog.show();
    }

    // ==================== Сохранение нового тура ====================
    private void saveTour(Tour tour, Runnable onComplete) {

        ApiService api = RetrofitClient.getClient().create(ApiService.class);

        api.createTour(tour).enqueue(new Callback<Tour>() {
            @Override
            public void onResponse(Call<Tour> call, Response<Tour> response) {
                if (response.isSuccessful() && response.body() != null) {

                    Tour created = response.body();

                    if (!selectedImages.isEmpty()) {
                        uploadPhotos(created.getId(), () -> {
                            onComplete.run();
                            loadTours();
                        });
                    } else {
                        onComplete.run();
                        loadTours();
                    }
                }
            }

            @Override
            public void onFailure(Call<Tour> call, Throwable t) { }
        });
    }

    // ==================== Редактирование ====================
    private void showEditTourDialog(Tour tour) {

        selectedImages.clear();

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_tour, null);

        EditText title = dialogView.findViewById(R.id.editTitle);
        EditText dest = dialogView.findViewById(R.id.editDestination);
        EditText price = dialogView.findViewById(R.id.editPrice);
        EditText start = dialogView.findViewById(R.id.editStartDate);
        EditText end = dialogView.findViewById(R.id.editEndDate);
        EditText desc = dialogView.findViewById(R.id.editDescription);

        imagePager = dialogView.findViewById(R.id.imagePager);

        List<Object> existingPhotos = new ArrayList<>();
        if (tour.getImageUrls() != null) existingPhotos.addAll(tour.getImageUrls());

        pagerAdapter = new PhotoPagerAdapter(getContext(), existingPhotos);
        imagePager.setAdapter(pagerAdapter);

        title.setText(tour.getTitle());
        dest.setText(tour.getDestination());
        price.setText(String.valueOf(tour.getPrice()));
        start.setText(tour.getStartDate());
        end.setText(tour.getEndDate());
        desc.setText(tour.getDescription());

        Button btnPick = dialogView.findViewById(R.id.btnPickImage);
        btnPick.setOnClickListener(v -> chooseImages());

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setTitle("Редактировать тур")
                .setView(dialogView)
                .setPositiveButton("Сохранить", null)
                .setNegativeButton("Отмена", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);

            save.setOnClickListener(v -> {

                double p = 0;
                try { p = Double.parseDouble(price.getText().toString().trim()); } catch (Exception ignored) {}

                tour.setTitle(title.getText().toString().trim());
                tour.setDestination(dest.getText().toString().trim());
                tour.setPrice(p);
                tour.setStartDate(start.getText().toString().trim());
                tour.setEndDate(end.getText().toString().trim());
                tour.setDescription(desc.getText().toString().trim());

                if (!selectedImages.isEmpty()) {

                    // Удаляем старые фото
                    tour.setImageUrls(new ArrayList<>());

                    uploadPhotos(tour.getId(), () -> {
                        updateTourOnServer(tour);
                        dialog.dismiss();
                    });

                } else {
                    updateTourOnServer(tour);
                    dialog.dismiss();
                }
            });
        });

        dialog.show();
    }

    // ==================== Обновление тура ====================
    private void updateTourOnServer(Tour tour) {
        ApiService api = RetrofitClient.getClient().create(ApiService.class);
        api.updateTour(tour.getId(), tour).enqueue(new Callback<Tour>() {
            @Override
            public void onResponse(Call<Tour> call, Response<Tour> response) {
                loadTours();
            }

            @Override
            public void onFailure(Call<Tour> call, Throwable t) { }
        });
    }

    // ==================== удаление ====================
    private void deleteTour(Long id) {
        ApiService api = RetrofitClient.getClient().create(ApiService.class);
        api.deleteTour(id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                loadTours();
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {}
        });
    }

    // ==================== Выбор изображений ====================
    private void chooseImages() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(Intent.createChooser(intent, "Выберите фотографии"), PICK_IMAGE);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK && data != null) {

            selectedImages.clear();

            if (data.getClipData() != null) {
                int count = data.getClipData().getItemCount();
                for (int i = 0; i < count; i++) {
                    selectedImages.add(data.getClipData().getItemAt(i).getUri());
                }
            } else if (data.getData() != null) {
                selectedImages.add(data.getData());
            }

            List<Object> list = new ArrayList<>(selectedImages);
            pagerAdapter.updatePhotos(list);
        }
    }

    // ==================== Загрузка фото ====================
    private void uploadPhotos(Long tourId, Runnable onSuccess) {

        if (selectedImages.isEmpty()) {
            onSuccess.run();
            return;
        }

        ApiService api = RetrofitClient.getClient().create(ApiService.class);

        int total = selectedImages.size();
        final int[] finished = {0};

        for (Uri uri : selectedImages) {

            String filePath = FileUtils.getPath(getContext(), uri);

            if (filePath != null) {

                File file = new File(filePath);
                RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);

                MultipartBody.Part part =
                        MultipartBody.Part.createFormData("file", file.getName(), requestFile);

                uploadPart(api, tourId, part, total, finished, onSuccess);

            } else try {

                InputStream is = getContext().getContentResolver().openInputStream(uri);

                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                int n;
                byte[] data = new byte[4096];

                while ((n = is.read(data, 0, data.length)) != -1) {
                    buffer.write(data, 0, n);
                }

                buffer.flush();
                byte[] bytes = buffer.toByteArray();
                is.close();

                RequestBody req = RequestBody.create(MediaType.parse("image/*"), bytes);
                MultipartBody.Part part =
                        MultipartBody.Part.createFormData("file", "upload.jpg", req);

                uploadPart(api, tourId, part, total, finished, onSuccess);
            } catch (Exception e) {
                finished[0]++;
                if (finished[0] == total) onSuccess.run();
            }
        }
    }

    private void uploadPart(ApiService api, Long tourId, MultipartBody.Part part,
                            int total, int[] finished, Runnable onSuccess) {

        api.uploadTourPhoto(tourId, part).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {

                finished[0]++;

                if (response.isSuccessful() && response.body() != null) {

                    String url = response.body().get("url");
                    Tour t = findTourById(tourId);

                    if (t != null) {
                        if (t.getImageUrls() == null)
                            t.setImageUrls(new ArrayList<>());
                        t.getImageUrls().add(url);
                    }
                }

                if (finished[0] == total) {
                    selectedImages.clear();
                    onSuccess.run();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {

                finished[0]++;
                if (finished[0] == total) onSuccess.run();
            }
        });
    }

    private Tour findTourById(Long id) {
        if (tourAdapter == null) return null;

        for (Tour t : tourAdapter.getTours()) {
            if (t.getId().equals(id)) return t;
        }
        return null;
    }
}
