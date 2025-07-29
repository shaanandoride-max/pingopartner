package com.pingo.partner.fragments;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.google.gson.Gson;
import com.pingo.partner.R;
import com.pingo.partner.adapters.BookingAdapter;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.MultiLanguageApp;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RejectFragment extends Fragment {
    String TAG = "RejectFragmentData";
    private final List<BookingModel> bookingModels = new ArrayList<>();
    private BookingAdapter bookingAdapter;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout refreshLayout;
    private Context mcontext;
    private LinearLayout pendingText;

    private ProgressDialog progressDialog;

    private boolean isLoading = false;
    private boolean dataFetchingInProgress = false;
    private int currentBookingSet = 1, totalBookingSet = 1;

    public RejectFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_reject, container, false);
        mcontext = getContext();
        progressDialog = BaseUrl.createProgressDialog(getContext());
        bookingAdapter = new BookingAdapter(bookingModels, mcontext, null, null, null, false, false);
        recyclerView = view.findViewById(R.id.recyclerviewhome);
        refreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        pendingText = view.findViewById(R.id.reject_text);
        LinearLayoutManager manager = new LinearLayoutManager(mcontext);
        recyclerView.setLayoutManager(manager);
        recyclerView.setAdapter(bookingAdapter);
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

        refreshLayout.setRefreshing(true);
        refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                resetDataValues();
                getBookingList(Constant.getString(mcontext, Session.VENDOR_ID));
            }
        });


        getBookingList(Constant.getString(mcontext, Session.VENDOR_ID));
        return view;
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

        getBookingList(Constant.getString(mcontext, Session.VENDOR_ID));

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

    private void getBookingList(String string) {
        if (currentBookingSet == 1) {
            BaseUrl.showProgressDialog(progressDialog);
        }
        String tag_json_obj = "json_login_req";
        pendingText.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);
        Map<String, String> params = new HashMap<String, String>();
        params.put("updated_api_booking", "anything");
        params.put("get_booking", "fetch");
        params.put("vendor_id", string);
        params.put("screen", "rejected");
        params.put("page", String.valueOf(currentBookingSet));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                Log.d("TAG", response.toString());

                try {
                    refreshLayout.setRefreshing(false);
                    totalBookingSet = response.getInt("total_pages");
                    currentBookingSet = response.getInt("current_page");
                    boolean status = response.getBoolean("status");
                    if (status) {
                        bookingModels.clear();
                        bookingAdapter.notifyDataSetChanged();
                        JSONArray jsonArray = response.getJSONArray("0");
                        ArrayList<BookingModel> tempDataList = new ArrayList<>();
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            if (jsonObject.getString("status").equalsIgnoreCase("cancelled")) {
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
                                model.setCab_id(jsonObject.getString("cab_id"));
                                model.setDrop_date(jsonObject.getString("drop_date"));
                                model.setAdmin_commission(jsonObject.getString("admin_commission"));
                                model.setTax(jsonObject.getString("tax"));
                                if (jsonObject.has("accept_time")) model.setAccept_Time(jsonObject.getString("accept_time"));
                                if (jsonObject.has("booking_days")) model.setNo_of_days(jsonObject.getString("booking_days"));
                                if (jsonObject.has("number_of_passenger")) model.setNo_of_people(jsonObject.getString("number_of_passenger"));
                                if (jsonObject.has("booking_hrs")) model.setBooking_hrs(jsonObject.getString("booking_hrs"));
                                if (jsonObject.has("distance")) model.setDistance(jsonObject.getString("distance"));
                                if (jsonObject.has("remark")) model.setRemark(jsonObject.getString("remark"));
                                if (jsonObject.has("cab_image")) model.setCab_img(jsonObject.getString("cab_image"));
                                if (jsonObject.has("luggage")) model.setLuggage(jsonObject.getString("luggage"));
                                if (jsonObject.has("night_charge")) model.setNight_charge(jsonObject.getString("night_charge"));
                                if (jsonObject.has("parking")) model.setParking(jsonObject.getString("parking"));
                                if (jsonObject.has("extra_price")) model.setExtra_price(jsonObject.getString("extra_price"));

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
                                setListAdapter(); // Only on first page load
                            }

                            if ((currentBookingSet < totalBookingSet)) {
                                currentBookingSet++;
                                bookingAdapter.addLoadingFooter(); // Add after data is inserted
                            } else {
                                bookingAdapter.setLastPage(true);
                            }

                            isLoading = false;
                        });


                    } else {
                        setListAdapter();
                    }
                } catch (JSONException e) {
                    setListAdapter();
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                setListAdapter();
                refreshLayout.setRefreshing(false);
                VolleyLog.d("TAG", "Error: " + error.getMessage());
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void setListAdapter(){
        if (bookingModels.isEmpty()) {
            pendingText.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            pendingText.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
        BaseUrl.hideProgressDialog(progressDialog);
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

}