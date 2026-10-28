package com.example.petcare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EventDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY = "details_category";
    public static final String EXTRA_TITLE = "details_title";
    public static final String EXTRA_DESCRIPTION = "details_description";
    public static final String EXTRA_TIME = "details_time";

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

        String category = intent.getStringExtra(EXTRA_CATEGORY);
        String title = intent.getStringExtra(EXTRA_TITLE);
        String description = intent.getStringExtra(EXTRA_DESCRIPTION);

        if (category == null
                || title == null
                || !intent.hasExtra(EXTRA_TIME)) {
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
        TextView textDescription = findViewById(
                R.id.textDetailsDescription
        );

        textCategory.setText(category);
        textTitle.setText(title);

        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "dd.MM.yyyy, HH:mm",
                Locale.getDefault()
        );

        textDate.setText(dateFormat.format(new Date(eventTime)));

        if (description == null || description.trim().isEmpty()) {
            textDescription.setText("Описание не указано");
        } else {
            textDescription.setText(description);
        }

        findViewById(R.id.buttonDetailsBack)
                .setOnClickListener(view -> finish());
    }
}