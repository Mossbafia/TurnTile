package com.example.turntile;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public class AchievementManager {

    private final SharedPreferences preferences;
    private final GameData gameData;

    //unique identifiers for our achievements
    public static final String FIRST_CONNECTION = "first_connection";
    public static final String POWER_TECHNICIAN = "power_technician";
    public static final String MASTER_ELECTRICIAN = "master_electrician";
    public static final String PERFECT_CIRCUIT = "perfect_circuit";
    public static final String PERFECTIONIST = "perfectionist";
    public static final String PUZZLE_VETERAN = "puzzle_veteran";

    public AchievementManager(Context context){

        preferences = context.getSharedPreferences(GameData.LEVELS_FILE, Context.MODE_PRIVATE);
        gameData = new GameData(context);
    }

    public static class Achievement { //represents one achievement and its current progress

        public final String id;
        public final String title;
        public final String description;

        public final int progress;
        public final int target;

        public final boolean unlocked;

        public Achievement(String id, String title, String description, int progress, int target, boolean unlocked) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.progress = progress;
            this.target = target;
            this.unlocked = unlocked;
        }
    }

        public List<Achievement> checkAchievements(){
            List<Achievement> newlyUnlocked = new ArrayList<>();
            int completedLevels = gameData.getLevelsCompleted();
            int perfectLevels = countPerfectLevels();

            //complete your first level
            unlockIfEligible(FIRST_CONNECTION, "First Connecction", "Complete your first level", completedLevels, 1, newlyUnlocked);

            unlockIfEligible(POWER_TECHNICIAN, "Power Technician", "Complete 4 levels", completedLevels, 10, newlyUnlocked);

            unlockIfEligible(MASTER_ELECTRICIAN, "Master Electrician", "Complete 10 levels", completedLevels, 20, newlyUnlocked);

            unlockIfEligible(PERFECT_CIRCUIT, "Perfect Circuit", "Earn 3 stars on a level", perfectLevels, 1, newlyUnlocked);

            unlockIfEligible(PERFECTIONIST, "Perfectionist", "Earn 3 stars on all levels", perfectLevels, LevelRepository.getLevelCount(), newlyUnlocked);

            unlockIfEligible(PUZZLE_VETERAN, "Puzzle Veteran", "Complete every available level", completedLevels, LevelRepository.getLevelCount(), newlyUnlocked);

            return  newlyUnlocked;
        }

        private int countPerfectLevels(){ //counts levels where player's result is 3 stars
            int count = 0;

            for(Level level : LevelRepository.getLevels()){
                if(gameData.getStars(level.id) == 3){
                    count++;
                }
            }
            return count;
        }

        //unlocks the target/achievement
        private void unlockIfEligible(String id, String title, String description, int progress, int target, List<Achievement> newlyUnlocked){

            boolean alreadyUnlocked = isUnlocked(id);

            if(progress >= target && !alreadyUnlocked){
                preferences.edit().putBoolean("achievement_unlocked_" + id, true).apply();

                newlyUnlocked.add(new Achievement(id, title, description, progress, target, true));
            }
        }

        //checks whether an achievement has already been unlocked
        public boolean isUnlocked(String id) {

            return preferences.getBoolean("achievement_unlocked_" + id, false);
        }

        public List<Achievement> getAllAchievement(){//returns player's all achievement

            List<Achievement> achievements = new ArrayList<>();

            int completedLevels = gameData.getLevelsCompleted();
            int perfectLevels = countPerfectLevels();

            addAchievement(achievements, FIRST_CONNECTION, "First Connection", "Complete your first level", completedLevels, 1);
            addAchievement(achievements, POWER_TECHNICIAN, "Power Technician", "Completed 10 levels", completedLevels, 10);
            addAchievement(achievements, MASTER_ELECTRICIAN, "Master Electrician", "Complete 20 levels", completedLevels, 20);
            addAchievement(achievements, PERFECT_CIRCUIT, "Perfect Circuit", "Earn 3 star on a level", perfectLevels, 1);
            addAchievement(achievements, PERFECTIONIST, "Perfectionist", "Earn 3 stars on every available level", perfectLevels, LevelRepository.getLevelCount());
            addAchievement(achievements, PUZZLE_VETERAN, "Puzzle Veteran", "Complete every available level", completedLevels, LevelRepository.getLevelCount());

            return achievements;
        }

        //creates an achievement object
        private void addAchievement(List<Achievement> achievements, String id, String title, String description, int progress, int target){

            achievements.add(new Achievement(id, title, description, Math.min(progress, target), target, isUnlocked(id)));
        }

}
