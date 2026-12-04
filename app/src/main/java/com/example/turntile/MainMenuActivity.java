package com.example.turntile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

/**
 * Main menu screen.
 * Displays the TurnTile home layout and hosts the Settings fragment overlay.
 */
public class MainMenuActivity extends AppCompatActivity implements SettingsFragment.Listener {

    private static final String SETTINGS_TAG = "settings";

    private TextView tvLevelsStat;
    private TextView tvStarsStat;
    private TextView tvPlaySubtitle;
    private ProgressBar pbLevels;
    private View btnPlay;
    private View flSettingsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_menu);
        ScreenInsets.apply(findViewById(R.id.svMainContent));

        tvLevelsStat = findViewById(R.id.tvLevelsStat);
        tvStarsStat = findViewById(R.id.tvStarsStat);
        tvPlaySubtitle = findViewById(R.id.tvPlaySubtitle);
        pbLevels = findViewById(R.id.pbLevels);
        btnPlay = findViewById(R.id.btnPlay);
        flSettingsContainer = findViewById(R.id.flSettingsContainer);

        View btnSettings = findViewById(R.id.btnSettings);
        View btnLevels = findViewById(R.id.btnLevels);
        View btnProfile = findViewById(R.id.btnProfile);

        btnSettings.setOnClickListener(v -> openSettings());

        btnPlay.setOnClickListener(v -> {
            // Add Play element later
        });

        btnLevels.setOnClickListener(v -> {
            // Add Levels element later
        });

        btnProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        // Tapping the dark area around the settings card closes it.
        flSettingsContainer.setOnClickListener(v -> closeSettings());

        // Keep the scrim in step with the fragment (also handles the Back button).
        getSupportFragmentManager().addOnBackStackChangedListener(() -> {
            boolean showing = getSupportFragmentManager().findFragmentByTag(SETTINGS_TAG) != null;
            flSettingsContainer.setVisibility(showing ? View.VISIBLE : View.GONE);
        });
        if (getSupportFragmentManager().findFragmentByTag(SETTINGS_TAG) != null) {
            flSettingsContainer.setVisibility(View.VISIBLE);
        }

        // Static placeholder stats until levels & stars are wired up
        tvPlaySubtitle.setText(getString(R.string.home_play_subtitle, 1, "First Spark"));
        tvLevelsStat.setText(getString(R.string.home_levels_stat, 0, 12));
        tvStarsStat.setText(getString(R.string.home_stars_stat, 0, 36));
        pbLevels.setMax(12);
        pbLevels.setProgress(0);
    }

    private void openSettings() {
        FragmentManager fm = getSupportFragmentManager();
        if (fm.findFragmentByTag(SETTINGS_TAG) != null) {
            return; // already open (e.g. double tap)
        }
        fm.beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out,
                        android.R.anim.fade_in, android.R.anim.fade_out)
                .add(R.id.flSettingsContainer, new SettingsFragment(), SETTINGS_TAG)
                .addToBackStack(SETTINGS_TAG)
                .commit();
    }

    private void closeSettings() {
        getSupportFragmentManager().popBackStack();
    }

    @Override
    public void onSettingsClosed() {
        closeSettings();
    }

    @Override
    public void onProgressReset() {
        // Add progress reset UI update later
    }
}
