package com.pingo.partner.fragments;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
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
import com.pingo.partner.service.AddMoneyToWallet;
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

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AcceptedFragment#newInstance} factory method to
 * create an instance of this fragment.
 * @noinspection ALL, CallToPrintStackTrace, CallToPrintStackTrace, CallToPrintStackTrace, CallToPrintStackTrace, CallToPrintStackTrace, CallToPrintStackTrace, CallToPrintStackTrace, CallToPrintStackTrace
 */
public class AcceptedFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private final List<BookingModel> bookingModels = new ArrayList<>();

    int listCount = 0;

    private BookingAdapter bookingAdapter;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout refreshLayout;
    private Context mcontext;
    private LinearLayout pendingText;
    private ProgressDialog progressDialog;

    private boolean isLoading = false;
    private boolean dataFetchingInProgress = false;
    private int currentBookingSet = 1, totalBookingSet = 1;

    String TAG = "AcceptedFragmentData";

    public AcceptedFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_accepted, container, false);
        mcontext = getContext();
        bookingAdapter = new BookingAdapter(bookingModels, mcontext, null, null, this, false, false);

        progressDialog = BaseUrl.createProgressDialog(getContext());

        recyclerView = view.findViewById(R.id.recyclerviewhome);
        refreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        pendingText = view.findViewById(R.id.accept_text);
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
        refreshLayout.setOnRefreshListener(() -> {
            resetDataValues();
            getBookingList(Constant.getString(mcontext, Session.VENDOR_ID), true);
        });

        getBookingList(Constant.getString(mcontext, Session.VENDOR_ID), true);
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

        getBookingList(Constant.getString(mcontext, Session.VENDOR_ID), true);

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



    public void getBookingList(String string, boolean b) {
        if (currentBookingSet == 1) {
            BaseUrl.showProgressDialog(progressDialog);
        }
        String tag_json_obj = "json_login_req";
//        getCabZ4youBookingLiat();
        pendingText.setVisibility(View.GONE);
        if (b) {
            refreshLayout.setRefreshing(true);
            recyclerView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.GONE);
        }
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_booking", "fetch");
        params.put("vendor_id", string);
        params.put("updated_api_booking", "anything");
        params.put("screen", "accepted");
        params.put("page", String.valueOf(currentBookingSet));
        Log.e(TAG, "getBookingList: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.BOOKING_API, params, response -> {
            Log.d(TAG, response.toString());
            try {
                refreshLayout.setRefreshing(false);
                totalBookingSet = response.getInt("total_pages");
                currentBookingSet = response.getInt("current_page");
                boolean status = response.getBoolean("status");
                if (status) {
                    bookingModels.clear();
                    JSONArray jsonArray = response.getJSONArray("0");
                    ArrayList<BookingModel> tempDataList = new ArrayList<>();
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        if (jsonObject.getString("status").equalsIgnoreCase("confirmed")) {
                            Log.e("TAG", "onSuccess: " + jsonObject);
                            BookingModel model = new Gson().fromJson(jsonObject.toString(), BookingModel.class);

                            if (model.getVendor_id().equalsIgnoreCase(new Session(getActivity()).getUserDetails().get(Session.VENDOR_ID))) {
                                model.setBookingOwnerType("Pingo");
                                tempDataList.add(model);
                            }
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

//                        bookingAdapter.removeLoadingFooter();


                        if ((currentBookingSet < totalBookingSet)) {
                            currentBookingSet++;
                            bookingAdapter.addLoadingFooter(); // Add after data is inserted
                        } else {
                            bookingAdapter.setLastPage(true);
                        }

                        isLoading = false;
                    });

                }else {
                    setListAdapter();
                }
            } catch (JSONException e) {
                setListAdapter();
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            BaseUrl.hideProgressDialog(progressDialog);
            refreshLayout.setRefreshing(false);
            VolleyLog.d("TAG", "Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(1000 * 20, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void getCabZ4youBookingLiat() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_url", "fetch");
        Log.e(TAG, "getCabZ4youBookingLiat: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.OTHER_API, params, response -> {
            Log.d("RESPONSE", response.toString());
            System.out.println("BOOKING RESPONSE: "+response);



            try {
                boolean status = response.getBoolean("status");
                if (status) {

                    // Parse the 'output' array
                    JSONArray outputArray = response.getJSONArray("output");
                    for (int i = 0; i < outputArray.length(); i++) {
                        JSONObject outputObject = outputArray.getJSONObject(i);
                        if (outputObject.has("booking")) {
                            // Save booking data in a string
                            String bookingUrl = outputObject.getString("booking");
                            String baseUrl = outputObject.getString("api_url");

                            getOtherAppsBookings(baseUrl, bookingUrl);
                        }

                    }

                } else {
                    Constant.showToast(getActivity(), response.getString("message"), 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);

    }

    public void getOtherAppsBookings(String baseUrl, String bookingUrl){
        String tag_json_obj1 = "json_other_api_req";
        Map<String, String> params1 = new HashMap<String, String>();
        params1.put("get_booking", "fetch");
        params1.put("vendor_type", "anything");
        params1.put("vendor_id", Constant.getString(getActivity(), Session.VENDOR_ID));
        params1.put("screen", "accepted");
        params1.put("company_type", getString(R.string.company_type));
        Log.e(TAG, "other_api: " + params1);

        CustomVolleyJsonRequest jsonObjReq1 = new CustomVolleyJsonRequest(Request.Method.POST,
                bookingUrl, params1, response1 -> {

            Log.d(TAG, "other_api response:-" + response1.toString());

            try {
                boolean otherApiStatus = response1.getBoolean("status");
                if (otherApiStatus) {
                    JSONArray jsonArray = response1.getJSONArray("0");
                    for (int bookingItmes = 0; bookingItmes < jsonArray.length(); bookingItmes++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(bookingItmes);
                        if (jsonObject.getString("status").equalsIgnoreCase("confirmed")) {
                            BookingModel model = new Gson().fromJson(jsonObject.toString().replaceAll("\\n",""), BookingModel.class);
                            model.setBookingOwnerType("CabZ");
                            model.setImage(baseUrl+model.getImage());
                            bookingModels.add(model);
                        }
                    }
                    if (bookingModels.isEmpty() || bookingModels.size() > listCount){
                        setListAdapter();
                    }
                } else {
                    Constant.showToast(getActivity(), response1.getString("message"), 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
        });
        jsonObjReq1.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq1, tag_json_obj1);
    }

    public void setListAdapter(){
        listCount = bookingModels.size();
        if (bookingModels.isEmpty()) {
            pendingText.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            pendingText.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
        BaseUrl.hideProgressDialog(progressDialog);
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
        params.put("vendor_id", Constant.getString(mcontext, Session.VENDOR_ID));

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.BOOKING_API, params, response -> {
            Log.d("TAG", response.toString());

            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    Constant.showToast(mcontext, "Cancelled Successfully...", 1);
                    int total_amount = Integer.parseInt(leftAmount) + Integer.parseInt(adminCommision);
                    Log.e("TAG", "onClick: balanceLeft" + total_amount);
                    Constant.setString(mcontext, Session.WALLET_AMOUNT, String.valueOf(total_amount));
                    Intent serviceIntent = new Intent(mcontext, AddMoneyToWallet.class);
                    serviceIntent.putExtra("points", Constant.getString(mcontext, Session.WALLET_AMOUNT));
                    serviceIntent.putExtra("action", "Refund Admin Commission Amount for booking ID: " + id);
                    serviceIntent.putExtra("txn_type", "credit");
                    serviceIntent.putExtra("txn_amount", adminCommision);
                    mcontext.startService(serviceIntent);


                    Intent serviceIntent1 = new Intent(mcontext, AddMoneyToWallet.class);
                    serviceIntent1.putExtra("points", Constant.getString(mcontext, Session.WALLET_AMOUNT));
                    serviceIntent1.putExtra("action", "Cut Amount for cancelling booking id: " + id);
                    serviceIntent1.putExtra("txn_type", "debit");
                    serviceIntent1.putExtra("txn_amount", perchantAmount);
                    mcontext.startService(serviceIntent1);

                    resetDataValues();
                    getBookingList(Constant.getString(mcontext, Session.VENDOR_ID), false);
                   /* if (getActivity() != null) {
                        ((MainActivity) getActivity()).updatenavigationHeader();
                    }*/
                } else {
                    Constant.showToast(mcontext, "Not Updated Try Again...", 1);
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
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(1000 * 30, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

}