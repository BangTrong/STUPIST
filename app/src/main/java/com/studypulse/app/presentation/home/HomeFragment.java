
package com.studypulse.app.presentation.home;

import android.content.Intent;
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

import com.studypulse.app.data.local.AppDatabase;
import com.studypulse.app.data.local.entity.Deck;
import com.studypulse.app.R;
import com.studypulse.app.presentation.deck.AddCardActivity;
import com.studypulse.app.presentation.deck.ManageCardsActivity;
import com.studypulse.app.presentation.review.LearnFragment;
import com.studypulse.app.presentation.deck.ShareDeckActivity;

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
        database = AppDatabase.getInstance(requireContext());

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

        // Import Deck
        View importDeck = view.findViewById(R.id.import_deck);

        importDeck.setOnClickListener(v -> {

            Intent intent = new Intent(
                    requireContext(),
                    ShareDeckActivity.class
            );

            intent.putExtra("open_import", true);

            startActivity(intent);
        });

        // Share Deck
        View shareDeck = view.findViewById(R.id.share_deck);

        shareDeck.setOnClickListener(v -> {

            Intent intent = new Intent(
                    requireContext(),
                    ShareDeckActivity.class
            );

            startActivity(intent);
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

        View btnReviewDeck =
                menuView.findViewById(R.id.btnMenuReviewDeck);

        View btnAddCard =
                menuView.findViewById(R.id.btnMenuAddCard);

        View btnManageCards =
                menuView.findViewById(R.id.btnMenuManageCards);

        View btnEditDeck =
                menuView.findViewById(R.id.btnMenuEditDeck);

        View btnDeleteDeck =
                menuView.findViewById(R.id.btnMenuDeleteDeck);

        txtMenuDeckName.setText(deck.getName());

        AlertDialog menuDialog = new AlertDialog.Builder(requireContext())
                .setView(menuView)
                .create();

        // Nút Ôn tập bộ từ vựng (từ Thành Tài)
        if (btnReviewDeck != null) {
            btnReviewDeck.setOnClickListener(v -> {
                menuDialog.dismiss();
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, LearnFragment.newInstance(deck.getId()))
                        .addToBackStack(null)
                        .commit();
            });
        }

        // Nút Add Card
        btnAddCard.setOnClickListener(v -> {

            Intent intent = new Intent(
                    requireContext(),
                    AddCardActivity.class
            );

            intent.putExtra("deck_id", deck.getId());
            intent.putExtra("deck_name", deck.getName());

            startActivity(intent);

            menuDialog.dismiss();
        });

        // Nút Manage Cards
        btnManageCards.setOnClickListener(v -> {

            Intent intent = new Intent(
                    requireContext(),
                    ManageCardsActivity.class
            );

            intent.putExtra("deck_id", deck.getId());
            intent.putExtra("deck_name", deck.getName());

            startActivity(intent);

            menuDialog.dismiss();
        });

        // Nút Edit Deck
        btnEditDeck.setOnClickListener(v -> {
            showEditDeckDialog(deck, menuDialog);
        });

        // Nút Delete Deck
        btnDeleteDeck.setOnClickListener(v -> {

            executor.execute(() -> {

                database.cardDao().deleteCardsByDeckId(deck.getId());
                database.deckDao().delete(deck);

                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> {

                        menuDialog.dismiss();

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

            if (name.isEmpty()) {
                edtDeckName.setError("Please enter deck name");
                return;
            }

            String visibility;

            if (rgVisibility.getCheckedRadioButtonId() == R.id.rbPublic) {
                visibility = "Public";
            } else {
                visibility = "Private";
            }

            deck.setName(name);
            deck.setVisibility(visibility);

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

            if (name.isEmpty()) {
                edtDeckName.setError("Please enter deck name");
                return;
            }

            String visibility;

            if (rgVisibility.getCheckedRadioButtonId() == R.id.rbPublic) {
                visibility = "Public";
            } else {
                visibility = "Private";
            }

            Deck deck = new Deck(name, visibility);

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
