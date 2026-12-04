package com.example.turntile;

public class ScoreCalculator {
    public static final int START_SCORE = 1000;
    public static final int POINTS_PER_ROTATION = 15;
    public static final int POINTS_PER_SECOND = 2;
    public static final int MIN_SCORE = 100;

    public static final int THREE_STARS = 750;
    public static final int TWO_STARS = 500;
    public static final int ONE_STAR = 250;

    private ScoreCalculator() {
    }

    public static int score(int rotations, int seconds) {
        int score = START_SCORE - rotations * POINTS_PER_ROTATION - seconds * POINTS_PER_SECOND;
        return Math.max(MIN_SCORE, score);
    }

    public static int stars(int score) {
        if (score >= THREE_STARS) return 3;
        if (score >= TWO_STARS) return 2;
        if (score >= ONE_STAR) return 1;
        return 0;
    }

    /** e.g. 75 seconds becomes "1:15" */
    public static String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return minutes + ":" + (seconds < 10 ? "0" : "") + seconds;
    }
}
