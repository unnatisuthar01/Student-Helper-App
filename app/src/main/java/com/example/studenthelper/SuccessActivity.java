package com.example.studenthelper;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class SuccessActivity extends AppCompatActivity {

    public static final String EXTRA_MESSAGE = "success_message";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_success);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.screen_root),
                (view, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout());
                    view.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });

        String message = getIntent().getStringExtra(EXTRA_MESSAGE);
        if (message != null && !message.trim().isEmpty()) {
            ((TextView) findViewById(R.id.text_success_message)).setText(message);
        }

        MaterialButton continueButton = findViewById(R.id.btn_continue);
        continueButton.setOnClickListener(view -> finish());
    }
}
