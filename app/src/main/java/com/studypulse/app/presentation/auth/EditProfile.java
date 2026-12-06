package com.studypulse.app.presentation.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;

public class EditProfile extends Fragment {

    private EditText etDisplayName;
    private EditText etUsername;
    private EditText etBio;
    private ImageView ivAvatar;

    private final ActivityResultLauncher<String> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null && getContext() != null) {
                    try {
                        requireContext().getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception ignored) {
                    }
                    StreakManager.setUserAvatar(requireContext(), uri.toString());
                    if (ivAvatar != null) {
                        StreakManager.loadUserAvatar(requireContext(), ivAvatar);
                    }
                }
            }
    );

    public EditProfile() {
        super(R.layout.edit_profiel_fragment);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etDisplayName = view.findViewById(R.id.etDisplayName);
        etUsername = view.findViewById(R.id.etUsername);
        etBio = view.findViewById(R.id.etBio);
        ivAvatar = view.findViewById(R.id.ivAvatar);
        View tvChangePhoto = view.findViewById(R.id.tvChangePhoto);
        Button btnSaveChanges = view.findViewById(R.id.btnSaveChanges);
        View btnBack = view.findViewById(R.id.button_back);

        String currentName = StreakManager.getUserName(requireContext());

        if (etDisplayName != null) {
            etDisplayName.setText(currentName);
        }

        if (etBio != null) {
            etBio.setText(StreakManager.getUserBio(requireContext()));
        }

        if (ivAvatar != null) {
            StreakManager.loadUserAvatar(requireContext(), ivAvatar);
            ivAvatar.setOnClickListener(v -> showChangePhotoOptions());
        }

        if (tvChangePhoto != null) {
            tvChangePhoto.setOnClickListener(v -> showChangePhotoOptions());
        }

        if (etUsername != null) {
            etUsername.setFocusable(false);
            etUsername.setClickable(false);
            etUsername.setCursorVisible(false);
            etUsername.setFocusableInTouchMode(false);
            etUsername.setEnabled(false);

            String handle = "@" + (currentName != null && !currentName.trim().isEmpty()
                    ? currentName.trim().replaceAll("\\s+", "_")
                    : "user");
            etUsername.setText(handle);
        }

        if (etDisplayName != null && etUsername != null) {
            etDisplayName.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String name = s.toString().trim();
                    String handle = "@" + (name.isEmpty() ? "user" : name.replaceAll("\\s+", "_"));
                    etUsername.setText(handle);
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        }

        if (btnSaveChanges != null) {
            btnSaveChanges.setOnClickListener(v -> {
                String newName = etDisplayName != null ? etDisplayName.getText().toString().trim() : "";
                String newBio = etBio != null ? etBio.getText().toString().trim() : "";
                if (!newName.isEmpty()) {
                    StreakManager.setUserName(requireContext(), newName);
                    StreakManager.setUserBio(requireContext(), newBio);

                    if (getActivity() instanceof com.studypulse.app.MainActivity) {
                        ((com.studypulse.app.MainActivity) getActivity()).refreshHeader();
                    }
                    Toast.makeText(requireContext(), "Đã lưu thay đổi!", Toast.LENGTH_SHORT).show();
                    getParentFragmentManager().popBackStack();
                } else if (etDisplayName != null) {
                    etDisplayName.setError("Tên không được để trống");
                }
            });
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());
        }
    }

    private void showChangePhotoOptions() {
        String[] options = {"Chọn từ thư viện ảnh", "Chọn avatar có sẵn (Preset)", "Hủy"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Thay đổi ảnh đại diện")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        pickImageLauncher.launch("image/*");
                    } else if (which == 1) {
                        showPresetAvatarsDialog();
                    }
                })
                .show();
    }

    private void showPresetAvatarsDialog() {
        String[] presets = {"Avatar 1", "Avatar 2", "Avatar 3", "Avatar 4", "Avatar 5"};
        String[] avatarKeys = {"avt1", "avt2", "avt3", "avt4", "avt5"};

        new AlertDialog.Builder(requireContext())
                .setTitle("Chọn Avatar có sẵn")
                .setItems(presets, (dialog, which) -> {
                    StreakManager.setUserAvatar(requireContext(), avatarKeys[which]);
                    if (ivAvatar != null) {
                        StreakManager.loadUserAvatar(requireContext(), ivAvatar);
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}