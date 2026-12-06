package com.example.turntile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Screen 3 - Level select.
 * A RecyclerView grid of every level. Level 1 is always open; each next level
 * opens once the one before it is completed. The chosen level id is sent to
 * GameActivity as an intent extra.
 */
public class LevelSelectActivity extends AppCompatActivity {

    private GameData data;
    private LevelAdapter adapter;
    private TextView txtStarTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_level_select);
        ScreenInsets.apply(findViewById(R.id.main));
        data = new GameData(this);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
        txtStarTotal = findViewById(R.id.txtStarTotal);

        RecyclerView recycler = findViewById(R.id.recyclerLevels);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LevelAdapter(LevelRepository.getLevels(), data, (level, unlocked) -> {
            if (!unlocked) {
                Toast.makeText(this, getString(R.string.level_locked_toast, level.id - 1),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, GameBoard.class);
            intent.putExtra(GameBoard.EXTRA_LEVEL_ID, level.id);
            startActivity(intent);
        });
        recycler.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Coming back from a level: stars, locks and "in progress" may have changed.
        adapter.notifyDataSetChanged();
        txtStarTotal.setText(getString(R.string.home_stars_stat,
                data.getCollectedStars(), LevelRepository.getLevelCount() * 3));
    }
}
