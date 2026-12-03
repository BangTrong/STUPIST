package com.studypulse.app.presentation.review;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.studypulse.app.R;
import com.studypulse.app.data.local.AppDatabase;
import com.studypulse.app.data.local.entity.Deck;
import com.studypulse.app.data.local.entity.ReviewLogEntity;
import com.studypulse.app.data.local.entity.ReviewStateEntity;
import com.studypulse.app.data.model.CardItem;
import com.studypulse.app.data.repository.CardRepository;
import com.studypulse.app.data.repository.CardRepositoryImpl;
import com.studypulse.app.domain.spacedrepetition.SM2Algorithm;
import com.studypulse.app.presentation.deck.AddCardActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.Executors;

public class LearnFragment extends Fragment {

    private static final int MAX_NEW_CARDS_PER_DAY = 20;

    public static LearnFragment newInstance(int deckId) {
        LearnFragment fragment = new LearnFragment();
        Bundle args = new Bundle();
        args.putInt("deck_id", deckId);
        fragment.setArguments(args);
        return fragment;
    }

    private CardRepository cardRepository;
    private final List<Deck> availableDecks = new ArrayList<>();

    // Queues for Phase 1 (Initial Pass) and Phase 2 (Re-learning Repeat Pass)
    private final List<CardItem> sessionCards = new ArrayList<>();
    private final List<CardItem> repeatCardsQueue = new ArrayList<>();

    private int selectedDeckId = 1;
    private String selectedDeckName = "English Vocabulary";
    private int currentCardIndex = 0;

    // Session stats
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

    private TextView tvAgainInterval;
    private TextView tvHardInterval;
    private TextView tvGoodInterval;
    private TextView tvEasyInterval;

    // Summary Views
    private TextView tvSummaryTitle;
    private TextView tvSummarySubtitle;
    private Button btnRestartSession;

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

    @Override
    public void onResume() {
        super.onResume();
        if (cardRepository != null) {
            loadReviewSession();
        }
    }

    private void initRepository() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        cardRepository = new CardRepositoryImpl(db.cardDao(), db.reviewLogDao(), db.deckDao(), db.reviewStateDao());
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

        tvAgainInterval = view.findViewById(R.id.tvAgainInterval);
        tvHardInterval = view.findViewById(R.id.tvHardInterval);
        tvGoodInterval = view.findViewById(R.id.tvGoodInterval);
        tvEasyInterval = view.findViewById(R.id.tvEasyInterval);

        tvSummaryTitle = view.findViewById(R.id.tvSummaryTitle);
        tvSummarySubtitle = view.findViewById(R.id.tvSummarySubtitle);
        btnRestartSession = view.findViewById(R.id.btnRestartSession);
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

        btnRestartSession.setOnClickListener(v -> {
            Executors.newSingleThreadExecutor().execute(() -> {
                List<CardItem> allCards = cardRepository.getAllCardsForDeckSession(selectedDeckId);
                mainHandler.post(() -> {
                    if (allCards != null && !allCards.isEmpty()) {
                        resetSessionStats();
                        repeatCardsQueue.clear();
                        sessionCards.clear();
                        sessionCards.addAll(allCards);
                        currentCardIndex = 0;
                        displayCurrentCard();
                    } else {
                        // Open AddCardActivity for this deck!
                        Intent intent = new Intent(requireContext(), AddCardActivity.class);
                        intent.putExtra("deck_id", selectedDeckId);
                        intent.putExtra("deck_name", selectedDeckName);
                        startActivity(intent);
                    }
                });
            });
        });
    }

    private void loadDecksAndStartSession() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Deck> decks = cardRepository.getAllDecks();
            mainHandler.post(() -> {
                availableDecks.clear();
                if (decks != null && !decks.isEmpty()) {
                    availableDecks.addAll(decks);

                    int passedDeckId = getArguments() != null ? getArguments().getInt("deck_id", -1) : -1;
                    Deck matchedDeck = null;
                    if (passedDeckId != -1) {
                        for (Deck d : availableDecks) {
                            if (d.getId() == passedDeckId) {
                                matchedDeck = d;
                                break;
                            }
                        }
                    }

                    if (matchedDeck != null) {
                        selectedDeckId = matchedDeck.getId();
                        selectedDeckName = matchedDeck.getName();
                        tvTitle.setText(selectedDeckName);
                        loadReviewSession();
                    } else {
                        showDeckSelectionDialog();
                    }
                } else {
                    showEmptySummaryView();
                }
            });
        });
    }

    private void showDeckSelectionDialog() {
        if (availableDecks.isEmpty()) return;

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_select_deck, null);
        RecyclerView rvDeckList = dialogView.findViewById(R.id.rvDeckList);
        rvDeckList.setLayoutManager(new LinearLayoutManager(requireContext()));

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        DeckDialogAdapter adapter = new DeckDialogAdapter(availableDecks, selectedDeck -> {
            selectedDeckId = selectedDeck.getId();
            selectedDeckName = selectedDeck.getName();
            tvTitle.setText(selectedDeckName);
            loadReviewSession();
            dialog.dismiss();
        });

        rvDeckList.setAdapter(adapter);
        dialog.show();
    }

    private void loadReviewSession() {
        resetSessionStats();
        repeatCardsQueue.clear();

        Executors.newSingleThreadExecutor().execute(() -> {
            long now = System.currentTimeMillis();
            List<CardItem> cards = cardRepository.getCardsForReviewSession(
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
            // If there are cards queued for re-learning, start Phase 2!
            if (!repeatCardsQueue.isEmpty()) {
                startRelearningPhase();
                return;
            }
            showCompletedSummaryView();
            return;
        }

        CardItem currentItem = sessionCards.get(currentCardIndex);

        tvFrontWord.setText(currentItem.card.getFront());
        tvWord.setText(currentItem.card.getFront());
        tvMeaningContent.setText(Objects.requireNonNullElse(currentItem.card.getBack(), ""));
        tvExampleContent.setText(Objects.requireNonNullElse(currentItem.card.getExample(), ""));

        // Dynamically calculate and update interval labels for the 4 buttons based on SM-2 state and word length
        if (tvAgainInterval != null) tvAgainInterval.setText(SM2Algorithm.getIntervalText(currentItem.card, currentItem.reviewState, SM2Algorithm.AGAIN));
        if (tvHardInterval != null) tvHardInterval.setText(SM2Algorithm.getIntervalText(currentItem.card, currentItem.reviewState, SM2Algorithm.HARD));
        if (tvGoodInterval != null) tvGoodInterval.setText(SM2Algorithm.getIntervalText(currentItem.card, currentItem.reviewState, SM2Algorithm.GOOD));
        if (tvEasyInterval != null) tvEasyInterval.setText(SM2Algorithm.getIntervalText(currentItem.card, currentItem.reviewState, SM2Algorithm.EASY));

        int total = sessionCards.size();
        int currentNumber = currentCardIndex + 1;
        tvCounter.setText(String.format(Locale.US, "%d / %d", currentNumber, total));

        progressBar.setMax(total);
        progressBar.setProgress(currentNumber);

        showFrontView();
    }

    private void startRelearningPhase() {
        sessionCards.clear();
        sessionCards.addAll(repeatCardsQueue);
        repeatCardsQueue.clear();
        currentCardIndex = 0;

        displayCurrentCard();
    }

    private boolean shouldRepeatInCurrentSession(int rating, ReviewStateEntity updatedState, long now) {
        return SM2Algorithm.isRepeatInSession(updatedState, rating, now);
    }

    private void handleRating(int rating) {
        if (sessionCards.isEmpty() || currentCardIndex >= sessionCards.size()) return;

        CardItem currentItem = sessionCards.get(currentCardIndex);
        long now = System.currentTimeMillis();

        // 1. Calculate next review using SM-2 with length scaling (TT-03)
        ReviewStateEntity updatedState = SM2Algorithm.calculateNextReview(currentItem.card, currentItem.reviewState, rating, now);
        if (updatedState != null) {
            currentItem.reviewState = updatedState;
        }

        // 2. Log review and update Room DB (TT-04)
        String stateValue = (updatedState != null && updatedState.state != null)
                ? updatedState.state
                : "";
        ReviewLogEntity log = new ReviewLogEntity(
                currentItem.card.getId(), currentItem.card.getDeckId(), rating, stateValue, now);

        Executors.newSingleThreadExecutor().execute(() -> {
            if (updatedState != null) {
                cardRepository.saveReviewState(updatedState);
            }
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

        // 4. Queue card for Re-learning Phase if its next review falls inside the short-term session window
        if (shouldRepeatInCurrentSession(rating, updatedState, now)) {
            repeatCardsQueue.add(new CardItem(currentItem.card, updatedState));
        }

        // 5. Advance to next card in current phase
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
        btnRestartSession.setText("Học lại bộ này");
    }

    private void showEmptySummaryView() {
        layoutFrontView.setVisibility(View.GONE);
        layoutBackView.setVisibility(View.GONE);
        layoutSummaryView.setVisibility(View.VISIBLE);

        tvSummaryTitle.setText("Chưa có thẻ từ vựng!");
        tvSummarySubtitle.setText("Bộ từ vựng \"" + selectedDeckName + "\" chưa được thêm thẻ nào hoặc đã hoàn thành ôn tập.");
        btnRestartSession.setText("Thêm thẻ vào bộ " + selectedDeckName);
    }

    private void resetSessionStats() {
        totalReviewedInSession = 0;
        againCount = 0;
        hardCount = 0;
        goodCount = 0;
        easyCount = 0;
    }

    private static class DeckDialogAdapter extends RecyclerView.Adapter<DeckDialogAdapter.ViewHolder> {
        private final List<Deck> decks;
        private final OnDeckClickListener listener;

        interface OnDeckClickListener {
            void onDeckClick(Deck deck);
        }

        DeckDialogAdapter(List<Deck> decks, OnDeckClickListener listener) {
            this.decks = decks;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_deck_dialog, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Deck deck = decks.get(position);
            holder.tvDeckName.setText(deck.getName());
            View.OnClickListener clickListener = v -> listener.onDeckClick(deck);
            holder.itemView.setOnClickListener(clickListener);
            holder.tvDeckName.setOnClickListener(clickListener);
        }

        @Override
        public int getItemCount() {
            return decks.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvDeckName;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvDeckName = itemView.findViewById(R.id.tvDeckName);
            }
        }
    }
}