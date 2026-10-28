package com.example.petcare;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Системные отступы.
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

        // Переход к профилю питомца.
        findViewById(R.id.buttonOpenProfile)
                .setOnClickListener(view -> {
                    Intent intent = new Intent(
                            MainActivity.this,
                            PetProfileActivity.class
                    );

                    startActivity(intent);
                });

        // Переход к журналу событий.
        findViewById(R.id.buttonOpenEvents)
                .setOnClickListener(view -> {
                    Intent intent = new Intent(
                            MainActivity.this,
                            EventListActivity.class
                    );

                    startActivity(intent);
                });
    }
}