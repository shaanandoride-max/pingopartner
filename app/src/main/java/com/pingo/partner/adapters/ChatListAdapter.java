package com.pingo.partner.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.ChatItemModel;
import com.pingo.partner.util.BaseUrl;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.ChatViewHolder> {

    String TAG = "ChatListAdapterData";
    Context context;
    ArrayList<ChatItemModel> list;

    ImageView viewImage, viewImageCrossIcon;

    private OnPayButtonClickListener listener;

    public ChatListAdapter(Context context, ArrayList<ChatItemModel> list, OnPayButtonClickListener listener, ImageView viewImage, ImageView viewImageCrossIcon) {
        this.context = context;
        this.list = list;
        this.listener = listener;
        this.viewImage = viewImage;
        this.viewImageCrossIcon = viewImageCrossIcon;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ChatViewHolder viewHolder = null;
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        viewHolder = new ChatViewHolder(inflater.inflate(R.layout.chat_list_item_design, parent, false));
        return viewHolder;
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatItemModel chatItem = list.get(position);


        Log.d(TAG, chatItem.getFile());
        // ArrayList to store extracted paths
        ArrayList<String> paths = new ArrayList<>();

        // Regular expression pattern to match each path
        Pattern pattern = Pattern.compile("\"(uploads/chat/[^\"]+)\"");
        Matcher matcher = pattern.matcher(chatItem.getFile());

        // Loop through all matches and add them to the ArrayList
        while (matcher.find()) {
            paths.add(matcher.group(1));
        }



        if (chatItem.getSender_id().equalsIgnoreCase(Constant.getString(context, Session.VENDOR_ID))){
            holder.senderLayout.setVisibility(View.VISIBLE);
            holder.receiverLayout.setVisibility(View.GONE);
            if (!chatItem.getAssign_price().isEmpty() && !chatItem.getAssign_price().equalsIgnoreCase("0")){
                holder.senderMessage.setText(chatItem.getMsg() + " : "+chatItem.getAssign_price());
            }
            else {
                holder.senderMessage.setText(chatItem.getMsg());
            }
            holder.senderTime.setText(BaseUrl.getDayAndTimeOnly(chatItem.getCreated_at()));

            // Set up a GridLayoutManager with 2 columns
            GridLayoutManager layoutManager = new GridLayoutManager(context, 2);
            holder.senderRecyclerView.setLayoutManager(layoutManager);

            // Set up the adapter
            ChatImageAdapter adapter = new ChatImageAdapter(context, paths, viewImage, viewImageCrossIcon);
            holder.senderRecyclerView.setAdapter(adapter);

        }else {
            holder.receiverLayout.setVisibility(View.VISIBLE);
            holder.senderLayout.setVisibility(View.GONE);
            if (!chatItem.getAssign_price().isEmpty() && !chatItem.getAssign_price().equalsIgnoreCase("0")){
                holder.receiverMessage.setText(chatItem.getMsg() + " : "+chatItem.getAssign_price());
                holder.payButton.setVisibility(View.VISIBLE);
                // Handle payButton click
                holder.payButton.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onPayButtonClick(chatItem);
                    }
                });
            }
            else {
                holder.receiverMessage.setText(chatItem.getMsg());
                holder.payButton.setVisibility(View.GONE);
            }
            holder.receiverTime.setText(BaseUrl.getDayAndTimeOnly(chatItem.getCreated_at()));

            // Set up a GridLayoutManager with 2 columns
            GridLayoutManager layoutManager = new GridLayoutManager(context, 2);
            holder.receiverRecyclerView.setLayoutManager(layoutManager);

            // Set up the adapter
            ChatImageAdapter adapter = new ChatImageAdapter(context, paths, viewImage, viewImageCrossIcon);
            holder.receiverRecyclerView.setAdapter(adapter);
        }

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView senderMessage, senderTime, receiverMessage,receiverTime;
        LinearLayout senderLayout, receiverLayout;
        RecyclerView senderRecyclerView, receiverRecyclerView;
        MaterialButton payButton;
        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);

            senderLayout = itemView.findViewById(R.id.senderLayout);
            senderMessage = itemView.findViewById(R.id.senderMessage);
            senderTime = itemView.findViewById(R.id.senderTime);

            receiverLayout = itemView.findViewById(R.id.receiverLayout);
            receiverMessage = itemView.findViewById(R.id.receiverMessage);
            receiverTime = itemView.findViewById(R.id.receiverTime);

            payButton = itemView.findViewById(R.id.payButton);

            senderRecyclerView = itemView.findViewById(R.id.senderRecyclerView);
            receiverRecyclerView = itemView.findViewById(R.id.receiverRecyclerView);
        }
    }

    public interface OnPayButtonClickListener {
        void onPayButtonClick(ChatItemModel chatItem);
    }
}
