package com.studypulse.app.presentation.review;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;
import com.studypulse.app.data.local.AppDatabase;
import com.studypulse.app.data.local.entity.CardEntity;
import com.studypulse.app.data.local.entity.DeckEntity;
import com.studypulse.app.data.local.entity.ReviewLogEntity;
import com.studypulse.app.data.repository.CardRepository;
import com.studypulse.app.data.repository.CardRepositoryImpl;
import com.studypulse.app.domain.spacedrepetition.SM2Algorithm;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.Executors;

public class LearnFragment extends Fragment {

    private static final int MAX_NEW_CARDS_PER_DAY = 20;

    private CardRepository cardRepository;
    private final List<DeckEntity> availableDecks = new ArrayList<>();
    private final List<CardEntity> sessionCards = new ArrayList<>();

    private int selectedDeckId = 1;
    private String selectedDeckName = "English Vocabulary";
    private int currentCardIndex = 0;

    // Session stats (TT-06)
    private int totalReviewedInSession = 0;
    private int againCount = 0;
    private int hardCount = 0;
    private int goodCount = 0;
    private int easyCount = 0;

    // Views
    private TextView tvTitle;
    private TextView tvCounter;
    private ProgressBar progressBar;

    private View layoutFrontView;
    private View layoutBackView;
    private View layoutSummaryView;

    private TextView tvFrontWord;
    private TextView tvWord;
    private TextView tvMeaningContent;
    private TextView tvExampleContent;

    // Summary Views
    private TextView tvSummaryTitle;
    private TextView tvSummarySubtitle;
    private TextView tvTotalReviewed;
    private TextView tvAgainSummary;
    private TextView tvHardSummary;
    private TextView tvGoodSummary;
    private TextView tvEasySummary;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_learn, container, false);

        initRepository();
        initViews(view);
        setupListeners(view);

        loadDecksAndStartSession();

        return view;
    }

    private void initRepository() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        cardRepository = new CardRepositoryImpl(db.cardDao(), db.reviewLogDao(), db.deckDao());
    }

    private void initViews(View view) {
        tvTitle = view.findViewById(R.id.tvTitle);
        tvCounter = view.findViewById(R.id.tvCounter);
        progressBar = view.findViewById(R.id.progressBar);

        layoutFrontView = view.findViewById(R.id.layoutFrontView);
        layoutBackView = view.findViewById(R.id.layoutBackView);
        layoutSummaryView = view.findViewById(R.id.layoutSummaryView);

        tvFrontWord = view.findViewById(R.id.tvFrontWord);
        tvWord = view.findViewById(R.id.tvWord);
        tvMeaningContent = view.findViewById(R.id.tvMeaningContent);
        tvExampleContent = view.findViewById(R.id.tvExampleContent);

        tvSummaryTitle = view.findViewById(R.id.tvSummaryTitle);
        tvSummarySubtitle = view.findViewById(R.id.tvSummarySubtitle);
        tvTotalReviewed = view.findViewById(R.id.tvTotalReviewed);
        tvAgainSummary = view.findViewById(R.id.tvAgainSummary);
        tvHardSummary = view.findViewById(R.id.tvHardSummary);
        tvGoodSummary = view.findViewById(R.id.tvGoodSummary);
        tvEasySummary = view.findViewById(R.id.tvEasySummary);
    }

    private void setupListeners(View view) {
        view.findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                getParentFragmentManager().popBackStack();
            }
        });

        // Click title to select Deck
        tvTitle.setOnClickListener(v -> showDeckSelectionDialog());

        // Clicking front card OR "Show Answer" button shows back view
        View.OnClickListener showAnswerListener = v -> showBackView();
        view.findViewById(R.id.btnShowAnswer).setOnClickListener(showAnswerListener);
        view.findViewById(R.id.cardFront).setOnClickListener(showAnswerListener);

        // Clicking back card flips back to front view
        view.findViewById(R.id.cardVocabulary).setOnClickListener(v -> showFrontView());

        // Rating buttons
        view.findViewById(R.id.btnAgain).setOnClickListener(v -> handleRating(SM2Algorithm.AGAIN));
        view.findViewById(R.id.btnHard).setOnClickListener(v -> handleRating(SM2Algorithm.HARD));
        view.findViewById(R.id.btnGood).setOnClickListener(v -> handleRating(SM2Algorithm.GOOD));
        view.findViewById(R.id.btnEasy).setOnClickListener(v -> handleRating(SM2Algorithm.EASY));

        view.findViewById(R.id.btnRestartSession).setOnClickListener(v -> loadReviewSession());
    }

    private void loadDecksAndStartSession() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<DeckEntity> decks = cardRepository.getAllDecks();
            mainHandler.post(() -> {
                availableDecks.clear();
                if (decks != null && !decks.isEmpty()) {
                    availableDecks.addAll(decks);
                    DeckEntity currentDeck = decks.get(0);
                    selectedDeckId = currentDeck.id;
                    selectedDeckName = currentDeck.name;
                    tvTitle.setText(selectedDeckName);
                }
                loadReviewSession();
            });
        });
    }

    private void showDeckSelectionDialog() {
        if (availableDecks.isEmpty()) return;

        String[] deckNames = new String[availableDecks.size()];
        for (int i = 0; i < availableDecks.size(); i++) {
            deckNames[i] = availableDecks.get(i).name;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Chọn bộ từ vựng (Deck)")
                .setItems(deckNames, (dialog, which) -> {
                    DeckEntity selectedDeck = availableDecks.get(which);
                    selectedDeckId = selectedDeck.id;
                    selectedDeckName = selectedDeck.name;
                    tvTitle.setText(selectedDeckName);
                    loadReviewSession();
                })
                .show();
    }

    private void loadReviewSession() {
        resetSessionStats();

        Executors.newSingleThreadExecutor().execute(() -> {
            long now = System.currentTimeMillis();
            List<CardEntity> cards = cardRepository.getCardsForReviewSession(
                    selectedDeckId, now, MAX_NEW_CARDS_PER_DAY);

            mainHandler.post(() -> {
                sessionCards.clear();
                if (cards != null && !cards.isEmpty()) {
                    sessionCards.addAll(cards);
                    currentCardIndex = 0;
                    displayCurrentCard();
                } else {
                    showEmptySummaryView();
                }
            });
        });
    }

    private void displayCurrentCard() {
        if (sessionCards.isEmpty() || currentCardIndex >= sessionCards.size()) {
            showCompletedSummaryView();
            return;
        }

        CardEntity card = sessionCards.get(currentCardIndex);

        tvFrontWord.setText(card.front);
        tvWord.setText(card.front);
        tvMeaningContent.setText(Objects.requireNonNullElse(card.meaning, ""));
        tvExampleContent.setText(Objects.requireNonNullElse(card.example, ""));

        int total = sessionCards.size();
        int currentNumber = currentCardIndex + 1;
        tvCounter.setText(String.format(Locale.US, "%d / %d", currentNumber, total));

        progressBar.setMax(total);
        progressBar.setProgress(currentNumber);

        showFrontView();
    }

    private void handleRating(int rating) {
        if (sessionCards.isEmpty() || currentCardIndex >= sessionCards.size()) return;

        CardEntity currentCard = sessionCards.get(currentCardIndex);
        long now = System.currentTimeMillis();

        // 1. Calculate next review using SM-2 (TT-03)
        CardEntity updatedCard = SM2Algorithm.calculateNextReview(currentCard, rating, now);

        // 2. Log review and update Room DB (TT-04)
        ReviewLogEntity log = new ReviewLogEntity(
                currentCard.id, currentCard.deckId, rating, currentCard.state, now);

        Executors.newSingleThreadExecutor().execute(() -> {
            cardRepository.updateCard(updatedCard);
            cardRepository.logReview(log);
        });

        // 3. Track session statistics
        totalReviewedInSession++;
        switch (rating) {
            case SM2Algorithm.AGAIN: againCount++; break;
            case SM2Algorithm.HARD: hardCount++; break;
            case SM2Algorithm.GOOD: goodCount++; break;
            case SM2Algorithm.EASY: easyCount++; break;
        }

        // 4. Advance to next card
        currentCardIndex++;
        displayCurrentCard();
    }

    private void showFrontView() {
        layoutSummaryView.setVisibility(View.GONE);
        layoutBackView.setVisibility(View.GONE);
        layoutFrontView.setVisibility(View.VISIBLE);
    }

    private void showBackView() {
        layoutSummaryView.setVisibility(View.GONE);
        layoutFrontView.setVisibility(View.GONE);
        layoutBackView.setVisibility(View.VISIBLE);
    }

    private void showCompletedSummaryView() {
        layoutFrontView.setVisibility(View.GONE);
        layoutBackView.setVisibility(View.GONE);
        layoutSummaryView.setVisibility(View.VISIBLE);

        tvSummaryTitle.setText("Phiên học hoàn tất!");
        tvSummarySubtitle.setText("Chúc mừng bạn đã hoàn thành phiên học bộ " + selectedDeckName + "!");
        tvTotalReviewed.setText("Tổng số thẻ đã học: " + totalReviewedInSession);

        tvAgainSummary.setText("Again (<1m): " + againCount + " thẻ");
        tvHardSummary.setText("Hard (<10m): " + hardCount + " thẻ");
        tvGoodSummary.setText("Good (1d): " + goodCount + " thẻ");
        tvEasySummary.setText("Easy (4d): " + easyCount + " thẻ");
    }

    private void showEmptySummaryView() {
        layoutFrontView.setVisibility(View.GONE);
        layoutBackView.setVisibility(View.GONE);
        layoutSummaryView.setVisibility(View.VISIBLE);

        tvSummaryTitle.setText("Không có thẻ cần ôn!");
        tvSummarySubtitle.setText("Bạn đã hoàn thành hết các thẻ cần ôn hôm nay hoặc Deck rỗng.");
        tvTotalReviewed.setText("Tổng số thẻ đã học: 0");

        tvAgainSummary.setText("Again (<1m): 0 thẻ");
        tvHardSummary.setText("Hard (<10m): 0 thẻ");
        tvGoodSummary.setText("Good (1d): 0 thẻ");
        tvEasySummary.setText("Easy (4d): 0 thẻ");
    }

    private void resetSessionStats() {
        totalReviewedInSession = 0;
        againCount = 0;
        hardCount = 0;
        goodCount = 0;
        easyCount = 0;
    }
}
