package com.pingo.partner.adapters;

import android.app.Activity;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.model.modelNotification;
import com.pingo.partner.util.BaseUrl;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;


public class adapterNotification extends RecyclerView.Adapter<adapterNotification.NotificationHolder> {

    ArrayList<modelNotification> list;
    private final Activity activity;

    public adapterNotification(ArrayList<modelNotification> list, Activity activity) {
        this.list = list;
        this.activity = activity;
    }

    @NonNull
    @NotNull
    @Override
    public NotificationHolder onCreateViewHolder(@NonNull @NotNull ViewGroup parent, int viewType) {
        View view = null;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_for_notification, parent, false);
        return new NotificationHolder(view);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onBindViewHolder(@NonNull @NotNull NotificationHolder holder, int position) {
        modelNotification notification = list.get(position);
        holder.notification_title.setText(notification.getTitle());
        holder.notification_message.setText(notification.getMessage());
        Log.e("TAG", "notification: " + notification.getTitle() + notification.getDate() + notification.getImg());

        String notification_date_string = notification.getDate();
        String[] date_time = notification_date_string.split(" ");
        String NotificationDate = Constant.getDateFormat(date_time[0]);
        String NotificationTime = Constant.getTimeFormat(date_time[1]);

        holder.notification_date.setText(NotificationDate + " at " + NotificationTime);
        if (!notification.getImg().isEmpty() || !notification.getImg().equals(""))
        Glide.with(activity).load(BaseUrl.IMAGE_URL + notification.getImg()).fitCenter().into(holder.notification_img);
//            holder.notification_img.setImageResource(R.mipmap.my_logo);
        else holder.notification_img.setVisibility(View.GONE);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class NotificationHolder extends RecyclerView.ViewHolder {

        TextView notification_title;
        TextView notification_message;
        TextView notification_date;
        ImageView notification_img;

        public NotificationHolder(@NonNull View itemView) {
            super(itemView);
            notification_img = itemView.findViewById(R.id.notification_img);
            notification_title = itemView.findViewById(R.id.notification_title);
            notification_message = itemView.findViewById(R.id.notification_message);
            notification_date = itemView.findViewById(R.id.notification_date);
        }
    }
}
