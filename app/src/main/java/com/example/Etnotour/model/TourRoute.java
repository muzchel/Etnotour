package com.example.Etnotour.model;

import java.io.Serializable;
import java.util.List;
import com.google.gson.annotations.SerializedName;

public class TourRoute implements Serializable {
    private Long id;
    private Long tourId;

    @SerializedName("points")  // Важно для GSON!
    private List<RoutePoint> points;

    private Double totalDistance;
    private Integer estimatedTime;
    private String polyline;

    // Конструкторы
    public TourRoute() {}
    public TourRoute(Long tourId) { this.tourId = tourId; }

    // Геттеры/сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTourId() { return tourId; }
    public void setTourId(Long tourId) { this.tourId = tourId; }

    public List<RoutePoint> getPoints() { return points; }
    public void setPoints(List<RoutePoint> points) { this.points = points; }

    public Double getTotalDistance() { return totalDistance; }
    public void setTotalDistance(Double totalDistance) { this.totalDistance = totalDistance; }

    public Integer getEstimatedTime() { return estimatedTime; }
    public void setEstimatedTime(Integer estimatedTime) { this.estimatedTime = estimatedTime; }

    public String getPolyline() { return polyline; }
    public void setPolyline(String polyline) { this.polyline = polyline; }

    // ============================================
    // ИЗМЕНИТЕ ВНУТРЕННИЙ КЛАСС RoutePoint!
    // ============================================
    public static class RoutePoint implements Serializable {
        private Double latitude;
        private Double longitude;
        private String name;
        private String description;

        @SerializedName("pointOrder")  // ← ЭТО ВАЖНО! Совпадает с бэкендом
        private Integer pointOrder;     // ← переименуйте с "order" на "pointOrder"

        private String type;

        public RoutePoint() {}

        public RoutePoint(Double latitude, Double longitude, String name) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.name = name;
            this.type = "checkpoint";
        }

        // Геттеры и сеттеры
        public Double getLatitude() { return latitude; }
        public void setLatitude(Double latitude) { this.latitude = latitude; }

        public Double getLongitude() { return longitude; }
        public void setLongitude(Double longitude) { this.longitude = longitude; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        // Измените эти методы!
        public Integer getPointOrder() { return pointOrder; }  // ← getPointOrder
        public void setPointOrder(Integer pointOrder) { this.pointOrder = pointOrder; }  // ← setPointOrder

        // Добавьте старые геттеры для совместимости с существующим кодом
        public Integer getOrder() { return pointOrder; }  // ← для совместимости
        public void setOrder(Integer order) { this.pointOrder = order; }  // ← для совместимости

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
    }
}