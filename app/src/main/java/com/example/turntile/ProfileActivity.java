package com.example.turntile;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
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

/**
 * Profile screen.
 * Shows the player's centered name, general stats, top 3 best levels,
 * and actions to change name or clear the profile.
 */
public class ProfileActivity extends AppCompatActivity {

    private SharedPreferences prefs;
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
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        ScreenInsets.apply(findViewById(R.id.main));
        prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);

        ImageButton btnBack = findViewById(R.id.btnBack);
        Button btnChangeName = findViewById(R.id.btnChangeName);
        Button btnClear = findViewById(R.id.btnClearProfile);
        txtName = findViewById(R.id.txtProfileName);
        txtLevels = findViewById(R.id.txtStatLevels);
        txtStars = findViewById(R.id.txtStatStars);
        txtTime = findViewById(R.id.txtStatTime);
        txtRotations = findViewById(R.id.txtStatRotations);
        txtTotalScore = findViewById(R.id.txtStatTotalScore);
        levelBestList = findViewById(R.id.levelBestList);

        btnBack.setOnClickListener(v -> finish());
        btnChangeName.setOnClickListener(v -> showChangeNameDialog());
        btnClear.setOnClickListener(v -> showClearProfileDialog());

        showProfile();
    }

    private void showProfile() {
        String username = prefs.getString(LoginActivity.KEY_USERNAME, "Player");
        txtName.setText(username);

        // Placeholder stats until level progression is wired up
        txtLevels.setText(getString(R.string.stat_levels, 0, 12));
        txtStars.setText(getString(R.string.stat_stars, 0, 36));
        txtTime.setText(getString(R.string.stat_time, "0:00"));
        txtRotations.setText(getString(R.string.stat_rotations, 0));
        txtTotalScore.setText(getString(R.string.stat_total_score, 0));

        // Populate top 3 played levels once LevelRepository is added
        levelBestList.removeAllViews();
        TextView empty = new TextView(this);
        empty.setText(R.string.no_levels_played);
        empty.setTextColor(ContextCompat.getColor(this, R.color.text_slate));
        empty.setTextSize(14);
        levelBestList.addView(empty);
    }

    private void showChangeNameDialog() {
        String currentName = prefs.getString(LoginActivity.KEY_USERNAME, "");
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
                if (name.length() < 2) {
                    input.setError("Your name needs at least 2 characters.");
                    return;
                }
                prefs.edit().putString(LoginActivity.KEY_USERNAME, name).apply();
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
                    prefs.edit().clear().apply();
                    getSharedPreferences(SettingsFragment.ACCOUNT_FILE, MODE_PRIVATE).edit().clear().apply();
                    getSharedPreferences(SettingsFragment.LEVELS_FILE, MODE_PRIVATE).edit().clear().apply();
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
