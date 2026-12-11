package com.example.petcare;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EventDetailsActivity extends AppCompatActivity {

    private static final String TAG = "EventDetailsActivity";

    public static final String EXTRA_CATEGORY = "details_category";
    public static final String EXTRA_TITLE = "details_title";
    public static final String EXTRA_DESCRIPTION = "details_description";
    public static final String EXTRA_TIME = "details_time";

    private Button buttonEdit;
    private Button buttonDelete;
    private Button buttonBack;

    private boolean deleting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_event_details);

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

        Intent intent = getIntent();
        long eventId = intent.getLongExtra(
                PetEventAdapter.EXTRA_EVENT_ID,
                -1L
        );

        String category = intent.getStringExtra(EXTRA_CATEGORY);
        String title = intent.getStringExtra(EXTRA_TITLE);
        String description = intent.getStringExtra(EXTRA_DESCRIPTION);

        if (category == null || title == null || !intent.hasExtra(EXTRA_TIME)) {
            Toast.makeText(
                    this,
                    "Не удалось открыть событие",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        long eventTime = intent.getLongExtra(EXTRA_TIME, 0L);

        TextView textCategory = findViewById(R.id.textDetailsCategory);
        TextView textTitle = findViewById(R.id.textDetailsTitle);
        TextView textDate = findViewById(R.id.textDetailsDate);
        TextView textDescription = findViewById(R.id.textDetailsDescription);

        textCategory.setText(category);
        textTitle.setText(title);

        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "dd.MM.yyyy, HH:mm",
                Locale.getDefault()
        );
        textDate.setText(dateFormat.format(new Date(eventTime)));

        textDescription.setText(
                description == null || description.trim().isEmpty()
                        ? "Описание не указано"
                        : description
        );

        buttonEdit = findViewById(R.id.buttonDetailsEdit);
        buttonDelete = findViewById(R.id.buttonDetailsDelete);
        buttonBack = findViewById(R.id.buttonDetailsBack);

        buttonEdit.setOnClickListener(view -> openEditor(eventId));
        buttonDelete.setOnClickListener(view -> confirmDeletion(eventId, title));
        buttonBack.setOnClickListener(view -> finish());
    }

    private void openEditor(long eventId) {
        if (deleting || hasValidEventId(eventId)) {
            return;
        }

        Intent editIntent = new Intent(this, AddEditEventActivity.class);
        editIntent.putExtra(PetEventAdapter.EXTRA_EVENT_ID, eventId);
        startActivity(editIntent);

        // После закрытия формы вернёмся к обновлённому журналу.
        finish();
    }

    private void confirmDeletion(long eventId, String title) {
        if (deleting || hasValidEventId(eventId)) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Удалить запись?")
                .setMessage("Запись «" + title + "» будет удалена из журнала.")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить", (dialog, which) ->
                        deleteEvent(eventId)
                )
                .show();
    }

    private void deleteEvent(long eventId) {
        if (deleting) {
            return;
        }

        deleting = true;
        setActionsEnabled(false);
        buttonDelete.setText("Удаление...");

        PetCareDatabase database = PetCareDatabase.getInstance(this);

        PetCareDatabase.databaseExecutor.execute(() -> {
            try {
                int deletedRows = database.petEventDao().deleteById(eventId);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    Toast.makeText(
                            this,
                            deletedRows > 0
                                    ? "Запись удалена"
                                    : "Запись уже отсутствует",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                });
            } catch (Exception exception) {
                Log.e(TAG, "Не удалось удалить событие, ID: " + eventId, exception);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    deleting = false;
                    setActionsEnabled(true);
                    buttonDelete.setText("Удалить запись");

                    Toast.makeText(
                            this,
                            "Не удалось удалить запись. Попробуйте снова.",
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private boolean hasValidEventId(long eventId) {
        if (eventId > 0L) {
            return false;
        }

        Toast.makeText(
                this,
                "Не удалось определить ID записи",
                Toast.LENGTH_SHORT
        ).show();

        return true;
    }

    private void setActionsEnabled(boolean enabled) {
        buttonEdit.setEnabled(enabled);
        buttonDelete.setEnabled(enabled);
        buttonBack.setEnabled(enabled);
    }
}