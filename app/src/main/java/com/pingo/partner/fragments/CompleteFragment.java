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
import android.widget.RelativeLayout;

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

public class CompleteFragment extends Fragment {

    String TAG = "CompleteFragmentData";
    private final List<BookingModel> bookingModels = new ArrayList<>();
    private BookingAdapter bookingAdapter;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout refreshLayout;
    private Context mcontext;
    // TODO: Rename and change types of parameters
    private RelativeLayout pendingText;
    private ProgressDialog progressDialog;

    private boolean isLoading = false;
    private boolean dataFetchingInProgress = false;
    private int currentBookingSet = 1, totalBookingSet = 1;

    public CompleteFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_complete, container, false);
        mcontext = getContext();
        bookingAdapter = new BookingAdapter(bookingModels, mcontext, null, null, null, false, false);
        recyclerView = view.findViewById(R.id.recyclerviewhome);
        refreshLayout = view.findViewById(R.id.swipeRefreshLayout);

        progressDialog = BaseUrl.createProgressDialog(getContext());

        LinearLayoutManager manager = new LinearLayoutManager(mcontext);
        recyclerView.setLayoutManager(manager);
        pendingText = view.findViewById(R.id.complete_text);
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
        refreshLayout.setOnRefreshListener(() -> {
            resetDataValues();
            getBookingList(Constant.getString(mcontext, Session.VENDOR_ID));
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
        params.put("get_booking", "fetch");
        params.put("vendor_id", string);
        params.put("updated_api_booking", "anything");
        params.put("screen", "completed");
        params.put("page", String.valueOf(currentBookingSet));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, new Response.Listener<JSONObject>() {

            @Override
            public void onResponse(JSONObject response) {
                Log.d(TAG, "getBookingList response: " + response.toString());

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
                            if (jsonObject.getString("status").equalsIgnoreCase("completed")) {
                                Log.d(TAG, "getBookingList jsonObject: " + jsonObject);
                                BookingModel model = new Gson().fromJson(jsonObject.toString(), BookingModel.class);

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
                    BaseUrl.hideProgressDialog(progressDialog);
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                setListAdapter();
                error.printStackTrace();
                BaseUrl.hideProgressDialog(progressDialog);
                refreshLayout.setRefreshing(false);
                VolleyLog.d("TAG", "Error: " + error.getMessage());
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(mcontext, getResources().getString(R.string.connection_time_out), 1);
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