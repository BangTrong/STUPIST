package com.studypulse.app.presentation.challenge;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.studypulse.app.R;
import com.studypulse.app.domain.battle.CardSource;
import com.studypulse.app.domain.battle.PracticeSession;
import com.studypulse.app.domain.battle.QuizCard;
import com.studypulse.app.domain.battle.QuizGenerator;
import com.studypulse.app.domain.battle.QuizQuestion;
import com.studypulse.app.domain.battle.SampleCardSource;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Quiz screen used by Practice (TH-02) and by the Ranked demo flow.
 * Shows question -> answer feedback -> next question, then the result.
 *
 * Practice (has a deckId): cards are read from the team's Room database (RoomCardSource).
 * Ranked demo (no deckId): sample cards, because there is no server yet.
 */
public class PracticeFragment extends Fragment {

    private static final String ARG_DECK_ID = "deck_id";
    private static final String ARG_RANKED = "ranked";
    private static final long FEEDBACK_AUTO_NEXT_MS = 2500;
    private static final String[] LETTERS = {"A", "B", "C", "D"};

    private boolean ranked;

    // views
    private TextView tvProgress;
    private TextView tvTimer;
    private ProgressBar progressBar;
    private TextView tvScoreYou;
    private TextView tvScoreOpp;
    private TextView tvQuestion;
    private TextView[] options;
    private View groupQuiz;
    private View groupFeedback;
    private View groupResult;
    private View panelFeedback;
    private ImageView ivFeedbackIcon;
    private TextView tvFeedbackTitle;
    private TextView tvFeedbackPoints;
    private TextView tvFeedbackWord;
    private TextView tvFeedbackMeaning;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final QuizGenerator generator = new QuizGenerator();

    private PracticeSession session;
    private CountDownTimer timer;
    private int secondsLeft = PracticeSession.SECONDS_PER_QUESTION;
    private boolean answered = false;
    private int opponentScore = 0; // SAMPLE opponent in the ranked demo
    private final Runnable autoNext = this::showQuestion;

    /** Practice for one deck. Plain "new PracticeFragment()" also works (uses sample cards). */
    public static PracticeFragment newInstance(long deckId) {
        PracticeFragment fragment = new PracticeFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_DECK_ID, deckId);
        fragment.setArguments(args);
        return fragment;
    }

    /** Ranked demo quiz (sample opponent until the server exists). */
    public static PracticeFragment newRanked() {
        PracticeFragment fragment = new PracticeFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_RANKED, true);
        fragment.setArguments(args);
        return fragment;
    }

    public PracticeFragment() {
        super(R.layout.fragment_practice);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        session = null;
        opponentScore = 0;
        answered = false;
        ranked = getArguments() != null && getArguments().getBoolean(ARG_RANKED, false);

        ((TextView) view.findViewById(R.id.tv_header_title)).setText(
                ranked ? R.string.quiz_title_ranked : R.string.quiz_title_practice);
        view.findViewById(R.id.btn_back).setOnClickListener(v -> leave());

        tvProgress = view.findViewById(R.id.tv_practice_progress);
        tvTimer = view.findViewById(R.id.tv_practice_timer);
        progressBar = view.findViewById(R.id.progress_practice);
        tvScoreYou = view.findViewById(R.id.tv_score_you);
        tvScoreOpp = view.findViewById(R.id.tv_score_opp);
        tvQuestion = view.findViewById(R.id.tv_practice_question);
        groupQuiz = view.findViewById(R.id.group_quiz);
        groupFeedback = view.findViewById(R.id.group_feedback);
        groupResult = view.findViewById(R.id.group_result);
        panelFeedback = view.findViewById(R.id.panel_feedback);
        ivFeedbackIcon = view.findViewById(R.id.iv_feedback_icon);
        tvFeedbackTitle = view.findViewById(R.id.tv_feedback_title);
        tvFeedbackPoints = view.findViewById(R.id.tv_feedback_points);
        tvFeedbackWord = view.findViewById(R.id.tv_feedback_word);
        tvFeedbackMeaning = view.findViewById(R.id.tv_feedback_meaning);
        options = new TextView[]{
                view.findViewById(R.id.btn_option_1),
                view.findViewById(R.id.btn_option_2),
                view.findViewById(R.id.btn_option_3),
                view.findViewById(R.id.btn_option_4)
        };

        for (int i = 0; i < options.length; i++) {
            final int index = i;
            options[i].setOnClickListener(v -> onOptionChosen(index));
        }
        view.findViewById(R.id.btn_next_question).setOnClickListener(v -> {
            mainHandler.removeCallbacks(autoNext);
            showQuestion();
        });
        view.findViewById(R.id.btn_result_back).setOnClickListener(v -> leave());

        tvScoreOpp.setVisibility(ranked ? View.VISIBLE : View.GONE);
        groupQuiz.setVisibility(View.INVISIBLE);
        tvQuestion.setText(R.string.practice_loading);
        loadQuiz();
    }

    private void leave() {
        if (ranked) {
            BattleNav.leaveRankedFlow(this);
        } else {
            getParentFragmentManager().popBackStack();
        }
    }

    private void loadQuiz() {
        final long deckId = getArguments() != null ? getArguments().getLong(ARG_DECK_ID, -1) : -1;
        final Context appContext = requireContext().getApplicationContext();
        final View currentView = getView();
        final boolean rankedMode = ranked;
        executor.execute(() -> {
            boolean failed = false;
            List<QuizQuestion> questions = null;
            try {
                // Real deck: read cards from Room. No deckId (Ranked demo): sample cards.
                if (!rankedMode && deckId < 0) throw new IllegalArgumentException("Missing deck ID");
                CardSource source = deckId >= 0
                        ? new RoomCardSource(BattleDatabase.get(appContext))
                        : new SampleCardSource();
                List<QuizCard> cards = source.loadCards(deckId);
                if (generator.hasEnoughCards(cards)) {
                    questions = generator.generate(cards);
                }
            } catch (Exception e) {
                android.util.Log.e("Practice", "Cannot load quiz", e);
                failed = true;
            }
            final List<QuizQuestion> result = questions;
            final boolean loadFailed = failed;
            mainHandler.post(() -> {
                if (!isAdded() || getView() != currentView || currentView == null) {
                    return;
                }
                if (result == null) {
                    groupQuiz.setVisibility(View.VISIBLE);
                    tvQuestion.setText(loadFailed ? R.string.battle_load_error : R.string.practice_not_enough_cards);
                    for (TextView option : options) {
                        option.setVisibility(View.GONE);
                    }
                    return;
                }
                session = new PracticeSession(result);
                showQuestion();
            });
        });
    }

    private void showQuestion() {
        if (!isAdded() || getView() == null || session == null) {
            return;
        }
        if (session.isFinished()) {
            showResult();
            return;
        }
        answered = false;
        QuizQuestion q = session.getCurrentQuestion();

        groupFeedback.setVisibility(View.GONE);
        groupQuiz.setVisibility(View.VISIBLE);

        tvProgress.setText(getString(R.string.quiz_question_number,
                session.getCurrentNumber(), session.getTotalQuestions()));
        progressBar.setProgress(session.getCurrentNumber() * 100 / session.getTotalQuestions());
        updateScores();

        tvQuestion.setText(q.getPrompt());
        for (int i = 0; i < options.length; i++) {
            options[i].setVisibility(View.VISIBLE);
            options[i].setText(getString(R.string.quiz_option, LETTERS[i], q.getOptions().get(i)));
        }
        startTimer();
    }

    private void startTimer() {
        cancelTimer();
        tvTimer.setTextColor(ContextCompat.getColor(requireContext(), R.color.battle_primary));
        tvTimer.setTypeface(null, Typeface.BOLD);
        secondsLeft = PracticeSession.SECONDS_PER_QUESTION;
        tvTimer.setText(getString(R.string.practice_timer, secondsLeft));
        timer = new CountDownTimer(PracticeSession.SECONDS_PER_QUESTION * 1000L, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                secondsLeft = (int) Math.ceil(millisUntilFinished / 1000.0);
                tvTimer.setText(getString(R.string.practice_timer, secondsLeft));
            }

            @Override
            public void onFinish() {
                secondsLeft = 0;
                onOptionChosen(-1); // time out counts as wrong
            }
        }.start();
    }

    private void onOptionChosen(int chosenIndex) {
        if (answered || session == null || session.isFinished()) {
            return;
        }
        answered = true;
        cancelTimer();

        QuizQuestion q = session.getCurrentQuestion();
        int scoreBefore = session.getScore();
        boolean right = session.answer(chosenIndex, secondsLeft);
        int earned = session.getScore() - scoreBefore;

        // SAMPLE opponent: gets 2 of every 3 questions right.
        if (ranked && session.getCurrentNumber() % 3 != 0) {
            opponentScore += PracticeSession.POINTS_CORRECT;
        }

        showFeedback(q, right, earned);
        mainHandler.postDelayed(autoNext, FEEDBACK_AUTO_NEXT_MS);
    }

    private void showFeedback(QuizQuestion q, boolean right, int earned) {
        groupQuiz.setVisibility(View.GONE);
        groupFeedback.setVisibility(View.VISIBLE);

        tvTimer.setText(getString(R.string.practice_timer, 0));
        tvTimer.setTextColor(ContextCompat.getColor(requireContext(), R.color.battle_muted));
        tvTimer.setTypeface(null, Typeface.NORMAL);

        int textColor = ContextCompat.getColor(requireContext(),
                right ? R.color.battle_success_text : R.color.battle_error_text);
        panelFeedback.setBackgroundResource(right
                ? R.drawable.bg_battle_feedback_correct : R.drawable.bg_battle_feedback_wrong);
        ivFeedbackIcon.setImageResource(right ? R.drawable.ic_battle_check : R.drawable.ic_battle_close);
        ivFeedbackIcon.setColorFilter(textColor);
        tvFeedbackTitle.setText(right ? R.string.feedback_correct : R.string.feedback_wrong);
        tvFeedbackTitle.setTextColor(textColor);
        tvFeedbackPoints.setText(getString(R.string.feedback_points, earned));
        tvFeedbackPoints.setTextColor(textColor);

        tvFeedbackWord.setText(q.getPrompt());
        tvFeedbackMeaning.setText(q.getOptions().get(q.getCorrectIndex()));
        updateScores();
    }

    private void updateScores() {
        tvScoreYou.setText(getString(R.string.quiz_your_score, session.getScore()));
        tvScoreOpp.setText(getString(R.string.quiz_opponent_score, opponentScore));
    }

    private void showResult() {
        cancelTimer();
        if (ranked) {
            BattleNav.open(this, BattleResultFragment.newInstance(session.getScore(), opponentScore), null);
            return;
        }
        groupQuiz.setVisibility(View.GONE);
        groupFeedback.setVisibility(View.GONE);
        groupResult.setVisibility(View.VISIBLE);
        tvTimer.setText("");
        ((TextView) groupResult.findViewById(R.id.tv_practice_result)).setText(
                getString(R.string.practice_result_text,
                        session.getCorrectCount(), session.getTotalQuestions(), session.getScore()));
    }

    private void cancelTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    @Override
    public void onDestroyView() {
        cancelTimer();
        mainHandler.removeCallbacksAndMessages(null);
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}