package com.studypulse.app.presentation.online;

import android.os.Bundle;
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

/**
 * TH-01: Friends screen UI (search box + list). The list is empty until TH-04 adds an adapter.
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

        RecyclerView rvFriends = view.findViewById(R.id.rv_friends);
        rvFriends.setLayoutManager(new LinearLayoutManager(requireContext()));

        TextView tvEmpty = view.findViewById(R.id.tv_friends_empty);
        tvEmpty.setVisibility(View.VISIBLE); // no data yet

        view.findViewById(R.id.btn_friends_back).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());
    }
}
