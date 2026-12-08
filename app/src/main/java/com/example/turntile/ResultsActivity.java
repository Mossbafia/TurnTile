package com.example.turntile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class ResultsActivity extends AppCompatActivity {

    public static final String EXTRA_LEVEL_ID = "com.example.turntile.RESULT_LEVEL_ID";
    public static final String EXTRA_SCORE = "com.example.turntile.RESULT_SCORE";
    public static final String EXTRA_STARS = "com.example.turntile.RESULT_STARS";
    public static final String EXTRA_SECONDS = "com.example.turntile.RESULT_SECONDS";
    public static final String EXTRA_ROTATIONS = "com.example.turntile.RESULT_ROTATIONS";
    public static final String EXTRA_NEW_BEST = "com.example.turntile.RESULT_NEW_BEST";
    public static final String EXTRA_BOARD_STATE = "com.example.turntile.RESULT_BOARD_STATE";
    public static final String EXTRA_NEW_ACHIEVEMENTS = "EXTRA_NEW_ACHIEVEMENTS";

    private int levelId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_results);
        ScreenInsets.apply(findViewById(R.id.main));

        android.content.Intent intent = getIntent();
        levelId = intent.getIntExtra(EXTRA_LEVEL_ID, 1);
        int score = intent.getIntExtra(EXTRA_SCORE, 0);
        int stars = intent.getIntExtra(EXTRA_STARS, 0);
        int seconds = intent.getIntExtra(EXTRA_SECONDS, 0);
        int rotations = intent.getIntExtra(EXTRA_ROTATIONS, 0);
        boolean newBest = intent.getBooleanExtra(EXTRA_NEW_BEST, false);
        String boardState = intent.getStringExtra(EXTRA_BOARD_STATE);
        ArrayList<String> newlyUnlockedIds = intent.getStringArrayListExtra(EXTRA_NEW_ACHIEVEMENTS);

        if (newlyUnlockedIds == null) {
            newlyUnlockedIds = new ArrayList<>();
        }

        Level level = LevelRepository.getLevel(levelId);
        String levelName = level != null ? level.name : "";
        GameData data = new GameData(this);

        TextView txtLevel = findViewById(R.id.txtResultLevel);
        TextView txtScore = findViewById(R.id.txtResultScore);
        TextView txtNewBest = findViewById(R.id.txtNewBest);
        TextView txtDetails = findViewById(R.id.txtResultDetails);
        TextView txtNewAchievements = findViewById(R.id.txtNewAchievements);
        ImageView[] starViews = {
                findViewById(R.id.resultStar1),
                findViewById(R.id.resultStar2),
                findViewById(R.id.resultStar3)
        };

        txtLevel.setText(getString(R.string.level_title, levelId, levelName));
        txtScore.setText(String.valueOf(score));
        txtNewBest.setVisibility(newBest ? View.VISIBLE : View.GONE);
        String time = ScoreCalculator.formatTime(seconds);
        txtDetails.setText(getString(R.string.result_details, time, rotations, data.getBestScore(levelId)));

        // display achievements unlocked during this level
        if (!newlyUnlockedIds.isEmpty()) {

            AchievementManager achievementManager = new AchievementManager(this);

            StringBuilder message = new StringBuilder();
            message.append("Achievement Unlocked!\n\n");

            for (AchievementManager.Achievement achievement :
                    achievementManager.getAllAchievement()) {

                if (newlyUnlockedIds.contains(achievement.id)) {
                    message.append(achievement.title).append("\n").append(achievement.description).append("\n\n");
                }
            }

            txtNewAchievements.setText(message.toString().trim());
            txtNewAchievements.setVisibility(View.VISIBLE);

        } else {
            txtNewAchievements.setVisibility(View.GONE);
        }

        // Stars pop in one after another.
        for (int i = 0; i < 3; i++) {
            ImageView star = starViews[i];
            star.setImageResource(i < stars ? R.drawable.ic_star_filled : R.drawable.ic_star_empty);
            if (i < stars) {
                star.setScaleX(0f);
                star.setScaleY(0f);
                star.animate().scaleX(1f).scaleY(1f).setStartDelay(250L * i + 150).setDuration(250).start();
            }
        }

        Button btnNext = findViewById(R.id.btnNextLevel);
        Button btnReview = findViewById(R.id.btnReviewBoard);
        Button btnReplay = findViewById(R.id.btnReplay);
        Button btnShare = findViewById(R.id.btnShare);
        Button btnLevels = findViewById(R.id.btnLevelSelect);

        boolean hasNext = levelId < LevelRepository.getLevelCount();
        btnNext.setEnabled(hasNext);
        if (!hasNext) {
            btnNext.setText(R.string.all_levels_done);
        }
        btnNext.setOnClickListener(v -> openLevel(levelId + 1));
        if (boardState != null && !boardState.isEmpty()) {
            btnReview.setOnClickListener(v -> {
                Intent review = new Intent(this, GameBoard.class);
                review.putExtra(GameBoard.EXTRA_LEVEL_ID, levelId);
                review.putExtra(GameBoard.EXTRA_REVIEW_STATE, boardState);
                review.putExtra(GameBoard.EXTRA_REVIEW_SECONDS, seconds);
                review.putExtra(GameBoard.EXTRA_REVIEW_ROTATIONS, rotations);
                startActivity(review);
            });
        } else {
            btnReview.setVisibility(View.GONE);
        }
        btnReplay.setOnClickListener(v -> openLevel(levelId));
        btnLevels.setOnClickListener(v -> finish()); // the level list is underneath this screen
        btnShare.setOnClickListener(v -> shareScore(levelName, score, stars, time));
    }

    private void openLevel(int id) {
        Intent intent = new Intent(this, GameBoard.class);
        intent.putExtra(GameBoard.EXTRA_LEVEL_ID, id);
        startActivity(intent);
        finish();
    }

    /** Implicit intent: lets the player pick any app that can share text. */
    private void shareScore(String levelName, int score, int stars, String time) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_message, levelId, levelName, score, stars, time));
        startActivity(Intent.createChooser(send, getString(R.string.share_chooser)));
    }
}