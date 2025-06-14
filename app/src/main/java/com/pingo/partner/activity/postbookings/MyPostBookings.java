package com.pingo.partner.activity.postbookings;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.google.gson.Gson;
import com.pingo.partner.R;
import com.pingo.partner.adapters.BookingAdapter;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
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

public class MyPostBookings extends BaseActivity {

    String TAG = "MyPostBookings";

    private final List<BookingModel> bookingModels = new ArrayList<>();
    private MyPostBookings activity;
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
        setContentView(R.layout.activity_post_booking);
        activity = this;
        Toolbar toolbar = findViewById(R.id.toolbar);
        bookingAdapter = new BookingAdapter(bookingModels, activity, null, null, null, true, true);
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
            getSupportActionBar().setTitle("My Post Booking");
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
        params.put("updated_api_booking", "anything");
        params.put("get_post_booking", "fetch");
        params.put("vendor_id", vendorID);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d(TAG, "get_post_booking response : " + response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    bookingModels.clear();
                    bookingAdapter.notifyDataSetChanged();
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        if (jsonObject.getString("post_by_id").equalsIgnoreCase(vendorID)) {
                            Log.e("TAG", "onSuccess: " + jsonObject);
                            BookingModel model = new Gson().fromJson(jsonObject.toString(), BookingModel.class);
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
                            if (jsonObject.has("tax")) model.setTax(jsonObject.getString("tax"));
                            if (jsonObject.has("remark"))
                                model.setRemark(jsonObject.getString("remark"));
                            if (jsonObject.has("post_by_id"))
                                model.setPost_by_id(jsonObject.getString("post_by_id"));
                            if (jsonObject.has("cab_image"))
                                model.setCab_img(jsonObject.getString("cab_image"));
                            if (jsonObject.has("luggage"))
                                model.setLuggage(jsonObject.getString("luggage"));
                            if (jsonObject.has("night_charge"))
                                model.setNight_charge(jsonObject.getString("night_charge"));
                            if (jsonObject.has("parking"))
                                model.setParking(jsonObject.getString("parking"));
                            if (jsonObject.has("extra_price"))
                                model.setExtra_price(jsonObject.getString("extra_price"));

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
                throw new RuntimeException(e);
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
}