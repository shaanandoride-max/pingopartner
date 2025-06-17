package com.pingo.partner.activity.postbookings;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.google.android.material.button.MaterialButton;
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

public class AllPostBookings extends BaseActivity {

    String TAG = "AllPostBookingsData";

    private final List<BookingModel> bookingModels = new ArrayList<>();
    private AllPostBookings activity;
    private BookingAdapter bookingAdapter;
    private RecyclerView recyclerView;
    private LinearLayout pendingText;
    private ProgressDialog progressDialog;
    RadioButton all_posts;
    RadioButton my_posts;

    private Handler handler = new Handler();
    private Runnable runnable;

    String postBookingView = "active";


    @Override
    protected void onResume() {
        super.onResume();
        // Start the runnable task
        handler.post(runnable);
        UserStatusChecker.getInstance(this).startChecking(this, Constant.getString(this, Session.CONTACT), "");
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Stop the runnable task
        handler.removeCallbacks(runnable);UserStatusChecker.getInstance(this).stopChecking();

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up the handler to avoid memory leaks
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_post_booking);
        activity = this;

        progressDialog = new ProgressDialog(activity);
        progressDialog.setTitle("Updating Data");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);

        Toolbar toolbar = findViewById(R.id.toolbar);
        MaterialButton post_new_btn = findViewById(R.id.post_new_btn);
        post_new_btn.setOnClickListener(view -> goToNextActivty());
        recyclerView = findViewById(R.id.booking_recyclerview);
        pendingText = findViewById(R.id.accept_text);
        LinearLayoutManager manager = new LinearLayoutManager(activity);
        recyclerView.setLayoutManager(manager);
        recyclerView.setHasFixedSize(true);

        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Post Bookings");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }
        setPathRadio();
        getBookingList(postBookingView, Constant.getString(AllPostBookings.this, Session.VENDOR_ID), true);
    }

    private void setPathRadio() {
        my_posts = findViewById(R.id.my_posts);
        all_posts = findViewById(R.id.all_posts);
        RadioGroup radioGroup = findViewById(R.id.radio);
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> onCheckedChanged(checkedId));
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void onCheckedChanged(int checkedId) {
        if (checkedId == R.id.my_posts) {
            my_posts.setBackground(getDrawable(R.drawable.rb_bg_urgent_selected));
            all_posts.setBackground(null);
            postBookingView = "other";
            getBookingList(postBookingView, Constant.getString(activity, Session.VENDOR_ID), true);
        } else {
            all_posts.setBackground(getDrawable(R.drawable.rb_bg_path_selected));
            my_posts.setBackground(null);
            postBookingView = "active";
            getBookingList(postBookingView, Constant.getString(activity, Session.VENDOR_ID), true);
        }
    }

    private void hideProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (progressDialog != null && progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            }, 1000); // 2-second delay
        }
    }

    private void showProgressDialog() {
        if (progressDialog != null && !progressDialog.isShowing()) {
            progressDialog.show();
        }
    }

    public void getBookingList(String bookingView, String vendorID, boolean isProgress) {

        Log.d(TAG, "bookingView : " + bookingView);

        progressDialog.setTitle("Getting Data");
        if (isProgress) {
            BaseUrl.showProgressDialog(progressDialog);
        }
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("updated_api_booking", "anything");
        params.put("get_post_booking", "fetch");
        params.put("vendor_id", vendorID);
        Log.d(TAG,  String.valueOf(params));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            try {
                handler.removeCallbacks(runnable);
                handler.removeCallbacksAndMessages(null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            Log.d(TAG, "get_all_post_booking response : " + response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                bookingModels.clear();
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        if (bookingView.equalsIgnoreCase("active") &&
                                (jsonObject.getString("status").equalsIgnoreCase("vendor_pass") ||
                                jsonObject.getString("status").equalsIgnoreCase("confirmed")))
                        {
                            BookingModel model = new Gson().fromJson(jsonObject.toString(), BookingModel.class);
                            model.setBookingOwnerType("Pingo");
                            bookingModels.add(model);
                        }
                        if (bookingView.equalsIgnoreCase("other") &&
                                (jsonObject.getString("status").equalsIgnoreCase("booked") ||
                                jsonObject.getString("status").equalsIgnoreCase("cancelled") ||
                                jsonObject.getString("status").equalsIgnoreCase("completed"))){
                            BookingModel model = new Gson().fromJson(jsonObject.toString(), BookingModel.class);
                            model.setBookingOwnerType("Pingo");
                            bookingModels.add(model);
                        }
                           /* model.setId(jsonObject.getString("id"));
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
                                model.setExtra_price(jsonObject.getString("extra_price"));*/
                        }
                } else {
//                    Constant.showToast(activity, response.getString("message"), 1);
                }
                bookingAdapter = new BookingAdapter(bookingModels, activity, null, null, null, true, true);
                recyclerView.setAdapter(bookingAdapter);
                if (bookingModels.isEmpty()) {
                    pendingText.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    pendingText.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d(TAG, "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
            }
            // Initialize the runnable task
            runnable = new Runnable() {
                @Override
                public void run() {
                    try {
                        getBookingList(postBookingView, Constant.getString(AllPostBookings.this, Session.VENDOR_ID), true);
                        handler.postDelayed(this, 3000); // Re-run every 3 seconds
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            // Start the runnable task initially
            handler.post(runnable);

        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void goToNextActivty(){
        this.overridePendingTransition(R.anim.enter, R.anim.exit);
        Constant.goToNextActivity(activity, PostNewRide.class);
        finish();
    }
}