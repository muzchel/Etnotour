package com.example.Etnotour.UI;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.Etnotour.R;
import com.example.Etnotour.model.Tour;
import com.example.Etnotour.model.TourRoute;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.network.RetrofitClient;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.OnMapsSdkInitializedCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "MapActivity";
    private GoogleMap googleMap;
    private Tour tour;
    private boolean isGuideMode = false;

    private LinearLayout panelGuideControls;
    private LinearLayout panelUserInfo;
    private Button btnAddPoint, btnRemovePoint, btnSaveRoute, btnCancel;
    private TextView txtRouteInfo, txtDistance, txtDuration;
    private Button btnBack;

    private List<LatLng> routePoints = new ArrayList<>();
    private List<Marker> markers = new ArrayList<>();
    private Polyline currentRoute;
    private static final int LOCATION_PERMISSION_CODE = 100;

    private ApiService apiService;
    private Button btnDeleteRoute;
    private Button btnUpdateRoute;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_google);
        try {
            MapsInitializer.initialize(this, MapsInitializer.Renderer.LATEST,
                    new OnMapsSdkInitializedCallback() {
                        @Override
                        public void onMapsSdkInitialized(MapsInitializer.Renderer renderer) {
                            Log.d(TAG, "✅ Maps SDK инициализирован с рендерером: " + renderer);
                            Toast.makeText(MapActivity.this, "Карта инициализирована", Toast.LENGTH_SHORT).show();
                        }
                    });
        } catch (Exception e) {
            Log.e(TAG, "❌ Ошибка инициализации Maps: " + e.getMessage());
            e.printStackTrace();
        }

        // 2. Проверка Google Play Services
        GoogleApiAvailability api = GoogleApiAvailability.getInstance();
        int status = api.isGooglePlayServicesAvailable(this);

        if (status == ConnectionResult.SUCCESS) {
            Log.d(TAG, "✅ Google Play Services доступны");
        } else {
            Log.e(TAG, "❌ Google Play Services недоступны. Код: " + status);
            api.getErrorDialog(this, status, 1001).show();
            return;
        }
        tour = (Tour) getIntent().getSerializableExtra("tour");
        isGuideMode = getIntent().getBooleanExtra("is_guide_mode", false);

        apiService = RetrofitClient.getApiService();

        initViews();
        setupMap();
        setupUI();
        checkLocationPermission();
    }

    private void initViews() {
        panelGuideControls = findViewById(R.id.panelGuideControls);
        panelUserInfo = findViewById(R.id.panelUserInfo);
        btnDeleteRoute = findViewById(R.id.btnDeleteRoute);
        btnUpdateRoute = findViewById(R.id.btnUpdateRoute);

        btnAddPoint = findViewById(R.id.btnAddPoint);
        btnRemovePoint = findViewById(R.id.btnRemovePoint);
        btnSaveRoute = findViewById(R.id.btnSaveRoute);
        btnCancel = findViewById(R.id.btnCancel);

        txtRouteInfo = findViewById(R.id.txtRouteInfo);
        txtDistance = findViewById(R.id.txtDistance);
        txtDuration = findViewById(R.id.txtDuration);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupMap() {
        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);

        if (mapFragment == null) {
            Toast.makeText(this, "Ошибка: карта не найдена", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        mapFragment.getMapAsync(this);
    }

    public void onMapReady(@NonNull GoogleMap googleMap) {
        this.googleMap = googleMap;

        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setCompassEnabled(true);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            googleMap.getUiSettings().setMyLocationButtonEnabled(true);
            googleMap.setMyLocationEnabled(true);
        }

        // Центр по умолчанию
        LatLng moscow = new LatLng(55.751574, 37.573856);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(moscow, 12));

        if (isGuideMode) {
            setupMapClickListener();
        }

        // Всегда загружаем с сервера
        loadRouteFromServer();
    }

    private void setupMapClickListener() {
        googleMap.setOnMapClickListener(latLng -> {
            if (isGuideMode) {
                addRoutePoint(latLng);
            }
        });
    }

    private void showDemoRoute() {
        // Проверяем, не загружен ли уже маршрут
        if (!routePoints.isEmpty()) {
            Log.d(TAG, "Пропускаем демо-маршрут, так как уже есть точки");
            return;
        }

        Log.d(TAG, "Показываем демо-маршрут");
        routePoints.clear();
        clearMarkers();

        routePoints.add(new LatLng(55.751574, 37.573856));
        routePoints.add(new LatLng(55.796127, 37.702152));
        routePoints.add(new LatLng(55.729038, 37.629568));

        for (int i = 0; i < routePoints.size(); i++) {
            Marker marker = googleMap.addMarker(new MarkerOptions()
                    .position(routePoints.get(i))
                    .title("Демо точка " + (i + 1))
                    .snippet("Только для примера")
                    .icon(BitmapDescriptorFactory.defaultMarker(
                            i == 0 ? BitmapDescriptorFactory.HUE_RED :
                                    i == routePoints.size() - 1 ? BitmapDescriptorFactory.HUE_GREEN :
                                            BitmapDescriptorFactory.HUE_BLUE)));
            markers.add(marker);
        }

        drawRoute();
        updateRouteInfo();

        Toast.makeText(this, "Демо-маршрут (реальный маршрут не найден)", Toast.LENGTH_LONG).show();
    }

    private void addRoutePoint(LatLng point) {
        routePoints.add(point);

        Marker marker = googleMap.addMarker(new MarkerOptions()
                .position(point)
                .title("Точка " + (routePoints.size()))
                .snippet("Добавлена вручную")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));

        markers.add(marker);

        if (routePoints.size() >= 2) {
            drawRoute();
        }

        updateRouteInfo();
    }

    private void drawRoute() {
        if (currentRoute != null) currentRoute.remove();

        if (routePoints.size() >= 2) {
            currentRoute = googleMap.addPolyline(new PolylineOptions()
                    .addAll(routePoints)
                    .width(8)
                    .color(Color.parseColor("#4CAF50"))
                    .geodesic(true));
        }
    }

    private void clearMarkers() {
        for (Marker marker : markers) marker.remove();
        markers.clear();
    }

    private void updateRouteInfo() {
        if (routePoints.size() < 2) {
            txtDistance.setText("Расстояние: добавьте минимум 2 точки");
            txtDuration.setText("Время: --");
            return;
        }

        double totalDistance = calculateRouteDistance();
        txtDistance.setText(String.format("Расстояние: %.1f км", totalDistance));

        int hours = (int) (totalDistance / 4);
        if (hours == 0 && totalDistance > 0) hours = 1;
        txtDuration.setText(String.format("Примерное время: %d час%s", hours, hours > 1 ? "а" : ""));
    }

    private double calculateRouteDistance() {
        double total = 0;
        for (int i = 0; i < routePoints.size() - 1; i++) {
            total += calculateDistance(
                    routePoints.get(i).latitude, routePoints.get(i).longitude,
                    routePoints.get(i + 1).latitude, routePoints.get(i + 1).longitude
            );
        }
        return total;
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon/2) * Math.sin(dLon/2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        return R * c;
    }

    private void setupUI() {
        if (isGuideMode) {
            panelGuideControls.setVisibility(View.VISIBLE);
            panelUserInfo.setVisibility(View.GONE);

            btnRemovePoint.setOnClickListener(v -> {
                if (!routePoints.isEmpty()) {
                    routePoints.remove(routePoints.size() - 1);
                    if (!markers.isEmpty()) {
                        markers.remove(markers.size() - 1).remove();
                    }
                    drawRoute();
                    updateRouteInfo();
                }
            });

            btnSaveRoute.setOnClickListener(v -> saveRoute());
            btnCancel.setOnClickListener(v -> finish());

        } else {
            panelGuideControls.setVisibility(View.GONE);
            panelUserInfo.setVisibility(View.VISIBLE);

            if (tour != null) {
                txtRouteInfo.setText("Маршрут: " + tour.getTitle());
            }
            updateRouteInfo();
            btnBack.setOnClickListener(v -> finish());
        }
        btnUpdateRoute.setOnClickListener(v -> updateRoute());

        btnDeleteRoute.setOnClickListener(v -> {
            apiService.deleteTourRoute(tour.getId()).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(MapActivity.this, "Маршрут удален", Toast.LENGTH_SHORT).show();
                        routePoints.clear();
                        clearMarkers();
                        drawRoute();
                        updateRouteInfo();
                    } else {
                        Toast.makeText(MapActivity.this, "Ошибка удаления маршрута", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(MapActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

    }
    private void updateRoute() {
        if (routePoints.size() < 2) {
            Toast.makeText(this, "Добавьте минимум 2 точки", Toast.LENGTH_SHORT).show();
            return;
        }

        List<TourRoute.RoutePoint> points = new ArrayList<>();
        for (int i = 0; i < routePoints.size(); i++) {
            LatLng latLng = routePoints.get(i);
            TourRoute.RoutePoint point = new TourRoute.RoutePoint(
                    latLng.latitude,
                    latLng.longitude,
                    "Точка " + (i + 1)
            );
            point.setPointOrder(i);  // ← setPointOrder вместо setOrder
            points.add(point);
        }

        TourRoute route = new TourRoute(tour.getId());
        route.setPoints(points);
        route.setTotalDistance(calculateRouteDistance());
        int estimatedMinutes = (int)(calculateRouteDistance() / 4 * 60);
        route.setEstimatedTime(estimatedMinutes);

        apiService.updateTourRoute(tour.getId(), route).enqueue(new Callback<TourRoute>() {
            @Override
            public void onResponse(Call<TourRoute> call, Response<TourRoute> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MapActivity.this, "✅ Маршрут обновлен!", Toast.LENGTH_SHORT).show();
                } else {
                    Log.e(TAG, "Ошибка обновления: " + response.code());
                    Toast.makeText(MapActivity.this, "Ошибка обновления маршрута", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TourRoute> call, Throwable t) {
                Toast.makeText(MapActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveRoute() {
        if (routePoints.size() < 2) {
            Toast.makeText(this, "Добавьте минимум 2 точки", Toast.LENGTH_SHORT).show();
            return;
        }

        // Преобразуем LatLng → RoutePoint
        List<TourRoute.RoutePoint> points = new ArrayList<>();
        for (int i = 0; i < routePoints.size(); i++) {
            LatLng latLng = routePoints.get(i);
            TourRoute.RoutePoint point = new TourRoute.RoutePoint(
                    latLng.latitude,
                    latLng.longitude,
                    "Точка " + (i + 1)
            );
            point.setPointOrder(i);  // ← ИСПОЛЬЗУЙТЕ setPointOrder вместо setOrder!
            points.add(point);
        }

        // Создаём объект маршрута
        TourRoute route = new TourRoute(tour.getId());
        route.setPoints(points);
        route.setTotalDistance(calculateRouteDistance());
        int estimatedMinutes = (int)(calculateRouteDistance() / 4 * 60);
        route.setEstimatedTime(estimatedMinutes);

        // Вызов API
        apiService.saveTourRoute(tour.getId(), route).enqueue(new Callback<TourRoute>() {
            @Override
            public void onResponse(Call<TourRoute> call, Response<TourRoute> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MapActivity.this, "✅ Маршрут сохранен!", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Маршрут сохранен на сервере");
                    tour.setHasRoute(true);  // Устанавливаем флаг
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Log.e(TAG, "Ошибка сохранения: " + response.code() + " " + response.message());
                    Toast.makeText(MapActivity.this, "Ошибка: " + response.code(), Toast.LENGTH_SHORT).show();

                    // Логируем тело ошибки
                    try {
                        String errorBody = response.errorBody().string();
                        Log.e(TAG, "Тело ошибки: " + errorBody);
                    } catch (IOException e) {
                        Log.e(TAG, "Не удалось прочитать тело ошибки", e);
                    }
                }
            }

            @Override
            public void onFailure(Call<TourRoute> call, Throwable t) {
                Toast.makeText(MapActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Ошибка сохранения маршрута", t);
            }
        });
    }
    private void loadRouteFromServer() {
        apiService.getTourRoute(tour.getId()).enqueue(new Callback<TourRoute>() {
            @Override
            public void onResponse(Call<TourRoute> call, Response<TourRoute> response) {
                if (response.isSuccessful() && response.body() != null) {
                    TourRoute route = response.body();
                    routePoints.clear();
                    clearMarkers();

                    if (route.getPoints() != null && !route.getPoints().isEmpty()) {
                        Log.d(TAG, "Загружен маршрут с сервера. Точек: " + route.getPoints().size());

                        // Сортируем точки по порядку
                        List<TourRoute.RoutePoint> sortedPoints = new ArrayList<>(route.getPoints());
                        sortedPoints.sort(Comparator.comparingInt(p -> p.getPointOrder() != null ? p.getPointOrder() : 0));

                        for (TourRoute.RoutePoint p : sortedPoints) {
                            LatLng latLng = new LatLng(p.getLatitude(), p.getLongitude());
                            routePoints.add(latLng);

                            Marker marker = googleMap.addMarker(new MarkerOptions()
                                    .position(latLng)
                                    .title(p.getName())
                                    .snippet(p.getDescription()));
                            markers.add(marker);
                        }

                        drawRoute();
                        updateRouteInfo();
                        Toast.makeText(MapActivity.this, "Маршрут загружен с сервера", Toast.LENGTH_SHORT).show();
                    } else {
                        Log.d(TAG, "Маршрут на сервере пустой");
                        // Не показываем демо, просто оставляем пустую карту
                    }
                } else if (response.code() == 404) {
                    Log.d(TAG, "Маршрут не найден на сервере (404)");
                    // Маршрута нет на сервере - это нормально
                } else {
                    Log.e(TAG, "Ошибка загрузки маршрута: " + response.code());
                    Toast.makeText(MapActivity.this, "Ошибка загрузки маршрута", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TourRoute> call, Throwable t) {
                Log.e(TAG, "Ошибка сети при загрузке маршрута: " + t.getMessage());
                Toast.makeText(MapActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
                // Не показываем демо при ошибке сети!
            }
        });
    }

            private void checkLocationPermission() {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                            != PackageManager.PERMISSION_GRANTED) {
                        Log.d(TAG, "Разрешение на геолокацию не предоставлено");
                    }
                }
            }

            @Override
            public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
            @NonNull int[] grantResults) {
                super.onRequestPermissionsResult(requestCode, permissions, grantResults);
                if (requestCode == LOCATION_PERMISSION_CODE) {
                    if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                        if (googleMap != null) {
                            try {
                                googleMap.setMyLocationEnabled(true);
                                googleMap.getUiSettings().setMyLocationButtonEnabled(true);
                                Toast.makeText(this, "Геолокация включена", Toast.LENGTH_SHORT).show();
                                Log.d(TAG, "Геолокация активирована после получения разрешения");
                            } catch (SecurityException e) {
                                Log.e(TAG, "SecurityException после получения разрешения: " + e.getMessage());
                            }
                        }
                    } else {
                        Toast.makeText(this, "Разрешение на геолокацию отклонено", Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "Пользователь отказал в разрешении на геолокацию");
                    }
                }
            }
        }
