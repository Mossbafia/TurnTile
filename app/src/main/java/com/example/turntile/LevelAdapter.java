package com.example.turntile;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for the level select grid.
 * Each card shows the level number (or a lock), its name, stars earned and
 * whether there's an unfinished attempt saved.
 */
public class LevelAdapter extends RecyclerView.Adapter<LevelAdapter.LevelViewHolder> {

    public interface OnLevelClickListener {
        void onLevelClick(Level level, boolean unlocked);
    }

    private final ArrayList<Level> levels;
    private final GameData data;
    private final OnLevelClickListener listener;

    public LevelAdapter(ArrayList<Level> levels, GameData data, OnLevelClickListener listener) {
        this.levels = levels;
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public LevelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_level, parent, false);
        return new LevelViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LevelViewHolder holder, int position) {
        Level level = levels.get(position);
        boolean unlocked = data.isUnlocked(level.id);
        int stars = data.getStars(level.id);

        holder.txtNumber.setText(String.valueOf(level.id));
        holder.txtNumber.setVisibility(unlocked ? View.VISIBLE : View.GONE);
        holder.imgLocked.setVisibility(unlocked ? View.GONE : View.VISIBLE);
        holder.txtName.setText(level.name);
        holder.card.setBackgroundResource(unlocked ? R.drawable.level_card : R.drawable.level_card_locked);
        holder.card.setAlpha(unlocked ? 1f : 0.6f);
        applyDifficultyBadge(holder.badge, level.id, levels.size(), unlocked);

        for (int i = 0; i < 3; i++) {
            holder.stars[i].setImageResource(i < stars ? R.drawable.ic_star_filled : R.drawable.ic_star_empty);
        }
        holder.txtInProgress.setVisibility(
                unlocked && data.hasLevelState(level.id) ? View.VISIBLE : View.GONE);

        holder.card.setOnClickListener(v -> listener.onLevelClick(level, unlocked));
    }

    @Override
    public int getItemCount() {
        return levels.size();
    }

    private static void applyDifficultyBadge(View badge, int levelId, int totalLevels, boolean unlocked) {
        if (!(badge.getBackground() instanceof GradientDrawable)) {
            return;
        }
        GradientDrawable bg = (GradientDrawable) badge.getBackground().mutate();
        int strokePx = Math.round(1.5f * badge.getResources().getDisplayMetrics().density);

        int fillRes;
        int strokeRes;
        ArrayList<Integer> easylevels = new ArrayList<Integer>(List.of(1,2));
        ArrayList<Integer> mediumlevels = new ArrayList<Integer>(List.of(3));
        ArrayList<Integer> hardlevels = new ArrayList<Integer>(List.of(4));
        if (!unlocked) {
            fillRes = R.color.badge_locked_fill;
            strokeRes = R.color.badge_locked_stroke;
        }
        else if (easylevels.contains(levelId)) {
            // Easy (Levels 1-2): vibrant, readable green
            fillRes = R.color.badge_easy_fill;
            strokeRes = R.color.badge_easy_stroke;
        } else if (mediumlevels.contains(levelId)) {
            // Medium (Level 3): yellow shifted closer toward green
            fillRes = R.color.badge_medium_fill;
            strokeRes = R.color.badge_medium_stroke;
        } else if (hardlevels.contains(levelId)) {
            // Hard (Level 4): orange transitioning between yellow and red
            fillRes = R.color.badge_hard_fill;
            strokeRes = R.color.badge_hard_stroke;
        } else {
            // Hardest (Level 5+): red
            fillRes = R.color.badge_expert_fill;
            strokeRes = R.color.badge_expert_stroke;
        }

        int fillColor = ContextCompat.getColor(badge.getContext(), fillRes);
        int strokeColor = ContextCompat.getColor(badge.getContext(), strokeRes);

        bg.setColor(fillColor);
        bg.setStroke(strokePx, strokeColor);
        badge.setBackground(bg);
    }

    static class LevelViewHolder extends RecyclerView.ViewHolder {
        final View card;
        final View badge;
        final TextView txtNumber;
        final ImageView imgLocked;
        final TextView txtName;
        final TextView txtInProgress;
        final ImageView[] stars = new ImageView[3];

        LevelViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.levelCard);
            badge = itemView.findViewById(R.id.levelBadge);
            txtNumber = itemView.findViewById(R.id.txtLevelNumber);
            imgLocked = itemView.findViewById(R.id.imgLocked);
            txtName = itemView.findViewById(R.id.txtLevelName);
            txtInProgress = itemView.findViewById(R.id.txtInProgress);
            stars[0] = itemView.findViewById(R.id.star1);
            stars[1] = itemView.findViewById(R.id.star2);
            stars[2] = itemView.findViewById(R.id.star3);
        }
    }
}
