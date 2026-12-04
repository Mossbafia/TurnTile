package com.example.turntile;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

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

    static class LevelViewHolder extends RecyclerView.ViewHolder {
        final View card;
        final TextView txtNumber;
        final ImageView imgLocked;
        final TextView txtName;
        final TextView txtInProgress;
        final ImageView[] stars = new ImageView[3];

        LevelViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.levelCard);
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
