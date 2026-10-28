package com.example.petcare;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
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

public class AddEditEventActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY = "event_category";
    public static final String EXTRA_TITLE = "event_title";
    public static final String EXTRA_DESCRIPTION = "event_description";
    public static final String EXTRA_TIME = "event_time";

    private final Calendar eventDateTime = Calendar.getInstance();

    private Spinner spinnerType;
    private EditText editTitle;
    private EditText editDescription;
    private EditText editWeight;
    private EditText editDuration;
    private Button buttonDate;
    private Button buttonTime;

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

        eventDateTime.set(Calendar.SECOND, 0);
        eventDateTime.set(Calendar.MILLISECOND, 0);

        if (savedInstanceState != null) {
            eventDateTime.setTimeInMillis(
                    savedInstanceState.getLong(
                            "selected_time",
                            eventDateTime.getTimeInMillis()
                    )
            );
        }

        String[] types = {
                "Выберите категорию",
                "Кормление",
                "Активность",
                "Уход",
                "Здоровье",
                "Вес",
                "Заметка"
        };

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                types
        );
        typeAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        spinnerType.setAdapter(typeAdapter);

        spinnerType.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        editWeight.setVisibility(
                                "Вес".equals(types[position])
                                        ? View.VISIBLE : View.GONE
                        );
                        editDuration.setVisibility(
                                "Активность".equals(types[position])
                                        ? View.VISIBLE : View.GONE
                        );
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );

        updateDateTimeButtons();

        buttonDate.setOnClickListener(view -> {
            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (picker, year, month, day) -> {
                        eventDateTime.set(Calendar.YEAR, year);
                        eventDateTime.set(Calendar.MONTH, month);
                        eventDateTime.set(Calendar.DAY_OF_MONTH, day);
                        updateDateTimeButtons();
                    },
                    eventDateTime.get(Calendar.YEAR),
                    eventDateTime.get(Calendar.MONTH),
                    eventDateTime.get(Calendar.DAY_OF_MONTH)
            );
            dialog.show();
        });

        buttonTime.setOnClickListener(view -> {
            TimePickerDialog dialog = new TimePickerDialog(
                    this,
                    (picker, hour, minute) -> {
                        eventDateTime.set(Calendar.HOUR_OF_DAY, hour);
                        eventDateTime.set(Calendar.MINUTE, minute);
                        updateDateTimeButtons();
                    },
                    eventDateTime.get(Calendar.HOUR_OF_DAY),
                    eventDateTime.get(Calendar.MINUTE),
                    true
            );
            dialog.show();
        });

        findViewById(R.id.buttonSaveEvent)
                .setOnClickListener(view -> saveEvent());

        findViewById(R.id.buttonCancelEvent)
                .setOnClickListener(view -> finish());
    }

    private void updateDateTimeButtons() {
        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "dd.MM.yyyy", Locale.getDefault()
        );
        SimpleDateFormat timeFormat = new SimpleDateFormat(
                "HH:mm", Locale.getDefault()
        );

        buttonDate.setText(
                "Дата: " + dateFormat.format(eventDateTime.getTime())
        );
        buttonTime.setText(
                "Время: " + timeFormat.format(eventDateTime.getTime())
        );
    }

    private void saveEvent() {
        editTitle.setError(null);
        editWeight.setError(null);
        editDuration.setError(null);

        if (spinnerType.getSelectedItemPosition() == 0) {
            Toast.makeText(
                    this, "Выберите категорию", Toast.LENGTH_SHORT
            ).show();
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
            String value = editWeight.getText().toString()
                    .trim().replace(',', '.');

            try {
                double weight = Double.parseDouble(value);

                if (Double.isNaN(weight)
                        || Double.isInfinite(weight)
                        || weight <= 0) {
                    throw new NumberFormatException();
                }

                description = appendDetail(
                        description, "Вес: " + weight + " кг"
                );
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
                    editDuration.setError(
                            "Введите целое неотрицательное число"
                    );
                    editDuration.requestFocus();
                    return;
                }
            }
        }

        Intent result = new Intent();
        result.putExtra(EXTRA_CATEGORY, category);
        result.putExtra(EXTRA_TITLE, title);
        result.putExtra(EXTRA_DESCRIPTION, description);
        result.putExtra(EXTRA_TIME, eventDateTime.getTimeInMillis());

        setResult(RESULT_OK, result);
        finish();
    }

    private String appendDetail(String description, String detail) {
        return description.isEmpty()
                ? detail
                : description + "\n" + detail;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putLong("selected_time", eventDateTime.getTimeInMillis());
        super.onSaveInstanceState(outState);
    }
}