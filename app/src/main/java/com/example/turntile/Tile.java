package com.example.turntile;

public class Tile {
    //Tile Classes
    public static final int WALL = 0; //wall
    public static final int EMPTYSLOT = 1; //used for draggable tile locations
    public static final int PIPE = 2; //normal pipes
    public static final int BRIDGE = 3; //seperate crossing pipe
    public static final int MIXER = 4; //color mixer
    public static final int SPLITTER = 5; //color splitter
    public static final int SOURCE = 6; //color source, always on
    public static final int END = 7; //color reciever

    public static final char DOT = 'D'; //starts / ends
    public static final char STRAIGHT = 'I';
    public static final char CORNER = 'L';
    public static final char T = 'T';
    public static final char CROSS = 'X';


    //Used for stepping in a direction
    //0 = North (up), 1 = East, 2 = South, 3 = West
    public static final int[] ROW_STEP = {-1, 0, 1, 0};
    public static final int[] COL_STEP = {0, 1, 0, -1};

    public int type;
    public char shape;
    public int color;
    public int rotation; //int in 90 deg rotations
    public boolean locked; //can it be altered?
    public int stamp; //Move number when last altered

    public boolean movable; //Used to track if tile came from tray

    public Tile(int type, char shape, int color, int rotation, boolean locked){
        this.type = type;
        this.shape = shape;
        this.color = color;
        this.rotation = rotation;
        this.locked = locked;
    }

    //Return opposite side
    public static int opposite(int direction) {
        return (direction + 2) % 4;
    }

    //Base arms of tile, before rotation
    public static boolean[] baseArms(char shape) {
        switch (shape) {
            case DOT:
                return new boolean[]{true, false, false, false};

            case STRAIGHT:
                return new boolean[]{true, false, true, false};

            case CORNER:
                return new boolean[]{true, true, false, false};

            case T:
                return new boolean[]{false, true, true, true};

            case CROSS:
                return new boolean[]{true, true, true, true};

            default:
                return new boolean[]{false, false, false, false};
        }
    }

    //rotate the arms! (bumps each index according to how many rotations)
    public static boolean[] rotateArms(boolean[] arms, int quarterTurns) {
        boolean[] rotated = new boolean[4];

        int r = ((quarterTurns % 4) + 4) % 4;

        for (int i = 0; i < 4; i++) {
            rotated[(i + r) % 4] = arms[i];
        }

        return rotated;
    }

    //arm constructor with rotation
    public boolean[] arms() {
        if (type == WALL || type == EMPTYSLOT) {
            return new boolean[]{false, false, false, false};
        }

        return rotateArms(baseArms(shape), rotation);
    }
    public boolean hasArm(int direction) {
        return arms()[direction];
    }

    public void rotateClockwise() {
        rotation = (rotation + 1) % 4;
    }

    public String encode() {
        return type + "," + shape + "," + color + "," + rotation + ","
                + locked + "," + stamp + "," + movable;
    }

    public static Tile decode(String text) {
        String[] p = text.split(",");
        Tile t = new Tile(Integer.parseInt(p[0]), p[1].charAt(0),
                Integer.parseInt(p[2]), Integer.parseInt(p[3]), Boolean.parseBoolean(p[4]));
        t.stamp = Integer.parseInt(p[5]);
        t.movable = Boolean.parseBoolean(p[6]);
        return t;
    }

    public String describe(){
        switch (type){
            case BRIDGE: return "Bridge";
            case MIXER: return "Mixer";
            case SPLITTER: return "Splitter";
            case SOURCE:
                switch (shape){
                    case DOT: return Color.name(color) + " source";
                    case STRAIGHT: return "Double " + Color.name(color) + " source";
                    case CORNER: return "Double Corner " + Color.name(color) + " source";
                    case T: return "Triple " + Color.name(color) + " source";
                    case CROSS: return "Quadruple " + Color.name(color) + " source";
                    default: return "Pipe " + Color.name(color) + " source";
                }
            case END:
                switch (shape){
                    case DOT: return Color.name(color) + " end point";
                    case STRAIGHT: return "Double " + Color.name(color) + " end point";
                    case CORNER: return "Double Corner " + Color.name(color) + " end point";
                    case T: return "Triple " + Color.name(color) + " end point";
                    case CROSS: return "Quadruple " + Color.name(color) + " end point";
                    default: return "Pipe " + Color.name(color) + " end point";
                }
            case PIPE:
                switch (shape){
                    case STRAIGHT: return "Straight";
                    case CORNER: return "Corner";
                    case T: return "Tee";
                    case CROSS: return "Cross";
                    default: return "Pipe";
                }
            default: return "Empty";
        }
    }
}
