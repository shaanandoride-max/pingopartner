package com.pingo.partner.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.VolleyLog;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.NotificationTripTypeListItem;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotificationTripTypeListAdapter extends RecyclerView.Adapter<NotificationTripTypeListAdapter.NCViewHolder> {

    String TAG = "NotificationTripTypeListAdapterData";
    Context context;
    ArrayList<NotificationTripTypeListItem> list;
    boolean notificationStatus = true;

    public NotificationTripTypeListAdapter(Context context, ArrayList<NotificationTripTypeListItem> list) {
        this.context = context;
        this.list = list;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setAllTripTypeStatus(boolean value){
        notificationStatus = value;
        if (list != null && !list.isEmpty()){
            for (NotificationTripTypeListItem item : list){
                item.setChecked(value);
            }
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public NotificationTripTypeListAdapter.NCViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = null;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout.notification_cab_list_design, parent, false);
        return new NotificationTripTypeListAdapter.NCViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationTripTypeListAdapter.NCViewHolder holder, int position) {
        NotificationTripTypeListItem data = list.get(position);
        holder.tripTypeName.setText(data.getType());
        holder.switchBtn.setChecked(data.isChecked() && notificationStatus);


        holder.itemView.setOnClickListener(view -> {
            list.get(position).setChecked(!data.isChecked());
            holder.switchBtn.setChecked(list.get(position).isChecked());

            List<String> selectedTypes = new ArrayList<>();
            for (NotificationTripTypeListItem item : list) {
                if (item.isChecked()) {
                    selectedTypes.add(item.getType());
                }
            }

            String selectedTripType = TextUtils.join(",", selectedTypes);

            saveNotificationData(selectedTripType);
        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class NCViewHolder extends RecyclerView.ViewHolder {
        TextView tripTypeName;
        Switch switchBtn;

        ImageView cabImage;
        public NCViewHolder(@NonNull View itemView) {
            super(itemView);
            tripTypeName = itemView.findViewById(R.id.cabName);
            switchBtn = itemView.findViewById(R.id.switchBtn);
            cabImage = itemView.findViewById(R.id.cabImage);
        }
    }

    private void saveNotificationData(String value) {
        // 0 for oneway
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("save_vendor_notification", "save_vendor_notification");
        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        params.put("triptype", value);

        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.VENDOR_NOTIFICATION, params, response -> {
            Log.d(TAG, response.toString());

        }, error -> {
            error.printStackTrace();
            VolleyLog.d(TAG, "Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }
}
