package com.example.turntile;

import java.util.ArrayList;
import java.util.PriorityQueue;

public class Board {
    public final int rows;
    public final int cols;

    private final Tile[][] tiles;
    private final ArrayList<Move> undoStack = new ArrayList<>();
    private int movecounter = 0;

    private int[][][] armColor; //Color drawn to each arms [row][column][direction]
    private int[][] centerColor; //Color drawn in center of tile
    private boolean[][] satisfied; // recievers getting the correct color

    //Move class, used to handle undoing
    private static class Move {
        static final int ROTATE = 0;
        int type;
        int row;
        int col;
        int oldRotation;
        int oldStamp;
    }

    public Board(Level level){
        rows = level.getRowCount();
        cols = rows; //board always square
        tiles = new Tile[rows][cols];
        for (int r = 0; r < rows; r++){
            String[] tile = level.rows[r].trim().split("\\s+"); //Regex used to fully wipe out whitespace
            for (int c = 0; c < cols; c++){
                tiles[r][c] = parseTile(tile[c]);
            }
        }

        //Store current data
        armColor = new int[rows][cols][4];
        centerColor = new int[rows][cols];
        satisfied = new boolean[rows][cols];
        movecounter = 0;
        simulate();
    }

    public Tile getTile(int r, int c) {
        return tiles[r][c];
    }

    static Tile parseTile(String tile){
        boolean locked = tile.contains("!");
        String t = tile.replace("!", ""); //Remove the ! to parse properly
        char first = t.charAt(0);
        switch (first) {
            case '_':
                return new Tile(Tile.WALL, 'D', Color.NONE, 0, locked);
            case '|': case 'L': case'T': case'X':
                return new Tile(Tile.PIPE, first, Color.NONE, Integer.parseInt(String.valueOf(t.charAt(1))), locked);
            case 'B':
                return new Tile(Tile.BRIDGE, Tile.CROSS, Color.NONE, Integer.parseInt(String.valueOf(t.charAt(1))), locked);
            case '+':
                return new Tile(Tile.MIXER, Tile.T, Color.NONE, Integer.parseInt(String.valueOf(t.charAt(1))), locked);
            case '/':
                return new Tile(Tile.SPLITTER, Tile.CROSS, Color.NONE, Integer.parseInt(String.valueOf(t.charAt(1))), locked);
            case 'S':
                return new Tile(Tile.SOURCE, Tile.DOT, Color.fromChar(t.charAt(1)), Integer.parseInt(String.valueOf(t.charAt(2))), locked);
            case 'E':
                return new Tile(Tile.END, t.charAt(2), Color.fromChar(t.charAt(1)), Integer.parseInt(String.valueOf(t.charAt(3))), locked);
            default: throw new IllegalArgumentException("Unknown tile: " + tile);
        }
    }

    public boolean rotate(int r, int c){
        Tile t = tiles[r][c];
        if (t.locked) {return false;} //cannot rotate if locked
        Move m = new Move();
        m.type = Move.ROTATE;
        m.row = r;
        m.col = c;
        m.oldRotation = t.rotation;
        m.oldStamp = t.stamp;
        undoStack.add(m);
        t.rotateClockwise();
        t.stamp = ++movecounter;
        simulate();
        return true;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean undo() {
        if (!canUndo()) {return false;}
        Move m = undoStack.remove(undoStack.size() - 1);
        switch (m.type){
            case Move.ROTATE:
                Tile t = tiles[m.row][m.col];
                t.rotation = m.oldRotation;
                t.stamp = m.oldStamp;
                break;
        }
        simulate();
        return true;
    }

    //Class for when color hits a tile
    private static class Arrival{
        int row;
        int col;
        int arm; //which arm?
        int color;
        int priority; //newest connection wins path finding
        int distance; //how many tiles travelled
        int order; //tie breaker
    }

    private boolean[][][] arrived;
    private int[][][] arrivedColor;
    private int[][][] arrivedPriority;
    private int[][][] channelColor; //for bridges (2 channels)
    private int[][][] channelPriority;
    private PriorityQueue<Arrival> queue; //Used due to its automatic sorting
    private int orderCounter;

    //Where all the magic happens
    public void simulate(){
        arrived = new boolean[rows][cols][4]; //4 arms
        arrivedColor = new int[rows][cols][4];
        arrivedPriority = new int[rows][cols][4];
        channelColor = new int[rows][cols][2]; //Only 2 channels
        channelPriority = new int[rows][cols][2];
        orderCounter = 0;
        queue = new PriorityQueue<>(64, (a,b) -> {
           if (a.distance != b.distance) return a.distance - b.distance;
           if (a.priority != b.priority) return b.priority - a.priority;
           return a.order - b.order;
        });

        //Sources send their color
        for (int r = 0; r<rows; r++){
            for(int c = 0; c < cols; c++){
                Tile t = tiles[r][c];
                if (t.type != Tile.SOURCE) continue;
                for (int dir = 0; dir<4; dir++){
                    if (t.hasArm(dir)){
                        send(r, c, dir, t.color, t.stamp, 0);
                    }
                }
            }
        }

        // Handle Arrivals
        int limit = rows*cols*200; //Stop over calculating
        while (!queue.isEmpty() && limit-- > 0){
            handleArrival(queue.poll());
        }
        calculateDrawingColors();
    }

    private void send(int r, int c, int d, int color, int priority, int distance){
        if (color == Color.NONE || !tiles[r][c].hasArm(d)) return; //Don't bother calculating when neither an arm nor color is present
        int nextr = r + Tile.ROW_STEP[d];
        int nextc = c + Tile.COL_STEP[d];
        if (nextr < 0 || nextr >= rows || nextc < 0 || nextc >= cols) return; //If out of bounds, stop check
        int back = Tile.opposite(d); //gets the opposite direction to check on the next tile
        if (!tiles[nextr][nextc].hasArm(back)) return; //if next tile doesn't have an arm there, do not send
        Arrival a = new Arrival();
        a.row = nextr;
        a.col = nextc;
        a.arm = back;
        a.color = color;
        a.priority = priority;
        a.distance = distance + 1;
        a.order = orderCounter++;
        queue.add(a);
    }

    //Handle arrivals, call appropriate function based on tile type
    private void handleArrival(Arrival a){
        int r = a.row;
        int c = a.col;
        Tile t = tiles[r][c];

        //Track the newest color to reach the arm
        if (arrived[r][c][a.arm] && a.priority <= arrivedPriority[r][c][a.arm]) return;
        arrived[r][c][a.arm] = true;
        arrivedColor[r][c][a.arm] = a.color;
        arrivedPriority[r][c][a.arm] = a.priority;

        switch (t.type){
            case Tile.PIPE: case Tile.BRIDGE:
                flowThroughPipe(a,t);
                break;
            case Tile.MIXER:
                mix(a,t);
                break;
            case Tile.SPLITTER:
                split(a,t);
                break;
            default:
                break;
        }
    }

    //Used for bridges, north-south = 0, pipes will only use 0 (only 1 channel)
    private static int channelOf(Tile t, int arm){
        if (t.type == Tile.BRIDGE && (arm == 1 || arm==3)) return 1;
        return 0;
    }

    private static boolean[] channelArms(Tile t, int channel) {
        if (t.type == Tile.BRIDGE) {
            return channel == 0 ? new boolean[]{true, false, true, false} : new boolean[]{false, true, false, true}; //Over complicated way to return arm orientation based on channel given
        }
        return t.arms();
    }

    private void flowThroughPipe(Arrival a, Tile t){
        int r = a.row;
        int c = a.col;
        int channel = channelOf(t, a.arm);
        int priority = Math.max(a.priority, t.stamp);
        boolean empty = channelColor[r][c][channel] == Color.NONE;
        if (!empty && priority <= channelPriority[r][c][channel]) return; //This pipe is already carrying a more important (newer) color
        channelColor[r][c][channel] = a.color;
        channelPriority[r][c][channel] = priority;
        boolean[] armsInChannel = channelArms(t, channel);
        //Send color through valid connections
        for (int dir = 0; dir < 4; dir++) {
            if (!armsInChannel[dir] || arrived[r][c][dir]) continue;
            send(r, c, dir, a.color, priority, a.distance);
        }
    }

    //Color mixing tile handler
    private void mix(Arrival a, Tile t){
        int r = a.row;
        int c= a.col;
        int first = -1;
        int second = -1;

        for (int dir = 0; dir < 4; dir++){
            if(t.hasArm(dir) || !arrived[r][c][dir]) continue; //if this is unhandled, and there is an arm, process
            if (first == -1 || arrivedPriority[r][c][dir] > arrivedPriority[r][c][first]){
                second = first;
                first = dir;
            } else if (second == -1 || arrivedPriority[r][c][dir] > arrivedPriority[r][c][second]){
                second = dir;
            }
        }
        if (second == -1) return; //Still no second color being inputted
        int result = Color.mix(arrivedColor[r][c][first], arrivedColor[r][c][second]);
        int priority = Math.max(Math.max(arrivedColor[r][c][first], arrivedColor[r][c][second]), t.stamp);
        if (result == channelColor[r][c][0] && priority <= channelPriority[r][c][0]) return;
        channelColor[r][c][0] = result;
        channelPriority[r][c][0] = priority;
        for (int dir = 0; dir < 4; dir++){
            if (!t.hasArm(dir) || arrived[r][c][dir]) continue;
            send(r,c,dir,result, priority, a.distance);
        }
    }

    //Splitter tile handler
    private void split(Arrival a, Tile t){
        int r = a.row;
        int c = a.col;
        int input = -1;
        for (int dir = 0; dir < 4; dir++){
            if (!t.hasArm(dir) || !arrived[r][c][dir] || !Color.isMixed(arrivedColor[r][c][dir])) continue; //If it is a mixed color, and it hasn't been handled, and the arm is present
            if (input == -1 || arrivedPriority[r][c][dir] > arrivedPriority[r][c][input]) input = dir;
        }

        if (input == -1) return; //Base colors cannot be split!
        int color = arrivedColor[r][c][input];
        int priority = Math.max(arrivedColor[r][c][input], t.stamp);
        if (color == channelColor[r][c][0] && priority <= channelPriority[r][c][0]) return; //Skip redundancy
        channelColor[r][c][0] = color;
        channelPriority[r][c][0] = priority;
        int[] out = splitterOutputs(t, input, color);
        for (int dir = 0; dir < 4; dir++){
            if (out[dir] == Color.NONE || arrived[r][c][dir]) continue; //If there is an output color, and there is a successful bridge, send the color
            send(r,c,dir,out[dir], priority, a.distance);
        }
    }

    //Handles which arm outputs what
    private static int[] splitterOutputs(Tile t, int input, int color){
        int[] result = new int[4];
        int[] parts = Color.split(color);
        if (parts == null) return result;
        int next = 0;
        for (int step = 1; step < 4; step++){
            int dir = (input + step) % 4;
            if (!t.hasArm(dir)) continue;
            result[dir] = parts[Math.min(next, 1)];
            next++;
        }
        return result;
    }

    //Work out the drawing of the colors!!
    private void calculateDrawingColors(){
        for (int r = 0; r<rows; r++){
            for (int c = 0; c<cols; c++){
                Tile t = tiles[r][c];
                centerColor[r][c] = Color.NONE;
                satisfied[r][c] = false;
                for (int dir = 0; dir < 4; dir++){
                    armColor[r][c][dir] = Color.NONE;
                }
                //Reset all colors before drawing
                switch (t.type){
                    case Tile.SOURCE:
                        for (int dir = 0; dir < 4; dir++){
                            if (t.hasArm(dir)) armColor[r][c][dir] = t.color;
                        }
                        centerColor[r][c] = t.color;
                        break;
                    case Tile.END:
                        boolean allgood = true; //assume all needs are met
                        for (int d=0; d<4; d++){
                            if (!t.hasArm(d)) continue; //pass directions without arms
                            int in = arrived[r][c][d] ? arrivedColor[r][c][d] : Color.NONE; //Return the color if a path has connected to it, otherwise its blank
                            armColor[r][c][d] = in;
                            boolean ok = in != Color.NONE && (t.color == Color.ANY || in == t.color);
                            if (!ok) allgood = false; //cannot set allgood = ok or else a positive check after a negative will falsely flag the whole thing as good
                        }
                        satisfied[r][c] = allgood;
                        centerColor[r][c] = allgood ? t.color : Color.NONE; //if good, fill center
                        break;
                    case Tile.PIPE: case Tile.BRIDGE:
                        for (int d = 0; d<4; d++){
                            if (t.hasArm(d)) armColor[r][c][d] = channelColor[r][c][channelOf(t,d)];
                        }
                        centerColor[r][c] = channelColor[r][c][0];
                        break;
                    case Tile.MIXER:
                        for (int d=0; d<4; d++){
                            if (!t.hasArm(d)) continue;
                            armColor[r][c][d] = arrived[r][c][d] ? arrivedColor[r][c][d] : channelColor[r][c][0];
                        }
                        centerColor[r][c] = channelColor[r][c][0];
                        break;
                    case Tile.SPLITTER:
                        int input = -1;
                        for (int d=0; d<4; d++){
                            if (t.hasArm(d) && arrived[r][c][d] && arrivedColor[r][c][d] == channelColor[r][c][0] && channelColor[r][c][0] != Color.NONE) input = d; //WOW!
                        }
                        int[] outputs = input == -1 ? new int[4] : splitterOutputs(t, input, channelColor[r][c][0]);
                        for (int d=0; d<4; d++){
                            if (!t.hasArm(d)) continue;
                            armColor[r][c][d] = arrived[r][c][d] ? arrivedColor[r][c][d] : outputs[d];
                        }
                        centerColor[r][c] = channelColor[r][c][0];
                        break;
                    default:
                        break;
                }
            }
        }
    }

    public int getArmColor(int r, int c, int direction){
        return armColor[r][c][direction];
    }

    public int getCenterColor(int r, int c){
        return centerColor[r][c];
    }

    public boolean isRecieverSatisfied(int r, int c){
        return satisfied[r][c];
    }

    public boolean isSolved(){
        int ends = 0;
        for (int r=0; r<rows; r++){
            for (int c=0; c<cols; c++){
                if (tiles[r][c].type == Tile.END){
                    ends++;
                    if (!satisfied[r][c]) return false;
                }
            }
        }
        return ends > 0;
    }

    public int countSatisfiedEnds() {
        int n = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (tiles[r][c].type == Tile.END && satisfied[r][c]) n++;
            }
        }
        return n;
    }

    //For saving unfinished levels
    public String serialize(){
        StringBuilder sb = new StringBuilder();
        sb.append(rows).append('x').append(cols).append('|').append(movecounter).append('|');
        for (int r=0; r<rows; r++){
            for (int c=0; c<cols; c++){
                if (r > 0 || c > 0) sb.append(';');
                sb.append(tiles[r][c].encode());
            }
        }
        return sb.toString();
    }

    //load level!
    public boolean restore(String text) {
        try {
            String[] parts = text.split("\\|", -1);
            String[] size = parts[0].split("x");
            if (Integer.parseInt(size[0]) != rows || Integer.parseInt(size[1]) != cols) {
                return false;
            }
            String[] cells = parts[2].split(";");
            if (cells.length != rows * cols) return false;
            Tile[][] loaded = new Tile[rows][cols];
            for (int i = 0; i < cells.length; i++) {
                loaded[i / cols][i % cols] = Tile.decode(cells[i]);
            }
            ArrayList<Tile> loadedTray = new ArrayList<>();
            if (parts.length > 3 && !parts[3].isEmpty()) {
                for (String piece : parts[3].split(";")) {
                    loadedTray.add(Tile.decode(piece));
                }
            }
            for (int r = 0; r < rows; r++) {
                System.arraycopy(loaded[r], 0, tiles[r], 0, cols);
            }
            movecounter = Integer.parseInt(parts[1]);
            undoStack.clear();
            simulate();
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
