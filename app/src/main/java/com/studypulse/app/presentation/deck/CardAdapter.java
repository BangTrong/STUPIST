package com.studypulse.app.presentation.deck;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.studypulse.app.R;
import com.studypulse.app.data.local.entity.Card;

import java.util.ArrayList;
import java.util.List;

public class CardAdapter extends RecyclerView.Adapter<CardAdapter.CardViewHolder> {

    private List<Card> cardList = new ArrayList<>();

    public interface OnCardActionListener {
        void onEdit(Card card);
        void onDelete(Card card);
    }

    private OnCardActionListener listener;

    public CardAdapter(OnCardActionListener listener) {
        this.listener = listener;
    }

    public void updateData(List<Card> cards) {
        cardList.clear();
        cardList.addAll(cards);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CardViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_card, parent, false);

        return new CardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull CardViewHolder holder, int position) {

        Card card = cardList.get(position);

        holder.txtFront.setText(card.getFront());
        holder.txtBack.setText(card.getBack());
        holder.txtExample.setText(card.getExample());

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(card);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(card);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cardList.size();
    }

    public static class CardViewHolder extends RecyclerView.ViewHolder {

        TextView txtFront, txtBack, txtExample;
        Button btnEdit, btnDelete;

        public CardViewHolder(@NonNull View itemView) {
            super(itemView);

            txtFront = itemView.findViewById(R.id.txtCardFront);
            txtBack = itemView.findViewById(R.id.txtCardBack);
            txtExample = itemView.findViewById(R.id.txtCardExample);

            btnEdit = itemView.findViewById(R.id.btnEditCard);
            btnDelete = itemView.findViewById(R.id.btnDeleteCard);
        }
    }
}
