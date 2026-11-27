package com.studypulse.app.presentation.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;

public class editProfile extends Fragment {

    private EditText etDisplayName;
    private EditText etBio;

    public editProfile() {
        super(R.layout.edit_profiel_fragment);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etDisplayName = view.findViewById(R.id.etDisplayName);
        etBio = view.findViewById(R.id.etBio);
        Button btnSaveChanges = view.findViewById(R.id.btnSaveChanges);
        View btnBack = view.findViewById(R.id.button_back);

        if (etDisplayName != null) {
            etDisplayName.setText(streakManager.getUserName(requireContext()));
        }

        if (etBio != null) {
            etBio.setText(streakManager.getUserBio(requireContext()));
        }

        if (btnSaveChanges != null) {
            btnSaveChanges.setOnClickListener(v -> {
                String newName = etDisplayName.getText().toString().trim();
                String newBio = etBio != null ? etBio.getText().toString().trim() : "";
                if (!newName.isEmpty()) {
                    streakManager.setUserName(requireContext(), newName);
                    streakManager.setUserBio(requireContext(), newBio);
                    Toast.makeText(requireContext(), "Đã lưu thay đổi!", Toast.LENGTH_SHORT).show();
                    getParentFragmentManager().popBackStack();
                } else {
                    etDisplayName.setError("Tên không được để trống");
                }
            });
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());
        }
    }
}
