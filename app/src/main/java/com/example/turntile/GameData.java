package com.example.turntile;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Map;

public class GameData {
    public static final String ACCOUNT_FILE = "turntile_account";
    public static final String LEVELS_FILE = "turntile_levels";

    // Account keys
    public static final String KEY_PLAYER_NAME = "player_name";
    public static final String KEY_SOUND_ENABLED = "sound_enabled";
    public static final String KEY_SHOW_HINTS = "show_hints";
    public static final String KEY_TOTAL_PLAY_SECONDS = "total_play_seconds";
    public static final String KEY_TOTAL_ROTATIONS = "total_rotations";

    // Level keys (the level id is added to the end, e.g. "best_score_3")
    private static final String KEY_COMPLETED = "completed_";
    private static final String KEY_BEST_SCORE = "best_score_";

    private static final String KEY_LEVEL = "level_";
    private static final String KEY_STARS = "stars_";
    private static final String KEY_STATE = "state_";
    private static final String KEY_STATE_SECONDS = "state_seconds_";
    private static final String KEY_STATE_ROTATIONS = "state_rotations_";

    private final SharedPreferences account;
    private final SharedPreferences levels;

    public GameData(Context context) {
        account = context.getSharedPreferences(ACCOUNT_FILE, Context.MODE_PRIVATE);
        levels = context.getSharedPreferences(LEVELS_FILE, Context.MODE_PRIVATE);
    }

    // ----- Profile -----

    public boolean hasPlayer() {
        return !getPlayerName().isEmpty();
    }

    public String getPlayerName() {
        return account.getString(KEY_PLAYER_NAME, "");
    }

    public void setPlayerName(String name) {
        account.edit().putString(KEY_PLAYER_NAME, name).apply();
    }

    /**
     * Checks a display name. Returns null if it's fine, otherwise a message to show.
     */
    public static String validateName(String raw) {
        String name = raw == null ? "" : raw.trim();
        if (name.isEmpty()) {
            return "Please enter a name.";
        }
        if (name.length() < 2) {
            return "Your name needs at least 2 characters.";
        }
        if (name.length() > 16) {
            return "Your name can be at most 16 characters.";
        }
        if (!name.matches("[A-Za-z0-9 _-]+")) {
            return "Use letters, numbers, spaces, - or _ only.";
        }
        return null;
    }

    // ----- Settings -----

    public boolean isSoundEnabled() {
        return account.getBoolean(KEY_SOUND_ENABLED, true);
    }

    public void setSoundEnabled(boolean enabled) {
        account.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply();
    }

    public boolean isShowHints() {
        return account.getBoolean(KEY_SHOW_HINTS, true);
    }

    public void setShowHints(boolean show) {
        account.edit().putBoolean(KEY_SHOW_HINTS, show).apply();
    }

    // ----- Overall stats -----

    public int getTotalPlaySeconds() {
        return account.getInt(KEY_TOTAL_PLAY_SECONDS, 0);
    }

    public int getTotalRotations() {
        return account.getInt(KEY_TOTAL_ROTATIONS, 0);
    }

    public int getTotalScore(){
        int counter = 0;
        for (Level l : LevelRepository.getLevels()){
            counter+=getBestScore(l.id);
        }
        return counter;
    }

    /** Adds play time and rotations from a session to the running totals. */
    public void addToTotals(int seconds, int rotations) {
        if (seconds == 0 && rotations == 0) return;
        account.edit()
                .putInt(KEY_TOTAL_PLAY_SECONDS, getTotalPlaySeconds() + seconds)
                .putInt(KEY_TOTAL_ROTATIONS, getTotalRotations() + rotations)
                .apply();
    }

    public int getLevelsCompleted() {
        int count = 0;
        for (Level level : LevelRepository.getLevels()) {
            if (isCompleted(level.id)) count++;
        }
        return count;
    }

    public int getCollectedStars(){
        int count = 0;
        for (Level level : LevelRepository.getLevels()){
            count+=getStars(level.id);
        }
        return count;
    }

    public Level getLastUnplayedLevel(){
        for (Level l : LevelRepository.getLevels()){
            String check = KEY_LEVEL + l.id;
            if(levels.getString(check, null) == null){
                return l;
            }
        }
        return LevelRepository.getLevels().get(LevelRepository.getLevels().size()-1);
    }

    /** Clears level results but keeps the name and settings. */
    public void resetProgress() {
        levels.edit().clear().apply();
        account.edit()
                .remove(KEY_TOTAL_PLAY_SECONDS)
                .remove(KEY_TOTAL_ROTATIONS)
                .apply();
    }

    // Delete Profile (All save data)

    public void resetAll(){
        levels.edit().clear().apply();
        account.edit().clear().apply();
    }

    // ----- Per level -----

    public boolean isCompleted(int levelId) {
        return levels.getBoolean(KEY_COMPLETED + levelId, false);
    }

    public int starCounter(int levelId){
        return levels.getInt(KEY_STARS + levelId, 0);
    }

    /** Level 1 is always open; every other level opens when the one before it is completed. */
    public boolean isUnlocked(int levelId) {
        return levelId <= 1 || isCompleted(levelId - 1);
    }

    public int getBestScore(int levelId) {
        return levels.getInt(KEY_BEST_SCORE + levelId, 0);
    }

    public int getStars(int levelId) {
        return levels.getInt(KEY_STARS + levelId, 0);
    }

    /**
     * Saves a finished level. Keeps the best score and best stars.
     * Returns true if this is a new best score.
     */
    public boolean saveResult(int levelId, int score, int stars) {
        boolean newBest = !isCompleted(levelId) || score > getBestScore(levelId);
        SharedPreferences.Editor editor = levels.edit();
        editor.putBoolean(KEY_COMPLETED + levelId, true);
        if (newBest) {
            editor.putInt(KEY_BEST_SCORE + levelId, score);
        }
        editor.putInt(KEY_STARS + levelId, Math.max(stars, getStars(levelId)));
        editor.putString(KEY_LEVEL + levelId, LevelRepository.getLevel(levelId).name);
        editor.apply();
        clearLevelState(levelId);
        return newBest;
    }

    // ----- Unfinished level ("Level State" in the proposal) -----

    public boolean hasLevelState(int levelId) {
        return levels.contains(KEY_STATE + levelId);
    }

    public String getLevelState(int levelId) {
        return levels.getString(KEY_STATE + levelId, null);
    }

    public int getLevelStateSeconds(int levelId) {
        return levels.getInt(KEY_STATE_SECONDS + levelId, 0);
    }

    public int getLevelStateRotations(int levelId) {
        return levels.getInt(KEY_STATE_ROTATIONS + levelId, 0);
    }

    public void saveLevelState(int levelId, String boardText, int seconds, int rotations) {
        levels.edit()
                .putString(KEY_STATE + levelId, boardText)
                .putInt(KEY_STATE_SECONDS + levelId, seconds)
                .putInt(KEY_STATE_ROTATIONS + levelId, rotations)
                .apply();
    }

    public void clearLevelState(int levelId) {
        levels.edit()
                .remove(KEY_STATE + levelId)
                .remove(KEY_STATE_SECONDS + levelId)
                .remove(KEY_STATE_ROTATIONS + levelId)
                .apply();
    }

}
