
package com.studypulse.app.presentation.deck;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.studypulse.app.R;
import com.studypulse.app.data.local.AppDatabase;
import com.studypulse.app.data.local.entity.Card;
import com.studypulse.app.data.local.entity.Deck;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ShareDeckActivity extends AppCompatActivity {

    private AppDatabase database;

    private ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private LinearLayout deckListContainer;
    private TextView txtNoDeck;

    private Deck selectedDeck = null;

    private String pendingCsvContent;

    private ActivityResultLauncher<Intent> createFileLauncher;

    private ActivityResultLauncher<String[]> importFileLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_share_deck);

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        finish();
                    }
                }
        );

        // Launcher Export
        createFileLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getResultCode() == RESULT_OK
                            && result.getData() != null) {

                        Uri uri = result.getData().getData();

                        if (uri != null && pendingCsvContent != null) {
                            saveCsvFile(uri, pendingCsvContent);
                        }

                    } else {
                        Toast.makeText(
                                this,
                                "Export cancelled!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );

        // Launcher Import
        importFileLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {

                    if (uri != null) {
                        importCsvFile(uri);
                    }
                }
        );

        database = AppDatabase.getInstance(this);

        deckListContainer = findViewById(R.id.deckListContainer);
        txtNoDeck = findViewById(R.id.txtNoDeck);

        TextView btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> {
            finish();
        });

        // Nút Import CSV
        findViewById(R.id.optionImportCsv).setOnClickListener(v -> {

            importFileLauncher.launch(
                    new String[]{
                            "text/csv",
                            "text/*",
                            "application/vnd.ms-excel"
                    }
            );
        });

        // Nút Export CSV
        findViewById(R.id.optionExportCsv).setOnClickListener(v -> {

            if (selectedDeck == null) {

                Toast.makeText(
                        this,
                        "Please select a Deck first!",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            exportDeck();
        });

        // Nút Publish
        findViewById(R.id.optionPublish).setOnClickListener(v -> {

            Toast.makeText(
                    this,
                    "Publish feature is coming later!",
                    Toast.LENGTH_SHORT
            ).show();
        });

        loadDecks();
    }

    // Lấy danh sách Deck từ Room theo Firebase UID
    private void loadDecks() {

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        // Kiểm tra người dùng đã đăng nhập chưa
        if (user == null) {

            deckListContainer.removeAllViews();
            deckListContainer.addView(txtNoDeck);

            txtNoDeck.setVisibility(View.VISIBLE);
            selectedDeck = null;

            return;
        }

        // Lấy UID tài khoản hiện tại
        String userId = user.getUid();

        executor.execute(() -> {

            // Chỉ lấy Deck thuộc tài khoản hiện tại
            List<Deck> decks =
                    database.deckDao().getAllDecksByUserId(userId);

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                deckListContainer.removeAllViews();
                deckListContainer.addView(txtNoDeck);

                selectedDeck = null;

                if (decks.isEmpty()) {
                    txtNoDeck.setVisibility(View.VISIBLE);
                    return;
                }

                txtNoDeck.setVisibility(View.GONE);

                for (Deck deck : decks) {
                    addDeckItem(deck);
                }
            });
        });
    }

    // Tạo giao diện từng Deck
    private void addDeckItem(Deck deck) {

        LinearLayout item = new LinearLayout(this);

        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(
                dpToPx(14),
                dpToPx(10),
                dpToPx(14),
                dpToPx(10)
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dpToPx(64)
                );

        params.topMargin = dpToPx(10);

        item.setLayoutParams(params);
        item.setBackgroundResource(R.drawable.bg_share_item);
        item.setClickable(true);
        item.setFocusable(true);
        item.setForeground(
                getDrawable(android.R.drawable.list_selector_background)
        );

        TextView name = new TextView(this);
        name.setText(deck.getName());
        name.setTextSize(14);
        name.setTextColor(getColor(R.color.text_primary));
        name.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView visibility = new TextView(this);
        visibility.setText(deck.getVisibility());
        visibility.setTextSize(11);
        visibility.setTextColor(getColor(R.color.text_secondary));

        item.addView(name);
        item.addView(visibility);

        item.setOnClickListener(v -> {

            selectedDeck = deck;

            Toast.makeText(
                    this,
                    "Selected: " + deck.getName(),
                    Toast.LENGTH_SHORT
            ).show();

            updateSelectedItem();
        });

        deckListContainer.addView(item);
    }

    // Cập nhật trạng thái Deck được chọn
    private void updateSelectedItem() {

        for (int i = 1; i < deckListContainer.getChildCount(); i++) {

            View item = deckListContainer.getChildAt(i);

            if (item instanceof LinearLayout) {
                item.setAlpha(1f);
            }
        }

        if (selectedDeck != null) {

            for (int i = 1; i < deckListContainer.getChildCount(); i++) {

                View item = deckListContainer.getChildAt(i);

                if (item instanceof LinearLayout) {

                    TextView name = (TextView)
                            ((LinearLayout) item).getChildAt(0);

                    if (name.getText().toString()
                            .equals(selectedDeck.getName())) {

                        item.setAlpha(0.6f);
                    }
                }
            }
        }
    }

    // Bắt đầu Export Deck
    private void exportDeck() {

        Deck deckToExport = selectedDeck;

        executor.execute(() -> {

            List<Card> cards = database.cardDao()
                    .getCardsByDeckId(deckToExport.getId());

            StringBuilder csv = new StringBuilder();

            csv.append("DeckName,Visibility,Front,Back,Example\n");

            if (cards.isEmpty()) {

                csv.append(csvEscape(deckToExport.getName())).append(",");
                csv.append(csvEscape(deckToExport.getVisibility()));
                csv.append(",,,\n");

            } else {

                for (Card card : cards) {

                    csv.append(csvEscape(deckToExport.getName())).append(",");
                    csv.append(csvEscape(deckToExport.getVisibility())).append(",");
                    csv.append(csvEscape(card.getFront())).append(",");
                    csv.append(csvEscape(card.getBack())).append(",");
                    csv.append(csvEscape(card.getExample()));
                    csv.append("\n");
                }
            }

            pendingCsvContent = csv.toString();

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                openSaveFileDialog(deckToExport);
            });
        });
    }

    // Xử lý dấu phẩy và dấu ngoặc kép trong CSV
    private String csvEscape(String value) {

        if (value == null) {
            value = "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // Mở hộp thoại chọn nơi lưu file
    private void openSaveFileDialog(Deck deck) {

        String fileName = deck.getName()
                .replaceAll("[\\\\/:*?\"<>|]", "_")
                .trim();

        if (fileName.isEmpty()) {
            fileName = "StudyPulse_Deck";
        }

        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);

        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/csv");

        intent.putExtra(
                Intent.EXTRA_TITLE,
                fileName + ".csv"
        );

        createFileLauncher.launch(intent);
    }

    // Ghi nội dung CSV vào file
    private void saveCsvFile(Uri uri, String content) {

        executor.execute(() -> {

            try {

                OutputStream outputStream =
                        getContentResolver().openOutputStream(uri);

                if (outputStream == null) {
                    throw new IOException("Cannot open file");
                }

                try (OutputStreamWriter writer =
                             new OutputStreamWriter(
                                     outputStream,
                                     StandardCharsets.UTF_8
                             )) {

                    writer.write('\uFEFF');
                    writer.write(content);
                    writer.flush();
                }

                runOnUiThread(() -> {

                    if (!isFinishing() && !isDestroyed()) {

                        Toast.makeText(
                                this,
                                "Deck exported successfully!",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });

            } catch (IOException e) {

                runOnUiThread(() -> {

                    if (!isFinishing() && !isDestroyed()) {

                        Toast.makeText(
                                this,
                                "Export failed: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
            }
        });
    }

    // Bắt đầu Import CSV
    private void importCsvFile(Uri uri) {

        executor.execute(() -> {

            try {

                InputStream inputStream =
                        getContentResolver().openInputStream(uri);

                if (inputStream == null) {
                    throw new IOException("Cannot open selected file");
                }

                StringBuilder content = new StringBuilder();

                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                inputStream,
                                StandardCharsets.UTF_8
                        ))) {

                    String line;

                    while ((line = reader.readLine()) != null) {
                        content.append(line).append("\n");
                    }
                }

                List<List<String>> rows =
                        parseCsv(content.toString());

                if (rows.isEmpty()) {
                    throw new IOException("CSV file is empty");
                }

                // Xác định vị trí các cột
                List<String> header = rows.get(0);

                int deckNameIndex = findColumn(header, "DeckName");
                int visibilityIndex = findColumn(header, "Visibility");
                int frontIndex = findColumn(header, "Front");
                int backIndex = findColumn(header, "Back");
                int exampleIndex = findColumn(header, "Example");

                int startRow = 0;

                // File Export của StudyPulse có dòng tiêu đề
                if (deckNameIndex != -1) {
                    startRow = 1;
                } else {
                    // Nếu không có header, dùng thứ tự cột mặc định
                    deckNameIndex = 0;
                    visibilityIndex = 1;
                    frontIndex = 2;
                    backIndex = 3;
                    exampleIndex = 4;
                }

                String deckName = "";
                String visibility = "Private";

                // Lấy thông tin Deck
                for (int i = startRow; i < rows.size(); i++) {

                    List<String> row = rows.get(i);

                    String name = getCell(row, deckNameIndex);

                    if (!name.trim().isEmpty()) {

                        deckName = name;
                        visibility = getCell(row, visibilityIndex);

                        if (visibility.trim().isEmpty()) {
                            visibility = "Private";
                        }

                        break;
                    }
                }

                if (deckName.trim().isEmpty()) {
                    throw new IOException("Cannot find Deck name in CSV");
                }

                // Kiểm tra tài khoản Firebase
                FirebaseUser user =
                        FirebaseAuth.getInstance().getCurrentUser();

                if (user == null) {
                    throw new IOException("Please login first!");
                }

                // Lấy UID tài khoản hiện tại
                String userId = user.getUid();

                // Tạo Deck mới gắn với UID tài khoản
                Deck importedDeck = new Deck(
                        deckName,
                        visibility,
                        userId
                );

                long deckId = database.deckDao().insert(importedDeck);

                int importedCardCount = 0;

                // Import các Card
                for (int i = startRow; i < rows.size(); i++) {

                    List<String> row = rows.get(i);

                    String front = getCell(row, frontIndex);
                    String back = getCell(row, backIndex);
                    String example = getCell(row, exampleIndex);

                    // Bỏ qua dòng không có nội dung Card
                    if (front.trim().isEmpty()
                            && back.trim().isEmpty()
                            && example.trim().isEmpty()) {
                        continue;
                    }

                    Card card = new Card(
                            (int) deckId,
                            front,
                            back,
                            example
                    );

                    database.cardDao().insert(card);

                    importedCardCount++;
                }

                int finalImportedCardCount = importedCardCount;

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    Toast.makeText(
                            this,
                            "Import successful! "
                                    + finalImportedCardCount
                                    + " cards imported.",
                            Toast.LENGTH_LONG
                    ).show();

                    setResult(RESULT_OK);
                    finish();

                    selectedDeck = null;
                    loadDecks();

                    // Nếu được mở từ nút Import ngoài Home
                    if (getIntent().getBooleanExtra("open_import", false)) {

                        getIntent().removeExtra("open_import");

                        getWindow().getDecorView().post(() -> {
                            importFileLauncher.launch(
                                    new String[]{
                                            "text/csv",
                                            "text/*",
                                            "application/vnd.ms-excel"
                                    }
                            );
                        });
                    }
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    if (!isFinishing() && !isDestroyed()) {

                        Toast.makeText(
                                this,
                                "Import failed: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
            }
        });
    }

    // Tìm vị trí cột trong Header
    private int findColumn(List<String> header, String columnName) {

        for (int i = 0; i < header.size(); i++) {

            String value = header.get(i)
                    .replace("\uFEFF", "")
                    .trim();

            if (value.equalsIgnoreCase(columnName)) {
                return i;
            }
        }

        return -1;
    }

    // Lấy dữ liệu một ô CSV
    private String getCell(List<String> row, int index) {

        if (index < 0 || index >= row.size()) {
            return "";
        }

        return row.get(index);
    }

    // Đọc CSV, hỗ trợ dấu phẩy và dấu ngoặc kép
    private List<List<String>> parseCsv(String csv) {

        List<List<String>> rows = new ArrayList<>();

        List<String> currentRow = new ArrayList<>();

        StringBuilder currentCell = new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < csv.length(); i++) {

            char c = csv.charAt(i);

            if (c == '"') {

                if (insideQuotes
                        && i + 1 < csv.length()
                        && csv.charAt(i + 1) == '"') {

                    currentCell.append('"');
                    i++;

                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (c == ',' && !insideQuotes) {

                currentRow.add(currentCell.toString());
                currentCell.setLength(0);

            } else if ((c == '\n' || c == '\r') && !insideQuotes) {

                if (c == '\r'
                        && i + 1 < csv.length()
                        && csv.charAt(i + 1) == '\n') {
                    i++;
                }

                currentRow.add(currentCell.toString());
                currentCell.setLength(0);

                rows.add(currentRow);
                currentRow = new ArrayList<>();

            } else {

                currentCell.append(c);
            }
        }

        // Lấy dữ liệu cuối cùng
        if (currentCell.length() > 0
                || !currentRow.isEmpty()) {

            currentRow.add(currentCell.toString());
            rows.add(currentRow);
        }

        return rows;
    }

    private int dpToPx(int dp) {

        return (int) (dp * getResources()
                .getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
