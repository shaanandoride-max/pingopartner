package com.pingo.partner.fragments;

import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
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
import com.pingo.partner.MultiLanguageApp;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NewFragment extends Fragment {

    private final List<BookingModel> bookingModels = new ArrayList<>();
    private final List<BookingModel> leadsBookedBookingModels = new ArrayList<>();
    private BookingAdapter bookingAdapter;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout refreshLayout;
    private Context activity;
    private ProgressBar progressBar;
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

        fragment = this;
        bookingAdapter = new BookingAdapter(bookingModels, activity, null, fragment, null, false, false, true);
        recyclerView = view.findViewById(R.id.recyclerviewhome);
        pendingText = view.findViewById(R.id.pending_text);
        refreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        listLayout = view.findViewById(R.id.listLayout);
        radio = view.findViewById(R.id.radio);
        allBooking = view.findViewById(R.id.allBooking);
        leadsBooking = view.findViewById(R.id.leadsBooking);
        progressBar = view.findViewById(R.id.progressBar);

        LinearLayoutManager manager = new LinearLayoutManager(activity);
        recyclerView.setLayoutManager(manager);
        recyclerView.setAdapter(bookingAdapter);

        recyclerView.setHasFixedSize(true);
        recyclerView.setItemViewCacheSize(20);
        recyclerView.setDrawingCacheEnabled(true);
        recyclerView.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_HIGH);


        refreshLayout.setOnRefreshListener(() -> {
            if (selectedTab == 0) {
                getCabZ4youBookingLiat(false);
            } else {
                getLeadsBookingList();
            }
        });

        radio.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int checkedId) {
                changeDataSet(checkedId != R.id.allBooking);

                /*listLayout.setVisibility(View.GONE);
                pendingText.setVisibility(View.GONE);
                if (progressBar.getVisibility() != View.VISIBLE) {
                    progressBar.setVisibility(View.VISIBLE);
                }
//                BaseUrl.hideKeyboard(requireContext(), view);
                if (checkedId == R.id.allBooking) {
                    allBooking.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_path_selected));
                    allBooking.setTextColor(getResources().getColor(R.color.white));
                    leadsBooking.setBackground(null);
                    leadsBooking.setTextColor(getResources().getColor(R.color.black));
                    selectedTab = 0;
                    getCabZ4youBookingLiat(false);
                } else {
                    leadsBooking.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_urgent_selected));
                    leadsBooking.setTextColor(getResources().getColor(R.color.white));
                    allBooking.setBackground(null);
                    allBooking.setTextColor(getResources().getColor(R.color.black));
                    selectedTab = 1;
                    getLeadsBookingList();
                }
                Constant.setString(getContext(), Session.SELECTED_TAB_CHAT_FRAGMENT, String.valueOf(selectedTab));*/
            }
        });

        if (progressBar.getVisibility() != View.VISIBLE) {
            progressBar.setVisibility(View.VISIBLE);
        }
        getCabZ4youBookingLiat(true);
        return view;
    }

    private void changeDataSet(boolean isLeads){
        listLayout.setVisibility(View.GONE);
        pendingText.setVisibility(View.GONE);
        if (progressBar.getVisibility() != View.VISIBLE) {
            progressBar.setVisibility(View.VISIBLE);
        }
//                BaseUrl.hideKeyboard(requireContext(), view);
        if (!isLeads) {
            allBooking.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_path_selected));
            allBooking.setTextColor(getResources().getColor(R.color.white));
            leadsBooking.setBackground(null);
            leadsBooking.setTextColor(getResources().getColor(R.color.black));
            selectedTab = 0;
            getCabZ4youBookingLiat(false);
        } else {
            leadsBooking.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_urgent_selected));
            leadsBooking.setTextColor(getResources().getColor(R.color.white));
            allBooking.setBackground(null);
            allBooking.setTextColor(getResources().getColor(R.color.black));
            selectedTab = 1;
            getLeadsBookingList();
        }
        Constant.setString(getContext(), Session.SELECTED_TAB_CHAT_FRAGMENT, String.valueOf(selectedTab));
    }

    private void getBookingList(String string, boolean changeToLead) {
//        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
       /* pendingText.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);*/
        Map<String, String> params = new HashMap<String, String>();
        params.put("updated_api_booking", "anything");
        params.put("get_booking", "fetch");
        params.put("vendor_id", string);
        params.put("screen", "new_booking");
        Log.d(TAG, "getBookingList: " + params);
        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d(TAG, " getBookingList:- " + response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    List<BookingModel> temp = new ArrayList<>();
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        BookingModel model = new Gson().fromJson(jsonObject.toString(), BookingModel.class);

                        if (model.getStatus().equalsIgnoreCase("confirmed") || model.getStatus().equalsIgnoreCase("vendor_pass")) {
                            Log.d(TAG, "onSuccess: " + jsonObject);
                            if (!model.getPost_by_id().equalsIgnoreCase(Constant.getString(getContext(), Session.VENDOR_ID))) {
                                model.setBookingOwnerType("Pingo");
                                temp.add(model);
                            }
                        }
                        Log.d(TAG, String.valueOf(temp.size()));
                    }

                    if (changeToLead && temp.isEmpty()){
                        changeDataSet(true);
                        return;
                    }else {
                        bookingModels.addAll(temp);
                    }

                    // Now sort based on user location proximity
                    try {
                        double userLat = Double.parseDouble(Constant.getString(getContext(), Session.USER_LOCATION_LATITUDE));
                        double userLng = Double.parseDouble(Constant.getString(getContext(), Session.USER_LOCATION_LONGITUDE));

                        Collections.sort(bookingModels, (b1, b2) -> {
                            String latStr1 = b1.getLatitude_from();
                            String lngStr1 = b1.getLongitude_from();
                            String latStr2 = b2.getLatitude_from();
                            String lngStr2 = b2.getLongitude_from();

                            boolean isB1Invalid = TextUtils.isEmpty(latStr1) || TextUtils.isEmpty(lngStr1);
                            boolean isB2Invalid = TextUtils.isEmpty(latStr2) || TextUtils.isEmpty(lngStr2);

                            if (isB1Invalid && !isB2Invalid) return 1;  // b1 should go after
                            if (!isB1Invalid && isB2Invalid) return -1; // b2 should go after
                            if (isB1Invalid && isB2Invalid) return 0;   // both invalid, keep as-is

                            double lat1 = Double.parseDouble(latStr1);
                            double lng1 = Double.parseDouble(lngStr1);
                            double lat2 = Double.parseDouble(latStr2);
                            double lng2 = Double.parseDouble(lngStr2);

                            float[] dist1 = new float[1];
                            float[] dist2 = new float[1];

                            Location.distanceBetween(userLat, userLng, lat1, lng1, dist1);
                            Location.distanceBetween(userLat, userLng, lat2, lng2, dist2);

                            boolean b1Exact = (lat1 == userLat && lng1 == userLng);
                            boolean b2Exact = (lat2 == userLat && lng2 == userLng);

                            if (b1Exact && !b2Exact) return -1;
                            if (!b1Exact && b2Exact) return 1;

                            return Float.compare(dist1[0], dist2[0]);
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                        /*if (changeToLead) {
                            changeDataSet(true);
                            return;
                        }*/
                    }
                }else {
                    if (changeToLead) {
                        changeDataSet(true);
                        return;
                    }
                }

                if (bookingModels.isEmpty() || bookingModels.size() > listCount) {
                    setListAdapter();
                }
            } catch (JSONException e) {
                if (changeToLead) {
                    changeDataSet(true);
                    return;
                }
                else {
                    setListAdapter();
                }
                e.printStackTrace();
            }

        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                if (changeToLead) {
                    changeDataSet(true);
                    return;
                }else {
                    setListAdapter();
                }
                error.printStackTrace();
                if (refreshLayout != null) {
                    refreshLayout.setRefreshing(false);
                }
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

    private void getCabZ4youBookingLiat(boolean changeToLead) {
        bookingModels.clear();
        listCount = 0;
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

                            getOthersAppBookings(baseUrl, bookingUrl, changeToLead);


                        }
                    }
                } else {
                    getBookingList(Constant.getString(activity, Session.VENDOR_ID), changeToLead);
                }
            } catch (JSONException e) {
                getBookingList(Constant.getString(activity, Session.VENDOR_ID), changeToLead);
                e.printStackTrace();
            }
        }, error -> {
            getBookingList(Constant.getString(activity, Session.VENDOR_ID), changeToLead);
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

    public void getOthersAppBookings(String baseUrl, String bookingUrl, boolean changeToLead) {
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
                            model.setImage(baseUrl + model.getImage());
                            bookingModels.add(model);
                        }
                    }

                    // Now sort based on user location proximity
                    try {
                        double userLat = Double.parseDouble(Constant.getString(getContext(), Session.USER_LOCATION_LATITUDE));
                        double userLng = Double.parseDouble(Constant.getString(getContext(), Session.USER_LOCATION_LONGITUDE));

                        Collections.sort(bookingModels, (b1, b2) -> {
                            double lat1 = Double.parseDouble(b1.getLatitude_from());
                            double lng1 = Double.parseDouble(b1.getLongitude_from());
                            double lat2 = Double.parseDouble(b2.getLatitude_from());
                            double lng2 = Double.parseDouble(b2.getLongitude_from());

                            float[] dist1 = new float[1];
                            float[] dist2 = new float[1];

                            Location.distanceBetween(userLat, userLng, lat1, lng1, dist1);
                            Location.distanceBetween(userLat, userLng, lat2, lng2, dist2);

                            boolean b1Exact = (lat1 == userLat && lng1 == userLng);
                            boolean b2Exact = (lat2 == userLat && lng2 == userLng);

                            if (b1Exact && !b2Exact) return -1;
                            if (!b1Exact && b2Exact) return 1;

                            return Float.compare(dist1[0], dist2[0]);
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    getBookingList(Constant.getString(activity, Session.VENDOR_ID), changeToLead);
                } else {
                    getBookingList(Constant.getString(activity, Session.VENDOR_ID), changeToLead);
                }
            } catch (JSONException e) {
                getBookingList(Constant.getString(activity, Session.VENDOR_ID), changeToLead);
                e.printStackTrace();
            }
        }, error -> {
            getBookingList(Constant.getString(activity, Session.VENDOR_ID), changeToLead);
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


    private void getLeadsBookingList() {
//        BaseUrl.showProgressDialog(progressDialog);
        bookingModels.clear();
        leadsBookedBookingModels.clear();
        listCount = 0;
        bookingAdapter.notifyDataSetChanged();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_lead", "fetch");
        Log.e(TAG, "getLeadsBookingList: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.Leads, params, response -> {
            Log.d(TAG, "getLeadsBookingList: " + response.toString());
            try {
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
                        model.setLatitude_from(leadJson.getString("lat_from"));
                        model.setLongitude_from(leadJson.getString("long_from"));
                        model.setLatitude_to(leadJson.getString("lat_to"));
                        model.setLongitude_to(leadJson.getString("long_to"));

                        model.setBookingOwnerType("Leads");

                        if (model.getStatus().equalsIgnoreCase("1")){
                            leadsBookedBookingModels.add(model);
                        }
                        else {
                            bookingModels.add(model);
                        }

                    }

                    // Now sort based on user location proximity
                    try {
                        double userLat = Double.parseDouble(Constant.getString(getContext(), Session.USER_LOCATION_LATITUDE));
                        double userLng = Double.parseDouble(Constant.getString(getContext(), Session.USER_LOCATION_LONGITUDE));

                        Collections.sort(bookingModels, (b1, b2) -> {
                            String latStr1 = b1.getLatitude_from();
                            String lngStr1 = b1.getLongitude_from();
                            String latStr2 = b2.getLatitude_from();
                            String lngStr2 = b2.getLongitude_from();

                            boolean isB1Invalid = TextUtils.isEmpty(latStr1) || TextUtils.isEmpty(lngStr1);
                            boolean isB2Invalid = TextUtils.isEmpty(latStr2) || TextUtils.isEmpty(lngStr2);

                            if (isB1Invalid && !isB2Invalid) return 1;  // b1 should go after
                            if (!isB1Invalid && isB2Invalid) return -1; // b2 should go after
                            if (isB1Invalid && isB2Invalid) return 0;   // both invalid, keep as-is

                            double lat1 = Double.parseDouble(latStr1);
                            double lng1 = Double.parseDouble(lngStr1);
                            double lat2 = Double.parseDouble(latStr2);
                            double lng2 = Double.parseDouble(lngStr2);

                            float[] dist1 = new float[1];
                            float[] dist2 = new float[1];

                            Location.distanceBetween(userLat, userLng, lat1, lng1, dist1);
                            Location.distanceBetween(userLat, userLng, lat2, lng2, dist2);

                            boolean b1Exact = (lat1 == userLat && lng1 == userLng);
                            boolean b2Exact = (lat2 == userLat && lng2 == userLng);

                            if (b1Exact && !b2Exact) return -1;
                            if (!b1Exact && b2Exact) return 1;

                            return Float.compare(dist1[0], dist2[0]);
                        });

                    } catch (Exception e) {
                        Log.d(TAG, "Exception: " + e);
                        e.printStackTrace();
                    }

                    bookingModels.addAll(leadsBookedBookingModels);

                    if (bookingModels.isEmpty() || bookingModels.size() > listCount) {
                        setListAdapter();
                    }

                } else {
                    setListAdapter();
                    Log.e("TAG", "Status is false: " + response.getString("msg"));
                }

            } catch (JSONException e) {
                setListAdapter();
                e.printStackTrace();
                Log.e("TAG", "JSON Parsing error: " + e.getMessage());
            }
        }, error -> {
            setListAdapter();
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

    @SuppressLint("NotifyDataSetChanged")
    public void setListAdapter() {
        if (refreshLayout != null) {
            refreshLayout.setRefreshing(false);
        }

        if (progressBar.getVisibility() == View.VISIBLE){
            progressBar.setVisibility(View.GONE);
        }

        Log.d(TAG, "Working");
        listCount = bookingModels.size();
        bookingAdapter.notifyDataSetChanged();

        if (bookingModels.isEmpty()) {
            Log.d(TAG, "Working1");
            pendingText.setVisibility(View.VISIBLE);
            listLayout.setVisibility(View.GONE);
        } else {
            Log.d(TAG, "Working2");
            pendingText.setVisibility(View.GONE);
            listLayout.setVisibility(View.VISIBLE);
        }
    }

}