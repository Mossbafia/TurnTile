package com.example.turntile;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/**
 * Login screen.
 * Saves the player's username, rotates the center tile to connect the yellow circuit,
 * and transitions to MainMenuActivity.
 */
public class LoginActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "username";
    public static final String KEY_USERNAME = "username";

    private SharedPreferences prefs;
    private ImageView ivCenterTile;
    private ImageView ivReceiverStem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // If a user already exists, skip login and go straight to the main menu.
        String existingUser = prefs.getString(KEY_USERNAME, "");
        if (!existingUser.trim().isEmpty()) {
            goToMainMenu();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ScreenInsets.apply(findViewById(R.id.main));

        EditText usernameInput = findViewById(R.id.usernameInput);
        Button saveButton = findViewById(R.id.createProfileButton);
        ivCenterTile = findViewById(R.id.ivLoginCenterTile);
        ivReceiverStem = findViewById(R.id.ivLoginReceiverStem);

        saveButton.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();

            if (username.length() < 2) {
                usernameInput.setError("Your name needs at least 2 characters.");
                return;
            }

            prefs.edit().putString(KEY_USERNAME, username).apply();
            Toast.makeText(LoginActivity.this, "Username Saved Successfully!", Toast.LENGTH_SHORT).show();

            saveButton.setEnabled(false);
            usernameInput.setEnabled(false);

            // Rotate center tile to connect the circuit and tint both pieces yellow
            ivCenterTile.animate()
                    .rotation(0f)
                    .setDuration(260)
                    .withEndAction(() -> {
                        ColorStateList yellowTint = ColorStateList.valueOf(
                                ContextCompat.getColor(this, R.color.pipe_yellow));
                        ivCenterTile.setImageTintList(yellowTint);
                        ivReceiverStem.setImageTintList(yellowTint);
                        ivCenterTile.postDelayed(this::goToMainMenu, 350);
                    })
                    .start();
        });
    }

    private void goToMainMenu() {
        startActivity(new Intent(this, MainMenuActivity.class));
        finish();
    }

    @Override
    protected void onDestroy() {
        if (ivCenterTile != null) {
            ivCenterTile.animate().cancel();
        }
        super.onDestroy();
    }
}
