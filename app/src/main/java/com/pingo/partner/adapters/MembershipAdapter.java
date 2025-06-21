package com.pingo.partner.adapters;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.pingo.partner.R;
import com.pingo.partner.activity.DonationPage;
import com.pingo.partner.activity.LoginActivity;
import com.pingo.partner.activity.Membership;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.MembershipModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MembershipAdapter extends RecyclerView.Adapter<MembershipAdapter.MYViewHolder> {
    String TAG = "MembershipAdapterData";
    private Session session;
    ArrayList<MembershipModel> mList;
    Context context;
    Membership activity;
    private int ActualPrice = 0;

    private ProgressDialog paymentProgressDialog;
    private final int[] colorSet = {R.drawable.membership_plan_duration_bg1, R.drawable.membership_plan_duration_bg, R.drawable.membership_plan_duration_bg2};


    public MembershipAdapter(Context context, ArrayList<MembershipModel> mList, Membership activity) {
        this.mList = mList;
        this.context = context;
        this.activity = activity;

        if (paymentProgressDialog == null) {
            paymentProgressDialog = new ProgressDialog(context);
            paymentProgressDialog.setMessage("Processing your payment...");
            paymentProgressDialog.setCancelable(false);
            paymentProgressDialog.setIndeterminate(true);
        }
    }

    @NonNull
    @Override
    public MYViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.membership_custom, parent, false);
        return new MYViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MYViewHolder holder, int position) {
        MembershipModel list = mList.get(position);
        holder.planName.setText(list.getMembership_name());

        int colorIndex = position % colorSet.length;
        int colorResId = colorSet[colorIndex];
        holder.planName.setBackgroundResource(colorResId);

        holder.planDuration.setText(list.getDuration());

        /*if (list.getGst_status().equals("1")) {
            int GST = Integer.parseInt(list.getGst_amount());
            holder.price.setText(list.getPrice() + " + " + GST + " % GST");
        }else{
            holder.price.setText(list.getPrice());
        }*/

        holder.price.setText(list.getPrice());

        holder.validity.setText(list.getduration());
        mList.get(position).getduration();
        String[] descriptions = mList.get(position).getDescription();
        setDescription(descriptions, holder);

        holder.buy.setOnClickListener(view1 -> {
            paymentProgressDialog.show();
            /*if (list.getGst_status().equals("1")) {
                int GST = Integer.parseInt(list.getGst_amount());
                int GSTAmount = (GST*(Integer.parseInt(list.getPrice())))/100;
                ActualPrice=  GSTAmount+Integer.parseInt(list.getPrice());
            }else{
                ActualPrice=  Integer.parseInt(list.getPrice());
            }*/

            ActualPrice = Integer.parseInt(list.getPrice());

            session = new Session(context);
            if (session.isLogin(Constant.IS_LOGIN)) {
                String tag_json_obj = "json_login_req";
                Map<String, String> params = new HashMap<String, String>();
                params.put("create_subscription", "create_subscription");
                params.put("membership_id", list.getId());
                params.put("plan_id", list.getPlan_id());
                params.put("amount", String.valueOf(ActualPrice));
                params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));

                /////////GETTING RAZORPAY KEY/////////////
                CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                        BaseUrl.createSubscription, params, response -> {
                    Log.d(TAG, "memberShip purchase response" + response.toString());
                    try {
                        // Parse the response string into a JSONObject
                        /*JSONObject responseObject = new JSONObject(String.valueOf(response));
                        if (responseObject.getJSONObject("orders").has("error")){
                            Log.d(TAG, "attemptWallet response error");
                            Constant.showToast(context, "Server not responding, please try after some time", 1);
                            BaseUrl.transactionFailed(TAG, context, String.valueOf(ActualPrice), "Membership",  "razorpay key not working");
                            return;
                        }*/

                        boolean status = response.getBoolean("status");
                        if (status) {
                            // Get the "orders" JSONObject from the response
                            JSONObject ordersObject = response.getJSONObject("msg");

                            // Extract the "id" field from the "orders" object
                            String subscriptionId = ordersObject.getString("id");
                            String subscriptionUrl = ordersObject.getString("short_url");
                            String startDate = BaseUrl.formatTimestamp(Long.parseLong(ordersObject.getString("start_at")), "yyyy-MM-dd HH:mm:ss");
                            String endDate = BaseUrl.formatTimestamp(Long.parseLong(ordersObject.getString("end_at")), "yyyy-MM-dd HH:mm:ss");
                            GetApiKey(String.valueOf(ActualPrice), mList.get(position).getId(), mList.get(position).getMembership_name(),
                                    mList.get(position).getduration(), subscriptionId
//                                    subscriptionUrl
                                    , startDate, endDate);
                        } else {
                            hidePaymentProgressDialog();
                            Constant.showToast(context, "Something went wrong... Please Try Again Later!", 1);
                        }
                    } catch (JSONException e) {
                        hidePaymentProgressDialog();
                        e.printStackTrace();
                    }
                }
                        , error -> {
                    hidePaymentProgressDialog();
                    Log.d(TAG, "Volley Error: " + error.getMessage());
                });
                jsonObjReq.setRetryPolicy(new
                        DefaultRetryPolicy(
                        1000 * 20,
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

                // Adding request to request queue
                MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);

            } else {
                hidePaymentProgressDialog();
                Intent intent = new Intent(context, LoginActivity.class);
                context.startActivity(intent);
            }
        });

        holder.more.setOnClickListener(view12 -> {
            if (holder.expandLayout.getVisibility() == View.VISIBLE)
                holder.expandLayout.setVisibility(View.GONE);
            else holder.expandLayout.setVisibility(View.VISIBLE);
        });
    }

    private void hidePaymentProgressDialog() {
        if (paymentProgressDialog != null && paymentProgressDialog.isShowing()) {
            paymentProgressDialog.dismiss();
        }
    }

    private void GetApiKey(final String Amount, final String id, final String Name,
                           final String duration, String subscriptionId, String startDate, String endDate) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("anything", "anything");

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.PAYMENT_METHOD, params, response -> {
            Log.d("TAG", "response" + response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    String rzr_pay_key = response.getString("msg");
                    if (rzr_pay_key.length() > 7) {
                        activity.getPaymentMethod(Constant.getString(context, Session.FULL_NAME),
                                Amount,
                                Constant.getString(context, Session.EMAIL),
                                Constant.getString(context, Session.CONTACT),
                                rzr_pay_key,
                                "Payment For " + Name + " Membership(" + duration + ")",
                                id,
                                duration, subscriptionId, startDate, endDate, paymentProgressDialog);
                    } else{
                        hidePaymentProgressDialog();
                        Constant.showToast(context, "Something went wrong...", 1);}
                } else {
                    hidePaymentProgressDialog();
                    Constant.showToast(context, "Something went wrong... Please Try Again Later!", 1);
                }
            } catch (JSONException e) {
                hidePaymentProgressDialog();
                e.printStackTrace();
            }
        },
                error -> {
                    VolleyLog.d("TAG", "Error: " + error.getMessage());
                    hidePaymentProgressDialog();
                });
        jsonObjReq.setRetryPolicy(new
                DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    /*private void GetApiKey(final String Amount, final String id, final String Name, final String duration) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("anything", "anything");

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.PAYMENT_METHOD, params, response -> {
                    Log.d("TAG", "response" + response.toString());
                    try {
                        boolean status = response.getBoolean("status");
                        if (status) {
                            String rzr_pay_key = response.getString("msg");
                            if (rzr_pay_key.length() > 7) {
                                activity.getPaymentMethod(Constant.getString(context, Session.FULL_NAME),
                                        Amount,
                                        Constant.getString(context, Session.EMAIL),
                                        Constant.getString(context, Session.CONTACT),
                                        rzr_pay_key,
                                        "Payment For " + Name + " Membership("+duration+")",
                                        id,
                                        duration);
                            } else Constant.showToast(context, "Something went wrong...", 1);
                        } else {
                            Constant.showToast(context, "Something went wrong... Please Try Again Later!", 1);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> {
                    VolleyLog.d("TAG", "Error: " + error.getMessage());
                    if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                        Constant.showToast(context, context.getResources().getString(R.string.connection_time_out), 1);
                    }
                });
        jsonObjReq.setRetryPolicy(new
                DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }*/

    private void setDescription(String[] descriptions, MYViewHolder holder) {
        for (int i = 0; i < descriptions.length && i < 5; i++) {
            TextView v = (TextView) holder.parentLayout.getChildAt(i);
            v.setText(descriptions[i]);
            v.setVisibility(View.VISIBLE);
            ImageView v2 = (ImageView) holder.parentLayout2.getChildAt(i);
            v2.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public static class MYViewHolder extends RecyclerView.ViewHolder {
        LinearLayout parentLayout;
        LinearLayout parentLayout2;
        TextView price;
        TextView planName;
        TextView planDuration;
        TextView more;
        TextView validity;
        LinearLayout expandLayout;
        Button buy;

        public MYViewHolder(View view) {
            super(view);

            parentLayout = view.findViewById(R.id.tv_lyt);
            parentLayout2 = view.findViewById(R.id.iv_lyt);

            price = view.findViewById(R.id.prices);
            planName = view.findViewById(R.id.plan_name);
            validity = view.findViewById(R.id.duration);
            expandLayout = view.findViewById(R.id.expand_lyt);
            more = view.findViewById(R.id.mn);
            buy = view.findViewById(R.id.buy);
            planDuration = view.findViewById(R.id.planDuration);

        }

    }

}

