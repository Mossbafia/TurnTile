package com.example.turntile;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        prefs = getSharedPreferences("username", MODE_PRIVATE);

        if(prefs.contains("username")){
            String username = prefs.getString("username", "Player"); //assigning the username if it already exists.
        } else{
            createProfile(); //else prompt user to add a username
        }
    }

    private void createProfile() {

        EditText usernameInput = findViewById(R.id.usernameInput);
        Button saveButton = findViewById(R.id.createProfileButton);

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String username = usernameInput.getText().toString().trim(); //get the string from the edittext

                if(username.isEmpty()){
                    usernameInput.setError("Username cannot be empty");
                    return;
                }

                prefs.edit().putString("username", username).apply(); //save username

                usernameInput.setText("");
                Toast.makeText(MainActivity.this, "Username Saved Successfully!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}