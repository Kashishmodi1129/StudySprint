package com.studysprint.app.adapters;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.studysprint.app.R;
import com.studysprint.app.model.ChatMessage;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays user and local Taskbot assistant messages in soft pastel bubbles.
 */
public class ChatMessageAdapter extends RecyclerView.Adapter<ChatMessageAdapter.ChatViewHolder> {

    private final List<ChatMessage> messages = new ArrayList<>();

    public void submitList(List<ChatMessage> items) {
        messages.clear();
        if (items != null) {
            messages.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat_message, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage msg = messages.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvMessage.setText(msg.getText());
        holder.tvTimestamp.setText(msg.getTimestamp());

        if (msg.isFromUser()) {
            holder.root.setGravity(Gravity.END);
            holder.bubble.setBackgroundResource(R.drawable.bg_chat_user);
            holder.tvMessage.setTextColor(ContextCompat.getColor(ctx, R.color.text_on_color));
            holder.tvTimestamp.setTextColor(ContextCompat.getColor(ctx, R.color.mint_light));
        } else {
            holder.root.setGravity(Gravity.START);
            holder.bubble.setBackgroundResource(R.drawable.bg_chat_bot);
            holder.tvMessage.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary));
            holder.tvTimestamp.setTextColor(ContextCompat.getColor(ctx, R.color.text_muted));
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        final LinearLayout root;
        final LinearLayout bubble;
        final TextView tvMessage;
        final TextView tvTimestamp;

        ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            root = itemView.findViewById(R.id.chatRowRoot);
            bubble = itemView.findViewById(R.id.chatBubbleContainer);
            tvMessage = itemView.findViewById(R.id.tvChatMessage);
            tvTimestamp = itemView.findViewById(R.id.tvChatTimestamp);
        }
    }
}
