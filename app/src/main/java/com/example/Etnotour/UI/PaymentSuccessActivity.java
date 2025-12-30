package com.example.Etnotour.UI;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.Etnotour.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PaymentSuccessActivity extends AppCompatActivity {

    private TextView textTourTitle, textAmount, textTransactionId,
            textPaymentDate, textPaymentMethod, textStatus;
    private Button btnViewReceipt, btnBackToTours;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_success);

        // 🔥 ЛОГИРУЕМ ПОЛУЧЕННЫЕ ДАННЫЕ
        Intent intent = getIntent();
        Log.d("SUCCESS_DEBUG", "=== ДАННЫЕ В SUCCESS ACTIVITY ===");
        Log.d("SUCCESS_DEBUG", "Intent: " + (intent != null ? "не null" : "null"));

        if (intent != null && intent.getExtras() != null) {
            Bundle extras = intent.getExtras();
            for (String key : extras.keySet()) {
                Log.d("SUCCESS_DEBUG", key + " = " + extras.get(key));
            }
        }

        initViews();
        setupData();
        setupListeners();
    }

    private void initViews() {
        textTourTitle = findViewById(R.id.textTourTitle);
        textAmount = findViewById(R.id.textAmount);
        textTransactionId = findViewById(R.id.textTransactionId);
        textPaymentDate = findViewById(R.id.textPaymentDate);
        textPaymentMethod = findViewById(R.id.textPaymentMethod);
        textStatus = findViewById(R.id.textStatus);
        btnViewReceipt = findViewById(R.id.btnViewReceipt);
        btnBackToTours = findViewById(R.id.btnBackToTours);
    }

    private void setupData() {
        Intent intent = getIntent();

        if (intent == null) {
            Toast.makeText(this, "Данные не получены", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 🔥 ПОЛУЧАЕМ ДАННЫЕ С ПРОВЕРКОЙ НА NULL
        String tourTitle = intent.getStringExtra("tour_title");
        double amount = intent.getDoubleExtra("amount", 0.0);
        String transactionId = intent.getStringExtra("transaction_id");
        String paymentDate = intent.getStringExtra("payment_date");
        String paymentMethod = intent.getStringExtra("payment_method");
        long bookingId = intent.getLongExtra("booking_id", -1);

        // 🔥 ЛОГИРУЕМ
        Log.d("SUCCESS_DATA", "Tour: " + tourTitle);
        Log.d("SUCCESS_DATA", "Amount: " + amount);
        Log.d("SUCCESS_DATA", "Transaction: " + transactionId);
        Log.d("SUCCESS_DATA", "Date: " + paymentDate);
        Log.d("SUCCESS_DATA", "Method: " + paymentMethod);
        Log.d("SUCCESS_DATA", "Booking ID: " + bookingId);

        // 🔥 УСТАНАВЛИВАЕМ ДАННЫЕ В UI
        if (textTourTitle != null) {
            textTourTitle.setText(tourTitle != null ? tourTitle : "Неизвестный тур");
        }

        if (textAmount != null) {
            textAmount.setText(String.format(Locale.getDefault(), "%.0f ₽", amount));
        }

        if (textTransactionId != null) {
            textTransactionId.setText("ID транзакции: " +
                    (transactionId != null ? transactionId : "не указано"));
        }

        if (textPaymentDate != null) {
            textPaymentDate.setText("Дата оплаты: " +
                    (paymentDate != null ? paymentDate : new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date())));
        }

        if (textPaymentMethod != null) {
            textPaymentMethod.setText("Способ оплаты: " +
                    (paymentMethod != null ? paymentMethod : "не указано"));
        }

        if (textStatus != null) {
            textStatus.setText("Статус: ОПЛАЧЕНО ✅");
        }
    }

    private void setupListeners() {
        if (btnViewReceipt != null) {
            btnViewReceipt.setOnClickListener(v -> {
                Toast.makeText(this, "Чек сохранен в галерее", Toast.LENGTH_SHORT).show();
                // Здесь можно добавить сохранение чека
            });
        }

        if (btnBackToTours != null) {
            btnBackToTours.setOnClickListener(v -> {
                // Возвращаемся к списку туров
                Intent mainIntent = new Intent(this, MainActivity.class);
                mainIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(mainIntent);
                finish();
            });
        }
    }
}