package com.pingo.partner.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pingo.partner.R;
import com.pingo.partner.activity.ChatDetailsPage;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.VendorListItemModel;
import com.pingo.partner.util.BaseUrl;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class VendorListAdapter extends RecyclerView.Adapter<VendorListAdapter.VendorHolder> {

    String TAG = "VendorListAdapterData";
    Context context;
    ArrayList<VendorListItemModel> list;
    int selectedTab;

    public VendorListAdapter(Context context, ArrayList<VendorListItemModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public VendorHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        VendorHolder viewHolder = null;
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        viewHolder = new VendorHolder(inflater.inflate(R.layout.vendor_list_item_design, parent, false));
        return viewHolder;
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull VendorHolder holder, int position) {
        VendorListItemModel vendorData = list.get(position);

        Picasso.get().load(BaseUrl.BASE_URL + vendorData.getProfile()).placeholder(R.drawable.user_icon).into(holder.vendorImage);
        holder.vendorName.setText(vendorData.getFull_name());
        holder.lastMessage.setText(vendorData.getMsg());
        holder.bookingId.setText("Booking Id: " +vendorData.getPickup_date().replace("-", "")+vendorData.getBooking_id());
        holder.date.setText(vendorData.getCreated_at());

        holder.itemView.setOnClickListener(view -> {
            Intent intent = new Intent(context, ChatDetailsPage.class);

            // in case of Posted Tab senderId will used as a receiver id
            Log.d(TAG, "selectedTab: "+ selectedTab);
            selectedTab = Integer.parseInt(Constant.getString(context, Session.SELECTED_TAB_CHAT_FRAGMENT));
            if (selectedTab == 0) {
                intent.putExtra("receiverId", vendorData.getSender_id());
                intent.putExtra("isPosted", true);
            } else {
                intent.putExtra("receiverId", vendorData.getPost_by_id());

            }
            intent.putExtra("bookingId", vendorData.getBooking_id());
            intent.putExtra("userName", vendorData.getFull_name());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class VendorHolder extends RecyclerView.ViewHolder {
        CircleImageView vendorImage;
        TextView vendorName, lastMessage, bookingId, date;
        public VendorHolder(@NonNull View itemView) {
            super(itemView);
            vendorImage = itemView.findViewById(R.id.vendorImage);
            vendorName = itemView.findViewById(R.id.vendorName);
            lastMessage = itemView.findViewById(R.id.lastMessage);
            bookingId = itemView.findViewById(R.id.bookingId);
            date = itemView.findViewById(R.id.date);
        }
    }
}
