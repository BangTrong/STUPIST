package com.studypulse.app.presentation.deck;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.studypulse.app.R;
import com.studypulse.app.data.local.AppDatabase;
import com.studypulse.app.data.local.entity.Card;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ManageCardsActivity extends AppCompatActivity {

    private AppDatabase database;

    private ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private CardAdapter cardAdapter;
    private RecyclerView rvCards;

    private int deckId;
    private String deckName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_manage_card);

        // Nhận thông tin Deck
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
        TextView btnBack = findViewById(R.id.btnBack);
        TextView txtDeckName = findViewById(R.id.txtDeckName);

        Button btnAddCard = findViewById(R.id.btnAddCard);

        rvCards = findViewById(R.id.rvCards);

        txtDeckName.setText(deckName);

        // Nút Back
        btnBack.setOnClickListener(v -> finish());

        // Khởi tạo RecyclerView
        rvCards.setLayoutManager(
                new LinearLayoutManager(this)
        );

        // Khởi tạo CardAdapter
        cardAdapter = new CardAdapter(
                new CardAdapter.OnCardActionListener() {

                    @Override
                    public void onEdit(Card card) {
                        showEditDialog(card);
                    }

                    @Override
                    public void onDelete(Card card) {
                        showDeleteDialog(card);
                    }
                });

        rvCards.setAdapter(cardAdapter);

        // Nút Add Card
        btnAddCard.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ManageCardsActivity.this,
                    AddCardActivity.class
            );

            intent.putExtra("deck_id", deckId);
            intent.putExtra("deck_name", deckName);

            startActivity(intent);
        });
    }

    // Tải danh sách Card
    @Override
    protected void onResume() {
        super.onResume();

        if (database != null) {
            loadCards();
        }
    }

    private void loadCards() {

        executor.execute(() -> {

            List<Card> cards =
                    database.cardDao().getCardsByDeckId(deckId);

            runOnUiThread(() -> {
                cardAdapter.updateData(cards);
            });
        });
    }

    // Hiển thị hộp thoại Edit Card
    private void showEditDialog(Card card) {

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (20 * getResources()
                .getDisplayMetrics().density);

        layout.setPadding(padding, padding, padding, padding);

        // Ô Front
        EditText edtFront = new EditText(this);

        edtFront.setHint("Enter front");
        edtFront.setText(card.getFront());
        edtFront.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );

        layout.addView(edtFront);

        // Ô Back
        EditText edtBack = new EditText(this);

        edtBack.setHint("Enter back");
        edtBack.setText(card.getBack());
        edtBack.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );

        layout.addView(edtBack);

        // Ô Example
        EditText edtExample = new EditText(this);

        edtExample.setHint("Enter example");
        edtExample.setText(card.getExample());
        edtExample.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );

        layout.addView(edtExample);

        // Hiển thị Dialog
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Card")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String front = edtFront.getText()
                                .toString().trim();

                        String back = edtBack.getText()
                                .toString().trim();

                        String example = edtExample.getText()
                                .toString().trim();

                        if (front.isEmpty()) {
                            edtFront.setError("Please enter front");
                            return;
                        }

                        if (back.isEmpty()) {
                            edtBack.setError("Please enter back");
                            return;
                        }

                        // Tạo Card đã chỉnh sửa
                        Card updatedCard = new Card(
                                card.getDeckId(),
                                front,
                                back,
                                example
                        );

                        // Giữ nguyên ID của Card cũ
                        updatedCard.setId(card.getId());

                        // Cập nhật Database
                        executor.execute(() -> {

                            database.cardDao().update(updatedCard);

                            runOnUiThread(() -> {

                                Toast.makeText(
                                        ManageCardsActivity.this,
                                        "Card updated!",
                                        Toast.LENGTH_SHORT
                                ).show();

                                dialog.dismiss();

                                loadCards();
                            });
                        });
                    });
        });

        dialog.show();
    }

    // Hiển thị hộp thoại Delete Card
    private void showDeleteDialog(Card card) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Card")
                .setMessage(
                        "Are you sure you want to delete this card?"
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {

                    executor.execute(() -> {

                        database.cardDao().delete(card);

                        runOnUiThread(() -> {

                            Toast.makeText(
                                    ManageCardsActivity.this,
                                    "Card deleted!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadCards();
                        });
                    });
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
