package com.example.petcare;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

public class EventListActivity extends AppCompatActivity {

    private final List<PetEvent> allEvents = new ArrayList<>();

    private PetEventAdapter adapter;
    private RecyclerView recyclerEvents;
    private TextView textEmptyEvents;
    private Spinner spinnerCategory;

    private final ActivityResultLauncher<Intent> addEventLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() != RESULT_OK
                                || result.getData() == null) {
                            return;
                        }

                        Intent data = result.getData();

                        String category = data.getStringExtra(
                                AddEditEventActivity.EXTRA_CATEGORY
                        );

                        String title = data.getStringExtra(
                                AddEditEventActivity.EXTRA_TITLE
                        );

                        String description = data.getStringExtra(
                                AddEditEventActivity.EXTRA_DESCRIPTION
                        );

                        long time = data.getLongExtra(
                                AddEditEventActivity.EXTRA_TIME,
                                System.currentTimeMillis()
                        );

                        if (category == null || title == null) {
                            return;
                        }

                        PetEvent newEvent = new PetEvent(
                                category,
                                title,
                                description == null ? "" : description,
                                time
                        );

                        allEvents.add(newEvent);
                        sortEvents();

                        spinnerCategory.setSelection(0);
                        filterEvents("Все категории");
                        recyclerEvents.scrollToPosition(0);

                        Toast.makeText(
                                this,
                                "Событие добавлено в текущий журнал",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
            );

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

        adapter = new PetEventAdapter();

        recyclerEvents.setLayoutManager(
                new LinearLayoutManager(this)
        );
        recyclerEvents.setAdapter(adapter);

        createDemoEvents();
        setupCategoryFilter();

        findViewById(R.id.buttonAddEvent)
                .setOnClickListener(view -> {
                    Intent intent = new Intent(
                            EventListActivity.this,
                            AddEditEventActivity.class
                    );

                    addEventLauncher.launch(intent);
                });

        findViewById(R.id.buttonBack)
                .setOnClickListener(view -> finish());

        filterEvents("Все категории");
    }

    private void setupCategoryFilter() {
        String[] categories = {
                "Все категории",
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
                        filterEvents(categories[position]);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        filterEvents("Все категории");
                    }
                }
        );
    }

    private void createDemoEvents() {
        allEvents.clear();

        allEvents.add(new PetEvent(
                "Кормление",
                "Утреннее кормление",
                "Демонстрационная запись: сухой корм, 50 г.",
                demoTime(27, 8, 0)
        ));

        allEvents.add(new PetEvent(
                "Активность",
                "Игра с питомцем",
                "Демонстрационная запись: игра с мячиком, 20 минут.",
                demoTime(27, 12, 30)
        ));

        allEvents.add(new PetEvent(
                "Уход",
                "Расчёсывание",
                "Демонстрационная запись: уход за шерстью.",
                demoTime(26, 19, 0)
        ));

        allEvents.add(new PetEvent(
                "Вес",
                "Контроль веса",
                "Демонстрационная запись: вес питомца — 4 кг.",
                demoTime(25, 10, 0)
        ));

        sortEvents();
    }

    private void sortEvents() {
        Collections.sort(
                allEvents,
                (first, second) -> Long.compare(
                        second.getEventTimeMillis(),
                        first.getEventTimeMillis()
                )
        );
    }

    private long demoTime(int day, int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.set(2026, Calendar.OCTOBER, day, hour, minute);
        return calendar.getTimeInMillis();
    }

    private void filterEvents(String category) {
        List<PetEvent> filtered = new ArrayList<>();

        for (PetEvent event : allEvents) {
            if ("Все категории".equals(category)
                    || category.equals(event.getCategory())) {
                filtered.add(event);
            }
        }

        adapter.setEvents(filtered);

        boolean empty = filtered.isEmpty();

        textEmptyEvents.setVisibility(
                empty ? View.VISIBLE : View.GONE
        );

        recyclerEvents.setVisibility(
                empty ? View.GONE : View.VISIBLE
        );
    }
}