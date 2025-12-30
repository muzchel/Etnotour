package com.example.Etnotour.network;

import com.example.Etnotour.model.Booking;
import com.example.Etnotour.model.BookingResponse;
import com.example.Etnotour.model.Guide;
import com.example.Etnotour.model.Notification;
import com.example.Etnotour.model.Review;
import com.example.Etnotour.model.Statistics;
import com.example.Etnotour.model.Tour;
import com.example.Etnotour.model.TourRoute;
import com.example.Etnotour.model.User;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // 🔥 АВТОРИЗАЦИЯ И ПОЛЬЗОВАТЕЛИ
    @POST("/api/users/register")
    Call<Void> registerUser(@Body User user);

    @POST("/api/users/login")
    Call<User> login(@Body User user);

    @GET("/api/users/{id}")
    Call<User> getUserById(@Path("id") long id);

    @GET("/api/users/byEmail")
    Call<User> getUserByEmail(@Query("email") String email);

    @PUT("/api/users/{id}/password")
    Call<Void> updatePassword(@Path("id") long id, @Query("newPassword") String newPassword);

    @PUT("/api/users/updatePassword")
    Call<Void> updatePassword(@Query("email") String email, @Query("newPassword") String newPassword);

    @GET("/api/users/all")
    Call<List<User>> getAllUsers();

    @DELETE("/api/users/{id}")
    Call<Void> deleteUser(@Path("id") Long id);

    @PUT("/api/users/{id}/role")
    Call<Void> updateUserRole(@Path("id") Long id, @Query("role") String role);

    @PUT("/api/users/{id}")
    Call<User> updateUser(@Path("id") Long id, @Body User user);

    // 🔥 ТУРЫ
    @GET("/api/tours")
    Call<List<Tour>> getTours();

    @GET("/api/tours/my-tours")
    Call<List<Tour>> getMyTours();

    @POST("/api/tours")
    Call<Tour> createTour(@Body Tour tour);

    @PUT("/api/tours/{id}")
    Call<Tour> updateTour(@Path("id") Long id, @Body Tour tour);

    @DELETE("/api/tours/{id}")
    Call<Void> deleteTour(@Path("id") Long id);

    @Multipart
    @POST("/api/tours/{id}/upload")
    Call<Map<String, String>> uploadTourPhoto(
            @Path("id") Long id,
            @Part MultipartBody.Part file
    );

    @DELETE("/api/tours/{id}/photos")
    Call<Void> deleteAllTourPhotos(@Path("id") Long id);

    // 🔥 ГИДЫ
    @POST("/api/guides/register/{userId}")
    Call<Void> registerAsGuide(@Path("userId") long userId);

    @GET("/api/guides/by-user/{userId}")
    Call<Guide> getGuideByUserId(@Path("userId") long userId);

    @GET("/api/guides/{guideId}/tours")
    Call<List<Tour>> getGuideTours(@Path("guideId") long guideId);

    // 🔥 БРОНИРОВАНИЯ
    @GET("/api/bookings")
    Call<List<Booking>> getAllBookings();

    @POST("/api/bookings")
    Call<Booking> createBooking(
            @Header("Authorization") String token,
            @Body Booking booking
    );

    @GET("/api/bookings/user/{userId}")
    Call<List<Booking>> getBookingsByUser(@Path("userId") long userId);

    // 🔥 ЗАКОММЕНТИРУЙТЕ ИЛИ УДАЛИТЕ ЭТОТ МЕТОД (Он использует Booking вместо BookingResponse)
    // @GET("/api/bookings/guide/tours/{tourId}")
    // Call<List<Booking>> getBookingsForGuideTour(@Path("tourId") Long tourId);

    // 🔥 ЗАМЕНИТЕ ЕГО НА ЭТОТ (использует BookingResponse)
    @GET("/api/bookings/guide/tours/{tourId}")
    Call<List<BookingResponse>> getTourParticipants(
            @Path("tourId") Long tourId
    );

    @PUT("/api/bookings/{id}")
    Call<Booking> updateBooking(@Path("id") Long id, @Body Booking booking);

    @PUT("/api/bookings/{id}/status")
    Call<Void> updateBookingStatus(@Path("id") Long id, @Query("status") String status);

    @PUT("/api/bookings/{id}/payment")
    Call<Void> updatePaymentDetails(
            @Path("id") Long id,
            @Query("paymentStatus") String paymentStatus,
            @Query("paymentMethod") String paymentMethod,
            @Query("transactionId") String transactionId
    );

    @DELETE("/api/bookings/{id}")
    Call<Void> deleteBooking(@Path("id") Long id);

    // 🔥 УВЕДОМЛЕНИЯ
    @POST("/api/notifications")
    Call<Notification> createNotification(@Body Notification notification);

    @GET("/api/notifications/user/{userId}")
    Call<List<Notification>> getUserNotifications(@Path("userId") Long userId);

    @GET("/api/notifications/user/{userId}/unread")
    Call<List<Notification>> getUnreadNotifications(@Path("userId") Long userId);

    @GET("/api/notifications/user/{userId}/count")
    Call<Integer> getUnreadCount(@Path("userId") Long userId);

    @PUT("/api/notifications/{id}/read")
    Call<Void> markAsRead(@Path("id") Long notificationId);

    @PUT("/api/notifications/user/{userId}/read-all")
    Call<Void> markAllAsRead(@Path("userId") Long userId);

    @DELETE("/api/notifications/{id}")
    Call<Void> deleteNotification(@Path("id") Long notificationId);

    @DELETE("/api/notifications/user/{userId}")
    Call<Void> deleteAllUserNotifications(@Path("userId") Long userId);

    @POST("/api/notifications/tour/{tourId}")
    Call<Void> sendNotificationToTourParticipants(
            @Path("tourId") Long tourId,
            @Query("message") String message,
            @Query("type") String type
    );

    @POST("/api/notifications/tour/{tourId}/guide")
    Call<Void> sendGuideNotificationToTour(
            @Path("tourId") Long tourId,
            @Query("guideId") Long guideId,
            @Query("message") String message
    );

    // 🔥 УЧАСТНИКИ ТУРА (старый метод, возвращает User)
    @GET("/api/tours/{tourId}/participants")
    Call<List<User>> getTourUsers(@Path("tourId") Long tourId); // ПЕРЕИМЕНОВАНО

    @GET("/api/tours/{tourId}/participants/ids")
    Call<List<Long>> getTourParticipantIds(@Path("tourId") Long tourId);

    @GET("/api/tours/{tourId}/participants/count")
    Call<Integer> getTourParticipantCount(@Path("tourId") Long tourId);

    @GET("/api/tours/{tourId}/participants/unpaid")
    Call<List<Booking>> getUnpaidParticipants(@Path("tourId") Long tourId);

    @GET("/api/tours/{tourId}/participants/paid")
    Call<List<Booking>> getPaidParticipants(@Path("tourId") Long tourId);

    // 🔥 ДОПОЛНИТЕЛЬНЫЕ МЕТОДЫ ДЛЯ УВЕДОМЛЕНИЙ
    @POST("/api/notifications/system")
    Call<Void> sendSystemNotification(
            @Query("title") String title,
            @Query("message") String message
    );

    @POST("/api/notifications/reminder")
    Call<Void> scheduleTourReminder(
            @Query("tourId") Long tourId,
            @Query("daysBefore") Integer daysBefore
    );

    @POST("/api/notifications/new-tour")
    Call<Void> notifyNewTour(@Query("tourId") Long tourId);

    @POST("/api/notifications/schedule-change")
    Call<Void> notifyScheduleChange(
            @Query("tourId") Long tourId,
            @Query("changes") String changes
    );

    @POST("/api/notifications/personal")
    Call<Void> sendPersonalNotification(
            @Query("senderId") Long senderId,
            @Query("receiverId") Long receiverId,
            @Query("message") String message
    );

    @POST("/api/messages/send")
    @FormUrlEncoded
    Call<ResponseBody> sendPersonalMessage(
            @Field("receiverId") Long receiverId,
            @Field("message") String message,
            @Field("senderId") Long senderId,
            @Field("senderRole") String senderRole
    );

    // 🔥 ОТЗЫВЫ
    @POST("/api/reviews")
    @FormUrlEncoded
    Call<Review> createReview(
            @Field("tourId") Long tourId,
            @Field("rating") Integer rating,
            @Field("comment") String comment
    );

    @GET("/api/reviews/user/{userId}")
    Call<List<Review>> getUserReviews(@Path("userId") Long userId);

    @GET("/api/reviews/tour/{tourId}")
    Call<List<Review>> getTourReviews(@Path("tourId") Long tourId);

    @PUT("/api/reviews/{id}/reply")
    @FormUrlEncoded
    Call<Review> addGuideReply(
            @Path("id") Long reviewId,
            @Field("reply") String reply
    );

    @DELETE("/api/reviews/{id}")
    Call<Void> deleteReview(@Path("id") Long reviewId);

    @GET("/api/reviews/tour/{tourId}/average")
    Call<Double> getTourAverageRating(@Path("tourId") Long tourId);

    @GET("/api/reviews/check/{tourId}")
    Call<Boolean> checkUserReview(@Path("tourId") Long tourId);

    // 🔥 МАРШРУТЫ
    @GET("/api/tours/{tourId}/route")
    Call<TourRoute> getTourRoute(@Path("tourId") Long tourId);

    @POST("/api/tours/{tourId}/route")
    Call<TourRoute> saveTourRoute(@Path("tourId") Long tourId, @Body TourRoute route);

    @PUT("/api/tours/{tourId}/route")
    Call<TourRoute> updateTourRoute(@Path("tourId") Long tourId, @Body TourRoute route);

    @DELETE("/api/tours/{tourId}/route")
    Call<Void> deleteTourRoute(@Path("tourId") Long tourId);

    // 🔥 ГЕОКОДИРОВАНИЕ
    @GET("/api/maps/geocode")
    Call<Map<String, Double>> geocodeAddress(@Query("address") String address);

    // 🔥 ДОПОЛНИТЕЛЬНЫЕ МЕТОДЫ С АВТОРИЗАЦИЕЙ (если нужны)
    @GET("bookings/guide/tours/{tourId}")
    Call<List<BookingResponse>> getTourParticipantsWithToken(
            @Path("tourId") Long tourId,
            @Header("Authorization") String token
    );

    // Добавить в ваш ApiService интерфейс
    @GET("/api/admin/reviews")
    Call<List<Review>> getAllReviews();


    @PUT("/api/admin/reviews/{id}/visibility")
    Call<Void> updateReviewVisibility(@Path("id") Long id, @Query("visible") boolean visible);



    @DELETE("/api/admin/users/{id}")
    Call<Void> deleteUserAdmin(@Path("id") Long id);
    // 🔥 БЫЛО (неправильный эндпоинт):


    // 🔥 СТАЛО (правильный эндпоинт с admin префиксом):
    @GET("/api/admin/statistics")
    Call<Statistics> getStatistics();


    @DELETE("/api/admin/reviews/{id}")
    Call<Void> deleteReviewAdmin(@Path("id") Long id);

    @PUT("/api/admin/reviews/{id}/verification")
    Call<Void> updateReviewVerification(@Path("id") Long id, @Query("verified") boolean verified);

    // Туры
    @PUT("/api/admin/tours/{id}/status")
    Call<Void> updateTourStatus(@Path("id") Long id, @Query("active") boolean active);

    @GET("/api/admin/tours/pending")
    Call<List<Tour>> getPendingTours();

    // Бронирования
    @GET("/api/admin/bookings/stats")
    Call<Map<String, Object>> getBookingStats();

    @GET("/api/admin/bookings/detailed")
    Call<List<Booking>> getAllBookingsDetailed();


    @GET("/api/admin/stats")
    Call<Statistics> getAdminStats();

    @GET("/api/statistics")
    Call<Statistics> getPublicStatistics();

    @GET("/api/stats")
    Call<Statistics> getStats();
    @PUT("/api/admin/users/{id}/role")
    Call<Void> updateUserRoleAdmin(@Path("id") Long id, @Query("role") String role);
}
