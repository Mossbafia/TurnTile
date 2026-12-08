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
        list.add(new Level(3, "Multi-Color Mania",
                new String[]{
                        "T2 SbD3! I2 T0! I2 L3",
                        "I0 _ L2 L2 I3 ErD0!",
                        "I1 X1 T3 T0 SgD2! I1",
                        "I2 I0 SrD0! I0 L2 T3",
                        "T2 L2! _ I0 B0! I3",
                        "T1 EbD0! I3 EgD1! T0 T2!"
                }, null, new int[]{200, 400, 600}));
        list.add(new Level(4, "A Long Way's To Go",
                new String[]{
                        "T2 L0 I1 L2 T3",
                        "L1! L3! T1 L1 L1",
                        "I1 T1 I0 L1 I3",
                        "T0 I3 ErD3! L0 T2",
                        "L0 T2 B0! SrD1! L2"
                }, null, new int[]{350, 650, 750}));
        list.add(new Level(5, "I Ain't Picky!",
                new String[]{
                        "SrD2! I1 L3 T3 L0",
                        "T0 I3 B0 L2 SgD3!",
                        "I1 T2 E*X0 I1 L3",
                        "L0 B0 B0 T0 L3",
                        "_ SbD0! L2 L0 T0"
                }, null, new int[]{200, 400, 600}));
        list.add(new Level(6, "The Mixer",
                new String[]{
                        "SrD0 _ _",
                        "+3! I0 EpD3!",
                        "SbD2 _ _"
                }, null, new int[]{200, 400, 600}));
        list.add(new Level(7, "The Mixer 2",
                new String[]{
                        "T1 L2 T3 EpD0",
                        "I3 SrD3 L2 I3",
                        "L3 T2 +2 T1",
                        "T1 L3 SbD3 T0"
                }, null, new int[]{200, 400, 600}));
        list.add(new Level(8, "Which Way's Which?",
                new String[]{
                        "T3 T1 SgD0 T2 SbD1",
                        "T0 T3 L2 +2 L1",
                        "I3 T3 T0 I0 T2",
                        "L1 L0 L2 I3 T2",
                        "L3 I1 L0 L1 EcD0"
                }, null, new int[]{200, 400, 600}));
        list.add(new Level(9, "So Close Yet So Far",
                new String[]{
                        "I0 I3 T2 L0 T3 T0",
                        "L3 T2 I2 I2 T0! T2",
                        "L0 L0 _ L0 +2! L3",
                        "EcD0! T0 T2 L2 L0 T2",
                        "T3 _ T1 I2 SbD1! T3",
                        "L1 L3 SgD0! T1 B0! I3"
                }, null, new int[]{200, 400, 600}));
        list.add(new Level(10, "Multi-Mixing!",
                new String[]{
                        "SbD1! I0 +2 I2 I0 SgD3!",
                        "I2 T3 L1 T1 T2 L1",
                        "EcD1! L3! I2 SrD1! T2 T1",
                        "T3 L2 T1 L1 +0 L3",
                        "L3 B0! T2 SgD1! L0 I3",
                        "I0 T1 L3 L0 L0 E*D0!"
                }, null, new int[]{200, 400, 600}));
        list.add(new Level(11, "The Splitter",
                new String[]{
                        "_ _ ErD0",
                        "SpD1! I0 /1!",
                        "_ _ EbD2"
                }, null, new int[]{200, 400, 600}));
        list.add(new Level(12, "The Splitter 2",
                new String[]{
                        "T3! T1 T2 SpD1",
                        "EbD0! T0 /3! T3",
                        "T2 ErD3 L0 L3",
                        "L0 T2 T2 I0"
                }, null, new int[]{200, 400, 600}));
        list.add(new Level(13, "Cyan's Demise",
                new String[]{
                        "T0 ScD1 T0 L3 EbD2",
                        "/2 I0 T0 T3 _",
                        "I1 I3 I2 L2 I3",
                        "T1 L1 T1 T3 T3",
                        "I0 L0! EgD3! I1 L2"
                }, null, new int[]{200, 400, 600}));
        list.add(new Level(14, "Take The Stairs!",
                new String[]{
                        "SyD3 L2! T2 I0 T1 L1",
                        "T1 L1 /1! I3 T0 L0",
                        "I1 T0 L1 L1 I3 ErD3",
                        "T2 _ T3 L3 T3 T3",
                        "I1 T0 T3 T3 L3 EgD3!"
                }, null, new int[]{200, 400, 600}));
        list.add(new Level(15, "Don't Fall For It...",
                new String[]{
                        "EbD2! L1 E*D2! T2 T1 SgD2",
                        "I3 T3 L1 I0 +0 L1",
                        "L1 L1 T1 T3 L3 SbD0!",
                        "T0 /2 I1! I2 EgD3! I0",
                        "L3 I1 T3 T1 T3 L3",
                        "I3 T1 ScD3! T2 I1 T0"
                }, null, new int[]{200, 400, 600}));
        list.add(new Level(16, "Put Em' Down",
                new String[]{
                        "_ _ _",
                        "- - -",
                        "_ _ _"
                }, new String[]{"SyD0", "I1!", "EyD2"}, new int[]{200, 400, 600}));
        list.add(new Level(17, "Hole-ly Split!",
                new String[]{
                        "EbD2! T1 - L2",
                        "- /0! T2! L0",
                        "T3 - L1 EgD2",
                        "I1 ScD0! _ L3"
                }, new String[]{"I1", "L2", "T0", "T2!"}, new int[]{200, 400, 600}));
        list.add(new Level(18, "Tee Time",
                new String[]{
                        "- T3 SrD2! I1 B0!",
                        "I2 L2 - I0 T2",
                        "SgD3 - +1! I2 L1",
                        "T3 _ I3 T1 L0",
                        "EyD1! T0! - T2 -"
                }, new String[]{"X2", "T1", "T1!", "T1", "I3", "T3"}, new int[]{200, 400, 600}));
        list.add(new Level(19, "Watch The Crossroads",
                new String[]{
                        "L0 I3 L1 I1 T2 B0!",
                        "L0 I2 T2 - I1 L1",
                        "EgD1! - B0! I0 T1 L1",
                        "I1 - /0! T0! ScD1 L2",
                        "EbD0 T2 - I3 T2 T1"
                }, new String[]{"T0", "T3!", "T1!", "L3!", "B0", "L0"}, new int[]{200, 400, 600}));
        list.add(new Level(20, "Choose Carefully...",
                new String[]{
                        "L0 ErD3! T3 T1 L3 I0",
                        "- I0 T2 L1! EgD3! L3",
                        "- /0! I2 L1 _ EgD2!",
                        "- - SyD3! I0 T0 T3",
                        "L0 L3 L0 L0 +2! L1",
                        "L2 B0! SgD2 - _ SgD0!"
                }, new String[]{"/2!", "L1", "L2", "T0!", "T2", "L0!", "L0!"}, new int[]{200, 400, 600}));
        list.add(new Level(21, "Tower Terror",
                new String[]{
                        "E*D0 I0 - T1 I1",
                        "I2 T1 +2! I0 SgD3!",
                        "I0 - T2 _ L3",
                        "EbD1! - I0 /0! T1!",
                        "T0 SrD0! I0 T0 SpD0!",
                        "- T0 L0 I1 L3",
                        "T0 T1 T0 E*D0! T0"
                }, new String[]{"T0", "I1", "I2!", "T0", "T3!", "B0"}, new int[]{200, 400, 600}));
        list.add(new Level(22, "Color Theory",
                new String[]{
                        "_ - I2 ErD2",
                        "T1 /1! EcD2! I2",
                        "T0 L1 - EgD3!",
                        "SyD3 L0 - L3",
                        "T1 - I3 T2",
                        "T3 T1 +3! SgD3!",
                        "I3 SbD1! T1! T2"
                }, new String[]{"B0", "/3", "B0", "L3", "T3!", "T0!"}, new int[]{200, 400, 600}));
        list.add(new Level(23, "placeholder",
                new String[]{
                        "T1 I1 T0 T1",
                        "T3 T1 - T0",
                        "T1 L1! +0! -",
                        "EyD1! - SgD2 SrD0!"
                }, new String[]{"I3", "I2", "T3", "T0!", "T0"}, new int[]{200, 400, 600}));
        list.add(new Level(24, "placeholder",
                new String[]{
                        "T2 EcD1! - SbD3",
                        "I0 T1 T3! +1!",
                        "T2 - T1 -",
                        "T3 T2 L0 SgD0!"
                }, new String[]{"X3!", "L1", "I3!", "L0", "T0"}, new int[]{200, 400, 600}));
        list.add(new Level(25, "placeholder",
                new String[]{
                        "I1 T0 L0 I1 -",
                        "T3 T0 T3 I0 L0",
                        "EbD2! _ T1 _ T3",
                        "T0 - /0! - -",
                        "I3 ScD1! T1! T3 EgD0!"
                }, new String[]{"L3", "T2!", "X0", "I3!", "T2", "+3"}, new int[]{200, 400, 600}));
        list.add(new Level(26, "placeholder",
                new String[]{
                        "- T0 L2 EpD0",
                        "T1 T3 SbD1 T3!",
                        "I1 - +2! -",
                        "I2 SrD0! T1 T1"
                }, new String[]{"T3", "T3", "L0", "B0", "T1"}, new int[]{200, 400, 600}));
        list.add(new Level(27, "placeholder",
                new String[]{
                        "_ L3 _ L0 SyD3! T0",
                        "T3 L3 - /2! L3 L3",
                        "I1 EgD0! _ T3 I0! T2",
                        "SbD2! T1 T2 - B0! EcD0",
                        "- - +1! - ErD3 L3",
                        "I3 L0 L2 SgD3! T0 L2"
                }, new String[]{"I2", "I2", "T2!", "T1", "I3!", "I1!", "I0!"}, new int[]{200, 400, 600}));
        list.add(new Level(28, "placeholder",
                new String[]{
                        "L1 L1 EbD2 T3 I1",
                        "L1 SgD1 T2 I1 SpD1",
                        "SrD0 +1! L0 /3! -",
                        "I1 - I1! - EyD2",
                        "- T2 B0! ErD0! L0"
                }, new String[]{"L1", "B0", "L2", "I0", "I0", "B0"}, new int[]{200, 400, 600}));
        list.add(new Level(29, "placeholder",
                new String[]{
                        "EgD2! EyD0 SyD3 L3 I3",
                        "- - /2! - I2",
                        "L0 I3 T3 I3 L0",
                        "I3 I0! - ErD3 I0",
                        "SgD3 +2! SrD2 I3 I1"
                }, new String[]{"/2", "L2", "L3", "L1", "B0", "L3"}, new int[]{200, 400, 600}));
        list.add(new Level(30, "placeholder",
                new String[]{
                        "L0 L3 T0 B0! SbD3",
                        "T0 EbD0 T0 _ -",
                        "EcD2 - I3! I2 +1!",
                        "ScD1! /1! I2 T3 SgD1",
                        "L0 L3 - EgD2 -"
                }, new String[]{"L0", "T2!", "L1", "I3", "L2", "B0"}, new int[]{200, 400, 600}));



        return list;
    }
}
