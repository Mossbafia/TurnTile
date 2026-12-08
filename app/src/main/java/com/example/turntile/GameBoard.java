package com.example.turntile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Screen 4 - The puzzle.
 *
 * Receives the level id as an intent extra, builds the board, and handles:
 *  - tapping a tile to rotate it (costs points)
 *  - picking a tray piece and tapping an empty slot to place it; long-press to take it back
 *  - undo (free, but doesn't give points back) and restart
 *  - a one-second timer on a background thread (ExecutorService + Thread.sleep + runOnUiThread)
 *  - saving an unfinished level when leaving, and resuming it next time
 *  - opening ResultsActivity with the score when every receiver is powered
 */
public class GameBoard extends AppCompatActivity {

    public static final String EXTRA_LEVEL_ID = "com.example.turntile.LEVEL_ID";
    public static final String EXTRA_REVIEW_STATE = "com.example.turntile.REVIEW_STATE";
    public static final String EXTRA_REVIEW_SECONDS = "com.example.turntile.REVIEW_SECONDS";
    public static final String EXTRA_REVIEW_ROTATIONS = "com.example.turntile.REVIEW_ROTATIONS";
    private static final long RESULTS_DELAY_MS = 900;

    private GameData data;
    private Level level;
    private Board board;

    // Views
    private FrameLayout boardArea;
    private GridLayout boardGrid;
    private TileView[][] tileViews;
    private LinearLayout trayPanel;
    private LinearLayout trayLayout;
    private TextView txtTrayLabel;
    private TextView txtScore;
    private TextView txtTime;
    private TextView txtReceivers;
    private Button btnUndo;
    private Button btnRestart;
    private Toast currentToast;

    // Game state
    private int seconds;
    private int rotations;
    private int sessionSeconds;    // added to the profile's totals when leaving
    private int sessionRotations;
    private int selectedTray = -1; // index of the chosen tray piece, or -1
    private int lastSatisfied;
    private int totalReceivers;
    private boolean hasTray;
    private boolean altered;       // has the player changed anything worth saving?
    private boolean won;

    // Timer (background thread, as in the ThreadCounter / ExecutorService lectures)
    private ExecutorService timerExecutor;
    private volatile boolean timerRunning;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game_board);
        ScreenInsets.apply(findViewById(R.id.main));

        if(getIntent().getBooleanExtra("admin", false)){
            System.out.println("ADMIN!");
            String[] allTiles = {
                    // Empty / Wall
                    "-", "_",

                    // Pipes
                    "I0", "L0", "T0", "X0",

                    // Special pipes
                    "B0", "+0", "/0",

                    // Sources
                    "SrD0", "SrI0", "SrL0", "SrT0", "SrX0",
                    "SgD0", "SgI0", "SgL0", "SgT0", "SgX0",
                    "SbD0", "SbI0", "SbL0", "SbT0", "SbX0",
                    "SyD0", "SyI0", "SyL0", "SyT0", "SyX0",
                    "SpD0", "SpI0", "SpL0", "SpT0", "SpX0",
                    "ScD0", "ScI0", "ScL0", "ScT0", "ScX0",
                    "S*D0", "S*I0", "S*L0", "S*T0", "S*X0",

                    // Receivers
                    "ErD0", "ErI0", "ErL0", "ErT0", "ErX0",
                    "EgD0", "EgI0", "EgL0", "EgT0", "EgX0",
                    "EbD0", "EbI0", "EbL0", "EbT0", "EbX0",
                    "EyD0", "EyI0", "EyL0", "EyT0", "EyX0",
                    "EpD0", "EpI0", "EpL0", "EpT0", "EpX0",
                    "EcD0", "EcI0", "EcL0", "EcT0", "EcX0",
                    "E*D0", "E*I0", "E*L0", "E*T0", "E*X0"
            };

            level = new Level(0, "TESTMAP",
                    new String[]{
                            "-   -   -   -   -   -   -",
                            "-   -   -   -   -   -   -",
                            "-   -   -   -   -   -   -",
                            "-   -   -   -   -   -   -",
                            "-   -   -   -   -   -   -",
                            "-   -   -   -   -   -   -",
                            "-   -   -   -   -   -   -"
                    }, allTiles, new int[]{600, 800, 900});
        }
        else {

            data = new GameData(this);

            int levelId = getIntent().getIntExtra(EXTRA_LEVEL_ID, -1);
            level = LevelRepository.getLevel(levelId);
            if (level == null || !data.isUnlocked(levelId)) {
                showLoadError();
                return;
            }
        }
        findViews();
        startLevel(true);
    }

    private void findViews() {
        ImageButton btnBack = findViewById(R.id.btnBack);
        TextView txtLevelTitle = findViewById(R.id.txtLevelTitle);
        TextView txtHint = findViewById(R.id.txtHint);
        boardArea = findViewById(R.id.boardArea);
        boardGrid = findViewById(R.id.boardGrid);
        trayPanel = findViewById(R.id.trayPanel);
        trayLayout = findViewById(R.id.trayLayout);
        txtTrayLabel = findViewById(R.id.txtTrayLabel);
        txtScore = findViewById(R.id.txtScore);
        txtTime = findViewById(R.id.txtTime);
        txtReceivers = findViewById(R.id.txtReceivers);
        btnUndo = findViewById(R.id.btnUndo);
        btnRestart = findViewById(R.id.btnRestart);

        txtLevelTitle.setText(getString(R.string.level_title, level.id, level.name));
        txtHint.setVisibility(View.GONE);

        btnBack.setOnClickListener(v -> finish());
        btnUndo.setOnClickListener(v -> undo());
        // If the space for the board changes size (e.g. after the system bars are measured), refit the tiles.
        boardArea.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (board != null && (right - left != oldRight - oldLeft || bottom - top != oldBottom - oldTop)) {
                v.post(this::buildBoard);
            }
        });
        btnRestart.setOnClickListener(v -> confirmRestart());
    }

    /** Sets up the board. When allowResume is true, a saved unfinished attempt is loaded. */
    private void startLevel(boolean allowResume) {
        board = new Board(level);
        if(getIntent().getBooleanExtra("admin", false)){
            board.admin = true;
        }
        won = false;
        selectedTray = -1;
        seconds = 0;
        rotations = 0;
        altered = false;

        String reviewState = getIntent().getStringExtra(EXTRA_REVIEW_STATE);
        if (reviewState != null) {
            board.restore(reviewState);
            won = true;
            seconds = getIntent().getIntExtra(EXTRA_REVIEW_SECONDS, 0);
            rotations = getIntent().getIntExtra(EXTRA_REVIEW_ROTATIONS, 0);
            hasTray = false;
            totalReceivers = countTiles(Tile.END);
            lastSatisfied = board.countSatisfiedEnds();
            trayPanel.setVisibility(View.GONE);
            btnUndo.setVisibility(View.GONE);
            btnRestart.setVisibility(View.GONE);
            boardArea.post(this::buildBoard);
            buildTray();
            updateHud();
            return;
        }

        if(!getIntent().getBooleanExtra("admin", false)) {

            boolean resumed = false;
            if (allowResume && data.hasLevelState(level.id)) {
                resumed = board.restore(data.getLevelState(level.id));
                System.out.println(resumed);
                if (resumed) {
                    seconds = data.getLevelStateSeconds(level.id);
                    rotations = data.getLevelStateRotations(level.id);
                    altered = true;
                    showToast(getString(R.string.resumed));
                }
            }
        }
        hasTray = !board.getTray().isEmpty() || countTiles(Tile.EMPTYSLOT) > 0;
        totalReceivers = countTiles(Tile.END);
        lastSatisfied = board.countSatisfiedEnds();

        trayPanel.setVisibility(hasTray ? View.VISIBLE : View.GONE);
        btnUndo.setEnabled(true);
        btnRestart.setEnabled(true);

        // The board area only has a size after layout, so build the tiles then.
        boardArea.post(this::buildBoard);
        buildTray();
        updateHud();
    }

    private int countTiles(int kind) {
        int n = 0;
        for (int r = 0; r < board.rows; r++) {
            for (int c = 0; c < board.cols; c++) {
                if (board.getTile(r, c).type == kind) n++;
            }
        }
        return n;
    }

    // ------------------------------------------------------------------
    // Building the board and tray
    // ------------------------------------------------------------------

    private void buildBoard() {
        if (boardArea.getWidth() <= 0 || boardArea.getHeight() <= 0) {
            return; // not measured yet; the layout listener will call this again
        }
        boardGrid.removeAllViews();
        boardGrid.setRowCount(board.rows);
        boardGrid.setColumnCount(board.cols);

        int padding = boardGrid.getPaddingLeft() + boardGrid.getPaddingRight();
        int availableWidth = boardArea.getWidth() - padding;
        int availableHeight = boardArea.getHeight() - padding;
        int cellSize = Math.min(availableWidth / board.cols, availableHeight / board.rows);
        int margin = Math.max(1, (int) (getResources().getDisplayMetrics().density));

        tileViews = new TileView[board.rows][board.cols];
        for (int r = 0; r < board.rows; r++) {
            for (int c = 0; c < board.cols; c++) {
                TileView tileView = new TileView(this);
                GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                        GridLayout.spec(r), GridLayout.spec(c));
                params.width = cellSize - margin * 2;
                params.height = cellSize - margin * 2;
                params.setMargins(margin, margin, margin, margin);
                boardGrid.addView(tileView, params);
                tileViews[r][c] = tileView;

                final int row = r;
                final int col = c;
                tileView.setOnClickListener(v -> onTileTapped(row, col));
                tileView.setOnLongClickListener(v -> onTileLongPressed(row, col));
            }
        }
        refreshBoard();
    }

    private void refreshBoard() {
        if (tileViews == null) return;
        for (int r = 0; r < board.rows; r++) {
            for (int c = 0; c < board.cols; c++) {
                tileViews[r][c].drawBoardTile(board, r, c);
            }
        }
    }

    private void buildTray() {
        trayLayout.removeAllViews();
        if (!hasTray) return;
        int size = getResources().getDimensionPixelSize(R.dimen.tray_tile_size);
        int gap = (int) (8 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < board.getTray().size(); i++) {
            TileView piece = new TileView(this);
            piece.drawTrayTile(board.getTray().get(i), i == selectedTray);
            piece.setContentDescription(board.getTray().get(i).describe());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMarginEnd(gap);
            trayLayout.addView(piece, params);
            final int index = i;
            piece.setOnClickListener(v -> onTrayPieceTapped(index));
        }
        txtTrayLabel.setText(board.getTray().isEmpty() ? R.string.tray_empty : R.string.tray_label);
    }

    // ------------------------------------------------------------------
    // Player input
    // ------------------------------------------------------------------

    private void onTrayPieceTapped(int index) {
        if (won) return;
        selectedTray = (selectedTray == index) ? -1 : index;
        buildTray();
    }

    private void onTileTapped(int r, int c) {
        updateHud();
        if (won) return;
        Tile tile = board.getTile(r, c);

        if (tile.type == Tile.EMPTYSLOT) {
            if (selectedTray < 0) {
                showToast(getString(R.string.pick_piece_first));
                SoundPlayer.play(this, R.raw.sfx_error);
                return;
            }
            if (board.place(selectedTray, r, c)) {
                selectedTray = -1;
                altered = true;
                buildTray();
                refreshBoard();
                tileViews[r][c].playPlaceAnimation();
                SoundPlayer.play(this, R.raw.sfx_place);
                afterMove();
            }
            return;
        }

        if (!tile.locked) {
            board.rotate(r, c);
            rotations++;
            sessionRotations++;
            altered = true;
            refreshBoard();
            tileViews[r][c].playRotateAnimation();
            SoundPlayer.play(this, R.raw.sfx_rotate);
            afterMove();
        } else {
            tileViews[r][c].playLockedAnimation();
            showToast(getString(R.string.tile_locked));
        }
    }

    /** Long-press a piece that came from the tray to put it back. */
    private boolean onTileLongPressed(int r, int c) {
        if (won) return false;
        if (!board.pickUp(r, c)) return false;
        selectedTray = -1;
        altered = true;
        buildTray();
        refreshBoard();
        SoundPlayer.play(this, R.raw.sfx_place);
        afterMove();
        return true;
    }

    private void undo() {
        if (won) return;
        if (!board.undo()) {
            showToast(getString(R.string.nothing_to_undo));
            return;
        }
        // Undo is free, but rotations already made still count against the score.
        selectedTray = -1;
        buildTray();
        refreshBoard();
        SoundPlayer.play(this, R.raw.sfx_rotate);
        afterMove();
    }

    private void confirmRestart() {
        if (won) return;
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.restart_title)
                .setMessage(R.string.restart_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.restart, (d, which) -> {
                    data.clearLevelState(level.id);
                    startLevel(false);
                })
                .create();
        dialog.create();
        DialogStyler.styleDestructive(this, dialog);
        dialog.show();
    }

    /** Called after every change to the board. */
    private void afterMove() {
        int satisfiedNow = board.countSatisfiedEnds();
        boolean solved = board.isSolved();
        if (satisfiedNow > lastSatisfied && !solved) {
            SoundPlayer.play(this, R.raw.sfx_connect);
        }
        lastSatisfied = satisfiedNow;
        updateHud();
        if (solved) {
            onLevelWon();
        }
    }

    private void updateHud() {
        totalReceivers = countTiles(Tile.END);
        int score = ScoreCalculator.score(rotations, seconds);
        txtScore.setText(String.valueOf(score));
        txtTime.setText(getString(R.string.time_and_turns, ScoreCalculator.formatTime(seconds), rotations));
        txtReceivers.setText(getString(R.string.receivers_powered, board.countSatisfiedEnds(), totalReceivers));
    }

    // ------------------------------------------------------------------
    // Winning
    // ------------------------------------------------------------------

    private void onLevelWon() {
        if(getIntent().getBooleanExtra("admin", false)){
            return;
        }
        won = true;
        stopTimer();
        btnUndo.setEnabled(false);
        btnRestart.setEnabled(false);

        int score = ScoreCalculator.score(rotations, seconds);
        int stars = ScoreCalculator.stars(score, level);
        boolean newBest = data.saveResult(level.id, score, stars);

        //checks whether completing this level unlocked any achievements
        AchievementManager achievementManager = new AchievementManager(this);
        ArrayList<String> newlyUnlockedIds = new ArrayList<>();

        for(AchievementManager.Achievement achievement : achievementManager.checkAchievements()){
            newlyUnlockedIds.add(achievement.id);
        }

        data.addToTotals(sessionSeconds, sessionRotations);
        sessionSeconds = 0;
        sessionRotations = 0;
        SoundPlayer.play(this, R.raw.sfx_win);

        final int finalSeconds = seconds;
        final int finalRotations = rotations;
        // Short pause so the player sees the finished board, then show results.
        boardGrid.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            Intent intent = new Intent(this, ResultsActivity.class);
            intent.putExtra(ResultsActivity.EXTRA_LEVEL_ID, level.id);
            intent.putExtra(ResultsActivity.EXTRA_SCORE, score);
            intent.putExtra(ResultsActivity.EXTRA_STARS, stars);
            intent.putExtra(ResultsActivity.EXTRA_SECONDS, finalSeconds);
            intent.putExtra(ResultsActivity.EXTRA_ROTATIONS, finalRotations);
            intent.putExtra(ResultsActivity.EXTRA_NEW_BEST, newBest);
            intent.putExtra(ResultsActivity.EXTRA_BOARD_STATE, board.serialize());
            intent.putStringArrayListExtra(ResultsActivity.EXTRA_NEW_ACHIEVEMENTS, newlyUnlockedIds);
            startActivity(intent);
            finish();
        }, RESULTS_DELAY_MS);
    }

    // ------------------------------------------------------------------
    // Timer
    // ------------------------------------------------------------------

    private void startTimer() {
        if (won || timerRunning) return;
        timerRunning = true;
        timerExecutor = Executors.newSingleThreadExecutor();
        timerExecutor.execute(() -> {
            while (timerRunning) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    return; // stopTimer() was called
                }
                runOnUiThread(this::onTimerTick);
            }
        });
    }

    private void onTimerTick() {
        if (!timerRunning || won) return;
        seconds++;
        sessionSeconds++;
        updateHud();
    }

    private void stopTimer() {
        timerRunning = false;
        if (timerExecutor != null) {
            timerExecutor.shutdownNow();
            timerExecutor = null;
        }
    }

    // ------------------------------------------------------------------
    // Lifecycle
    // ------------------------------------------------------------------

    @Override
    protected void onResume() {
        super.onResume();
        if (board != null) {
            startTimer();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopTimer();
        if (board == null) return;
        // Remember an unfinished level so it can be resumed later.
        if (!won && altered) {
            data.saveLevelState(level.id, board.serialize(), seconds, rotations);
        }
        data.addToTotals(sessionSeconds, sessionRotations);
        sessionSeconds = 0;
        sessionRotations = 0;
    }

    private void showLoadError() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.level_load_error_title)
                .setMessage(R.string.level_load_error_message)
                .setCancelable(false)
                .setPositiveButton(R.string.ok, (dialog, which) -> finish())
                .show();
    }

    private void showToast(String message) {
        if (currentToast != null) {
            currentToast.cancel();
        }
        currentToast = Toast.makeText(this, message, Toast.LENGTH_SHORT);
        currentToast.show();
    }
}
