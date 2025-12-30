package com.example.Etnotour.UI;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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

import com.example.Etnotour.R;
import com.example.Etnotour.Adapter.TourAdapter;
import com.example.Etnotour.model.Tour;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.network.RetrofitClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {
    private RecyclerView recyclerView;
    private TourAdapter tourAdapter;
    private EditText editTextSearch;
    private Button btnFilterPrice, btnFilterDate;

    private List<Tour> allTours = new ArrayList<>();

    @SuppressLint("MissingInflatedId")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewTours);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        editTextSearch = view.findViewById(R.id.editTextSearch);
        btnFilterPrice = view.findViewById(R.id.btnFilterPrice);
        btnFilterDate = view.findViewById(R.id.btnFilterDate);

        loadTours();

        return view;
    }

    private void loadTours() {
        ApiService api = RetrofitClient.getClient().create(ApiService.class);
        api.getTours().enqueue(new Callback<List<Tour>>() {
            @Override
            public void onResponse(Call<List<Tour>> call, Response<List<Tour>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allTours = response.body();
                    tourAdapter = new TourAdapter(allTours, getContext());
                    recyclerView.setAdapter(tourAdapter);
                    setupSearchAndFilters();
                } else {
                    Toast.makeText(getContext(), "Ошибка загрузки туров", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Tour>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка соединения: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupSearchAndFilters() {
        // 🔍 Поиск по направлению
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterTours();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 💰 Фильтр по цене (по возрастанию)
        btnFilterPrice.setOnClickListener(v -> {
            Collections.sort(allTours, Comparator.comparingDouble(Tour::getPrice));
            tourAdapter.updateList(new ArrayList<>(allTours));
            Toast.makeText(getContext(), "Отсортировано по цене ↑", Toast.LENGTH_SHORT).show();
        });

        // 📅 Фильтр по дате
        btnFilterDate.setOnClickListener(v -> {
            Collections.sort(allTours, Comparator.comparing(Tour::getStartDate));
            tourAdapter.updateList(new ArrayList<>(allTours));
            Toast.makeText(getContext(), "Отсортировано по дате ↑", Toast.LENGTH_SHORT).show();
        });
    }

    private void filterTours() {
        String query = editTextSearch.getText().toString().toLowerCase();
        List<Tour> filtered = new ArrayList<>();
        for (Tour t : allTours) {
            if (t.getDestination() != null && t.getDestination().toLowerCase().contains(query)) {
                filtered.add(t);
            }
        }
        tourAdapter.updateList(filtered);
    }
}
