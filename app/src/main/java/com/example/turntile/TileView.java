package com.example.turntile;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

public class TileView extends FrameLayout {
    private final FrameLayout pipeLayer;
    private final ImageView[] arms = new ImageView[4];
    private EnergyflowView enerygyFlowView;
    private final ImageView bridgeShadow;
    private final ImageView bridgeTop;
    private final ImageView centerDisc;
    private final ImageView centerIcon;
    private final ImageView lockIcon;
    private final ImageView highlight;

    public TileView(Context context){
        super(context);

        pipeLayer = new FrameLayout(context);
        addView(pipeLayer, fullSize());

        enerygyFlowView = new EnergyflowView(getContext());
        addView(enerygyFlowView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        for (int d = 0; d < 4; d++) {
            arms[d] = makeImage(context, R.drawable.ic_arm);
            arms[d].setRotation(d * 90f);
            pipeLayer.addView(arms[d], fullSize());
        }
        bridgeShadow = makeImage(context, R.drawable.ic_bridge_shadow);
        pipeLayer.addView(bridgeShadow, fullSize());
        bridgeTop = makeImage(context, R.drawable.ic_bridge_top);
        pipeLayer.addView(bridgeTop, fullSize());
        centerDisc = makeImage(context, R.drawable.ic_symbol_disc);
        pipeLayer.addView(centerDisc, fullSize());
        centerIcon = makeImage(context, R.drawable.ic_combiner);
        pipeLayer.addView(centerIcon, fullSize());

        lockIcon = makeImage(context, R.drawable.ic_lock);
        addView(lockIcon, fullSize());
        highlight = new ImageView(context);
        highlight.setVisibility(GONE);
        addView(highlight, fullSize());
    }

    private static ImageView makeImage(Context context, int drawable) {
        ImageView image = new ImageView(context);
        image.setImageResource(drawable);
        image.setScaleType(ImageView.ScaleType.FIT_XY);
        image.setVisibility(GONE);
        return image;
    }

    private static LayoutParams fullSize() {
        return new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
    }

    private static void tint(ImageView image, int powerColor) {
        image.setImageTintList(ColorStateList.valueOf(Color.toArgb(powerColor)));
    }

    public void drawBoardTile(Board board, int r, int c){
        Tile tile = board.getTile(r,c);
        int[] armColors = new int[4];
        for (int d=0; d<4; d++){
            armColors[d] = board.getArmColor(r,c,d);
        }
        draw(tile, armColors, board.getCenterColor(r,c), board.isRecieverSatisfied(r,c));
    }

    public void drawTrayTile(Tile tile, boolean selected) {
        draw(tile, new int[4], Color.NONE, false);
        if (selected) {
            highlight.setImageResource(R.drawable.tile_selected);
            highlight.setVisibility(VISIBLE);
        }
    }

    public void draw(Tile tile, int[] armColors, int centerColor, boolean satisfied){
        // Reset everything, then switch on what this tile needs.
        for (ImageView arm : arms) arm.setVisibility(GONE);
        bridgeShadow.setVisibility(GONE);
        bridgeTop.setVisibility(GONE);
        centerDisc.setVisibility(GONE);
        centerIcon.setVisibility(GONE);
        centerIcon.setImageTintList(null);
        lockIcon.setVisibility(tile.locked ? VISIBLE : GONE);
        highlight.setVisibility(GONE);

        if (tile.type == Tile.WALL) {
            enerygyFlowView.setPoweredArms(new int[4], new boolean[4]);
            setBackgroundResource(R.drawable.tile_background_blank);
            return;
        }
        if (tile.type == Tile.EMPTYSLOT) {
            enerygyFlowView.setPoweredArms(new int[4], new boolean[4]);
            setBackgroundResource(R.drawable.tile_hole);
            return;
        }

        enerygyFlowView.setPoweredArms(armColors, tile.arms()); //updates the electricity animations using the current powered arms
        setBackgroundResource(tile.locked ? R.drawable.tile_background_locked : R.drawable.tile_background);

        boolean[] armMask = tile.arms();
        for (int d = 0; d < 4; d++) {
            if (armMask[d]) {
                arms[d].setVisibility(View.VISIBLE);
                tint(arms[d], armColors[d]);
            }
        }

        switch (tile.type) {
            case Tile.BRIDGE:
                // The east-west pipe goes over the top when the bridge isn't turned (or turned 180).
                boolean overIsEastWest = tile.rotation % 2 == 0;
                int overColor = overIsEastWest ? armColors[1] : armColors[0];
                float overRotation = overIsEastWest ? 0f : 90f;
                bridgeShadow.setRotation(overRotation);
                bridgeTop.setRotation(overRotation);
                bridgeShadow.setVisibility(VISIBLE);
                bridgeTop.setVisibility(VISIBLE);
                tint(bridgeTop, overColor);
                break;
            case Tile.MIXER:
                showCenterSymbol(R.drawable.ic_combiner, centerColor);
                break;
            case Tile.SPLITTER:
                showCenterSymbol(R.drawable.ic_splitter, centerColor);
                break;
            case Tile.SOURCE:
                centerIcon.setImageResource(R.drawable.ic_source);
                tint(centerIcon, tile.color);
                centerIcon.setVisibility(VISIBLE);
                break;
            case Tile.END:
                // Ring in the wanted colour with a hollow tile-colored center (matching home screen).
                centerDisc.setImageResource(R.drawable.ic_receiver_fill);
                centerDisc.setImageTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(getContext(), R.color.tile_surface_dark)));
                centerDisc.setVisibility(VISIBLE);
                centerIcon.setImageResource(R.drawable.ic_receiver_ring);
                tint(centerIcon, tile.color);
                centerIcon.setVisibility(VISIBLE);
                if (satisfied) {
                    highlight.setImageResource(R.drawable.tile_won);
                    highlight.setVisibility(VISIBLE);
                }
                break;
            default:
                break;
        }
    }

    private void showCenterSymbol(int symbol, int centerColor) {
        centerDisc.setImageResource(R.drawable.ic_symbol_disc);
        tint(centerDisc, centerColor);
        centerDisc.setVisibility(VISIBLE);
        centerIcon.setImageResource(symbol);
        centerIcon.setVisibility(VISIBLE);
    }

    private static int armColorOf(int[] armColors) {
        for (int color : armColors) {
            if (color != Color.NONE) return color;
        }
        return Color.NONE;
    }

    // Spins the pipes a quarter turn into place (the tile has already been rotated programatically).
    public void playRotateAnimation() {
        pipeLayer.animate().cancel();
        pipeLayer.setRotation(-90f);
        pipeLayer.animate().rotation(0f).setDuration(140).start();
    }

    // Little pop when a piece is placed
    public void playPlaceAnimation() {
        setScaleX(0.6f);
        setScaleY(0.6f);
        animate().scaleX(1f).scaleY(1f).setDuration(160).start();
    }

    // Shake for a tile that can't be turned.
    public void playLockedAnimation() {
        animate().cancel();
        setTranslationX(0f);
        animate().translationX(8f).setDuration(50).withEndAction(() ->
                animate().translationX(-8f).setDuration(80).withEndAction(() ->
                        animate().translationX(0f).setDuration(50).start()).start()).start();
    }

    // Hides views not needed, used by the tray so the highlight can be cleared.
    public void clearHighlight() {
        highlight.setVisibility(View.GONE);
    }
}
