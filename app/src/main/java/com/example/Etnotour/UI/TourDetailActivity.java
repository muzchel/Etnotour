package com.example.Etnotour.UI;

import android.Manifest;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.Etnotour.Adapter.PhotoPagerAdapter;
import com.example.Etnotour.Adapter.ReviewAdapter;
import com.example.Etnotour.R;
import com.example.Etnotour.UI.guide.EditTourActivity;
import com.example.Etnotour.UI.guide.TourParticipantsActivity;
import com.example.Etnotour.model.Booking;
import com.example.Etnotour.model.BookingResponse;
import com.example.Etnotour.model.Notification;
import com.example.Etnotour.model.Review;
import com.example.Etnotour.model.Tour;
import com.example.Etnotour.model.User;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.notifications.TourNotificationManager;
import com.example.Etnotour.services.NotificationService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class TourDetailActivity extends AppCompatActivity {

    private TextView textDestination, textPrice, textDates, textDescription;
    private Button buttonBook, buttonBack, buttonManage, buttonPay, buttonCheckBooking;
    private Tour tour;
    private ViewPager2 viewPager;

    private boolean isGuideMode = false;
    private boolean isUserMode = false;
    private boolean isAdminMode = false;

    private Booking currentBooking;
    private boolean hasActiveBooking = false;
    private boolean isCheckingBooking = false;

    private ApiService apiService;
    private RecyclerView recyclerReviews;
    private ReviewAdapter reviewAdapter;
    private TextView textNoReviews;
    private RatingBar ratingBarAverage;
    private TextView textRatingCount;
    private Button btnWriteReview;

    private static final int NOTIFICATION_PERMISSION_CODE = 1002;
    private static final int REQUEST_CODE_REVIEW = 1003;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tour_detail);

        TourNotificationManager.createNotificationChannel(this);
        checkNotificationPermission();

        viewPager = findViewById(R.id.viewPagerTour);
        textDestination = findViewById(R.id.textDestinationDetail);
        textPrice = findViewById(R.id.textPriceDetail);
        textDates = findViewById(R.id.textDates);
        textDescription = findViewById(R.id.textDescription);
        buttonBook = findViewById(R.id.buttonBook);
        buttonBack = findViewById(R.id.buttonBack);
        buttonManage = findViewById(R.id.buttonManage);
        buttonPay = findViewById(R.id.buttonPay);
        buttonCheckBooking = findViewById(R.id.buttonCheckBooking);
        recyclerReviews = findViewById(R.id.recyclerReviews);
        textNoReviews = findViewById(R.id.textNoReviews);
        ratingBarAverage = findViewById(R.id.ratingBarAverage);
        textRatingCount = findViewById(R.id.textRatingCount);
        btnWriteReview = findViewById(R.id.btnWriteReview);

        checkUserRole();
        apiService = createApiServiceWithAuth();

        tour = (Tour) getIntent().getSerializableExtra("tour");
        isGuideMode = getIntent().getBooleanExtra("is_guide_mode", false);

        if (tour != null) {
            textDestination.setText(tour.getTitle());
            textPrice.setText("💸 " + tour.getPrice() + " ₽");
            textDates.setText("📅 " + tour.getStartDate() + " - " + tour.getEndDate());
            textDescription.setText(tour.getDescription());

            List<Object> images = new ArrayList<>();
            if (tour.getImageUrls() != null && !tour.getImageUrls().isEmpty()) {
                for (String imageUrl : tour.getImageUrls()) {
                    String fullImageUrl = fixImageUrl(imageUrl);
                    images.add(fullImageUrl);
                }
            }
            if (images.isEmpty()) {
                images.add(R.drawable.ic_mountain);
            }

            PhotoPagerAdapter adapter = new PhotoPagerAdapter(this, images);
            viewPager.setAdapter(adapter);

            setupReviewsTab();
            setupInitialUI();
            setupButtonsBasedOnRole();
        }

        buttonBook.startAnimation(AnimationUtils.loadAnimation(this, android.R.anim.fade_in));
        if (buttonCheckBooking != null) {
            buttonCheckBooking.startAnimation(AnimationUtils.loadAnimation(this, android.R.anim.fade_in));
        }

        buttonBook.setOnClickListener(v -> makeBooking());
        buttonBack.setOnClickListener(v -> onBackPressed());
        buttonPay.setOnClickListener(v -> openPayment());

        if (buttonCheckBooking != null) {
            buttonCheckBooking.setOnClickListener(v -> checkMyBooking());
        }

        if (buttonManage != null) {
            buttonManage.setOnClickListener(v -> openGuideManagementMenu());
        }

        Button btnShowMap = findViewById(R.id.btnShowMap);
        if (btnShowMap != null) {
            btnShowMap.setOnClickListener(v -> {
                Intent mapIntent = new Intent(this, MapActivity.class);
                mapIntent.putExtra("tour", tour);
                mapIntent.putExtra("is_guide_mode", isGuideMode);
                startActivity(mapIntent);
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tour != null && tour.getId() != null && apiService != null) {
            loadTourReviews();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1001 && resultCode == RESULT_OK) {
            NotificationService.sendPaymentSuccess(this, tour);

            TourNotificationManager.sendSystemNotification(
                    this,
                    "✅ Оплата подтверждена!",
                    "Вы успешно оплатили тур: " + tour.getTitle() + "\nСумма: " + tour.getPrice() + " ₽",
                    generateNotificationId()
            );

            Toast.makeText(this, "✅ Оплата подтверждена!", Toast.LENGTH_SHORT).show();
            buttonPay.setVisibility(View.GONE);
            buttonCheckBooking.setVisibility(View.GONE);
            showAlreadyPaidMessage();
        }

        if (requestCode == REQUEST_CODE_REVIEW && resultCode == RESULT_OK) {
            loadTourReviews();
            Toast.makeText(this, "Отзыв успешно добавлен!", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isUserLoggedIn() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String token = prefs.getString("auth_token", "");
        return token != null && !token.isEmpty();
    }

    private void setupReviewsTab() {
        recyclerReviews = findViewById(R.id.recyclerReviews);
        textNoReviews = findViewById(R.id.textNoReviews);
        ratingBarAverage = findViewById(R.id.ratingBarAverage);
        textRatingCount = findViewById(R.id.textRatingCount);
        btnWriteReview = findViewById(R.id.btnWriteReview);

        if (recyclerReviews != null) {
            recyclerReviews.setLayoutManager(new LinearLayoutManager(this));
            reviewAdapter = new ReviewAdapter(new ArrayList<>());
            recyclerReviews.setAdapter(reviewAdapter);
            recyclerReviews.setVisibility(View.VISIBLE);
            loadTourReviews();
        }

        if (btnWriteReview != null) {
            btnWriteReview.setOnClickListener(v -> {
                if (isUserLoggedIn()) {
                    Intent intent = new Intent(this, WriteReviewActivity.class);
                    intent.putExtra("tourId", tour.getId());
                    intent.putExtra("tourTitle", tour.getTitle());
                    startActivityForResult(intent, REQUEST_CODE_REVIEW);
                } else {
                    Toast.makeText(this, "Войдите, чтобы оставить отзыв", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void loadTourReviews() {
        if (tour == null || tour.getId() == null) return;

        if (textNoReviews != null) {
            textNoReviews.setText("Загрузка отзывов...");
            textNoReviews.setVisibility(View.VISIBLE);
        }

        Log.d("REVIEWS", "Загружаем отзывы для тура ID: " + tour.getId());

        apiService.getTourReviews(tour.getId()).enqueue(new Callback<List<Review>>() {
            @Override
            public void onResponse(Call<List<Review>> call, Response<List<Review>> response) {
                Log.d("REVIEWS", "Ответ от сервера: код=" + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    List<Review> reviews = response.body();
                    Log.d("REVIEWS", "Получено отзывов: " + reviews.size());

                    if (reviewAdapter != null) {
                        reviewAdapter.setReviews(reviews);
                    }

                    runOnUiThread(() -> {
                        if (textNoReviews != null) {
                            if (reviews.isEmpty()) {
                                textNoReviews.setText("Пока нет отзывов. Будьте первым!");
                                textNoReviews.setVisibility(View.VISIBLE);
                            } else {
                                textNoReviews.setVisibility(View.GONE);
                            }
                        }
                        updateAverageRating(reviews);
                        if (recyclerReviews != null && reviewAdapter != null) {
                            reviewAdapter.notifyDataSetChanged();
                        }
                    });

                } else {
                    Log.e("REVIEWS", "Ошибка: " + response.code());
                    runOnUiThread(() -> {
                        if (textNoReviews != null) {
                            textNoReviews.setText("Не удалось загрузить отзывы");
                            textNoReviews.setVisibility(View.VISIBLE);
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<List<Review>> call, Throwable t) {
                Log.e("REVIEWS", "Ошибка загрузки отзывов: " + t.getMessage(), t);
                runOnUiThread(() -> {
                    if (textNoReviews != null) {
                        textNoReviews.setText("Ошибка загрузки отзывов");
                        textNoReviews.setVisibility(View.VISIBLE);
                    }
                });
            }
        });
    }

    private void updateAverageRating(List<Review> reviews) {
        if (reviews == null || reviews.isEmpty()) {
            if (ratingBarAverage != null) ratingBarAverage.setRating(0);
            if (textRatingCount != null) textRatingCount.setText("Нет оценок");
            return;
        }

        double sum = 0;
        for (Review review : reviews) {
            sum += review.getRating();
        }
        double average = sum / reviews.size();

        if (ratingBarAverage != null) {
            ratingBarAverage.setRating((float) average);
        }
        if (textRatingCount != null) {
            textRatingCount.setText(String.format(Locale.getDefault(),
                    "%.1f из 5 (%d отзывов)", average, reviews.size()));
        }
    }

    private void setupInitialUI() {
        if (isUserMode) {
            buttonBook.setVisibility(View.VISIBLE);
            buttonBook.setText("Забронировать");
            buttonBook.setEnabled(true);
            buttonPay.setVisibility(View.GONE);
            if (buttonCheckBooking != null) {
                buttonCheckBooking.setVisibility(View.VISIBLE);
            }
        } else if (isGuideMode || isAdminMode) {
            buttonBook.setVisibility(View.GONE);
            buttonPay.setVisibility(View.GONE);
            if (buttonCheckBooking != null) {
                buttonCheckBooking.setVisibility(View.GONE);
            }
        }
    }

    private void checkMyBooking() {
        if (!isUserMode) return;

        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        long userId = prefs.getLong("user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "Вы не авторизованы", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Проверяем ваше бронирование...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        isCheckingBooking = true;

        apiService.getBookingsByUser(userId).enqueue(new Callback<List<Booking>>() {
            @Override
            public void onResponse(Call<List<Booking>> call, Response<List<Booking>> response) {
                progressDialog.dismiss();
                isCheckingBooking = false;

                if (response.isSuccessful() && response.body() != null) {
                    boolean foundBooking = false;

                    for (Booking booking : response.body()) {
                        if (booking.getTourId() != null &&
                                booking.getTourId() != null &&
                                booking.getTourId().equals(tour.getId())) {

                            currentBooking = booking;
                            foundBooking = true;
                            hasActiveBooking = true;

                            if (booking.getPaymentStatus() != null &&
                                    booking.getPaymentStatus().equalsIgnoreCase("оплачено")) {
                                buttonBook.setVisibility(View.GONE);
                                buttonPay.setVisibility(View.GONE);
                                buttonCheckBooking.setVisibility(View.GONE);
                                showAlreadyPaidMessage();
                                Toast.makeText(TourDetailActivity.this,
                                        "✅ У вас уже оплачен этот тур!",
                                        Toast.LENGTH_SHORT).show();
                            } else {
                                updateUIForUnpaidBooking();
                                Toast.makeText(TourDetailActivity.this,
                                        "✅ У вас есть бронирование этого тура. Можете оплатить.",
                                        Toast.LENGTH_SHORT).show();
                            }
                            break;
                        }
                    }

                    if (!foundBooking) {
                        hasActiveBooking = false;
                        updateUIForNoBooking();
                        Toast.makeText(TourDetailActivity.this,
                                "❌ У вас нет бронирования этого тура",
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    hasActiveBooking = false;
                    updateUIForNoBooking();
                    Toast.makeText(TourDetailActivity.this,
                            "Ошибка проверки бронирования",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Booking>> call, Throwable t) {
                progressDialog.dismiss();
                isCheckingBooking = false;
                Log.e("BOOKING_CHECK", "Ошибка проверки бронирования: " + t.getMessage());
                Toast.makeText(TourDetailActivity.this,
                        "Ошибка сети при проверке бронирования",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) !=
                    android.content.pm.PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] ==
                    android.content.pm.PackageManager.PERMISSION_GRANTED) {
                Log.d("NOTIFICATION_PERM", "Разрешение на уведомления получено");
            } else {
                Toast.makeText(this,
                        "Без разрешения уведомления не будут работать",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void updateUIForNoBooking() {
        runOnUiThread(() -> {
            buttonBook.setVisibility(View.VISIBLE);
            buttonBook.setText("Забронировать");
            buttonBook.setEnabled(true);
            buttonPay.setVisibility(View.GONE);
            if (buttonCheckBooking != null) {
                buttonCheckBooking.setVisibility(View.VISIBLE);
                buttonCheckBooking.setText("🔍 Проверить мое бронирование");
            }
            hasActiveBooking = false;
        });
    }

    private void updateUIForUnpaidBooking() {
        runOnUiThread(() -> {
            buttonBook.setVisibility(View.GONE);
            buttonPay.setVisibility(View.VISIBLE);
            buttonPay.setText("💳 ОПЛАТИТЬ ТУР");
            buttonPay.setEnabled(true);
            if (buttonCheckBooking != null) {
                buttonCheckBooking.setVisibility(View.GONE);
            }

            if (currentBooking != null && currentBooking.getBookedAt() != null) {
                Toast.makeText(this,
                        "Тур забронирован " + currentBooking.getBookedAt() + ". Необходимо оплатить.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showAlreadyPaidMessage() {
        runOnUiThread(() -> {
            TextView paidInfo = findViewById(R.id.textPaidInfo);
            if (paidInfo == null) {
                paidInfo = new TextView(this);
                paidInfo.setId(R.id.textPaidInfo);
                paidInfo.setText("✅ Тур уже оплачен. Ждем вас!");
                paidInfo.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                paidInfo.setTextSize(16);
                paidInfo.setGravity(View.TEXT_ALIGNMENT_CENTER);
                paidInfo.setPadding(0, 16, 0, 0);

                View root = findViewById(R.id.rootLayout);
                if (root instanceof ViewGroup) {
                    ((ViewGroup) root).addView(paidInfo);
                }
            } else {
                paidInfo.setText("✅ Тур уже оплачен. Ждем вас!");
                paidInfo.setVisibility(View.VISIBLE);
            }
        });
    }

    private void checkUserRole() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String userRole = prefs.getString("user_role", "user");

        switch (userRole.toLowerCase()) {
            case "guide":
                isGuideMode = true;
                break;
            case "admin":
                isAdminMode = true;
                break;
            default:
                isUserMode = true;
                break;
        }
    }

    private void setupButtonsBasedOnRole() {
        CardView guideButtonsCard = findViewById(R.id.guideButtonsCard);
        Button btnNotifyParticipants = findViewById(R.id.btnNotifyParticipants);

        if (isGuideMode || isAdminMode) {
            if (guideButtonsCard != null) {
                guideButtonsCard.setVisibility(View.VISIBLE);
                guideButtonsCard.startAnimation(AnimationUtils.loadAnimation(this, android.R.anim.fade_in));
            }

            buttonBook.setVisibility(View.GONE);
            buttonPay.setVisibility(View.GONE);
            if (buttonCheckBooking != null) {
                buttonCheckBooking.setVisibility(View.GONE);
            }

            if (buttonManage != null) {
                buttonManage.setVisibility(View.VISIBLE);
                buttonManage.startAnimation(AnimationUtils.loadAnimation(this, android.R.anim.fade_in));

                if (isGuideMode) {
                    buttonManage.setText("✏️ Управление туром");
                } else if (isAdminMode) {
                    buttonManage.setText("⚙️ Администрирование");
                }
            }

            if (btnNotifyParticipants != null) {
                btnNotifyParticipants.setVisibility(View.VISIBLE);
                btnNotifyParticipants.setOnClickListener(v -> showNotificationDialogForGuide());
                btnNotifyParticipants.startAnimation(AnimationUtils.loadAnimation(this, android.R.anim.fade_in));
                Log.d("SETUP_BUTTONS", "Кнопка уведомлений настроена для гида");
            } else {
                Log.e("SETUP_BUTTONS", "Кнопка уведомлений не найдена!");
            }
        } else {
            if (guideButtonsCard != null) {
                guideButtonsCard.setVisibility(View.GONE);
            }

            if (buttonManage != null) {
                buttonManage.setVisibility(View.GONE);
            }

            if (btnNotifyParticipants != null) {
                btnNotifyParticipants.setVisibility(View.GONE);
            }

            if (buttonCheckBooking != null) {
                buttonCheckBooking.setVisibility(View.VISIBLE);
            }
        }
    }

    private void showNotificationDialogForGuide() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 10);

        TextView titleTextView = new TextView(this);
        titleTextView.setText("📢 Отправить уведомление участникам");
        titleTextView.setTextSize(18);
        titleTextView.setTypeface(null, Typeface.BOLD);
        titleTextView.setTextColor(Color.DKGRAY);
        titleTextView.setGravity(Gravity.CENTER);
        layout.addView(titleTextView);

        TextView subtitleTextView = new TextView(this);
        subtitleTextView.setText("Тур: " + tour.getTitle());
        subtitleTextView.setTextSize(14);
        subtitleTextView.setTextColor(Color.GRAY);
        subtitleTextView.setGravity(Gravity.CENTER);
        subtitleTextView.setPadding(0, 10, 0, 20);
        layout.addView(subtitleTextView);

        final EditText input = new EditText(this);
        input.setHint("Введите сообщение для участников...");
        input.setMinLines(4);
        input.setMaxLines(8);
        input.setGravity(Gravity.TOP | Gravity.START);
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setBackgroundResource(R.drawable.edittext_border);

        int padding = getResources().getDimensionPixelSize(R.dimen.dialog_padding);
        input.setPadding(padding, padding, padding, padding);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 10, 0, 20);
        input.setLayoutParams(params);

        layout.addView(input);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);

        builder.setPositiveButton("📨 Отправить", (dialog, which) -> {
            String message = input.getText().toString().trim();
            if (!message.isEmpty()) {
                sendGuideNotificationToParticipants(message);
            } else {
                Toast.makeText(this, "Введите сообщение", Toast.LENGTH_SHORT).show();
                new Handler().postDelayed(this::showNotificationDialogForGuide, 500);
            }
        });

        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.cancel());

        AlertDialog dialog = builder.create();
        dialog.show();

        input.requestFocus();
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
    }

    private void sendGuideNotificationToParticipants(String message) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) !=
                    android.content.pm.PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(this,
                        "Разрешите уведомления в настройках приложения",
                        Toast.LENGTH_LONG).show();
                return;
            }
        }

        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        Long guideId = prefs.getLong("user_id", -1L);
        String guideName = prefs.getString("user_name", "Гид");

        if (guideId == -1L) {
            Toast.makeText(this, "Ошибка: гид не авторизован", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Отправка сообщения участникам...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        apiService.sendNotificationToTourParticipants(
                tour.getId(),
                message,
                "guide_message"
        ).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                progressDialog.dismiss();

                if (response.isSuccessful()) {
                    showSuccessMessage(guideName);
                    Log.d("GUIDE_NOTIFICATION",
                            "Гид " + guideName + " отправил сообщение участникам тура " + tour.getTitle());
                } else {
                    Toast.makeText(TourDetailActivity.this,
                            "⚠️ Ошибка отправки: " + response.code(),
                            Toast.LENGTH_SHORT).show();
                    sendToParticipantsIndividually(guideId, guideName, message, progressDialog);
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(TourDetailActivity.this,
                        "⚠️ Ошибка сети: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
                sendToParticipantsIndividually(guideId, guideName, message, progressDialog);
            }
        });
    }

    private void sendToParticipantsIndividually(Long guideId, String guideName, String message, ProgressDialog progressDialog) {
        progressDialog.setMessage("Получаем список участников...");
        progressDialog.show();

        apiService.getTourParticipants(tour.getId()).enqueue(new Callback<List<BookingResponse>>() {
            @Override
            public void onResponse(Call<List<BookingResponse>> call, Response<List<BookingResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<BookingResponse> participants = response.body();

                    // 🔥 Теперь participants содержит BookingResponse, а не User
                    // Нужно преобразовать данные для отображения
                    List<String> participantNames = new ArrayList<>();
                    for (BookingResponse booking : participants) {
                        String name = booking.getUserName() != null ?
                                booking.getUserName() : "Неизвестный пользователь";
                        participantNames.add(name);

                        // 🔥 Отправляем уведомление каждому участнику
                        if (booking.getUserId() != null) {
                            sendNotificationToServer(guideId, guideName, booking.getUserId(), message);
                        }
                    }

                    // Обновите UI с participantNames (если нужно)
                    // updateParticipantsUI(participantNames);

                    progressDialog.dismiss();
                    showSuccessMessage(guideName);

                } else {
                    progressDialog.dismiss();
                    saveNotificationLocally(guideName, message);
                }
            }

            @Override
            public void onFailure(Call<List<BookingResponse>> call, Throwable t) {
                progressDialog.dismiss();
                saveNotificationLocally(guideName, message);
            }
        });
    }
    private void sendNotificationToServer(Long guideId, String guideName, Long receiverId, String message) {
        Notification notification = new Notification();

        User sender = new User();
        sender.setId(guideId);
        sender.setFullName(guideName);

        User receiver = new User();
        receiver.setId(receiverId);

        notification.setTitle("📢 Сообщение от гида");
        notification.setMessage(message + "\n\nТур: " + tour.getTitle());
        notification.setType("guide_message");
        notification.setRelatedTourId(tour.getId());

        notification.setCreatedAt(new Date());
        notification.setRead(false);

        Log.d("NOTIFICATION_TO_SEND",
                String.format("Нужно отправить уведомление от %s к %s: %s",
                        guideId, receiverId, message));
    }

    private void createAndSendNotification(Long senderId, Long receiverId, String message) {
        Log.d("NOTIFICATION_TO_SEND",
                String.format("Нужно отправить уведомление от %s к %s: %s",
                        senderId, receiverId, message));
    }

    private void showSuccessMessage(String guideName) {
        String resultMessage = String.format(
                "✅ Сообщение отправлено участникам тура \"%s\"",
                tour.getTitle());

        TourNotificationManager.sendSystemNotification(
                this,
                "Сообщение отправлено",
                resultMessage,
                generateNotificationId()
        );

        Toast.makeText(this, resultMessage, Toast.LENGTH_LONG).show();
    }

    private void saveNotificationLocally(String guideName, String message) {
        SharedPreferences prefs = getSharedPreferences("pending_notifications", MODE_PRIVATE);
        String pendingKey = "pending_" + System.currentTimeMillis();

        String notificationData = String.format("%s|%d|%s|%s|%d",
                guideName,
                tour.getId(),
                tour.getTitle(),
                message,
                System.currentTimeMillis());

        prefs.edit().putString(pendingKey, notificationData).apply();

        TourNotificationManager.sendGuideNotification(
                this,
                guideName,
                "⚠️ Сервер недоступен. Сообщение сохранено локально:\n" + message,
                generateNotificationId()
        );

        Toast.makeText(this,
                "⚠️ Сервер недоступен. Сообщение сохранено локально.",
                Toast.LENGTH_LONG).show();
    }

    private int generateNotificationId() {
        return (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
    }

    private void openPayment() {
        if (currentBooking == null) {
            Toast.makeText(this, "Ошибка: бронирование не найдено", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent paymentIntent = new Intent(this, PaymentActivity.class);
        paymentIntent.putExtra("booking_id", currentBooking.getId());
        paymentIntent.putExtra("tour_title", tour.getTitle());
        paymentIntent.putExtra("tour_price", tour.getPrice());
        startActivityForResult(paymentIntent, 1001);
    }

    private void openGuideManagementMenu() {
        String[] options;
        String title;

        if (isGuideMode) {
            title = "Управление туром (Гид)";
            options = new String[]{
                    "✏️ Редактировать тур",
                    "👥 Просмотреть участников",
                    "📢 Уведомить участников этого тура",
                    "✉️ Отправить личное сообщение",
                    "🗑️ Удалить тур"
            };
        } else if (isAdminMode) {
            title = "Администрирование тура";
            options = new String[]{
                    "✏️ Редактировать тур",
                    "📢 Отправить уведомление всем участникам",
                    "✉️ Отправить личное сообщение любому пользователю",
                    "🗑️ Удалить тур",
                    "📊 Просмотреть статистику"
            };
        } else {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(options, (dialog, which) -> {
                    if (isGuideMode) {
                        handleGuideOption(which);
                    } else if (isAdminMode) {
                        handleAdminOption(which);
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void handleGuideOption(int which) {
        switch (which) {
            case 0:
                Intent editIntent = new Intent(this, EditTourActivity.class);
                editIntent.putExtra("tour_to_edit", tour);
                startActivity(editIntent);
                break;
            case 1:
                Intent participantsIntent = new Intent(this, TourParticipantsActivity.class);
                participantsIntent.putExtra("tour", tour);
                startActivity(participantsIntent);
                break;
            case 2:
                showNotificationDialogForGuide();
                break;
            case 3:
                openPersonalMessageActivity();
                break;
            case 4:
                showDeleteConfirmationDialog();
                break;
        }
    }

    private void handleAdminOption(int which) {
        switch (which) {
            case 0:
                Intent editIntent = new Intent(this, EditTourActivity.class);
                editIntent.putExtra("tour_to_edit", tour);
                startActivity(editIntent);
                break;
            case 1:
                showNotificationDialogForGuide();
                break;
            case 2:
                openPersonalMessageActivity();
                break;
            case 3:
                showDeleteConfirmationDialog();
                break;
            case 4:
                Toast.makeText(this, "Статистика тура (в разработке)", Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private void openPersonalMessageActivity() {
        Intent intent = new Intent(this, PersonalMessageActivity.class);
        startActivity(intent);
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Удаление тура")
                .setMessage("Вы уверены, что хотите удалить тур \"" + tour.getTitle() + "\"?")
                .setPositiveButton("Удалить", (dialog, which) -> deleteTour())
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void deleteTour() {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Удаление тура...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        apiService.deleteTour(tour.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                progressDialog.dismiss();

                if (response.isSuccessful()) {
                    TourNotificationManager.sendSystemNotification(
                            TourDetailActivity.this,
                            "Тур удален",
                            "Тур \"" + tour.getTitle() + "\" был удален",
                            generateNotificationId()
                    );

                    Toast.makeText(TourDetailActivity.this, "✅ Тур успешно удален", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(TourDetailActivity.this,
                            "Ошибка удаления: " + response.code(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(TourDetailActivity.this,
                        "Сетевая ошибка: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void makeBooking() {
        Log.d("BOOKING", "makeBooking вызван!");
        if (isGuideMode || isAdminMode) {
            Toast.makeText(this, "Гиды и админы не могут бронировать туры", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        long userId = prefs.getLong("user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "Ошибка: пользователь не найден", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Подтверждение бронирования")
                .setMessage("Вы уверены, что хотите забронировать тур \"" + tour.getTitle() + "\"?\n\n" +
                        "Цена: " + tour.getPrice() + " ₽\n" +
                        "Дата: " + tour.getStartDate())
                .setPositiveButton("Да, забронировать", (dialog, which) -> processBooking(userId))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void processBooking(long userId) {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Создание бронирования...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        // 🔥 Создаем Booking с ID вместо полных объектов
        Booking booking = new Booking();

        // Устанавливаем только ID тура и пользователя
        booking.setTourId(tour.getId());
        booking.setUserId(userId);

        // Не устанавливаем tour и user объекты!
        // booking.setTour(...) - ❌ НЕ ДЕЛАЙТЕ ЭТОГО!
        // booking.setUser(...) - ❌ НЕ ДЕЛАЙТЕ ЭТОГО!

        booking.setStatus("ожидает подтверждения");
        booking.setPaymentStatus("не оплачено");

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String formattedDate = dateFormat.format(new Date());
        booking.setBookedAt(formattedDate);

        // Достаём токен из SharedPreferences
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String encodedToken = prefs.getString("auth_token", "");
        String token = "Bearer " + encodedToken;

        // Логи для проверки
        Log.d("BOOKING", "processBooking вызван!");
        Log.d("BOOKING", "Token = " + token);
        Log.d("BOOKING", "TourId = " + tour.getId());
        Log.d("BOOKING", "UserId = " + userId);
        Log.d("BOOKING", "Booking JSON (только ID): " + new Gson().toJson(booking));

        // Отправляем POST запрос
        apiService.createBooking(token, booking).enqueue(new Callback<Booking>() {
            @Override
            public void onResponse(Call<Booking> call, Response<Booking> response) {
                progressDialog.dismiss();

                if (response.isSuccessful()) {
                    currentBooking = response.body();
                    hasActiveBooking = true;

                    Toast.makeText(TourDetailActivity.this,
                            "✅ Тур успешно забронирован!\nТеперь вы можете оплатить его.",
                            Toast.LENGTH_LONG).show();

                    updateUIForUnpaidBooking();
                } else {
                    try {
                        String errorBody = response.errorBody().string();
                        Log.e("BOOKING_ERROR", "Ошибка сервера: " + errorBody);
                        Toast.makeText(TourDetailActivity.this,
                                "Ошибка сервера: " + errorBody,
                                Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<Booking> call, Throwable t) {
                progressDialog.dismiss();
                Log.e("BOOKING_ERROR", "Ошибка сети: " + t.getMessage());
                Toast.makeText(TourDetailActivity.this,
                        "Ошибка сети: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String fixImageUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            return "";
        }
        if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
            return imageUrl;
        }
        String baseUrl = "https://moodily-trusted-katydid.cloudpub.ru";
        if (!imageUrl.startsWith("/")) {
            imageUrl = "/" + imageUrl;
        }
        imageUrl = imageUrl.replace("//", "/");
        return baseUrl + imageUrl;
    }

    private ApiService createApiServiceWithAuth() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String token = prefs.getString("auth_token", "");

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    okhttp3.Request original = chain.request();
                    okhttp3.Request.Builder builder = original.newBuilder();

                    if (!token.isEmpty()) {
                        builder.header("Authorization", "Bearer " + token);
                    }

                    return chain.proceed(builder.build());
                })
                .build();

        Gson gson = new GsonBuilder()
                .setLenient()
                .setDateFormat("yyyy-MM-dd'T'HH:mm:ss")
                .create();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://moodily-trusted-katydid.cloudpub.ru/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();

        return retrofit.create(ApiService.class);
    }
}
