package com.example.turntile;

import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class AchievementActivity extends AppCompatActivity {

    private LinearLayout achievementList;
    private TextView txtAchievementSummary;
    private AchievementManager achievementManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_achievements);

        ScreenInsets.apply(findViewById(R.id.main));

        achievementManager = new AchievementManager(this);

        achievementList = findViewById(R.id.achievementList);
        txtAchievementSummary = findViewById(R.id.txtAchievementSummary);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        displayAchievements();
    }

    private void displayAchievements() {
        List<AchievementManager.Achievement> achievements = achievementManager.getAllAchievement();

        int unlockedCount = 0;

        for (AchievementManager.Achievement achievement : achievements) {

            if (achievement.unlocked) {
                unlockedCount++;
            }
        }

        //updates the achievement summary
        txtAchievementSummary.setText(unlockedCount + " / " + achievements.size() + " Achievements Unlocked");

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

    @Override
    protected void onResume() {
        super.onResume();

        if (achievementList != null) {
            displayAchievements();
        }
    }
}
