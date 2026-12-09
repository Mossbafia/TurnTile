package com.example.turntile;


//The level class :)
    //stores the level id (number), name, string (the level formatted in text), the tray tiles, and the scores needed for each star
public class Level {
    public final int id;
    public final String name;
    public final String[] rows;
    public final String[] extraTray;
    public int[] starScores;

    public Level(int id, String name, String[] rows, String[] extraTray, int[] starScores){
        this.id = id;
        this.name = name;
        this.rows = rows;
        this.extraTray = extraTray;
        this.starScores = starScores;
    }

    public int getRowCount(){
        return rows.length;
    }

    public int getColumnCount() {return rows[0].trim().split("\\s+").length;} //extra split logic so levels can be rectangular instead of just square
}
