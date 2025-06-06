package com.pingo.partner.fragments;

import android.annotation.SuppressLint;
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
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;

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
import com.pingo.partner.util.MultiLanguageApp;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NewFragment extends Fragment {

    private final List<BookingModel> bookingModels = new ArrayList<>();
    private BookingAdapter bookingAdapter;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout refreshLayout;
    private Context activity;
    private ProgressDialog progressDialog;
    private NewFragment fragment;
    private RelativeLayout pendingText;
    LinearLayout listLayout;

    String TAG = "NewFragmentData";

    RadioButton allBooking, leadsBooking;
    int listCount = 0;
    int selectedTab = 0;

    RadioGroup radio;

    public NewFragment() {
        // Required empty public constructor
    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_new, container, false);
        activity = getActivity();

        if (activity != null) {
            progressDialog = new ProgressDialog(getContext());
            progressDialog.setTitle("Updating Data");
            progressDialog.setMessage("Please Wait...");
            progressDialog.setCancelable(false);
            progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        }

        fragment = this;
        bookingAdapter = new BookingAdapter(bookingModels, activity, null, fragment, null, false, false, true);
        recyclerView = view.findViewById(R.id.recyclerviewhome);
        pendingText = view.findViewById(R.id.pending_text);
        refreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        listLayout = view.findViewById(R.id.listLayout);
        radio = view.findViewById(R.id.radio);
        allBooking = view.findViewById(R.id.allBooking);
        leadsBooking = view.findViewById(R.id.leadsBooking);

        LinearLayoutManager manager = new LinearLayoutManager(activity);
        recyclerView.setLayoutManager(manager);
        recyclerView.setAdapter(bookingAdapter);
        refreshLayout.setRefreshing(true);
        refreshLayout.setOnRefreshListener(() -> {
            getBookingList(Constant.getString(activity, Session.VENDOR_ID));
        });

        radio.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int checkedId) {
//                BaseUrl.hideKeyboard(requireContext(), view);
                if (checkedId == R.id.allBooking) {
                    allBooking.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_path_selected));
                    leadsBooking.setBackground(null);
                    selectedTab = 0;
                    getBookingList(Constant.getString(activity, Session.VENDOR_ID));
                } else {
                    leadsBooking.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_urgent_selected));
                    allBooking.setBackground(null);
                    selectedTab = 1;
                    getLeadsBookingList();
                }
                Constant.setString(getContext(), Session.SELECTED_TAB_CHAT_FRAGMENT, String.valueOf(selectedTab));
//                getVendorList();
            }
        });

        getBookingList(Constant.getString(activity, Session.VENDOR_ID));
        return view;
    }

    private void getBookingList(String string) {
        BaseUrl.showProgressDialog(progressDialog);
        bookingModels.clear();
        listCount = 0;
        getCabZ4youBookingLiat();
        String tag_json_obj = "json_login_req";
       /* pendingText.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);*/
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_booking", "fetch");
        params.put("vendor_id", string);
        Log.e("TAG", "getBookingList: " + params);
        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d(TAG, " getBookingList:- "+response.toString());
            try {
                if (refreshLayout != null) {
                    refreshLayout.setRefreshing(false);
                }
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
//                        if (jsonObject.getString("status").equalsIgnoreCase("vendor_pass")) {
//                                if (jsonObject.getString("status") != null) {
                        BookingModel model = new Gson().fromJson(jsonObject.toString(), BookingModel.class);
                        /*model.setId(jsonObject.getString("id"));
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

//                        model.setLeadsBooking(false);

//                        Log.e("12e4",jsonObject.getString("status"));
//                        if (jsonObject.getString("status").equals("")){
//
//                        }
                        if (jsonObject.has("image"))
                            model.setImage(jsonObject.getString("image"));
                        if (jsonObject.has("accept_time"))
                            model.setAccept_Time(jsonObject.getString("accept_time"));
                        if (jsonObject.has("booking_days"))
                            model.setNo_of_days(jsonObject.getString("booking_days"));
                        if (jsonObject.has("number_of_passenger"))
                            model.setNo_of_people(jsonObject.getString("number_of_passenger"));
                        if (jsonObject.has("booking_hrs"))
                            model.setBooking_hrs(jsonObject.getString("booking_hrs"));

                        if (jsonObject.has("bidding_id")) {
                            model.setBidding_id(jsonObject.getString("bidding_id"));
                        }
                        if (jsonObject.has("distance"))
                            model.setDistance(jsonObject.getString("distance"));
                        if (jsonObject.has("remark"))
                            model.setRemark(jsonObject.getString("remark"));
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

                        if (model.getStatus().equalsIgnoreCase("confirmed")|| model.getStatus().equalsIgnoreCase("vendor_pass")){
                            Log.d(TAG, "onSuccess: " + jsonObject);

                            model.setBookingOwnerType("Pingo");
                            bookingModels.add(model);
                        }
                        Log.d(TAG, String.valueOf(bookingModels.size()));
                    }

                    if (bookingModels.isEmpty() || bookingModels.size() > listCount){
                        setListAdapter();
                    }

                }

                BaseUrl.hideProgressDialog(progressDialog);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                if (refreshLayout != null) {
                    refreshLayout.setRefreshing(false);
                }

                VolleyLog.d("TAG", "Error: " + error.getMessage());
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

    private void getCabZ4youBookingLiat() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_url", "fetch");
        Log.e(TAG, "getCabZ4youBookingLiat: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.OTHER_API, params, response -> {
            Log.d("RESPONSE", response.toString());
            System.out.println("BOOKING RESPONSE: " + response);


            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray outputArray = response.getJSONArray("output");
                    for (int i = 0; i < outputArray.length(); i++) {
                        JSONObject outputObject = outputArray.getJSONObject(i);
                        if (outputObject.has("booking")) {
                            String bookingUrl = outputObject.getString("booking");
                            String baseUrl = outputObject.getString("api_url");

                            getOthersAppBookings(baseUrl, bookingUrl);


                        }
                    }
                }else {
                    Constant.showToast(getActivity(), response.getString("message"), 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(getActivity(), getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);

    }

    public void getOthersAppBookings(String baseUrl,String bookingUrl){
        String tag_json_obj1 = "json_other_api_req";
        Map<String, String> params1 = new HashMap<String, String>();
        params1.put("get_booking", "fetch");
        params1.put("vendor_type", "0");
        params1.put("vendor_id", Constant.getString(getContext(), Session.VENDOR_ID));
        params1.put("screen", "home");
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
                        if (jsonObject.getString("status").equalsIgnoreCase("vendor_pass") ||
                                jsonObject.getString("status").equalsIgnoreCase("confirmed")) {
                            BookingModel model = new Gson().fromJson(jsonObject.toString().replaceAll("\\n", ""), BookingModel.class);
                            model.setBookingOwnerType("CabZ");
                            model.setImage(baseUrl+model.getImage());
                            bookingModels.add(model);
                        }
                    }
                    if (bookingModels.isEmpty() || bookingModels.size() > listCount) {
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
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(getActivity(), getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq1.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq1, tag_json_obj1);
    }


    private void getLeadsBookingList() {
        BaseUrl.showProgressDialog(progressDialog);
        bookingModels.clear();
        listCount = 0;
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_lead", "fetch");
        Log.e(TAG, "getLeadsBookingList: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.Leads, params, response -> {
            Log.d(TAG, response.toString());

            try {
                if (refreshLayout != null) {
                    refreshLayout.setRefreshing(false);
                }

                // Check if the status is true
                if (response.getBoolean("status")) {
                    // Get the msg array from the response
                    JSONArray msgArray = response.getJSONArray("msg");

                    // Loop through the msg array and populate the ArrayList
                    for (int i = 0; i < msgArray.length(); i++) {
                        JSONObject leadJson = msgArray.getJSONObject(i);
                        BookingModel model = new BookingModel();
                        model.setLeadsBooking(true);
                        model.setId(leadJson.getString("id"));
                        model.setBooking_from(leadJson.getString("pickup_address"));
                        model.setBooking_to(leadJson.getString("drop_address"));
                        model.setPickup_address(leadJson.getString("pickup_address"));
                        model.setCab_type(leadJson.getString("vehicle"));
                        model.setContact(leadJson.getString("phone"));
                        model.setStatus(leadJson.getString("status"));
                        model.setMessage(leadJson.getString("message"));
                        model.setCreated_at(leadJson.getString("created_at"));

                        model.setBookingOwnerType("Leads");
                        bookingModels.add(model);

                    }

                    if (bookingModels.isEmpty() || bookingModels.size() > listCount) {
                        setListAdapter();
                    }

                } else {
                    Log.e("TAG", "Status is false: " + response.getString("msg"));
                }

                BaseUrl.hideProgressDialog(progressDialog);
            } catch (JSONException e) {
                e.printStackTrace();
                Log.e("TAG", "JSON Parsing error: " + e.getMessage());
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(getContext(), getResources().getString(R.string.connection_time_out), 1);
            }
        });

        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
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

    public void setListAdapter() {
        Log.d(TAG, "Working");
        listCount = bookingModels.size();
        bookingAdapter = new BookingAdapter(bookingModels, activity, null, fragment, null, false, false, true);
        recyclerView.setAdapter(bookingAdapter);

        if (bookingModels.isEmpty()) {
            Log.d(TAG, "Working1");
            pendingText.setVisibility(View.VISIBLE);
            listLayout.setVisibility(View.GONE);
        } else {
            Log.d(TAG, "Working2");
            pendingText.setVisibility(View.GONE);
            listLayout.setVisibility(View.VISIBLE);
        }
        BaseUrl.hideProgressDialog(progressDialog);
    }

}