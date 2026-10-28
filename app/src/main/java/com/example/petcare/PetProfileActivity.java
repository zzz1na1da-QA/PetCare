package com.example.petcare;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class PetProfileActivity extends AppCompatActivity {

    private static final String KEY_BIRTH_DATE = "birth_date";

    private EditText editPetName;
    private EditText editPetWeight;
    private RadioGroup groupSpecies;
    private Button buttonBirthDate;

    private Long birthDateMillis;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pet_profile);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (view, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );
                    Insets ime = insets.getInsets(
                            WindowInsetsCompat.Type.ime()
                    );

                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            Math.max(systemBars.bottom, ime.bottom)
                    );

                    return insets;
                }
        );

        editPetName = findViewById(R.id.editPetName);
        editPetWeight = findViewById(R.id.editPetWeight);
        groupSpecies = findViewById(R.id.groupSpecies);
        buttonBirthDate = findViewById(R.id.buttonBirthDate);

        if (savedInstanceState != null
                && savedInstanceState.containsKey(KEY_BIRTH_DATE)) {
            birthDateMillis = savedInstanceState.getLong(KEY_BIRTH_DATE);
            updateBirthDateText();
        }

        buttonBirthDate.setOnClickListener(view -> showBirthDatePicker());

        findViewById(R.id.buttonCheckProfile)
                .setOnClickListener(view -> validateProfile());

        findViewById(R.id.buttonCancel)
                .setOnClickListener(view -> finish());
    }

    private void showBirthDatePicker() {
        Calendar calendar = Calendar.getInstance();

        if (birthDateMillis != null) {
            calendar.setTimeInMillis(birthDateMillis);
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (datePicker, year, month, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.clear();
                    selectedDate.set(year, month, dayOfMonth);

                    birthDateMillis = selectedDate.getTimeInMillis();
                    updateBirthDateText();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void updateBirthDateText() {
        if (birthDateMillis == null) {
            return;
        }

        SimpleDateFormat format = new SimpleDateFormat(
                "dd.MM.yyyy",
                Locale.getDefault()
        );

        buttonBirthDate.setText(
                format.format(new java.util.Date(birthDateMillis))
        );
    }

    private void validateProfile() {
        editPetName.setError(null);
        editPetWeight.setError(null);

        String name = editPetName.getText().toString().trim();

        if (name.isEmpty()) {
            editPetName.setError("Введите кличку питомца");
            editPetName.requestFocus();
            return;
        }

        if (groupSpecies.getCheckedRadioButtonId() == -1) {
            Toast.makeText(
                    this,
                    "Выберите вид питомца",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String weightText = editPetWeight.getText()
                .toString()
                .trim()
                .replace(',', '.');

        if (!weightText.isEmpty()) {
            try {
                double weight = Double.parseDouble(weightText);

                if (Double.isNaN(weight)
                        || Double.isInfinite(weight)
                        || weight <= 0) {
                    editPetWeight.setError("Вес должен быть больше нуля");
                    editPetWeight.requestFocus();
                    return;
                }

            } catch (NumberFormatException exception) {
                editPetWeight.setError("Введите корректный вес");
                editPetWeight.requestFocus();
                return;
            }
        }

        Toast.makeText(
                this,
                "Данные корректны. Сохранение подключим позже.",
                Toast.LENGTH_LONG
        ).show();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        if (birthDateMillis != null) {
            outState.putLong(KEY_BIRTH_DATE, birthDateMillis);
        }

        super.onSaveInstanceState(outState);
    }
}