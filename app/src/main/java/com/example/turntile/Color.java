package com.example.turntile;

public class Color {
    public static final int NONE = 0;
    public static final int RED = 1;
    public static final int BLUE = 2;
    public static final int GREEN = 3;
    public static final int YELLOW = 4;
    public static final int PURPLE = 5;
    public static final int CYAN = 6;
    public static final int ANY = 7; //unbiased recievers only

    private Color(){} //No constructor needed, class just acts as a common means to share data

    public static boolean isBase(int color){
        return color==RED || color==GREEN || color==BLUE;
    }

    public static boolean isMixed(int color){
        return color==YELLOW || color==PURPLE || color==CYAN;
    }

    public static int mix(int a, int b){
        // if mixer is only taking in one color, only output that color, already mixed colors overpower the other color
        if (a==NONE || isMixed(b)) return b;
        if (b==NONE || isMixed(a)) return a;
        if (a==b) return a; //skip extra calculation if color is same
        switch (a){ //yay
            case RED:
                if (b==BLUE){return PURPLE;}
                if (b==GREEN){return YELLOW;}
                return NONE; //something is wrong if the previous two did not work, return none
            case BLUE:
                if (b==RED){return PURPLE;}
                if (b==GREEN){return CYAN;}
                return NONE;
            case GREEN:
                if (b==RED){return YELLOW;}
                if (b==BLUE){return CYAN;}
                return NONE;
        }
        return NONE; //if you somehow get out here... not good...
    }

    public static int[] split(int color){
        if (!isMixed(color)){
            return null;
        }

        switch (color){
            case YELLOW:
                return new int[]{RED, GREEN};
            case PURPLE:
                return new int[]{RED, BLUE};
            case CYAN:
                return new int[]{BLUE, GREEN};
        }
        return null;
    }

    public static int fromChar(char c){
        switch (c){
            case 'r': return RED;
            case 'g': return GREEN;
            case 'b': return BLUE;
            case 'y': return YELLOW;
            case 'p': return PURPLE;
            case 'c': return CYAN;
            case '*': return ANY;
            default: return NONE;
        }
    }

    public static char toChar(int c){
        switch (c){
            case RED: return 'r';
            case GREEN: return 'g';
            case BLUE: return 'b';
            case PURPLE: return 'p';
            case CYAN: return 'c';
            case YELLOW: return 'y';
            case ANY: return '*';
            default: return 'n';
        }
    }
    public static int toArgb(int c) {
        switch (c) {
            case RED: return 0xFFFC4849;
            case BLUE: return 0xFF1E88E5;
            case YELLOW: return 0xFFFFC32F;
            case PURPLE: return 0xFF8E24AA;
            case CYAN: return 0xFF3DE1FF;
            case GREEN: return 0xFF43A047;
            case ANY: return 0xFFB0BCCB; // light silver-grey so wildcard receiver stands out from unpowered pipes
            default: return 0xFF5D6778; // unpowered pipe grey
        }
    }

    public static String name(int color){
        switch (color){
            case RED: return "Red";
            case BLUE: return "Blue";
            case YELLOW: return "Yellow";
            case PURPLE: return "Purple";
            case CYAN: return "Cyan";
            case ANY: return "Any color";
            default: return "None";
        }

    }
}
