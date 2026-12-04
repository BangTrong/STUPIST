package com.studypulse.app.presentation.deck;

import android.content.Context;
import android.os.Bundle;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.studypulse.app.R;
import com.studypulse.app.data.local.AppDatabase;
import com.studypulse.app.data.local.entity.Card;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddCardActivity extends AppCompatActivity {

    private AppDatabase database;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private EditText edtFront;
    private EditText edtBack;
    private EditText edtExample;

    private int deckId;
    private String deckName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_card);

        deckId = getIntent().getIntExtra("deck_id", -1);
        deckName = getIntent().getStringExtra("deck_name");

        if (deckId == -1) {
            Toast.makeText(this, "Deck not found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        database = AppDatabase.getInstance(this);

        TextView txtDeckName = findViewById(R.id.txtDeckName);
        TextView btnBack = findViewById(R.id.btnBack);

        edtFront = findViewById(R.id.edtFront);
        edtBack = findViewById(R.id.edtBack);
        edtExample = findViewById(R.id.edtExample);

        Button btnSaveAddAnother = findViewById(R.id.btnSaveAddAnother);
        Button btnSaveFinish = findViewById(R.id.btnSaveFinish);

        txtDeckName.setText(deckName);

        btnBack.setOnClickListener(v -> finish());
        btnSaveAddAnother.setOnClickListener(v -> saveCard(false));
        btnSaveFinish.setOnClickListener(v -> saveCard(true));
    }

    private void saveCard(boolean finishAfterSave) {
        String front = edtFront.getText().toString().trim();
        String back = edtBack.getText().toString().trim();
        String example = edtExample.getText().toString().trim();

        if (front.isEmpty()) {
            edtFront.setError("Please enter the front of the card");
            focusAndShowKeyboard(edtFront);
            return;
        }

        if (back.isEmpty()) {
            edtBack.setError("Please enter the back of the card");
            focusAndShowKeyboard(edtBack);
            return;
        }

        Card card = new Card(deckId, front, back, example);

        executor.execute(() -> {
            database.cardDao().insert(card);

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                Toast.makeText(AddCardActivity.this, "Card saved successfully!", Toast.LENGTH_SHORT).show();

                if (finishAfterSave) {
                    finish();
                } else {
                    edtFront.setText("");
                    edtBack.setText("");
                    edtExample.setText("");
                    focusAndShowKeyboard(edtFront);
                }
            });
        });
    }

    private void focusAndShowKeyboard(EditText target) {
        target.clearFocus();
        target.requestFocus();
        target.post(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(target, InputMethodManager.SHOW_IMPLICIT);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}