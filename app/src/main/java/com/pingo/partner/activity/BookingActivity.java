package com.pingo.partner.activity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.pingo.partner.R;
import com.pingo.partner.adapters.BookingAdapter;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.service.AddMoneyToWallet;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookingActivity extends BaseActivity {
    String TAG = "BookingActivityData";
    private BookingActivity activity;
    private final List<BookingModel> bookingModels = new ArrayList<>();
    private BookingAdapter bookingAdapter;
    private ProgressDialog progressDialog;

    @Override
    protected void onResume() {
        super.onResume();
        UserStatusChecker.getInstance(this).startChecking(this, Constant.getString(this, Session.CONTACT), "");
    }

    @Override
    protected void onPause() {
        super.onPause();
        UserStatusChecker.getInstance(this).stopChecking();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);
        activity = this;
        Toolbar toolbar = findViewById(R.id.toolbar);
        bookingAdapter = new BookingAdapter(bookingModels, activity, null, null, null, false, true);
        RecyclerView recyclerView = findViewById(R.id.booking_recyclerview);
        LinearLayoutManager manager = new LinearLayoutManager(activity);
        recyclerView.setLayoutManager(manager);
        recyclerView.setHasFixedSize(true);
        recyclerView.setAdapter(bookingAdapter);
        progressDialog = new ProgressDialog(activity);
        progressDialog.setTitle("Getting Data");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Bookings");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }

        getBookingList(Constant.getString(activity, Session.VENDOR_ID), true);
    }

    private void hideProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    private void showProgressDialog() {
        if (progressDialog != null && !progressDialog.isShowing()) {
            progressDialog.show();
        }
    }

    public void getBookingList(String vendorID, boolean isProgress) {
        progressDialog.setTitle("Getting Data");
        if (isProgress) {
            BaseUrl.showProgressDialog(progressDialog);
        }
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_booking", "fetch");
        params.put("vendor_id", vendorID);
        params.put("updated_api_booking", "anything");
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d("TAG1212", response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    bookingModels.clear();
                    bookingAdapter.notifyDataSetChanged();
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        if (!jsonObject.getString("status").equalsIgnoreCase("booked")) {
                            Log.e("TAGno", "onSuccess: " + jsonObject);
                            BookingModel model = new BookingModel();
                            model.setId(jsonObject.getString("id"));
                            model.setStatus(jsonObject.getString("status"));
                            model.setBooking_from(jsonObject.getString("booking_from"));
                            model.setBooking_to(jsonObject.getString("booking_to"));
                            model.setPickup_date(jsonObject.getString("pickup_date"));
                            model.setPickup_time(jsonObject.getString("pickup_time"));
                            model.setPickup_address(jsonObject.getString("pickup_address"));
                            model.setPrice(jsonObject.getString("price"));
                            model.setCab_type(jsonObject.getString("cab_type"));
                            model.setTrip_type(jsonObject.getString("trip_type"));
                            model.setToll_tax(jsonObject.getString("toll_tax"));
                            model.setDriver_id(jsonObject.getString("driver_id"));
                            model.setDrop_date(jsonObject.getString("drop_date"));
                            model.setCab_id(jsonObject.getString("cab_id"));
                            model.setAdmin_commission(jsonObject.getString("admin_commission"));
                            if (jsonObject.has("accept_time"))
                                model.setAccept_Time(jsonObject.getString("accept_time"));

                            if (jsonObject.has("booking_days"))
                                model.setNo_of_days(jsonObject.getString("booking_days"));

                            if (jsonObject.has("number_of_passenger"))
                                model.setNo_of_people(jsonObject.getString("number_of_passenger"));

                            if (jsonObject.has("booking_hrs"))
                                model.setBooking_hrs(jsonObject.getString("booking_hrs"));

                            if (jsonObject.has("distance"))
                                model.setDistance(jsonObject.getString("distance"));

                            if (jsonObject.has("tax"))
                                model.setTax(jsonObject.getString("tax"));

                            if (jsonObject.has("cab_image"))
                                model.setCab_img(jsonObject.getString("cab_image"));
                            if (jsonObject.has("luggage"))
                                model.setLuggage(jsonObject.getString("luggage"));

                            if (jsonObject.has("remark"))
                                model.setRemark(jsonObject.getString("remark"));


                            if (jsonObject.has("cab_image"))
                                model.setCab_img(jsonObject.getString("cab_image"));
                            if (jsonObject.has("luggage"))
                                model.setLuggage(jsonObject.getString("luggage"));

                            model.setBookingOwnerType("Pingo");
                            bookingModels.add(model);
                        }
                    }
                    bookingAdapter.notifyDataSetChanged();
                } else {
                    Constant.showToast(activity, response.getString("message"), 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void CancelAssignBooking(final String id, final String leftAmount, final String adminCommision, final String perchantAmount) {
        progressDialog.setTitle("Updating Data");
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("update_booking", "upd");
        params.put("booking_id", id);
        params.put("status", "cancelled");
        params.put("updated_api_booking", "anything");
        params.put("vendor_id", Constant.getString(activity, Session.VENDOR_ID));

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d(TAG, response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    Constant.showToast(activity, "Cancelled Successfully...", 1);
                    int total_amount = Integer.parseInt(leftAmount) + Integer.parseInt(adminCommision);
                    Log.e(TAG, "onClick: balanceLeft" + total_amount);
                    Constant.setString(activity, Session.WALLET_AMOUNT, String.valueOf(total_amount));
                    Intent serviceIntent = new Intent(activity, AddMoneyToWallet.class);
                    serviceIntent.putExtra("points", Constant.getString(activity, Session.WALLET_AMOUNT));
                    serviceIntent.putExtra("action", "Refund Admin Commission Amount for Booking Id: " + id);
                    serviceIntent.putExtra("txn_type", "credit");
                    serviceIntent.putExtra("txn_amount", adminCommision);
                    activity.startService(serviceIntent);

                    Intent serviceIntent1 = new Intent(activity, AddMoneyToWallet.class);
                    serviceIntent1.putExtra("points", Constant.getString(activity, Session.WALLET_AMOUNT));
                    serviceIntent1.putExtra("action", "Cut Amount for cancelling Booking Id: " + id);
                    serviceIntent1.putExtra("txn_type", "debit");
                    serviceIntent1.putExtra("txn_amount", perchantAmount);
                    activity.startService(serviceIntent1);

                    getBookingList(Constant.getString(activity, Session.VENDOR_ID), false);
                } else {
                    Constant.showToast(activity, "Not Updated Try Again...", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }


    public void AcceptRejectBooking(final String id, final boolean isAccept, final String adminCommision) {
        progressDialog.setTitle("Updating Data");
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("updated_api_booking", "anything");
        params.put("update_booking", "upd");
        params.put("booking_id", id);
        params.put("vendor_id", Constant.getString(activity, Session.VENDOR_ID));
        if (isAccept) {
            params.put("status", "confirmed");
        } else {
            params.put("status", "cancelled");
        }

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d("TAG", response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    if (isAccept) {
                        Constant.showToast(activity, "Accept Successfully...", 1);
                        int UserAmount = Integer.parseInt(Constant.getString(activity, Session.WALLET_AMOUNT));
                        Log.e("TAG", "onResponse: " + UserAmount);
                        int balanceLeft = UserAmount - Integer.parseInt(adminCommision);
                        Log.e("TAG", "onResponse: " + balanceLeft);
                        Constant.setString(activity, Session.WALLET_AMOUNT, String.valueOf(balanceLeft));
                        Intent serviceIntent = new Intent(activity, AddMoneyToWallet.class);
                        serviceIntent.putExtra("points", Constant.getString(activity, Session.WALLET_AMOUNT));
                        serviceIntent.putExtra("action", "Admin Commission Amount for booking id: " + id);
                        serviceIntent.putExtra("txn_type", "debit");
                        serviceIntent.putExtra("txn_amount", adminCommision);
                        activity.startService(serviceIntent);
                    } else {
                        Constant.showToast(activity, "Reject Successfully...", 1);
                    }
                    getBookingList(Constant.getString(activity, Session.VENDOR_ID), false);
                } else {
                    if (response.getString("message").equalsIgnoreCase("This Booking is Already Assign to Another Vendor")) {
                        Constant.showToast(activity, response.getString("message"), 1);
                        getBookingList(Constant.getString(activity, Session.VENDOR_ID), false);
                        return;
                    }
                    Constant.showToast(activity, "Not Updated Try Again...", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                VolleyLog.d("TAG", "Error: " + error.getMessage());
                BaseUrl.hideProgressDialog(progressDialog);
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
                }
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

}