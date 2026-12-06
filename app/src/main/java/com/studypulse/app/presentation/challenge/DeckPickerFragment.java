package com.studypulse.app.presentation.challenge;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.studypulse.app.R;
import com.studypulse.app.data.local.AppDatabase;
import com.studypulse.app.data.local.entity.Deck;
import com.studypulse.app.domain.battle.QuizCard;
import com.studypulse.app.domain.battle.QuizGenerator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Step before Practice: pick a deck. Decks without enough cards are shown but cannot be started. */
public class DeckPickerFragment extends Fragment {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final QuizGenerator generator = new QuizGenerator();

    private LinearLayout container;
    private TextView tvEmpty;

    public DeckPickerFragment() {
        super(R.layout.fragment_deck_picker);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ((TextView) view.findViewById(R.id.tv_header_title)).setText(R.string.deck_picker_title);
        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                getParentFragmentManager().popBackStack());

        container = view.findViewById(R.id.container_decks);
        tvEmpty = view.findViewById(R.id.tv_decks_empty);
        loadDecks();
    }

    private void loadDecks() {
        final Context appContext = requireContext().getApplicationContext();
        final View currentView = getView();
        executor.execute(() -> {
            boolean failed = false;
            List<Deck> decks;
            Map<Integer, List<QuizCard>> cardsByDeck = new HashMap<>();
            try {
                AppDatabase db = BattleDatabase.get(appContext);
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                decks = user == null
                        ? new ArrayList<>()
                        : db.deckDao().getAllDecksByUserId(user.getUid());
                for (Deck deck : decks) {
                    List<QuizCard> list = new RoomCardSource(db).loadCards(deck.getId());
                    cardsByDeck.put(deck.getId(), list);
                }
            } catch (Exception e) {
                android.util.Log.e("DeckPicker", "Cannot load decks", e);
                failed = true;
                decks = new ArrayList<>();
            }
            final List<Deck> result = decks;
            final boolean loadFailed = failed;
            mainHandler.post(() -> {
                if (isAdded() && getView() == currentView && currentView != null) {
                    render(result, cardsByDeck);
                    if (loadFailed) tvEmpty.setText(R.string.battle_load_error);
                }
            });
        });
    }

    private void render(List<Deck> decks, Map<Integer, List<QuizCard>> cardsByDeck) {
        container.removeAllViews();
        tvEmpty.setVisibility(decks.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = getLayoutInflater();
        for (Deck deck : decks) {
            List<QuizCard> cards = cardsByDeck.get(deck.getId());
            if (cards == null) {
                cards = new ArrayList<>();
            }
            boolean enough = generator.hasEnoughCards(cards);

            View row = inflater.inflate(R.layout.item_deck_picker, container, false);
            ((TextView) row.findViewById(R.id.tv_deck_name)).setText(deck.getName());
            TextView tvInfo = row.findViewById(R.id.tv_deck_info);

            if (enough) {
                tvInfo.setText(getString(R.string.deck_cards_count, cards.size()));
                final int deckId = deck.getId();
                row.setOnClickListener(v ->
                        BattleNav.open(this, PracticeFragment.newInstance(deckId), "practice"));
            } else {
                tvInfo.setText(getString(R.string.deck_needs_more, cards.size()));
                row.setAlpha(0.5f);
                row.setClickable(false);
                row.findViewById(R.id.iv_deck_chevron).setVisibility(View.INVISIBLE);
            }
            container.addView(row);
        }
    }

    @Override
    public void onDestroyView() {
        mainHandler.removeCallbacksAndMessages(null);
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}