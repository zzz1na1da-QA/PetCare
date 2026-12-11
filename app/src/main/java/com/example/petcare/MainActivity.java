package com.example.petcare;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int MAX_RECENT_EVENTS = 3;

    private TextView textPetName;
    private TextView textPetInfo;
    private TextView textTodayCount;
    private TextView textLastAdded;
    private TextView textRecentEvents;

    private PetCareDatabase database;
    private int summaryRequestId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (view, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        textPetName = findViewById(R.id.textPetName);
        textPetInfo = findViewById(R.id.textPetInfo);
        textTodayCount = findViewById(R.id.textTodayCount);
        textLastAdded = findViewById(R.id.textLastAdded);
        textRecentEvents = findViewById(R.id.textRecentEvents);

        database = PetCareDatabase.getInstance(this);

        findViewById(R.id.buttonOpenProfile)
                .setOnClickListener(view -> startActivity(
                        new Intent(MainActivity.this, PetProfileActivity.class)
                ));

        findViewById(R.id.buttonQuickAddEvent)
                .setOnClickListener(view -> startActivity(
                        new Intent(MainActivity.this, AddEditEventActivity.class)
                ));

        findViewById(R.id.buttonOpenEvents)
                .setOnClickListener(view -> startActivity(
                        new Intent(MainActivity.this, EventListActivity.class)
                ));
    }

    @Override
    protected void onResume() {
        super.onResume();

        loadPetProfile();
        loadEventSummary();
    }

    private void loadPetProfile() {
        PetCareDatabase.databaseExecutor.execute(() -> {
            try {
                PetProfileEntity profile =
                        database.petProfileDao().getProfile();

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    displayPetProfile(profile);
                });

            } catch (Exception exception) {
                Log.e(
                        TAG,
                        "Не удалось загрузить профиль на главном экране",
                        exception
                );

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    textPetName.setText("Не удалось загрузить профиль");
                    textPetInfo.setText(
                            "Откройте профиль питомца "
                                    + "или попробуйте вернуться "
                                    + "на главный экран позже."
                    );
                });
            }
        });
    }

    private void loadEventSummary() {
        int requestId = ++summaryRequestId;

        PetCareDatabase.databaseExecutor.execute(() -> {
            String todayText;
            String lastAddedText;
            String recentText;

            try {
                PetEventDao dao = database.petEventDao();

                Calendar start = Calendar.getInstance();
                start.set(Calendar.HOUR_OF_DAY, 0);
                start.set(Calendar.MINUTE, 0);
                start.set(Calendar.SECOND, 0);
                start.set(Calendar.MILLISECOND, 0);

                Calendar end = (Calendar) start.clone();
                end.add(Calendar.DAY_OF_MONTH, 1);

                int todayCount = dao.countBetween(
                        start.getTimeInMillis(),
                        end.getTimeInMillis()
                );

                PetEventEntity lastAdded = dao.getLastAdded();
                List<PetEventEntity> events = new ArrayList<>(dao.getAll());

                todayText = todayCount == 0
                        ? "Сегодня событий пока нет"
                        : "Сегодня событий: " + todayCount;

                lastAddedText = formatLastAdded(lastAdded);
                recentText = formatRecentEvents(events);

            } catch (Exception exception) {
                Log.e(
                        TAG,
                        "Не удалось загрузить события на главном экране",
                        exception
                );

                todayText = "Сегодня: не удалось загрузить данные";
                lastAddedText = "Последнее добавленное: недоступно";
                recentText = "Не удалось загрузить события.";
            }

            final String todayResult = todayText;
            final String lastAddedResult = lastAddedText;
            final String recentResult = recentText;

            runOnUiThread(() -> {
                if (isFinishing()
                        || isDestroyed()
                        || requestId != summaryRequestId) {
                    return;
                }

                textTodayCount.setText(todayResult);
                textLastAdded.setText(lastAddedResult);
                textRecentEvents.setText(recentResult);
            });
        });
    }

    private String formatLastAdded(PetEventEntity event) {
        if (event == null) {
            return "Последнее добавленное: пока нет событий";
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "dd.MM.yyyy, HH:mm",
                Locale.getDefault()
        );

        return "Последнее добавленное: "
                + event.title
                + "\n"
                + event.category
                + " · "
                + dateFormat.format(new Date(event.eventTimeMillis));
    }

    private String formatRecentEvents(List<PetEventEntity> events) {
        if (events.isEmpty()) {
            return "Пока нет событий. Нажмите «Добавить событие».";
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "dd.MM.yyyy, HH:mm",
                Locale.getDefault()
        );

        StringBuilder preview = new StringBuilder();
        int count = Math.min(MAX_RECENT_EVENTS, events.size());

        for (int i = 0; i < count; i++) {
            PetEventEntity event = events.get(i);

            if (i > 0) {
                preview.append("\n\n");
            }

            preview.append(event.title)
                    .append("\n")
                    .append(event.category)
                    .append(" · ")
                    .append(dateFormat.format(new Date(event.eventTimeMillis)));
        }

        return preview.toString();
    }

    private void displayPetProfile(PetProfileEntity profile) {
        if (profile == null) {
            textPetName.setText("Профиль пока не сохранён");
            textPetInfo.setText(
                    "Укажите кличку, вид и другие сведения "
                            + "о вашей кошке или собаке."
            );
            return;
        }

        textPetName.setText(profile.name);

        StringBuilder info = new StringBuilder();

        if (PetProfileEntity.SPECIES_CAT.equals(profile.species)) {
            info.append("Кошка");
        } else if (PetProfileEntity.SPECIES_DOG.equals(profile.species)) {
            info.append("Собака");
        } else {
            info.append("Вид не указан");
        }

        if (profile.breed != null && !profile.breed.trim().isEmpty()) {
            info.append("\nПорода: ").append(profile.breed.trim());
        }

        if (profile.birthDateMillis != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat(
                    "dd.MM.yyyy",
                    Locale.getDefault()
            );

            info.append("\nДата рождения: ")
                    .append(dateFormat.format(new Date(profile.birthDateMillis)));
        }

        if (profile.weightKg != null) {
            NumberFormat weightFormat =
                    NumberFormat.getNumberInstance(Locale.getDefault());

            weightFormat.setMaximumFractionDigits(3);
            weightFormat.setGroupingUsed(false);

            info.append("\nВес: ")
                    .append(weightFormat.format(profile.weightKg))
                    .append(" кг");
        }

        textPetInfo.setText(info.toString());
    }
}