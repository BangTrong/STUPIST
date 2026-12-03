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
 * TH-04: Friends screen. Search box filters a SAMPLE friend list
 * (no server yet - online data comes with TH-05).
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

        List<FriendItem> sample = new ArrayList<>();
        sample.add(new FriendItem("Alex", 12, 2480));
        sample.add(new FriendItem("Minh", 11, 2310));
        sample.add(new FriendItem("Linh", 10, 2105));
        sample.add(new FriendItem("Sam", 9, 1960));
        sample.add(new FriendItem("Hana", 8, 1840));
        sample.add(new FriendItem("Bao", 7, 1722));
        sample.add(new FriendItem("Kai", 6, 1650));
        sample.add(new FriendItem("Mai", 5, 1590));

        FriendsAdapter adapter = new FriendsAdapter(sample);
        RecyclerView rv = view.findViewById(R.id.rv_friends);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        TextView tvEmpty = view.findViewById(R.id.tv_friends_empty);
        tvEmpty.setText(R.string.th04_friends_no_result);
        tvEmpty.setVisibility(View.GONE);

        EditText search = findFirstEditText(view);
        if (search != null) {
            search.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int a, int b, int c) {
                }

                @Override
                public void onTextChanged(CharSequence s, int a, int b, int c) {
                    int n = adapter.filter(s.toString());
                    tvEmpty.setVisibility(n == 0 ? View.VISIBLE : View.GONE);
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        }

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