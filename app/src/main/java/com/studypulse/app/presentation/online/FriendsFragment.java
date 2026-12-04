package com.studypulse.app.presentation.online;


import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.studypulse.app.R;

import java.util.ArrayList;
import java.util.List;

/**
 * TH-04: Search the server player directory (demo accounts).
 */
public class FriendsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_friends, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rv = view.findViewById(R.id.rv_friends);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        TextView status = view.findViewById(R.id.tv_friends_empty);
        EditText search = view.findViewById(R.id.et_friend_search);
        android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        Runnable load = () -> {
            if (getView() != view) return;
            String query = search.getText().toString().trim();
            status.setText("Loading server players (demo)...");
            status.setVisibility(View.VISIBLE);
            new Thread(() -> {
                List<FriendItem> rows = new ArrayList<>();
                String error = null;
                try {
                    org.json.JSONArray data = new com.studypulse.app.data.remote.BackendRepository().searchPlayers(query);
                    for (int i = 0; i < data.length(); i++) {
                        org.json.JSONObject item = data.getJSONObject(i);
                        rows.add(new FriendItem(item.getString("name"), item.getInt("level"), item.getInt("rp")));
                    }
                } catch (Exception e) {
                    android.util.Log.e("StudyPulseAPI", "Players request failed", e);
                    error = "API error: " + e.getClass().getSimpleName() + ": " + e.getMessage();
                }
                final String message = error;
                main.post(() -> {
                    if (getView() != view || !query.equals(search.getText().toString().trim())) return;
                    rv.setAdapter(new FriendsAdapter(rows));
                    status.setText(message != null ? message : rows.isEmpty() ? "No players found" : "Server players (demo, not confirmed friends)");
                    status.setVisibility(View.VISIBLE);
                });
            }).start();
        };
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                main.removeCallbacks(load);
                main.postDelayed(load, 400);
            }
            public void afterTextChanged(Editable s) {}
        });
        load.run();

        view.findViewById(R.id.btn_friends_back).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());
    }

    /** Finds the search box without needing its id. */
    private static EditText findFirstEditText(View root) {
        if (root instanceof EditText) return (EditText) root;
        if (root instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                EditText e = findFirstEditText(g.getChildAt(i));
                if (e != null) return e;
            }
        }
        return null;
    }
}