package com.studypulse.app.presentation.review;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.studypulse.app.R;

public class LearnFragment extends Fragment {

    private View layoutFrontView;
    private View layoutBackView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_learn, container, false);

        layoutFrontView = view.findViewById(R.id.layoutFrontView);
        layoutBackView = view.findViewById(R.id.layoutBackView);

        View btnShowAnswer = view.findViewById(R.id.btnShowAnswer);
        btnShowAnswer.setOnClickListener(v -> showBackView());

        View.OnClickListener ratingClickListener = v -> showFrontView();
        view.findViewById(R.id.btnAgain).setOnClickListener(ratingClickListener);
        view.findViewById(R.id.btnHard).setOnClickListener(ratingClickListener);
        view.findViewById(R.id.btnGood).setOnClickListener(ratingClickListener);
        view.findViewById(R.id.btnEasy).setOnClickListener(ratingClickListener);

        return view;
    }

    private void showBackView() {
        if (layoutFrontView != null && layoutBackView != null) {
            layoutFrontView.setVisibility(View.GONE);
            layoutBackView.setVisibility(View.VISIBLE);
        }
    }

    private void showFrontView() {
        if (layoutFrontView != null && layoutBackView != null) {
            layoutBackView.setVisibility(View.GONE);
            layoutFrontView.setVisibility(View.VISIBLE);
        }
    }
}
