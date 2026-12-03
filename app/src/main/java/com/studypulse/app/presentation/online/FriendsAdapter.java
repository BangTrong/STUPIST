package com.studypulse.app.presentation.online;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.studypulse.app.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FriendsAdapter extends RecyclerView.Adapter<FriendsAdapter.Holder> {

    private final List<FriendItem> all;
    private final List<FriendItem> shown = new ArrayList<>();

    public FriendsAdapter(List<FriendItem> items) {
        this.all = new ArrayList<>(items);
        this.shown.addAll(items);
    }

    /** Filters by name (case-insensitive). Returns number of rows shown. */
    public int filter(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        shown.clear();
        for (FriendItem f : all) {
            if (q.isEmpty() || f.name.toLowerCase(Locale.ROOT).contains(q)) shown.add(f);
        }
        notifyDataSetChanged();
        return shown.size();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_friend, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        FriendItem f = shown.get(position);
        h.name.setText(f.name);
        h.info.setText(h.itemView.getContext().getString(R.string.th04_friend_info, f.level, f.points));
    }

    @Override
    public int getItemCount() {
        return shown.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView info;

        Holder(@NonNull View v) {
            super(v);
            name = v.findViewById(R.id.tv_friend_name);
            info = v.findViewById(R.id.tv_friend_info);
        }
    }
}