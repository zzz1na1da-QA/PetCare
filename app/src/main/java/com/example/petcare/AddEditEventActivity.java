package com.example.petcare;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AddEditEventActivity extends AppCompatActivity {

    private static final String TAG = "AddEditEventActivity";

    private static final String KEY_SELECTED_TIME = "selected_time";
    private static final String KEY_FORM_READY = "form_ready";

    // Оставлены для совместимости с существующим кодом проекта.
    public static final String EXTRA_CATEGORY = "event_category";
    public static final String EXTRA_TITLE = "event_title";
    public static final String EXTRA_DESCRIPTION = "event_description";
    public static final String EXTRA_TIME = "event_time";

    private static final String[] CATEGORIES = {
            "Выберите категорию",
            "Кормление",
            "Активность",
            "Уход",
            "Здоровье",
            "Вес",
            "Заметка"
    };

    private static final Pattern WEIGHT_DETAIL = Pattern.compile(
            "(?:^|\\n)Вес: (\\d+(?:\\.\\d+)?(?:[Ee][+-]?\\d+)?) кг\\z"
    );

    private static final Pattern DURATION_DETAIL = Pattern.compile(
            "(?:^|\\n)Длительность: (\\d+) мин\\z"
    );

    private final Calendar eventDateTime = Calendar.getInstance();

    private Spinner spinnerType;
    private EditText editTitle;
    private EditText editDescription;
    private EditText editWeight;
    private EditText editDuration;

    private Button buttonDate;
    private Button buttonTime;
    private Button buttonSave;

    private PetCareDatabase database;
    private boolean editMode;
    private long eventId;
    private boolean formReady;
    private boolean saving;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_edit_event);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (view, insets) -> {
                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    Insets keyboard = insets.getInsets(
                            WindowInsetsCompat.Type.ime()
                    );

                    view.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            Math.max(bars.bottom, keyboard.bottom)
                    );

                    return insets;
                }
        );

        spinnerType = findViewById(R.id.spinnerEventType);
        editTitle = findViewById(R.id.editEventTitle);
        editDescription = findViewById(R.id.editEventDescription);
        editWeight = findViewById(R.id.editEventWeight);
        editDuration = findViewById(R.id.editEventDuration);

        buttonDate = findViewById(R.id.buttonEventDate);
        buttonTime = findViewById(R.id.buttonEventTime);
        buttonSave = findViewById(R.id.buttonSaveEvent);

        database = PetCareDatabase.getInstance(this);

        editMode = getIntent().hasExtra(PetEventAdapter.EXTRA_EVENT_ID);
        eventId = getIntent().getLongExtra(
                PetEventAdapter.EXTRA_EVENT_ID,
                -1L
        );

        if (editMode && eventId <= 0L) {
            closeWithError("Не удалось определить ID записи.");
            return;
        }

        eventDateTime.set(Calendar.SECOND, 0);
        eventDateTime.set(Calendar.MILLISECOND, 0);

        if (savedInstanceState != null) {
            eventDateTime.setTimeInMillis(
                    savedInstanceState.getLong(
                            KEY_SELECTED_TIME,
                            eventDateTime.getTimeInMillis()
                    )
            );
        }

        setupCategorySpinner();
        updateDateTimeButtons();

        buttonDate.setOnClickListener(view -> showDatePicker());
        buttonTime.setOnClickListener(view -> showTimePicker());
        buttonSave.setOnClickListener(view -> saveEvent());

        findViewById(R.id.buttonCancelEvent)
                .setOnClickListener(view -> finish());

        // После поворота Android восстановит текст полей и выбор категории.
        // Повторная загрузка записи затёрла бы несохранённые правки.
        formReady = !editMode || (savedInstanceState != null
                && savedInstanceState.getBoolean(KEY_FORM_READY));

        if (formReady) {
            buttonSave.setText(getSaveLabel());
        } else {
            loadEventForEditing();
        }
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                CATEGORIES
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerType.setAdapter(adapter);
        spinnerType.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        updateExtraFields(CATEGORIES[position]);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        updateExtraFields("");
                    }
                }
        );

        updateExtraFields("");
    }

    private void loadEventForEditing() {
        setFormEnabled(false);
        buttonSave.setText("Загрузка...");

        PetCareDatabase.databaseExecutor.execute(() -> {
            try {
                PetEventEntity event = database.petEventDao().getById(eventId);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (event == null) {
                        closeWithError("Запись больше не найдена.");
                        return;
                    }

                    fillForm(event);
                    formReady = true;
                    setFormEnabled(true);
                    buttonSave.setText(getSaveLabel());
                });
            } catch (Exception exception) {
                Log.e(TAG, "Не удалось загрузить событие", exception);

                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        closeWithError("Не удалось загрузить событие.");
                    }
                });
            }
        });
    }

    private void fillForm(PetEventEntity event) {
        int position = 0;

        for (int i = 1; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(event.category)) {
                position = i;
                break;
            }
        }

        spinnerType.setSelection(position);
        updateExtraFields(CATEGORIES[position]);
        editTitle.setText(event.title);

        String description = event.description == null
                ? ""
                : event.description;

        editWeight.setText("");
        editDuration.setText("");

        if ("Вес".equals(event.category)) {
            description = extractDetail(description, WEIGHT_DETAIL, editWeight);
        } else if ("Активность".equals(event.category)) {
            description = extractDetail(
                    description,
                    DURATION_DETAIL,
                    editDuration
            );
        }

        editDescription.setText(description);
        eventDateTime.setTimeInMillis(event.eventTimeMillis);
        updateDateTimeButtons();
    }

    private String extractDetail(
            String description,
            Pattern pattern,
            EditText target
    ) {
        Matcher matcher = pattern.matcher(description);

        if (!matcher.find()) {
            return description;
        }

        target.setText(matcher.group(1));
        return description.substring(0, matcher.start());
    }

    private void updateExtraFields(String category) {
        editWeight.setVisibility(
                "Вес".equals(category) ? View.VISIBLE : View.GONE
        );

        editDuration.setVisibility(
                "Активность".equals(category) ? View.VISIBLE : View.GONE
        );
    }

    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (picker, year, month, day) -> {
                    int hour = eventDateTime.get(Calendar.HOUR_OF_DAY);
                    int minute = eventDateTime.get(Calendar.MINUTE);

                    eventDateTime.clear();
                    eventDateTime.set(year, month, day, hour, minute, 0);
                    updateDateTimeButtons();
                },
                eventDateTime.get(Calendar.YEAR),
                eventDateTime.get(Calendar.MONTH),
                eventDateTime.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (picker, hour, minute) -> {
                    eventDateTime.set(Calendar.HOUR_OF_DAY, hour);
                    eventDateTime.set(Calendar.MINUTE, minute);
                    eventDateTime.set(Calendar.SECOND, 0);
                    eventDateTime.set(Calendar.MILLISECOND, 0);
                    updateDateTimeButtons();
                },
                eventDateTime.get(Calendar.HOUR_OF_DAY),
                eventDateTime.get(Calendar.MINUTE),
                true
        );

        dialog.show();
    }

    private void updateDateTimeButtons() {
        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "dd.MM.yyyy",
                Locale.getDefault()
        );

        SimpleDateFormat timeFormat = new SimpleDateFormat(
                "HH:mm",
                Locale.getDefault()
        );

        buttonDate.setText("Дата: " + dateFormat.format(eventDateTime.getTime()));
        buttonTime.setText("Время: " + timeFormat.format(eventDateTime.getTime()));
    }

    private void saveEvent() {
        if (!formReady || saving) {
            return;
        }

        editTitle.setError(null);
        editWeight.setError(null);
        editDuration.setError(null);

        if (spinnerType.getSelectedItemPosition() <= 0) {
            Toast.makeText(this, "Выберите категорию", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = editTitle.getText().toString().trim();

        if (title.isEmpty()) {
            editTitle.setError("Введите название события");
            editTitle.requestFocus();
            return;
        }

        String category = spinnerType.getSelectedItem().toString();
        String description = editDescription.getText().toString().trim();

        if ("Вес".equals(category)) {
            String value = editWeight.getText().toString().trim().replace(',', '.');

            try {
                double weight = Double.parseDouble(value);

                if (Double.isNaN(weight) || Double.isInfinite(weight) || weight <= 0) {
                    throw new NumberFormatException();
                }

                description = appendDetail(description, "Вес: " + weight + " кг");
            } catch (NumberFormatException exception) {
                editWeight.setError("Укажите вес больше нуля");
                editWeight.requestFocus();
                return;
            }
        }

        if ("Активность".equals(category)) {
            String value = editDuration.getText().toString().trim();

            if (!value.isEmpty()) {
                try {
                    int duration = Integer.parseInt(value);

                    if (duration < 0) {
                        throw new NumberFormatException();
                    }

                    description = appendDetail(
                            description,
                            "Длительность: " + duration + " мин"
                    );
                } catch (NumberFormatException exception) {
                    editDuration.setError("Введите целое неотрицательное число");
                    editDuration.requestFocus();
                    return;
                }
            }
        }

        PetEventEntity event = new PetEventEntity();
        event.id = editMode ? eventId : 0L;
        event.category = category;
        event.title = title;
        event.description = description;
        event.eventTimeMillis = eventDateTime.getTimeInMillis();

        saveEventToDatabase(event);
    }

    private void saveEventToDatabase(PetEventEntity event) {
        saving = true;
        setFormEnabled(false);
        buttonSave.setText("Сохранение...");

        PetCareDatabase.databaseExecutor.execute(() -> {
            try {
                PetEventDao dao = database.petEventDao();

                if (editMode) {
                    if (dao.update(event) == 0) {
                        runOnUiThread(() -> {
                            if (!isFinishing() && !isDestroyed()) {
                                closeWithError("Запись больше не найдена.");
                            }
                        });
                        return;
                    }
                } else {
                    dao.insert(event);
                }

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    Toast.makeText(
                            this,
                            editMode ? "Изменения сохранены" : "Событие сохранено",
                            Toast.LENGTH_SHORT
                    ).show();

                    setResult(RESULT_OK);
                    finish();
                });
            } catch (Exception exception) {
                Log.e(TAG, "Не удалось сохранить событие", exception);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    saving = false;
                    setFormEnabled(true);
                    buttonSave.setText(getSaveLabel());

                    Toast.makeText(
                            this,
                            "Не удалось сохранить событие. Попробуйте снова.",
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private String getSaveLabel() {
        return editMode ? "Сохранить изменения" : "Сохранить";
    }

    private void closeWithError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        finish();
    }

    private void setFormEnabled(boolean enabled) {
        spinnerType.setEnabled(enabled);
        editTitle.setEnabled(enabled);
        editDescription.setEnabled(enabled);
        editWeight.setEnabled(enabled);
        editDuration.setEnabled(enabled);
        buttonDate.setEnabled(enabled);
        buttonTime.setEnabled(enabled);
        buttonSave.setEnabled(enabled);
    }

    private String appendDetail(String description, String detail) {
        return description.isEmpty() ? detail : description + "\n" + detail;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putLong(KEY_SELECTED_TIME, eventDateTime.getTimeInMillis());
        outState.putBoolean(KEY_FORM_READY, formReady);
        super.onSaveInstanceState(outState);
    }
}