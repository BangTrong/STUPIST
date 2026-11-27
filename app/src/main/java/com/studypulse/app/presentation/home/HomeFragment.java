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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.studypulse.app.data.local.AppDatabase;
import com.studypulse.app.data.local.entity.Deck;
import com.studypulse.app.R;
import com.studypulse.app.presentation.deck.AddCardActivity;
import com.studypulse.app.presentation.deck.ManageCardsActivity;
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

        // Khoi tao Room Database
        database = AppDatabase.getInstance(requireContext());

        // Anh xa RecyclerView va thong bao rong
        deckRecyclerView = view.findViewById(R.id.deck_list);
        emptyDecks = view.findViewById(R.id.empty_decks);

        // Khoi tao Adapter
        deckAdapter = new DeckAdapter(deckList, new DeckAdapter.OnDeckClickListener() {

            // Bam binh thuong: mo giao dien Card
            @Override
            public void onDeckClick(Deck deck) {
                Intent intent = new Intent(
                        requireContext(),
                        ManageCardsActivity.class
                );

                intent.putExtra("deck_id", deck.getId());
                intent.putExtra("deck_name", deck.getName());

                startActivity(intent);
            }

            // Nhan giu: mo popup menu
            @Override
            public void onDeckLongClick(Deck deck) {
                showDeckMenu(deck);
            }
        });

        deckRecyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );
        deckRecyclerView.setAdapter(deckAdapter);

        // Nut Create Deck tren Home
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

        // Tai danh sach Deck
        loadDecks();
    }

    // Lay UID tai khoan Firebase hien tai
    private String getCurrentUserId() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            return null;
        }

        return user.getUid();
    }

    // Tai danh sach Deck theo UID
    private void loadDecks() {

        String userId = getCurrentUserId();

        if (userId == null) {
            deckAdapter.updateData(new ArrayList<>());

            emptyDecks.setVisibility(View.VISIBLE);
            deckRecyclerView.setVisibility(View.GONE);

            return;
        }

        executor.execute(() -> {

            List<Deck> decks =
                    database.deckDao().getAllDecksByUserId(userId);

            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {

                    if (!isAdded() || getView() == null) {
                        return;
                    }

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

    // Hien thi menu cua Deck duoc chon
    private void showDeckMenu(Deck deck) {

        View menuView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_deck_menu, null);

        TextView txtMenuDeckName =
                menuView.findViewById(R.id.txtMenuDeckName);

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

        // Nut Add Card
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

        // Nut Manage Cards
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

        // Nut Edit Deck
        btnEditDeck.setOnClickListener(v -> {
            showEditDeckDialog(deck, menuDialog);
        });

        // Nut Delete Deck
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

    // Hien thi giao dien Edit Deck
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

        // Dien thong tin hien tai cua Deck
        edtDeckName.setText(deck.getName());

        if ("Public".equals(deck.getVisibility())) {
            rgVisibility.check(R.id.rbPublic);
        } else {
            rgVisibility.check(R.id.rbPrivate);
        }

        // Nut Cancel
        btnCancel.setOnClickListener(v -> {
            editDialog.dismiss();
        });

        // Nut Save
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

    // Hien thi giao dien Create Deck
    private void showCreateDeckDialog() {

        // Kiem tra tai khoan Firebase
        String userId = getCurrentUserId();

        if (userId == null) {
            Toast.makeText(
                    requireContext(),
                    "Please login first!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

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

        // Nut Cancel
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        // Nut Create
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

            // Tao Deck kem UID cua tai khoan
            Deck deck = new Deck(name, visibility, userId);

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
