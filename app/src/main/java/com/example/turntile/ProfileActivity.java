package com.example.turntile;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.time.Duration;
import java.util.List;


//the profile screen... just a lot of view updating really......
public class ProfileActivity extends AppCompatActivity {

    GameData data;
    private TextView txtName;
    private TextView txtLevels;
    private TextView txtStars;
    private TextView txtTime;
    private TextView txtRotations;
    private TextView txtTotalScore;

    private LinearLayout achievementList;

    AchievementManager AM;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        data = new GameData(this);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        ScreenInsets.apply(findViewById(R.id.main));

        ImageButton btnBack = findViewById(R.id.btnBack);
        Button btnChangeName = findViewById(R.id.btnChangeName);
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
        achievementList = findViewById(R.id.achivementlist);

        AM = new AchievementManager(this);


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

    @Override
    protected void onResume() {
        super.onResume();
        if (achievementList != null) {
            displayAchievements();
        }
    }

    private void displayAchievements() {
        List<AchievementManager.Achievement> achievements = AM.getAllAchievement();

        int unlockedCount = 0;

        for (AchievementManager.Achievement achievement : achievements) {

            if (achievement.unlocked) {
                unlockedCount++;
            }
        }

        //updates the achievement summary
        TextView tas = findViewById(R.id.txtAchievementSummary2);
        tas.setText(unlockedCount + " / " + achievements.size() + " Achievements Unlocked");

        //remove existing cards before rebuilding the list
        achievementList.removeAllViews();

        for (AchievementManager.Achievement achievement : achievements) {
            addAchievementCard(achievement);
        }
    }

    private void addAchievementCard(AchievementManager.Achievement achievement) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(18, 22, 18, 22);
        card.setMinimumHeight(105);

        //card background
        GradientDrawable background = new GradientDrawable();
        background.setColor(android.graphics.Color.rgb(29, 39, 58));
        background.setCornerRadius(20f);
        background.setStroke(2, achievement.unlocked ? android.graphics.Color.rgb(246, 190, 65) : android.graphics.Color.rgb(65, 76, 95));

        card.setBackground(background);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = 16;
        achievementList.addView(card, cardParams);

        //achievement icon
        TextView icon = new TextView(this);
        icon.setText(achievement.unlocked ? "🏆" : "🔒");
        icon.setTextSize(32);

        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(64, LinearLayout.LayoutParams.WRAP_CONTENT);

        iconParams.rightMargin = 14;
        iconParams.gravity = Gravity.CENTER_VERTICAL;

        icon.setGravity(Gravity.CENTER);
        icon.setTextSize(30);

        card.addView(icon, iconParams);

        //details container
        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);

        detailsParams.leftMargin = 4;
        card.addView(details, detailsParams);

        //achievement title
        TextView title = new TextView(this);
        title.setText(achievement.title);
        title.setTextColor(android.graphics.Color.WHITE);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);

        details.addView(title);

        //achievement description
        TextView description = new TextView(this);
        description.setText(achievement.description);
        description.setTextColor(android.graphics.Color.LTGRAY);
        description.setTextSize(14);

        LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);

        descriptionParams.topMargin = 5;
        details.addView(description, descriptionParams);

        //achievement progress
        TextView progressText = new TextView(this);
        progressText.setText(achievement.progress + " / " + achievement.target);
        progressText.setTextColor(android.graphics.Color.rgb(246, 190, 65));
        progressText.setTextSize(13);

        LinearLayout.LayoutParams progressTextParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);

        progressTextParams.topMargin = 9;
        details.addView(progressText, progressTextParams);

        //progress bar
        ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);

        progressBar.setMax(achievement.target);
        progressBar.setProgress(achievement.progress);
        progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.rgb(255, 193, 7)));

        progressBar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.rgb(75, 85, 100)));

        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 10);

        progressParams.topMargin = 6;
        details.addView(progressBar, progressParams);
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
