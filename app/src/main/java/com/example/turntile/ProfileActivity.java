package com.example.turntile;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.time.Duration;

/**
 * Profile screen.
 * Shows the player's centered name, general stats, top 3 best levels,
 * and actions to change name or clear the profile.
 */
public class ProfileActivity extends AppCompatActivity {

    GameData data;
    private TextView txtName;
    private TextView txtLevels;
    private TextView txtStars;
    private TextView txtTime;
    private TextView txtRotations;
    private TextView txtTotalScore;
    private LinearLayout levelBestList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        data = new GameData(this);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        ScreenInsets.apply(findViewById(R.id.main));

        ImageButton btnBack = findViewById(R.id.btnBack);
        Button btnChangeName = findViewById(R.id.btnChangeName);
        Button btnAchievements = findViewById(R.id.btnAchievements);
        Button btnClear = findViewById(R.id.btnClearProfile);
        txtName = findViewById(R.id.txtProfileName);
        txtLevels = findViewById(R.id.txtStatLevels);
        txtStars = findViewById(R.id.txtStatStars);
        txtTime = findViewById(R.id.txtStatTime);
        txtRotations = findViewById(R.id.txtStatRotations);
        txtTotalScore = findViewById(R.id.txtStatTotalScore);

        btnBack.setOnClickListener(v -> finish());
        btnChangeName.setOnClickListener(v -> showChangeNameDialog());
        btnClear.setOnClickListener(v -> showClearProfileDialog());
        btnAchievements.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileActivity.this, AchievementActivity.class);
                startActivity(intent);
            }
        });

        showProfile();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        data = new GameData(this);
        String username = data.getPlayerName();
        txtName.setText(username);
        txtLevels.setText(getString(R.string.stat_levels, data.getLevelsCompleted(), LevelRepository.getLevelCount()));
        txtStars.setText(getString(R.string.stat_stars, data.getCollectedStars(), LevelRepository.getLevelCount() * 3));
        int totalSeconds = data.getTotalPlaySeconds();
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;
        txtTime.setText(getString(R.string.stat_time, String.format("%02d:%02d:%02d", hours, minutes, seconds)));
        txtRotations.setText(getString(R.string.stat_rotations, data.getTotalRotations()));
        txtTotalScore.setText(getString(R.string.stat_total_score, data.getTotalScore()));
    }

    private void showProfile() {
        String username = data.getPlayerName();
        txtName.setText(username);
        txtLevels.setText(getString(R.string.stat_levels, data.getLevelsCompleted(), LevelRepository.getLevelCount()));
        txtStars.setText(getString(R.string.stat_stars, data.getCollectedStars(), LevelRepository.getLevelCount() * 3));
        int totalSeconds = data.getTotalPlaySeconds();
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;
        txtTime.setText(getString(R.string.stat_time, String.format("%02d:%02d:%02d", hours, minutes, seconds)));
        txtRotations.setText(getString(R.string.stat_rotations, data.getTotalRotations()));
        txtTotalScore.setText(getString(R.string.stat_total_score, data.getTotalScore()));
    }

    private void showChangeNameDialog() {
        String currentName = data.getPlayerName();
        EditText input = new EditText(this);
        input.setHint(R.string.name_hint);
        input.setTextColor(ContextCompat.getColor(this, R.color.text_cream));
        input.setHintTextColor(ContextCompat.getColor(this, R.color.text_slate));
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
        input.setSingleLine(true);
        input.setText(currentName);
        input.setSelection(currentName.length());

        FrameLayout container = new FrameLayout(this);
        int padding = (int) (24 * getResources().getDisplayMetrics().density);
        container.setPadding(padding, padding / 2, padding, 0);
        container.addView(input);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.change_name_title)
                .setMessage(R.string.name_message)
                .setView(container)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, null)
                .create();

        dialog.setOnShowListener(d -> {
            DialogStyler.styleConfirm(this, dialog);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String name = input.getText().toString().trim();
                String error = data.validateName(name);
                if (error != null){
                    Toast.makeText(ProfileActivity.this, error, Toast.LENGTH_SHORT).show();
                    return;
                }
                data.setPlayerName(name);
                dialog.dismiss();
                Toast.makeText(this, R.string.name_saved, Toast.LENGTH_SHORT).show();
                showProfile();
            });
        });
        dialog.show();
    }

    private void showClearProfileDialog() {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.clear_profile_title)
                .setMessage(R.string.clear_profile_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.clear, (d, which) -> {
                    data.resetAll();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .create();
        dialog.setOnShowListener(d -> DialogStyler.styleDestructive(this, dialog));
        dialog.show();
    }
}
