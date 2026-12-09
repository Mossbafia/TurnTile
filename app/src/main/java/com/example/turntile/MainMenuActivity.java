package com.example.turntile;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

//The main menu :D
public class MainMenuActivity extends AppCompatActivity implements SettingsFragment.Listener {

    private static final String SETTINGS_TAG = "settings";

    private TextView tvLevelsStat;
    private TextView tvStarsStat;
    private TextView tvPlaySubtitle;
    private ProgressBar pbLevels;
    private View btnPlay;
    private View flSettingsContainer;

    private Level l;

    GameData data;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        //If music is remembered to be off on startup... dont play it! otherwise do
        SharedPreferences account = this.getSharedPreferences(
                SettingsFragment.ACCOUNT_FILE, Context.MODE_PRIVATE);
        if(account.getBoolean(SettingsFragment.KEY_SHOW_HINTS, true)){
            SoundPlayer.startMusic(this);
        }
        super.onCreate(savedInstanceState);

        data = new GameData(this); //data needs to be fetched a lot to make sure the continue button is correct (and the star and level complete count)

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

        //find what level is next for user to play so it can be loaded when hitting play
        l = data.getLastUnplayedLevel();
        btnPlay.setOnClickListener(v -> {
            Intent intent = new Intent(this, GameBoard.class);
            intent.putExtra(GameBoard.EXTRA_LEVEL_ID, l.id);
            startActivity(intent);
        });

        btnLevels.setOnClickListener(v -> openLevelSelect());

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

        tvPlaySubtitle.setText(getString(R.string.home_play_subtitle, l.id, l.name));
        tvLevelsStat.setText(getString(R.string.home_levels_stat, data.getLevelsCompleted(), LevelRepository.getLevelCount()));
        tvStarsStat.setText(getString(R.string.home_stars_stat, data.getCollectedStars(), LevelRepository.getLevelCount() * 3));
        pbLevels.setMax(LevelRepository.getLevelCount() * 3);
        pbLevels.setProgress(data.getCollectedStars());
    }

    //When repoening the activity from any other, make sure the text is right
    @Override
    protected void onRestart() {
        super.onRestart();
        data = new GameData(this);
        l = data.getLastUnplayedLevel();
        tvPlaySubtitle.setText(getString(R.string.home_play_subtitle, l.id, l.name));
        tvLevelsStat.setText(getString(R.string.home_levels_stat, data.getLevelsCompleted(), LevelRepository.getLevelCount()));
        tvStarsStat.setText(getString(R.string.home_stars_stat, data.getCollectedStars(), LevelRepository.getLevelCount() * 3));
        pbLevels.setMax(LevelRepository.getLevelCount() * 3);
        pbLevels.setProgress(data.getCollectedStars());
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

    private void openLevelSelect(){
        startActivity(new Intent(this, LevelSelectActivity.class));
    }

    private void closeSettings() {
        getSupportFragmentManager().popBackStack();
    }

    @Override
    public void onSettingsClosed() {
        closeSettings();
    }

    //updating text again when progress is reset
    @Override
    public void onProgressReset() {
        data = new GameData(this);
        l = data.getLastUnplayedLevel();
        tvPlaySubtitle.setText(getString(R.string.home_play_subtitle, l.id, l.name));
        tvLevelsStat.setText(getString(R.string.home_levels_stat, data.getLevelsCompleted(), LevelRepository.getLevelCount()));
        tvStarsStat.setText(getString(R.string.home_stars_stat, data.getCollectedStars(), LevelRepository.getLevelCount() * 3));
        pbLevels.setMax(LevelRepository.getLevelCount() * 3);
        pbLevels.setProgress(data.getCollectedStars());
    }
}
