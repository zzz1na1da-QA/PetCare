package com.example.petcare;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class EventListActivity extends AppCompatActivity {

    private static final String TAG = "EventListActivity";
    private static final String ALL_CATEGORIES = "Все категории";

    private final List<PetEvent> allEvents = new ArrayList<>();

    private PetEventAdapter adapter;
    private RecyclerView recyclerEvents;
    private TextView textEmptyEvents;
    private Spinner spinnerCategory;

    private PetCareDatabase database;

    private boolean loading = true;
    private boolean loadFailed = false;

    // Позволяет игнорировать устаревший результат загрузки.
    private int loadRequestId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_event_list);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (view, insets) -> {
                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            bars.bottom
                    );

                    return insets;
                }
        );

        recyclerEvents = findViewById(R.id.recyclerEvents);
        textEmptyEvents = findViewById(R.id.textEmptyEvents);
        spinnerCategory = findViewById(R.id.spinnerEventCategory);

        database = PetCareDatabase.getInstance(this);

        adapter = new PetEventAdapter();
        recyclerEvents.setLayoutManager(new LinearLayoutManager(this));
        recyclerEvents.setAdapter(adapter);

        setupCategoryFilter();

        findViewById(R.id.buttonAddEvent)
                .setOnClickListener(view -> {
                    Intent intent = new Intent(
                            EventListActivity.this,
                            AddEditEventActivity.class
                    );
                    startActivity(intent);
                });

        findViewById(R.id.buttonBack)
                .setOnClickListener(view -> finish());

        renderEvents();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEvents();
    }

    private void setupCategoryFilter() {
        String[] categories = {
                ALL_CATEGORIES,
                "Кормление",
                "Активность",
                "Уход",
                "Здоровье",
                "Вес",
                "Заметка"
        };

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        categoryAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerCategory.setAdapter(categoryAdapter);

        spinnerCategory.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        renderEvents();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        renderEvents();
                    }
                }
        );
    }

    private void loadEvents() {
        int requestId = ++loadRequestId;

        loading = true;
        loadFailed = false;
        renderEvents();

        PetCareDatabase.databaseExecutor.execute(() -> {
            try {
                List<PetEventEntity> storedEvents =
                        database.petEventDao().getAll();

                List<PetEvent> loadedEvents = new ArrayList<>();

                for (PetEventEntity entity : storedEvents) {
                    loadedEvents.add(
                            new PetEvent(
                                    entity.id,
                                    entity.category,
                                    entity.title,
                                    entity.description == null
                                            ? ""
                                            : entity.description,
                                    entity.eventTimeMillis
                            )
                    );
                }

                runOnUiThread(() -> {
                    if (isFinishing()
                            || isDestroyed()
                            || requestId != loadRequestId) {
                        return;
                    }

                    allEvents.clear();
                    allEvents.addAll(loadedEvents);

                    loading = false;
                    loadFailed = false;
                    renderEvents();
                });

            } catch (Exception exception) {
                Log.e(TAG, "Не удалось загрузить события", exception);

                runOnUiThread(() -> {
                    if (isFinishing()
                            || isDestroyed()
                            || requestId != loadRequestId) {
                        return;
                    }

                    loading = false;
                    loadFailed = true;
                    renderEvents();
                });
            }
        });
    }

    private void renderEvents() {
        if (loading) {
            recyclerEvents.setVisibility(View.GONE);
            textEmptyEvents.setText("Загрузка событий...");
            textEmptyEvents.setVisibility(View.VISIBLE);
            return;
        }

        if (loadFailed) {
            recyclerEvents.setVisibility(View.GONE);
            textEmptyEvents.setText(
                    "Не удалось загрузить события. "
                            + "Вернитесь на главный экран "
                            + "и откройте журнал снова."
            );
            textEmptyEvents.setVisibility(View.VISIBLE);
            return;
        }

        Object selectedItem = spinnerCategory.getSelectedItem();
        String category = selectedItem == null
                ? ALL_CATEGORIES
                : selectedItem.toString();

        List<PetEvent> filtered = new ArrayList<>();

        for (PetEvent event : allEvents) {
            if (ALL_CATEGORIES.equals(category)
                    || category.equals(event.getCategory())) {
                filtered.add(event);
            }
        }

        adapter.setEvents(filtered);

        if (filtered.isEmpty()) {
            recyclerEvents.setVisibility(View.GONE);
            textEmptyEvents.setVisibility(View.VISIBLE);

            if (allEvents.isEmpty()) {
                textEmptyEvents.setText(
                        "Пока нет событий. Добавьте первую запись."
                );
            } else {
                textEmptyEvents.setText(
                        "В этой категории пока нет событий."
                );
            }
        } else {
            textEmptyEvents.setVisibility(View.GONE);
            recyclerEvents.setVisibility(View.VISIBLE);
        }
    }
}