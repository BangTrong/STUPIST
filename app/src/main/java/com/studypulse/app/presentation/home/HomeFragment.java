
package com.studypulse.app.presentation.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.studypulse.app.AppDatabase;
import com.studypulse.app.Deck;
import com.studypulse.app.R;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeFragment extends Fragment {

    private AppDatabase database;
    private DeckAdapter deckAdapter;
    private List<Deck> deckList = new ArrayList<>();
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    private RecyclerView deckRecyclerView;
    private View emptyDecks;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        // Khởi tạo Room Database
        database = Room.databaseBuilder(
                requireContext().getApplicationContext(),
                AppDatabase.class,
                "studypulse_database"
        ).build();

        // Ánh xạ RecyclerView và thông báo rỗng
        deckRecyclerView = view.findViewById(R.id.deck_list);
        emptyDecks = view.findViewById(R.id.empty_decks);

        // Khởi tạo Adapter
        deckAdapter = new DeckAdapter(deckList, deck -> {
            showDeckMenu(deck);
        });

        deckRecyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );
        deckRecyclerView.setAdapter(deckAdapter);

        // Nút Create Deck trên Home
        View createDeck = view.findViewById(R.id.create_deck);

        createDeck.setOnClickListener(v -> {
            showCreateDeckDialog();
        });

        // Tải danh sách Deck
        loadDecks();
    }

    // Lấy danh sách Deck từ Room
    private void loadDecks() {

        executor.execute(() -> {

            List<Deck> decks = database.deckDao().getAllDecks();

            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {

                    deckAdapter.updateData(decks);

                    if (decks.isEmpty()) {
                        emptyDecks.setVisibility(View.VISIBLE);
                        deckRecyclerView.setVisibility(View.GONE);
                    } else {
                        emptyDecks.setVisibility(View.GONE);
                        deckRecyclerView.setVisibility(View.VISIBLE);
                    }
                });
            }
        });
    }

    // Hiển thị menu của Deck được chọn
    private void showDeckMenu(Deck deck) {

        View menuView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_deck_menu, null);

        TextView txtMenuDeckName =
                menuView.findViewById(R.id.txtMenuDeckName);

        View btnEditDeck =
                menuView.findViewById(R.id.btnMenuEditDeck);

        View btnDeleteDeck =
                menuView.findViewById(R.id.btnMenuDeleteDeck);

        txtMenuDeckName.setText(deck.getName());

        AlertDialog menuDialog = new AlertDialog.Builder(requireContext())
                .setView(menuView)
                .create();

        // Nút Edit Deck
        btnEditDeck.setOnClickListener(v -> {
            showEditDeckDialog(deck, menuDialog);
        });

        // Nút Delete Deck
        btnDeleteDeck.setOnClickListener(v -> {

            // Xóa Deck khỏi Room
            executor.execute(() -> {

                database.deckDao().delete(deck);

                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> {

                        // Đóng menu
                        menuDialog.dismiss();

                        // Tải lại danh sách Deck
                        loadDecks();

                        Toast.makeText(
                                requireContext(),
                                "Deck deleted successfully!",
                                Toast.LENGTH_SHORT
                        ).show();
                    });
                }
            });
        });

        menuDialog.show();
    }

    // Hiển thị giao diện Edit Deck
    private void showEditDeckDialog(Deck deck, AlertDialog menuDialog) {

        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_edit_deck, null);

        AlertDialog editDialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        EditText edtDeckName =
                dialogView.findViewById(R.id.edtDeckName);

        RadioGroup rgVisibility =
                dialogView.findViewById(R.id.rgVisibility);

        View btnCancel =
                dialogView.findViewById(R.id.btnCancel);

        View btnSave =
                dialogView.findViewById(R.id.btnSave);

        // Điền thông tin hiện tại của Deck
        edtDeckName.setText(deck.getName());

        if ("Public".equals(deck.getVisibility())) {
            rgVisibility.check(R.id.rbPublic);
        } else {
            rgVisibility.check(R.id.rbPrivate);
        }

        // Nút Cancel
        btnCancel.setOnClickListener(v -> {
            editDialog.dismiss();
        });

        // Nút Save
        btnSave.setOnClickListener(v -> {

            String name = edtDeckName.getText().toString().trim();

            // Kiểm tra tên Deck
            if (name.isEmpty()) {
                edtDeckName.setError("Please enter deck name");
                return;
            }

            // Lấy Visibility mới
            String visibility;

            if (rgVisibility.getCheckedRadioButtonId() == R.id.rbPublic) {
                visibility = "Public";
            } else {
                visibility = "Private";
            }

            // Cập nhật Deck đang chọn
            deck.setName(name);
            deck.setVisibility(visibility);

            // Lưu thay đổi vào Room
            executor.execute(() -> {

                database.deckDao().update(deck);

                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> {

                        loadDecks();

                        editDialog.dismiss();
                        menuDialog.dismiss();

                        Toast.makeText(
                                requireContext(),
                                "Deck updated successfully!",
                                Toast.LENGTH_SHORT
                        ).show();
                    });
                }
            });
        });

        editDialog.show();
    }

    // Hiển thị giao diện Create Deck
    private void showCreateDeckDialog() {

        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_create_deck, null);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        EditText edtDeckName =
                dialogView.findViewById(R.id.edtDeckName);

        RadioGroup rgVisibility =
                dialogView.findViewById(R.id.rgVisibility);

        View btnCancel =
                dialogView.findViewById(R.id.btnCancel);

        View btnCreate =
                dialogView.findViewById(R.id.btnCreate);

        // Nút Cancel
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        // Nút Create
        btnCreate.setOnClickListener(v -> {

            String name = edtDeckName.getText().toString().trim();

            // Kiểm tra tên Deck
            if (name.isEmpty()) {
                edtDeckName.setError("Please enter deck name");
                return;
            }

            // Lấy Visibility
            String visibility;

            if (rgVisibility.getCheckedRadioButtonId() == R.id.rbPublic) {
                visibility = "Public";
            } else {
                visibility = "Private";
            }

            // Tạo Deck mới
            Deck deck = new Deck(name, visibility);

            // Lưu Deck vào Room
            executor.execute(() -> {

                database.deckDao().insert(deck);

                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> {

                        loadDecks();
                        dialog.dismiss();

                        Toast.makeText(
                                requireContext(),
                                "Deck created successfully!",
                                Toast.LENGTH_SHORT
                        ).show();
                    });
                }
            });
        });

        dialog.show();
    }
}
