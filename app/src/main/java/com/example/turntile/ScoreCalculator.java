package com.example.turntile;
//Mostly a remnant of old score calculation, before the star count varied per level, still useful though
public class ScoreCalculator {
    public static final int START_SCORE = 1000;
    public static final int POINTS_PER_ROTATION = 15;
    public static final int POINTS_PER_SECOND = 2;
    public static final int MIN_SCORE = 100;

    private ScoreCalculator() {
    }

    public static int score(int rotations, int seconds) {
        int score = START_SCORE - rotations * POINTS_PER_ROTATION - seconds * POINTS_PER_SECOND;
        return Math.max(MIN_SCORE, score);
    }

    public static int stars(int score, Level level) {

        if (score >= level.starScores[2]) return 3;
        if (score >= level.starScores[1]) return 2;
        if (score >= level.starScores[0]) return 1;
        return 0;
    }

    //format time from seconds to minutes:seconds
    public static String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return minutes + ":" + (seconds < 10 ? "0" : "") + seconds;
    }
}
