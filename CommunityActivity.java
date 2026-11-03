
package com.example.uicommunity;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

public class CommunityActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_community);

        Button friends = findViewById(R.id.btnFriends);
        Button clubs = findViewById(R.id.btnClubs);
        Button decks = findViewById(R.id.btnDecks);

        friends.setOnClickListener(v -> showMessage("Friends"));
        clubs.setOnClickListener(v -> showMessage("Clubs"));
        decks.setOnClickListener(v -> showMessage("Community Decks"));
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
