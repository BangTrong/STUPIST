
package com.studypulse.app.presentation.deck;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

import com.studypulse.app.R;
import com.studypulse.app.data.local.AppDatabase;
import com.studypulse.app.data.local.entity.Card;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddCardActivity extends AppCompatActivity {

    private AppDatabase database;

    private ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private EditText edtFront;
    private EditText edtBack;
    private EditText edtExample;

    private int deckId;
    private String deckName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_card);

        // Nhận thông tin Deck từ màn hình trước
        deckId = getIntent().getIntExtra("deck_id", -1);
        deckName = getIntent().getStringExtra("deck_name");

        if (deckId == -1) {
            Toast.makeText(
                    this,
                    "Deck not found!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        // Khởi tạo Database
        database = Room.databaseBuilder(
                getApplicationContext(),
                AppDatabase.class,
                "studypulse_database"
        ).build();

        // Ánh xạ giao diện
        TextView txtDeckName = findViewById(R.id.txtDeckName);
        TextView btnBack = findViewById(R.id.btnBack);

        edtFront = findViewById(R.id.edtFront);
        edtBack = findViewById(R.id.edtBack);
        edtExample = findViewById(R.id.edtExample);

        Button btnSaveAddAnother =
                findViewById(R.id.btnSaveAddAnother);

        Button btnSaveFinish =
                findViewById(R.id.btnSaveFinish);

        // Hiển thị tên Deck
        txtDeckName.setText(deckName);

        // Quay lại
        btnBack.setOnClickListener(v -> finish());

        // Lưu và thêm thẻ tiếp theo
        btnSaveAddAnother.setOnClickListener(v -> {
            saveCard(false);
        });

        // Lưu và kết thúc
        btnSaveFinish.setOnClickListener(v -> {
            saveCard(true);
        });
    }

    // Hàm lưu Card
    private void saveCard(boolean finishAfterSave) {

        String front = edtFront.getText().toString().trim();
        String back = edtBack.getText().toString().trim();
        String example = edtExample.getText().toString().trim();

        // Kiểm tra Front
        if (front.isEmpty()) {
            edtFront.setError("Please enter the front of the card");
            edtFront.requestFocus();
            return;
        }

        // Kiểm tra Back
        if (back.isEmpty()) {
            edtBack.setError("Please enter the back of the card");
            edtBack.requestFocus();
            return;
        }

        // Tạo Card mới
        Card card = new Card(
                deckId,
                front,
                back,
                example
        );

        // Lưu vào Room
        executor.execute(() -> {

            database.cardDao().insert(card);

            runOnUiThread(() -> {

                Toast.makeText(
                        AddCardActivity.this,
                        "Card saved successfully!",
                        Toast.LENGTH_SHORT
                ).show();

                if (finishAfterSave) {

                    finish();

                } else {

                    edtFront.setText("");
                    edtBack.setText("");
                    edtExample.setText("");

                    edtFront.requestFocus();
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
