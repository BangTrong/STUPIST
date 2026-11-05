
package com.studypulse.app.presentation.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;

public class HomeFragment extends Fragment {

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        // Nút Create Deck trên Home
        View createDeck = view.findViewById(R.id.create_deck);

        createDeck.setOnClickListener(v -> {
            showCreateDeckDialog();
        });
    }

    // Hiển thị giao diện Create Deck của M.Tài
    private void showCreateDeckDialog() {

        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_create_deck, null);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        // Nút Cancel
        View btnCancel = dialogView.findViewById(R.id.btnCancel);

        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();
        });

        // Nút Create - chỉ kiểm tra UI
        View btnCreate = dialogView.findViewById(R.id.btnCreate);

        btnCreate.setOnClickListener(v -> {
            Toast.makeText(
                    requireContext(),
                    "MT-01: Chưa tích hợp lưu Deck",
                    Toast.LENGTH_SHORT
            ).show();
        });

        dialog.show();
    }
}
