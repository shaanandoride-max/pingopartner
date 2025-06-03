package com.pingo.partner.adapters;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.pingo.partner.R;
import com.pingo.partner.databinding.CallItemDesignBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.CallListItemModel;
import com.pingo.partner.model.SaleItemModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CallItemAdapter extends RecyclerView.Adapter<CallItemAdapter.CallViewItemHolder>{

    String TAG = "CallItemAdapterData";
    Activity context;
    ArrayList<CallListItemModel> list;

    UpdateDataListener listener;

    public CallItemAdapter(Activity context, ArrayList<CallListItemModel> list, UpdateDataListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CallItemAdapter.CallViewItemHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        CallItemDesignBinding callItemDesignBinding = CallItemDesignBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);

//        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.call_item_design, parent, false);
        return new CallItemAdapter.CallViewItemHolder(callItemDesignBinding);
    }

    @Override
    public void onBindViewHolder(@NonNull CallItemAdapter.CallViewItemHolder holder, int position) {
        CallListItemModel model = list.get(position);
        holder.callItemDesignBinding.vendorName.setText(model.getFull_name());
        holder.callItemDesignBinding.userContact.setText(model.getContact());

        holder.callItemDesignBinding.call.setOnClickListener(view -> {
            changeStatus(model.getId());
            BaseUrl.openDialPad(context, model.getContact());
        });

        holder.callItemDesignBinding.whatsApp.setOnClickListener(view -> {
            changeStatus(model.getId());
            BaseUrl.openWhatsAppChat(context, model.getContact());
        });

        /*if (model.getCall_type().equalsIgnoreCase("Call")){
            holder.callItemDesignBinding.call.setVisibility(View.VISIBLE);
        }else {
            holder.callItemDesignBinding.call.setVisibility(View.GONE);
        }

        if (model.getCall_type().equalsIgnoreCase("Whatsapp")){
            holder.callItemDesignBinding.whatsApp.setVisibility(View.VISIBLE);
        }else {
            holder.callItemDesignBinding.whatsApp.setVisibility(View.GONE);
        }*/
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class CallViewItemHolder extends RecyclerView.ViewHolder {
        CallItemDesignBinding callItemDesignBinding;
        public CallViewItemHolder(CallItemDesignBinding callItemDesignBinding) {
            super(callItemDesignBinding.getRoot());

            this.callItemDesignBinding = callItemDesignBinding;
        }
    }


    public interface UpdateDataListener{
        public void OnUpdateData();
    }

    public void changeStatus(String id) {
        String tag_json_obj = "json_leadsContactCount_req";
        Map<String, String> params = new HashMap<String, String>();

        params.put("change_status", "change_status");
        params.put("id", id);

        Log.d(TAG, "changeStatus: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.CALL_LIST, params, response -> {
            Log.d(TAG,"changeStatus response:- " + response.toString());
            if (listener != null){
                listener.OnUpdateData();
            }
        }, error -> {
            error.printStackTrace();
            Log.d(TAG, " changeStatus Volley Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }
}
