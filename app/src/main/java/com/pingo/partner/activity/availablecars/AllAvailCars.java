package com.pingo.partner.activity.availablecars;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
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
import com.pingo.partner.R;
import com.pingo.partner.adapters.AvailAdapter;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.AvailModel;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AllAvailCars extends BaseActivity {
    String  TAG = "AllAvailCarsData";
    private final List<AvailModel> bookingModels = new ArrayList<>();
    private AllAvailCars activity;
    private AvailAdapter avalAdapter;
    private RecyclerView recyclerView;
    private LinearLayout pendingText;
    RadioButton all_posts;
    RadioButton my_posts;
    ProgressBar progressBar;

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
        setContentView(R.layout.activity_all_avail_cars);
        activity = this;
        Toolbar toolbar = findViewById(R.id.toolbar);


        progressBar = findViewById(R.id.progressBar);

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
            getSupportActionBar().setTitle("Available Cars");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }
        setPathRadio();
        getCarList("get_all_avail_cars", Constant.getString(activity, Session.VENDOR_ID), true, false);
    }

    public void hideProgress(ProgressBar progressBar) {
        if (progressBar.getVisibility() == View.VISIBLE) {
            progressBar.setVisibility(View.GONE);
            /*new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    progressBar.setVisibility(View.GONE);
                } catch (Exception e) {
                    Log.d("BaseUrlData", "hideProgressDialog Error:- " + e.getMessage());
                }
            }, 1000); // 2-second delay*/

        }
    }

    public void showProgress(ProgressBar progressBar) {
        if (progressBar.getVisibility() != View.VISIBLE) {
            progressBar.setVisibility(View.VISIBLE);
        }
        pendingText.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);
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
            getCarList("get_avail_cars", Constant.getString(activity, Session.VENDOR_ID), true, true);
        } else {
            all_posts.setBackground(getDrawable(R.drawable.rb_bg_path_selected));
            my_posts.setBackground(null);
            getCarList("get_all_avail_cars", Constant.getString(activity, Session.VENDOR_ID), true, false);
        }
    }

    public void getCarList(String txt, String vendorID, boolean isProgress, boolean my_vehicle) {
        if (isProgress) {
            showProgress(progressBar);
        }
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put(txt, "fetch");
        params.put("vendor_id", vendorID);
        Log.d(TAG, "getCarList getParams : " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.AVAIL_API, params, response -> {
            Log.e(TAG, "getCarList1 response : " + response.toString());
            try {
                hideProgress(progressBar);
                bookingModels.clear();
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        Log.e("TAGscds", "onSuccess: " + jsonObject);
                        AvailModel model = new AvailModel();
                        model.setVehicle_id(jsonObject.getString("vehicle_id"));
                        model.setId(jsonObject.getString("id"));
                        model.setStatus(jsonObject.getString("status"));
                        model.setBooking_from(jsonObject.getString("from"));
                        model.setBooking_to(jsonObject.getString("to"));
                        model.setPickup_date(jsonObject.getString("date"));
                        model.setPickup_time(jsonObject.getString("time"));
                        model.setCab_type(jsonObject.getString("cab_type"));

                        model.setHidecancelclose(jsonObject.getString("status").equalsIgnoreCase("close") || jsonObject.getString("status").equalsIgnoreCase("cancel"));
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
                        if (jsonObject.has("contact"))
                            model.setContact(jsonObject.getString("contact"));
                        bookingModels.add(model);
                    }
                } else {
//                    Constant.showToast(activity, response.getString("message"), 1);
                }
                avalAdapter = new AvailAdapter(bookingModels, activity, null, null, null, my_vehicle, true);
                recyclerView.setAdapter(avalAdapter);
                if (bookingModels.isEmpty()) {
                    pendingText.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    pendingText.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                }
                hideProgress(progressBar);
            } catch (JSONException e) {
                hideProgress(progressBar);
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            hideProgress(progressBar);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void goToNextActivty() {
        this.overridePendingTransition(R.anim.enter, R.anim.exit);
        Constant.goToNextActivity(activity, AvailNewCar.class);
    }
}