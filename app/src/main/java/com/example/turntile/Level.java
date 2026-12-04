package com.example.turntile;

/**
 * Tile String Building Blocks
 * _ = wall
 * | = pipe (etc... using the chars from the tile class
 * x0 = number following char is rotation
 * B = bridge
 * + = mixer
 * / = splitter
 * Sx = source, x would be shorthand of what color it provides
 * ExX = end, x = wanted color (* = any) X = shape (like pipes)
 * ! = locked
 */

public class Level {
    public final int id;
    public final String name;
    public final String[] rows;

    public Level(int id, String name, String[] rows){
        this.id = id;
        this.name = name;
        this.rows = rows;
    }

    public int getRowCount(){
        return rows.length;
    }
}
