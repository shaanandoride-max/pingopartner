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
        recyclerView.setHasFixedSize(true);
        recyclerView.setAdapter(bookingAdapter);
        refreshLayout.setRefreshing(true);
        refreshLayout.setOnRefreshListener(() -> getBookingList(Constant.getString(mcontext, Session.VENDOR_ID)));
        getBookingList(Constant.getString(mcontext, Session.VENDOR_ID));
        return view;
    }

    private void getBookingList(String string) {
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        pendingText.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_booking", "fetch");
        params.put("vendor_id", string);
        params.put("updated_api_booking", "anything");
        params.put("screen", "completed");
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, new Response.Listener<JSONObject>() {

            @Override
            public void onResponse(JSONObject response) {
                Log.d(TAG, "getBookingList response: " + response.toString());

                try {
                    refreshLayout.setRefreshing(false);
                    boolean status = response.getBoolean("status");
                    if (status) {
                        bookingModels.clear();
                        bookingAdapter.notifyDataSetChanged();
                        JSONArray jsonArray = response.getJSONArray("0");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            if (jsonObject.getString("status").equalsIgnoreCase("completed")) {
                                /*Log.e("TAG", "onSuccess: " + jsonObject);
                                BookingModel model = new Gson().fromJson(jsonObject.toString(), BookingModel.class);
                                model.setId(jsonObject.getString("id"));
                                model.setStatus(jsonObject.getString("status"));
                                model.setBooking_from(jsonObject.getString("booking_from"));
                                model.setBooking_to(jsonObject.getString("booking_to"));
                                model.setPickup_date(jsonObject.getString("pickup_date"));
                                model.setPickup_time(jsonObject.getString("pickup_time"));
                                model.setPickup_address(jsonObject.getString("pickup_address"));
                                model.setPrice(jsonObject.getString("price"));
                                model.setDrop_date(jsonObject.getString("drop_date"));
                                model.setCab_type(jsonObject.getString("cab_type"));
                                model.setTrip_type(jsonObject.getString("trip_type"));
                                model.setToll_tax(jsonObject.getString("toll_tax"));
                                model.setDriver_id(jsonObject.getString("driver_id"));
                                model.setCab_id(jsonObject.getString("cab_id"));
                                model.setAdmin_commission(jsonObject.getString("admin_commission"));
                                if (jsonObject.has("accept_time")) {
                                    model.setAccept_Time(jsonObject.getString("accept_time"));
                                }
                                model.setTax(jsonObject.getString("tax"));
                                if (jsonObject.has("booking_days"))
                                    model.setNo_of_days(jsonObject.getString("booking_days"));
                                if (jsonObject.has("number_of_passenger"))
                                    model.setNo_of_people(jsonObject.getString("number_of_passenger"));
                                if (jsonObject.has("booking_hrs"))
                                    model.setBooking_hrs(jsonObject.getString("booking_hrs"));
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
                                    model.setExtra_price(jsonObject.getString("extra_price"));

                                model.setBookingOwnerType("Pingo");
                                bookingModels.add(model);*/

                                Log.d(TAG, "getBookingList jsonObject: " + jsonObject);
                                BookingModel model = new Gson().fromJson(jsonObject.toString(), BookingModel.class);

                                model.setBookingOwnerType("Pingo");
                                bookingModels.add(model);
                            }
                        }
                        bookingAdapter.notifyDataSetChanged();
                        BaseUrl.hideProgressDialog(progressDialog);
                        if (bookingModels.isEmpty()) {
                            pendingText.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        } else {
                            pendingText.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);
                        }
                    } else {
                        pendingText.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                        Constant.showToast(mcontext, response.getString("message"), 1);
                    }
                } catch (JSONException e) {
                    BaseUrl.hideProgressDialog(progressDialog);
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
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