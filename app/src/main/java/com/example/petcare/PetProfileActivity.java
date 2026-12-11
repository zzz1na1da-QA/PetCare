package com.example.petcare;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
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
import java.util.Date;
import java.util.Locale;

public class PetProfileActivity extends AppCompatActivity {

    private static final String TAG = "PetProfileActivity";

    private static final String KEY_FORM_READY = "form_ready";
    private static final String KEY_NAME = "pet_name";
    private static final String KEY_BREED = "pet_breed";
    private static final String KEY_WEIGHT = "pet_weight";
    private static final String KEY_SPECIES = "pet_species";
    private static final String KEY_BIRTH_DATE = "birth_date";

    private EditText editPetName;
    private EditText editPetBreed;
    private EditText editPetWeight;

    private RadioGroup groupSpecies;

    private Button buttonBirthDate;
    private Button buttonSaveProfile;

    private PetCareDatabase database;

    private Long birthDateMillis;

    private boolean formReady = false;
    private boolean saving = false;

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
        editPetBreed = findViewById(R.id.editPetBreed);
        editPetWeight = findViewById(R.id.editPetWeight);

        groupSpecies = findViewById(R.id.groupSpecies);

        buttonBirthDate = findViewById(R.id.buttonBirthDate);
        buttonSaveProfile = findViewById(R.id.buttonCheckProfile);

        database = PetCareDatabase.getInstance(this);

        buttonBirthDate.setOnClickListener(
                view -> showBirthDatePicker()
        );

        buttonSaveProfile.setOnClickListener(
                view -> saveProfile()
        );

        findViewById(R.id.buttonCancel).setOnClickListener(
                view -> finish()
        );

        if (savedInstanceState != null
                && savedInstanceState.getBoolean(
                KEY_FORM_READY,
                false
        )) {

            restoreDraft(savedInstanceState);

            formReady = true;
            setFormEnabled(true);

        } else {
            loadProfile();
        }
    }

    private void loadProfile() {
        formReady = false;
        setFormEnabled(false);
        buttonSaveProfile.setText("Загрузка...");

        PetCareDatabase.databaseExecutor.execute(() -> {
            try {
                PetProfileEntity profile =
                        database.petProfileDao().getProfile();

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (profile != null) {
                        displayProfile(profile);
                    }

                    formReady = true;
                    setFormEnabled(true);
                    buttonSaveProfile.setText("Сохранить профиль");
                });

            } catch (Exception exception) {
                Log.e(
                        TAG,
                        "Не удалось загрузить профиль",
                        exception
                );

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    // Не разрешаем сохранять пустую форму
                    // поверх профиля, который не удалось прочитать.
                    formReady = false;
                    setFormEnabled(false);
                    buttonSaveProfile.setText("Ошибка загрузки");

                    Toast.makeText(
                            this,
                            "Не удалось загрузить профиль. "
                                    + "Закройте экран и попробуйте снова.",
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private void displayProfile(PetProfileEntity profile) {
        editPetName.setText(profile.name);
        editPetBreed.setText(profile.breed);

        if (PetProfileEntity.SPECIES_CAT.equals(profile.species)) {
            groupSpecies.check(R.id.radioCat);

        } else if (
                PetProfileEntity.SPECIES_DOG.equals(profile.species)
        ) {
            groupSpecies.check(R.id.radioDog);

        } else {
            groupSpecies.clearCheck();
        }

        birthDateMillis = profile.birthDateMillis;
        updateBirthDateText();

        if (profile.weightKg == null) {
            editPetWeight.setText("");
        } else {
            editPetWeight.setText(
                    String.valueOf(profile.weightKg)
            );
        }
    }

    private void saveProfile() {
        if (!formReady || saving) {
            return;
        }

        editPetName.setError(null);
        editPetWeight.setError(null);

        String name = editPetName.getText()
                .toString()
                .trim();

        String breed = editPetBreed.getText()
                .toString()
                .trim();

        if (name.isEmpty()) {
            editPetName.setError("Введите кличку питомца");
            editPetName.requestFocus();
            return;
        }

        int speciesId = groupSpecies.getCheckedRadioButtonId();

        if (speciesId != R.id.radioCat
                && speciesId != R.id.radioDog) {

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

        Double weight = null;

        if (!weightText.isEmpty()) {
            try {
                weight = Double.parseDouble(weightText);

                if (Double.isNaN(weight)
                        || Double.isInfinite(weight)
                        || weight <= 0) {

                    editPetWeight.setError(
                            "Вес должен быть больше нуля"
                    );

                    editPetWeight.requestFocus();
                    return;
                }

            } catch (NumberFormatException exception) {
                editPetWeight.setError(
                        "Введите корректный вес"
                );

                editPetWeight.requestFocus();
                return;
            }
        }

        if (birthDateMillis != null
                && birthDateMillis > System.currentTimeMillis()) {

            Toast.makeText(
                    this,
                    "Дата рождения не может быть в будущем",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        PetProfileEntity profile = new PetProfileEntity();

        profile.id = PetProfileEntity.PROFILE_ID;
        profile.name = name;
        profile.breed = breed;

        profile.species = speciesId == R.id.radioCat
                ? PetProfileEntity.SPECIES_CAT
                : PetProfileEntity.SPECIES_DOG;

        profile.birthDateMillis = birthDateMillis;
        profile.weightKg = weight;

        saving = true;
        setFormEnabled(false);
        buttonSaveProfile.setText("Сохранение...");

        PetCareDatabase.databaseExecutor.execute(() -> {
            try {
                database.petProfileDao().saveProfile(profile);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    saving = false;
                    setFormEnabled(true);
                    buttonSaveProfile.setText("Сохранить профиль");

                    Toast.makeText(
                            this,
                            "Профиль сохранён",
                            Toast.LENGTH_SHORT
                    ).show();
                });

            } catch (Exception exception) {
                Log.e(
                        TAG,
                        "Не удалось сохранить профиль",
                        exception
                );

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    saving = false;
                    setFormEnabled(true);
                    buttonSaveProfile.setText("Сохранить профиль");

                    Toast.makeText(
                            this,
                            "Не удалось сохранить профиль. "
                                    + "Попробуйте снова.",
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private void setFormEnabled(boolean enabled) {
        editPetName.setEnabled(enabled);
        editPetBreed.setEnabled(enabled);
        editPetWeight.setEnabled(enabled);

        groupSpecies.setEnabled(enabled);

        for (int i = 0; i < groupSpecies.getChildCount(); i++) {
            groupSpecies.getChildAt(i).setEnabled(enabled);
        }

        buttonBirthDate.setEnabled(enabled);
        buttonSaveProfile.setEnabled(enabled);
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

                    birthDateMillis =
                            selectedDate.getTimeInMillis();

                    updateBirthDateText();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMaxDate(
                System.currentTimeMillis()
        );

        dialog.show();
    }

    private void updateBirthDateText() {
        if (birthDateMillis == null) {
            buttonBirthDate.setText("Выбрать дату");
            return;
        }

        SimpleDateFormat format = new SimpleDateFormat(
                "dd.MM.yyyy",
                Locale.getDefault()
        );

        buttonBirthDate.setText(
                format.format(new Date(birthDateMillis))
        );
    }

    private void restoreDraft(Bundle state) {
        editPetName.setText(state.getString(KEY_NAME, ""));
        editPetBreed.setText(state.getString(KEY_BREED, ""));
        editPetWeight.setText(state.getString(KEY_WEIGHT, ""));

        int speciesId = state.getInt(KEY_SPECIES, -1);

        if (speciesId == R.id.radioCat
                || speciesId == R.id.radioDog) {
            groupSpecies.check(speciesId);
        } else {
            groupSpecies.clearCheck();
        }

        birthDateMillis = state.containsKey(KEY_BIRTH_DATE)
                ? state.getLong(KEY_BIRTH_DATE)
                : null;

        updateBirthDateText();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        // При пересоздании во время загрузки или сохранения
        // новый экран повторно прочитает базу.
        boolean preserveDraft = formReady && !saving;

        outState.putBoolean(KEY_FORM_READY, preserveDraft);

        if (!preserveDraft) {
            return;
        }

        outState.putString(
                KEY_NAME,
                editPetName.getText().toString()
        );

        outState.putString(
                KEY_BREED,
                editPetBreed.getText().toString()
        );

        outState.putString(
                KEY_WEIGHT,
                editPetWeight.getText().toString()
        );

        outState.putInt(
                KEY_SPECIES,
                groupSpecies.getCheckedRadioButtonId()
        );

        if (birthDateMillis != null) {
            outState.putLong(KEY_BIRTH_DATE, birthDateMillis);
        }
    }
}