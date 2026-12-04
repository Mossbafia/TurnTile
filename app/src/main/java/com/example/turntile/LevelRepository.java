package com.example.turntile;

import java.util.ArrayList;

/**
 * Every level in the game, stored in an ArrayList.
 * Each level is written in its solved layout (see Level for the token format).
 * The levels introduce one mechanic at a time.
 */
public final class LevelRepository {

    private static ArrayList<Level> levels;

    private LevelRepository() {
    }

    public static ArrayList<Level> getLevels() {
        if (levels == null) {
            levels = buildLevels();
        }
        return levels;
    }

    public static int getLevelCount() {
        return getLevels().size();
    }

    /** Level ids start at 1. Returns null if there is no such level. */
    public static Level getLevel(int id) {
        for (Level level : getLevels()) {
            if (level.id == id) return level;
        }
        return null;
    }

    private static ArrayList<Level> buildLevels() {
        ArrayList<Level> list = new ArrayList<>();

        list.add(new Level(1, "Light it up!",
                new String[]{
                        "SrD2!",
                        "I1",
                        "ErD0!"
                }, null, new int[]{800, 900, 950}));
        list.add(new Level(2, "The Bridge",
                new String[]{
                        "L3 T1 X1",
                        "EyL2 B0 T2",
                        "_ SyD0 _"
                }, null, new int[]{600, 700, 850}));
        list.add(new Level(3, "I ain't picky!",
                new String[]{
                        "SrD2! I1 L3 T3 L0",
                        "T0 L3 B0 L2 SgD3!",
                        "I1 T2 E*X0 I1 L3",
                        "L0 B0 B0 T0 L3",
                        "_ SbD0! L2 L0 T0"
                }, null, new int[]{200, 400, 600}));
        list.add(new Level(4, "f",
                new String[]{
                        "_   _   -   _   _",
                        "_   _   _   _   _",
                        "Sr1! I0  I0  I0  ErD3!",
                        "_   _   _   _   _",
                        "_   _   _   _   _"
                }, new String[]{"Sr1"}, new int[]{600, 800, 900}));


        return list;
    }
}
