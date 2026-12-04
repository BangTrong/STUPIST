package com.studypulse.app.presentation.online;


import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.studypulse.app.R;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * TH-04: lists decks whose visibility is "public" from the team's shared AppDatabase.
 * Read-only. Online (server) decks come later.
 */
public class PublicDecksFragment extends Fragment {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    private static class Row {
        final String name;
        final int cards;

        Row(String name, int cards) {
            this.name = name;
            this.cards = cards;
        }
    }

    public PublicDecksFragment() {
        super(R.layout.fragment_public_decks);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.btn_decks_back).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        RecyclerView rv = view.findViewById(R.id.rv_public_decks);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        TextView empty = view.findViewById(R.id.tv_public_empty);

        ((TextView) view.findViewById(R.id.tv_decks_note)).setText("Local sample catalog (demo)");
        executor.execute(() -> {
            List<Row> rows = new ArrayList<>();
            try {
                org.json.JSONArray data = new com.studypulse.app.data.remote.BackendRepository().getPublicDecks();
                for (int i = 0; i < data.length(); i++) {
                    org.json.JSONObject item = data.getJSONObject(i);
                    rows.add(new Row(item.getString("name") + " - " + item.getString("ownerName"), item.getInt("cardCount")));
                }
            } catch (Exception e) {
                android.util.Log.e("StudyPulseAPI", "Public decks request failed", e);
                main.post(() -> {
                    if (getView() == view) empty.setText("API error: " + e.getClass().getSimpleName() + ": " + e.getMessage());
                });
                return;
            }
            main.post(() -> {
                if (getView() != view) return;
                if (rows.isEmpty()) {
                    empty.setText(R.string.th04_decks_empty);
                } else {
                    empty.setVisibility(View.GONE);
                    rv.setAdapter(new RowAdapter(rows));
                }
            });
        });
    }

    @Override
    public void onDestroyView() {
        main.removeCallbacksAndMessages(null);
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }

    private static class RowAdapter extends RecyclerView.Adapter<RowAdapter.Holder> {
        private final List<Row> rows;

        RowAdapter(List<Row> rows) {
            this.rows = rows;
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_public_deck, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            Row r = rows.get(position);
            h.name.setText(r.name);
            h.info.setText(h.itemView.getContext().getString(R.string.th04_cards_count, r.cards));
        }

        @Override
        public int getItemCount() {
            return rows.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final TextView name;
            final TextView info;

            Holder(@NonNull View v) {
                super(v);
                name = v.findViewById(R.id.tv_pd_name);
                info = v.findViewById(R.id.tv_pd_info);
            }
        }
    }
}