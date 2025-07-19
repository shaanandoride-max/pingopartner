package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.google.gson.Gson;
import com.pingo.partner.MultiLanguageApp;
import com.pingo.partner.R;
import com.pingo.partner.adapters.BookingAdapter;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AllBookingActivity extends AppCompatActivity {
    String TAG = "AllBookingActivityData";
    private final List<BookingModel> bookingModels = new ArrayList<>();
    private AllBookingActivity activity;
    private BookingAdapter bookingAdapter;
    private ProgressDialog progressDialog;

    RadioGroup radio;

    RadioButton postBooking, myBooking;
    int selectedTab = 0;
    RecyclerView recyclerView;
    LinearLayout emptyLayout;
    private ProgressBar progressBar;
    private SwipeRefreshLayout refreshLayout;

    private boolean isLoading = false;
    private boolean dataFetchingInProgress = false;
    private int currentBookingSet = 1, totalBookingSet = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_booking);
        activity = this;
        Toolbar toolbar = findViewById(R.id.toolbar);
        postBooking = findViewById(R.id.postBooking);
        myBooking = findViewById(R.id.myBooking);
        radio = findViewById(R.id.radio);
        refreshLayout = findViewById(R.id.swipeRefreshLayout);

        progressBar = findViewById(R.id.progressBar);

        bookingAdapter = new BookingAdapter(bookingModels, activity, null, null, null, true, true);
        bookingAdapter.showStatus(true);
        recyclerView = findViewById(R.id.booking_recyclerview);
        emptyLayout = findViewById(R.id.emptyLayout);
        LinearLayoutManager manager = new LinearLayoutManager(activity);
        recyclerView.setLayoutManager(manager);
//        recyclerView.setHasFixedSize(true);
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
            getSupportActionBar().setTitle("My Booking");
            toolbar.setNavigationOnClickListener(v -> back());
        } catch (Exception e) {
            e.printStackTrace();
        }

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                // ✅ Pagination logic (converted from scrollY logic)
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();

                Log.e(TAG, "isLoading: " + isLoading + " currentBookingSet: " + currentBookingSet
                        + " totalBookingSet: " + totalBookingSet + " LastPage: " + bookingAdapter.isLastPage());

                if (!isLoading && currentBookingSet <= totalBookingSet && !bookingAdapter.isLastPage()) {
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                            && firstVisibleItemPosition >= 0) {
                        Log.d(TAG, "RecyclerView: Triggering loadMoreItems()");
                        loadMoreItems();
                    }
                }
            }
        });


        refreshLayout.setOnRefreshListener(() -> {
            resetDataValues();
            getBookingList(Constant.getString(activity, Session.VENDOR_ID), true, selectedTab == 0);
        });

        radio.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int checkedId) {
                resetDataValues();
//                BaseUrl.hideKeyboard(requireContext(), view);
                if (progressBar.getVisibility() != View.VISIBLE) {
                    progressBar.setVisibility(View.VISIBLE);
                }
                if (checkedId == R.id.postBooking) {
                    postBooking.setBackground(getDrawable(R.drawable.rb_bg_urgent_selected));
                    postBooking.setTextColor(getResources().getColor(R.color.white));
                    myBooking.setBackground(getDrawable(R.drawable.rb_bg_path_unselected));
                    myBooking.setTextColor(getResources().getColor(R.color.black));
                    selectedTab = 0;
                    getBookingList(Constant.getString(activity, Session.VENDOR_ID), true, true);
                } else {
                    myBooking.setBackground(getDrawable(R.drawable.rb_bg_path_selected));
                    myBooking.setTextColor(getResources().getColor(R.color.white));
                    postBooking.setBackground(getDrawable(R.drawable.rb_bg_urgent_unselected));
                    postBooking.setTextColor(getResources().getColor(R.color.black));
                    selectedTab = 1;
                    getBookingList(Constant.getString(activity, Session.VENDOR_ID), true, false);
                }
            }
        });

        if (progressBar.getVisibility() != View.VISIBLE) {
            progressBar.setVisibility(View.VISIBLE);
        }

        getBookingList(Constant.getString(activity, Session.VENDOR_ID), true, false);
    }

    private void loadMoreItems() {
        isLoading = true;
//        bookingAdapter.addLoadingFooter();  // show loading at bottom

        if (!dataFetchingInProgress) {
            new Handler().postDelayed(this::callNextSet, 1500);  // small delay to simulate network
        }
    }

    public void callNextSet() {
        Log.d(TAG, "callNextSet run ");

        if (isLoading) {
//            bookingAdapter.removeLoadingFooter();
            isLoading = false;
        }

        /*bookingAdapter.removeLoadingFooter();
        bookingAdapter.addLoadingFooter();  // show loader for next batch*/

        if (selectedTab == 0) {
            getBookingList(Constant.getString(activity, Session.VENDOR_ID), true, true);
        } else if (selectedTab == 1) {
            getBookingList(Constant.getString(activity, Session.VENDOR_ID), true, false);
        }

        Log.d(TAG, "Requesting page: " + currentBookingSet + " of " + totalBookingSet);
    }

    private void resetDataValues() {
//        listLayout.setVisibility(View.GONE);
        bookingModels.clear();
//        leadsBookedBookingModels.clear();
        bookingAdapter.setLastPage(false);
        bookingAdapter.notifyDataSetChanged();
        currentBookingSet = 1;
        totalBookingSet = 1;
    }

    public void back(){
        Intent mainPage = new Intent(AllBookingActivity.this, MainActivity.class);
        startActivity(mainPage);
        finish();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        back();
    }

    public void getBookingList(String vendorID, boolean isProgress, boolean isPostBooking) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("updated_api_booking", "anything");
        params.put("page", String.valueOf(currentBookingSet));
        if (isPostBooking) {
            params.put("get_post_booking", "fetch");
        }else {
            params.put("get_booking", "fetch");
            params.put("screen", "all");
        }

        params.put("vendor_id", vendorID);
        Log.d(TAG, "getBookingList params : " + params);
        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d(TAG, "getBookingList response : " + response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                totalBookingSet = response.getInt("total_pages");
                currentBookingSet = response.getInt("current_page");
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    ArrayList<BookingModel> tempDataList = new ArrayList<>();
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        if ((isPostBooking && jsonObject.getString("post_by_id").equalsIgnoreCase(vendorID)) ||
                                !isPostBooking && !jsonObject.getString("status").equalsIgnoreCase("vendor_pass")) {
                            Log.e(TAG, "onSuccess: " + jsonObject);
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
                            tempDataList.add(model);
                        }
                    }

                    new Handler(Looper.getMainLooper()).post(() -> {
                        bookingAdapter.removeLoadingFooter(); // ✅ 1. Remove footer

                        int oldSize = bookingModels.size();   // ✅ 2. Take size AFTER removing footer
                        bookingModels.addAll(tempDataList);   // ✅ 3. Add new data
                        bookingAdapter.notifyItemRangeInserted(oldSize, tempDataList.size()); // ✅ 4. Notify range

                        if (currentBookingSet == 1 && !bookingModels.isEmpty()) {
                            showData(); // Only on first page load
                        }

//                        bookingAdapter.removeLoadingFooter();


                        if ((currentBookingSet < totalBookingSet)) {
                            currentBookingSet++;
                            bookingAdapter.addLoadingFooter(); // Add after data is inserted
                        } else {
                            bookingAdapter.setLastPage(true);
                        }

                        isLoading = false;
                    });
                } else {
                    showNoData();
                }
            } catch (JSONException e) {
                Log.d(TAG, "getBookingList Error: " + e.getMessage());
                showNoData();
                e.printStackTrace();
//                throw new RuntimeException(e);
            }
        }, error -> {
            error.printStackTrace();
            showNoData();
            Log.d(TAG, "Volley Error: " + error.getMessage());
            /*if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
            }*/
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void showData(){
        recyclerView.setVisibility(View.VISIBLE);
        emptyLayout.setVisibility(View.GONE);

        if (refreshLayout.isRefreshing()){
            refreshLayout.setRefreshing(false);
        }

        if (progressBar.getVisibility() == View.VISIBLE) {
            progressBar.setVisibility(View.GONE);
        }
    }

    public void showNoData(){
        recyclerView.setVisibility(View.GONE);
        emptyLayout.setVisibility(View.VISIBLE);

        if (progressBar.getVisibility() == View.VISIBLE) {
            progressBar.setVisibility(View.GONE);
        }
    }
}