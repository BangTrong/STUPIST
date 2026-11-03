package com.studypulse.app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

public class MainActivity extends AppCompatActivity {

    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Kết nối Room Database
        db = Room.databaseBuilder(
                getApplicationContext(),
                AppDatabase.class,
                "studypulse_database"
        ).build();

        // Nút Create Deck
        Button btnCreateDeck = findViewById(R.id.btnCreateDeck);

        btnCreateDeck.setOnClickListener(v -> {
            showCreateDeckDialog();
        });
    }

    private void showCreateDeckDialog() {

        View view = getLayoutInflater().inflate(
                R.layout.dialog_create_deck,
                null
        );

        EditText edtDeckName = view.findViewById(R.id.edtDeckName);
        Button btnCancel = view.findViewById(R.id.btnCancel);
        Button btnCreate = view.findViewById(R.id.btnCreate);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .create();

        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();
        });

        btnCreate.setOnClickListener(v -> {

            String deckName = edtDeckName.getText()
                    .toString()
                    .trim();

            if (deckName.isEmpty()) {
                edtDeckName.setError("Please enter deck name");
                return;
            }

            // Tạo Deck mới
            Deck deck = new Deck(deckName, "private");

            // Lưu Deck vào Room
            new Thread(() -> {
                db.deckDao().insert(deck);
            }).start();

            dialog.dismiss();
        });

        dialog.show();
    }
}