package com.example.turntile;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

//THIS IS OLD AND WAS USED FOR ORIGINAL TESTING, HAD WEIRD PIXEL LOGIC EW
public class gameplayscreen5x5 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gameplayscreen5x5);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        LinearLayout grid = findViewById(R.id.grid);

        grid.post(() -> {
            int availableSize = Math.min(grid.getWidth(), grid.getHeight());

            // Round down to the nearest multiple of 5
            int gridSize = (availableSize / 5) * 5;

            ViewGroup.LayoutParams params = grid.getLayoutParams();
            params.width = gridSize;
            params.height = gridSize;

            grid.setLayoutParams(params);
        });

        int[][] level = {
                {1,0,1,0,1},
                {0,1,2,3,0},
                {0,1,1,1,0},
                {0,2,3,2,0},
                {2,0,2,0,2}
        };

        LinearLayout row1 = findViewById(R.id.row1);
        LinearLayout row2 = findViewById(R.id.row2);
        LinearLayout row3 = findViewById(R.id.row3);
        LinearLayout row4 = findViewById(R.id.row4);
        LinearLayout row5 = findViewById(R.id.row5);

        LinearLayout[] table = {row1, row2, row3, row4, row5};

        for(int y = 0; y < level.length; y++){
            for(int x = 0; x < level.length; x++){
                addtotable(table[y], level[y][x]);
            }
        }
    }
    private void addtotable(LinearLayout row, int block) {
        View tile;

        switch (block) {
            case 0:
                tile = LayoutInflater.from(this).inflate(R.layout.walltile, row, false);
                break;
            case 1:
                tile = LayoutInflater.from(this).inflate(R.layout.testtileone, row, false);
                break;
            case 2:
                tile = LayoutInflater.from(this).inflate(R.layout.testtiletwo, row, false);
                break;
            case 3:
                tile = LayoutInflater.from(this).inflate(R.layout.testtilethree, row, false);
                break;
            default:
                return;
        }

        row.addView(tile, new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.MATCH_PARENT,
                1f
        ));
    }
}