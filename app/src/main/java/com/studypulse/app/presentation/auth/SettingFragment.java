package com.studypulse.app.presentation.auth;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;

public class SettingFragment extends Fragment {

    private static final String PREF_SETTINGS = "AppSettingPrefs";
    private static final String KEY_MAX_CARDS = "max_cards_per_deck";
    private static final String KEY_THEME = "app_theme_mode";

    private TextView tvNewCardsLimit;
    private TextView tvThemeSelected;
    private SharedPreferences prefs;

    public SettingFragment() {
        super(R.layout.setting_fragment);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefs = requireContext().getSharedPreferences(PREF_SETTINGS, Context.MODE_PRIVATE);

        View btnBack = view.findViewById(R.id.button_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());
        }

        tvNewCardsLimit = view.findViewById(R.id.tvNewCardsLimit);
        tvThemeSelected = view.findViewById(R.id.tvThemeSelected);

        View itemNewCards = view.findViewById(R.id.itemNewCards);
        View itemTheme = view.findViewById(R.id.itemTheme);

        loadSettings();

        if (itemNewCards != null) {
            itemNewCards.setOnClickListener(v -> showMaxCardsDialog());
        }

        if (itemTheme != null) {
            itemTheme.setOnClickListener(v -> showThemeSelectionDialog());
        }
    }

    private void loadSettings() {
        int maxCards = prefs.getInt(KEY_MAX_CARDS, 20);
        if (tvNewCardsLimit != null) {
            tvNewCardsLimit.setText(String.valueOf(maxCards));
        }

        int themeMode = prefs.getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_NO);
        updateThemeText(themeMode);
    }

    private void showMaxCardsDialog() {
        int currentLimit = prefs.getInt(KEY_MAX_CARDS, 20);

        final EditText input = new EditText(requireContext());
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(currentLimit));
        input.setSelection(input.getText().length());

        new AlertDialog.Builder(requireContext())
                .setTitle("Số lượng card tối đa / ngày")
                .setMessage("Nhập số lượng thẻ học mới tối đa mỗi ngày trong 1 deck:")
                .setView(input)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String valueStr = input.getText().toString().trim();
                    if (!valueStr.isEmpty()) {
                        try {
                            int newLimit = Integer.parseInt(valueStr);
                            if (newLimit <= 0) {
                                Toast.makeText(getContext(), "Số lượng phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            prefs.edit().putInt(KEY_MAX_CARDS, newLimit).apply();
                            if (tvNewCardsLimit != null) {
                                tvNewCardsLimit.setText(String.valueOf(newLimit));
                            }
                            Toast.makeText(getContext(), "Đã cập nhật số lượng card: " + newLimit, Toast.LENGTH_SHORT).show();
                        } catch (NumberFormatException e) {
                            Toast.makeText(getContext(), "Số lượng không hợp lệ", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showThemeSelectionDialog() {
        String[] themes = {"Giao diện sáng (Light)", "Giao diện tối (Dark)", "Theo hệ thống (System)"};
        int currentMode = prefs.getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_NO);

        int selectedIndex = 0;
        if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
            selectedIndex = 1;
        } else if (currentMode == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM) {
            selectedIndex = 2;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Chọn chủ đề (Theme)")
                .setSingleChoiceItems(themes, selectedIndex, (dialog, which) -> {
                    int chosenMode;
                    if (which == 1) {
                        chosenMode = AppCompatDelegate.MODE_NIGHT_YES;
                    } else if (which == 2) {
                        chosenMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
                    } else {
                        chosenMode = AppCompatDelegate.MODE_NIGHT_NO;
                    }

                    prefs.edit().putInt(KEY_THEME, chosenMode).apply();
                    AppCompatDelegate.setDefaultNightMode(chosenMode);
                    updateThemeText(chosenMode);
                    dialog.dismiss();
                })
                .setNegativeButton("Đóng", null)
                .show();
    }

    private void updateThemeText(int themeMode) {
        if (tvThemeSelected == null) return;

        if (themeMode == AppCompatDelegate.MODE_NIGHT_YES) {
            tvThemeSelected.setText("Giao diện tối (Dark)");
        } else if (themeMode == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM) {
            tvThemeSelected.setText("Theo hệ thống (System)");
        } else {
            tvThemeSelected.setText("Giao diện sáng (Light)");
        }
    }
}
