package com.pingo.partner.activity;

import static com.pingo.partner.util.AppUtils.showGifDialog;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.pingo.partner.MultiLanguageApp;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.RazPayment;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.model.CabListModel;
import com.pingo.partner.model.DriverList;
import com.pingo.partner.service.AddMoneyToWallet;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.Constants;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public class BookingDetail extends BaseActivity {
    private final static int MY_PERMISSIONS_REQUEST_CALL_PHONE = 23;
    private final List<CabListModel> cab_type_list = new ArrayList<>();
    private final List<DriverList> driverLists = new ArrayList<>();
    String pickupdate, booking_id, booking_type, driverId, cabId, cabType;
    private ProgressDialog progressDialog;
    private Context context;
    private TextView booking_track_status;
    private TextView date_text;
    private TextView time_text;
    private TextView booking_from;
    private TextView booking_price;
    private TextView booking_status;
    private TextView booking_cab_type;
    private TextView booking_trip_type;
    private TextView booking_admin_commision;
    private TextView booking_remark;
    private TextView booking_driver_id;
    private TextView booking_cab_id;
    private TextView booking_tax;
    private TextView booking_toll_tax;
    private TextView booking_parking;
    private TextView booking_extra_price;
    private TextView booking_night_charge;
//    private TextView booking_view_more;
    private TextView booking_to;
    private TextView bookingId;
    private TextView pick_up_address_text;
    private LinearLayout llprice;
//    private TextView customer_number;
//    private TextView call_customer;
    private TextView tvVendorPrice, tvVendorCommission;
    private TextView tvTotalAmount;
    //    private ImageView car_img;
    private MaterialButton bid_btn;
    private MaterialButton acceptBtn;
//    private MaterialButton rejectBtn;
    private MaterialButton assign_ride;
//    private MaterialButton cancel_ride;
//    private MaterialButton complete_ride;
//    private MaterialButton share_btn;
    private LinearLayout tax_lyt;
    private LinearLayout toll_lyt;

    private LinearLayout accept_lyt;
    private LinearLayout assign_lyt, contactLayout, vendor_contact_details;

    private LinearLayout booking_driver_lyt;

    private CardView remark_lyt, pick_up_lyt, admin_lyt;

    private TextView distance_tv;
    private TextView no_of_people;
    private TextView booking_days;

    private TextView bidamt;
    private TextView luggage_tv, vendor_details;
    private String bidprice = "0";
    private String biddingid = "", activityName = "";

    ImageView call_vendor;

    BookingModel bookingModel;
    LinearLayout whatsapp_us, call, picked,
            endBooking, cancel_ride, share_btn;
//    rejectBtn,

    private Handler handler = new Handler();
    private Runnable runnable;

    String TAG = "BookingDetailsLogData";

    @Override
    protected void onResume() {
        super.onResume();
//        handler.post(runnable);
        UserStatusChecker.getInstance(this).startChecking(this, Constant.getString(this, Session.CONTACT), "");
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(runnable);
        UserStatusChecker.getInstance(this).stopChecking();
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
        setContentView(R.layout.activity_booking_detail);
        this.context = this;
//        this.car_img = findViewById(R.id.car_img);
        this.bidamt = findViewById(R.id.bidamt);
        this.booking_track_status = findViewById(R.id.booking_track_status);
        this.date_text = findViewById(R.id.date_text);
        this.bookingId = findViewById(R.id.booking_id);
        this.time_text = findViewById(R.id.time_text);
        this.booking_from = findViewById(R.id.booking_from);
        this.booking_to = findViewById(R.id.booking_to);
        this.accept_lyt = findViewById(R.id.accept_lyt);
        this.bid_btn = findViewById(R.id.bid_btn);
        this.acceptBtn = findViewById(R.id.accept_btn);
//        this.rejectBtn = findViewById(R.id.reject_btn);
//        LinearLayout mainView = findViewById(R.id.mainView);
        this.tvVendorPrice = findViewById(R.id.tvVendorPrice);
        this.tvVendorCommission = findViewById(R.id.tvVendorCommission);
        this.tvTotalAmount = findViewById(R.id.tvTotalAmount);
        this.llprice = findViewById(R.id.llprice);

        this.vendor_contact_details = findViewById(R.id.contact_details);
        this.vendor_details = findViewById(R.id.vendor_details);

        whatsapp_us = findViewById(R.id.chat);
        call = findViewById(R.id.call);
        picked = findViewById(R.id.picked);
        endBooking = findViewById(R.id.endBooking);

        this.contactLayout = findViewById(R.id.contactLayout);
        this.call_vendor = findViewById(R.id.call_vendor);

        this.booking_remark = findViewById(R.id.booking_remark);
        this.remark_lyt = findViewById(R.id.remark_lyt);

        this.pick_up_address_text = findViewById(R.id.booking_pick_up_address);
        this.pick_up_lyt = findViewById(R.id.booking_pickUpLyt);

        this.booking_cab_id = findViewById(R.id.booking_cab_id);

        this.cancel_ride = findViewById(R.id.cancel_ride_btn);
//        this.complete_ride = findViewById(R.id.complete_ride_btn);
        this.assign_ride = findViewById(R.id.assign_drive_btn);
//        this.customer_number = findViewById(R.id.customer_number);

        this.booking_price = findViewById(R.id.booking_price);
        this.booking_status = findViewById(R.id.booking_status);
        this.booking_cab_type = findViewById(R.id.booking_cab_type);
        this.booking_trip_type = findViewById(R.id.booking_trip_type);
        this.booking_admin_commision = findViewById(R.id.booking_admin_commision);
        this.booking_tax = findViewById(R.id.booking_tax);
        this.booking_toll_tax = findViewById(R.id.booking_toll_tax);
        this.booking_parking = findViewById(R.id.booking_parking);
        this.booking_extra_price = findViewById(R.id.booking_extra_km);
        this.booking_night_charge = findViewById(R.id.booking_night_charge);
//        this.call_customer = findViewById(R.id.call_customer);
//        this.booking_view_more = findViewById(R.id.booking_view_more);

        this.admin_lyt = findViewById(R.id.booking_adminComision_lyt);
        this.tax_lyt = findViewById(R.id.booking_tax_lyt);
        this.toll_lyt = findViewById(R.id.booking_toll_lyt);
        this.assign_lyt = findViewById(R.id.assine_lyt);
        this.booking_driver_lyt = findViewById(R.id.booking_driver_lyt);
        this.booking_driver_id = findViewById(R.id.booking_driver_id);

        /////////////////
        this.distance_tv = findViewById(R.id.distance_tv);
        this.no_of_people = findViewById(R.id.no_of_people);
        this.booking_days = findViewById(R.id.booking_days);
        this.luggage_tv = findViewById(R.id.luggage_tv);
        this.share_btn = findViewById(R.id.share_btn);
        ///////////////////

        Intent intent = getIntent();

        try {
            activityName = intent.getStringExtra("activityName");
        } catch (Exception e) {
//            throw new RuntimeException(e);
        }

        booking_id = intent.getStringExtra("booking_id");
        pickupdate = intent.getStringExtra("pickupdate");
        booking_type = intent.getStringExtra("booking_type");
        getBookingList(booking_id, true);
        setupview();
        getMybid(Constant.getString(context, Session.VENDOR_ID));


        call.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkMemberShipStatus(bookingModel, "1");
            }
        });

        whatsapp_us.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkMemberShipStatus(bookingModel, "0");
            }
        });

        picked.setOnClickListener(view -> {
            final AlertDialog.Builder builder1 = new AlertDialog.Builder(BookingDetail.this);
            builder1.setTitle("Are You Sure?");
            builder1.setMessage("Your Drive Will Be Marked Picked, Please Confirm!");
            builder1.setCancelable(true);
            builder1.setPositiveButton(
                    "Ok",
                    (dialog, id) -> passengerPicked());
            builder1.setNegativeButton(
                    "Cancel",
                    (dialog, id) -> dialog.cancel());
            AlertDialog alert11 = builder1.create();
            alert11.show();
        });

        endBooking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                final AlertDialog.Builder builder1 = new AlertDialog.Builder(BookingDetail.this);
                builder1.setTitle("Are You Sure?");
                builder1.setMessage("Your Drive Will Be Marked Completed, Please Confirm!");
                builder1.setCancelable(true);
                builder1.setPositiveButton(
                        "Ok",
                        (dialog, id) -> {
                            Intent ratingPage = new Intent(BookingDetail.this, RatingPage.class);
                            ratingPage.putExtra("activityName", activityName);
                            ratingPage.putExtra("bookingData", bookingModel);
                            finish();
                            startActivity(ratingPage);

//                            completeride();
                        });
                builder1.setNegativeButton(
                        "Cancel",
                        (dialog, id) -> dialog.cancel());
                AlertDialog alert11 = builder1.create();
                alert11.show();

            }
        });

        // Initialize the runnable task
        runnable = new Runnable() {
            @Override
            public void run() {
                try {
                    if (bookingModel != null && bookingModel.getId() != null) {
                        getBookingList(bookingModel.getId(), false);
                    }
                    handler.postDelayed(this, 1000); // Re-run every 3 seconds
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
    }

    private void passengerPicked() {
        showProgressDialog();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();

        params.put("picked_ride", "picked_ride");
        params.put("booking_id", bookingModel.getId());
        params.put("updated_api_booking", "anything");
        Log.d(TAG, "passengerPicked params" + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d(TAG, "passengerPicked response: " + response.toString());

            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    Constant.showToast(context, "Picked Successfully!", 1);
                    Intent myIntent = new Intent(BookingDetail.this, MainActivity.class);
                    startActivity(myIntent);
                    finish();
                } else {
                    Constant.showToast(context, "Something Went Wrong Try Again", 1);
                }
                hideProgressDialog();
            } catch (JSONException e) {
                //
                Constant.showToast(context, "Picked Successfully!", 1);
                Intent myIntent = new Intent(BookingDetail.this, MainActivity.class);
                startActivity(myIntent);
                finish();
                e.printStackTrace();
            }
        }, error -> {
            hideProgressDialog();
            error.printStackTrace();
            VolleyLog.d(TAG, "Error: " + error.getMessage());
            hideProgressDialog();
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(context, context.getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void setupview() {
        try {
            /*Toolbar toolbar;
            toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);
            Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);*/
            String title = context.getResources().getString(R.string.booking);
            if (booking_type != null) {
                if (booking_type.equalsIgnoreCase("vendor_pass")) {
                    title = context.getResources().getString(R.string.pending1);
                } else if (booking_type.equalsIgnoreCase("confirmed")) {
                    title = "Confirmed Booking";
                } else if (booking_type.equalsIgnoreCase("completed")) {
                    title = context.getResources().getString(R.string.completed);
                } else if (booking_type.equalsIgnoreCase("cancelled")) {
                    title = "Cancelled Booking";
                }
            }
            ImageView backIcon = findViewById(R.id.backIcon);
            TextView titleTextView = findViewById(R.id.title);
            titleTextView.setText(title);

            backIcon.setOnClickListener(view -> {
                onBackPressed();
            });

            /*getSupportActionBar().setTitle(title);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());*/
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void getBookingList(String string, boolean isReset) {
        if (isReset) {
            createProgressDialog();
            BaseUrl.showProgressDialog(progressDialog);
        }

        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_booking", "fetch");
        params.put("booking_id", string);
        params.put("updated_api_booking", "anything");
        params.put("screen", "details");
        Log.d(TAG, "BookingList Params: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d(TAG, response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        if (jsonObject.getString("id").equals(booking_id)) {
                            Log.d(TAG, jsonObject.toString());
//                            BookingModel model = new BookingModel();
                            BookingModel model = new Gson().fromJson(jsonObject.toString(), BookingModel.class);

//                            model.setId(jsonObject.getString("id"));
//                            model.setStatus(jsonObject.getString("status"));
//                            model.setBooking_from(jsonObject.getString("booking_from"));
//                            model.setBooking_to(jsonObject.getString("booking_to"));
//                            model.setPickup_date(jsonObject.getString("pickup_date"));
//                            model.setPickup_time(jsonObject.getString("pickup_time"));
//                            model.setPickup_address(jsonObject.getString("pickup_address"));
//                            model.setPrice(jsonObject.getString("price"));
//                            model.setCab_type(jsonObject.getString("cab_type"));
//                            model.setTrip_type(jsonObject.getString("trip_type"));
//                            model.setToll_tax(jsonObject.getString("toll_tax"));
//                            model.setDriver_id(jsonObject.getString("driver_id"));
//                            model.setDrop_date(jsonObject.getString("drop_date"));
//                            model.setCab_id(jsonObject.getString("cab_id"));
//                            model.setAdmin_commission(jsonObject.getString("admin_commission"));
//                            if (jsonObject.has("accepted_vendor"))
//                                model.setAccepted_vendor(jsonObject.getString("accepted_vendor"));
//                            if (jsonObject.has("driver_name"))
//                                model.setDriver_name(jsonObject.getString("driver_name"));
//                            if (jsonObject.has("cab_no"))
//                                model.setCab_no(jsonObject.getString("cab_no"));
//                            if (jsonObject.has("user_contact"))
//                                model.setContact(jsonObject.getString("user_contact"));
//                            if (jsonObject.has("accept_time"))
//                                model.setAccept_Time(jsonObject.getString("accept_time"));
//                            if (jsonObject.has("booking_days"))
//                                model.setNo_of_days(jsonObject.getString("booking_days"));
//                            if (jsonObject.has("number_of_passenger"))
//                                model.setNo_of_people(jsonObject.getString("number_of_passenger"));
//                            if (jsonObject.has("booking_hrs"))
//                                model.setBooking_hrs(jsonObject.getString("booking_hrs"));
//                            if (jsonObject.has("distance"))
//                                model.setDistance(jsonObject.getString("distance"));
//                            model.setTax(jsonObject.getString("tax"));
//                            if (jsonObject.has("cab_image"))
//                                model.setCab_img(jsonObject.getString("cab_image"));
//                            if (jsonObject.has("luggage"))
//                                model.setLuggage(jsonObject.getString("luggage"));
//                            if (jsonObject.has("remark"))
//                                model.setRemark(jsonObject.getString("remark"));
//                            if (jsonObject.has("night_charge"))
//                                model.setNight_charge(jsonObject.getString("night_charge"));
//                            if (jsonObject.has("parking"))
//                                model.setParking(jsonObject.getString("parking"));
//                            if (jsonObject.has("extra_price"))
//                                model.setExtra_price(jsonObject.getString("extra_price"));
//                            if (jsonObject.has("customer_contact"))
//                                model.setCustomer_contact(jsonObject.getString("customer_contact"));
//                            Log.e("jsonObject12", "onSuccess: " + jsonObject.toString());
//                            Log.e("jsonObject12", "onSuccess: " + jsonObject.getString("id"));
//                            Log.e("TAGxyz123", "onSuccess: " + model.getDriver_name());

                            if (isReset) {
                                Log.d(TAG, "getBookingListData reset");
                                bookingModel = model;
                                setdata(model);
                            } else {
                                Log.d(TAG, "getBookingListData check to reset");
                                if ((bookingModel != null && !bookingModel.getStatus().equalsIgnoreCase(model.getStatus())) ||
                                        (Objects.requireNonNull(bookingModel).getPicked() != null && !bookingModel.getPicked().equalsIgnoreCase(model.getPicked()))) {
                                    Log.d(TAG, "getBookingListData check to reset");
                                    getBookingList(model.getId(), true);

                                }
                            }
                        }
                    }
                } else {
                    BaseUrl.hideProgressDialog(progressDialog);
                    Constant.showToast(context, response.getString("message"), 1);
                }
            } catch (JSONException e) {
                Toast.makeText(context, e.getLocalizedMessage() + "*", Toast.LENGTH_SHORT).show();
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        }, error -> {
            BaseUrl.hideProgressDialog(progressDialog);
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(context, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void getMybid(String string) {
        createProgressDialog();
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_bid", "get_bid");
        params.put("vendor_id", string);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.MAKE_BID, params, response -> {
//            Toast.makeText(context, response + "", Toast.LENGTH_SHORT).show();
//            Log.d("TAGresponse123x", response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    JSONObject jsonObject = jsonArray.getJSONObject(0);
                    biddingid = jsonObject.getString("id").trim();
                    bidprice = jsonObject.getString("bidding_price");
                    bid_btn.setText("BID AGAIN");
                    bidamt.setText("Your Bid Amount: ₹" + bidprice);
                } else {
                    bid_btn.setText("BID NOW");
                    bidamt.setText("");
                    BaseUrl.hideProgressDialog(progressDialog);
                    Constant.showToast(context, response.getString("message"), 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            BaseUrl.hideProgressDialog(progressDialog);
//            error.printStackTrace();
//            VolleyLog.d("TAG", "Error: " + error.getMessage());
//            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
//                Constant.showToast(context, getResources().getString(R.string.connection_time_out), 1);
//            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }


    @SuppressLint("SetTextI18n")
    private void setdata(BookingModel bookingModel) {
//        if (booking_id != null) {
//            Glide.with(context).load("http://ayancab.com/" + bookingModel.getCab_img()).into(car_img);
//        }
        if (booking_id != null) {
            bookingId.setText(getString(R.string.booking_id) + pickupdate + bookingModel.getId());
        } else {
            bookingId.setText("No Booking Id");
        }

        if (Constant.getString(BookingDetail.this, Session.VENDOR_ID).equals(bookingModel.getPost_by_id())){
            contactLayout.setVisibility(View.GONE);
            call.setVisibility(View.GONE);
            whatsapp_us.setVisibility(View.GONE);
        }


        call_vendor.setOnClickListener(v -> {

            checkMemberShipStatus(bookingModel, "2");

            /*showProgressDialog();
            String tag_json_obj = "json_login_req";
            Map<String, String> params = new HashMap<String, String>();
            params.put("get_active", "fetch");
            params.put("vendor_id", Constant.getString(BookingDetail.this, Session.VENDOR_ID));
            Log.e(TAG, "acceptBtn membership check: " + params);
            CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                    BaseUrl.MEMBERSHIP, params, response -> {
                Log.d(TAG, response.toString());
                try {
                    boolean status = response.getBoolean("status");
                    hideProgressDialog();
                    if (status || (bookingModel.getStatus().equalsIgnoreCase("confirmed"))) {
                        String phone_number = bookingModel.getUser_contact();
                        if (phone_number == null || phone_number.isEmpty()) {
                            Toast.makeText(BookingDetail.this, "This service is not available", Toast.LENGTH_SHORT).show();
                        } else {
                            BaseUrl.call_action(BookingDetail.this, phone_number);
                        }
                    } else {
                        final Dialog dialog = new Dialog(context);
                        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        dialog.setContentView(R.layout.block_dialog);
                        Window window = dialog.getWindow();

                        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
                        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                        dialog.setCancelable(false);

                        MaterialButton button = dialog.findViewById(R.id.exit_btn);
                        MaterialButton membership_btn = dialog.findViewById(R.id.membership_btn);
                        button.setVisibility(View.GONE);
                        membership_btn.setVisibility(View.VISIBLE);
                        TextView titleView = dialog.findViewById(R.id.title_text);
                        TextView descView = dialog.findViewById(R.id.desc_text);

                        ImageView closeButton = dialog.findViewById(R.id.closeButton);
                        closeButton.setVisibility(View.VISIBLE);

                        closeButton.setOnClickListener(v1 -> dialog.dismiss());

                        titleView.setText("Buy a Membership Plan");
                        descView.setText("Membership To Accept Bookings.");

                        membership_btn.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Constant.goToNextActivity(context, MembershipActivity.class);
                                dialog.dismiss();
                            }
                        });
                        dialog.show();
                    }
                } catch (JSONException e) {
                    Toast.makeText(context, "Server not responding", Toast.LENGTH_SHORT).show();
                    hideProgressDialog();
                    e.printStackTrace();
                }
            }, error -> {
                hideProgressDialog();
                error.printStackTrace();
                Log.d(TAG, "Volley Error: " + error.getMessage());
                Toast.makeText(context, "Server not responding", Toast.LENGTH_SHORT).show();
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(context, getResources().getString(R.string.connection_time_out), 1);
                }
            });
            jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                    1000 * 20,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            // Adding request to request queue
            App.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);*/
        });

        //////////////////////////////////
//        Toast.makeText(context, bookingModel.getVendor_id()+"", Toast.LENGTH_SHORT).show();
//        Toast.makeText(context, bookingModel.getAccepted_vendor()+"", Toast.LENGTH_SHORT).show();
        if (bookingModel.getStatus() != null) {
            if (bookingModel.getStatus().equalsIgnoreCase("vendor_pass")) {
                findViewById(R.id.bottombtns).setVisibility(View.VISIBLE);
                /*findViewById(R.id.bottombtns).setVisibility(View.VISIBLE);
                findViewById(R.id.bidamt).setVisibility(View.VISIBLE);
                findViewById(R.id.bid_btn).setVisibility(View.VISIBLE);*/
            }
        }

        if (bookingModel.getVendor_id() != null) {
//            Toast.makeText(context, bookingModel.getVendor_id() + "", Toast.LENGTH_SHORT).show();
//            Toast.makeText(context, new Session(BookingDetail.this).getUserDetails().get(Session.VENDOR_ID) + "", Toast.LENGTH_SHORT).show();
            if (bookingModel.getVendor_id().equals(new Session(BookingDetail.this).getUserDetails().get(Session.VENDOR_ID))) {
                findViewById(R.id.bottombtns).setVisibility(View.VISIBLE);
            }
        }
        if (bookingModel.getDistance() != null) {
            Log.e("TAG", "onBindViewHolder getDistance : " + bookingModel.getDistance());
            distance_tv.setText(bookingModel.getDistance() + " Kms");
        }
        /*if (bookingModel.getBooking_hrs().trim().isEmpty()) {
            findViewById(R.id.bookinghrsview).setVisibility(View.GONE);
            findViewById(R.id.bookinghrslayout).setVisibility(View.GONE);
        }*/
//        Toast.makeText(context,bookingModel.getNo_of_people()+ "", Toast.LENGTH_SHORT).show();
        if (bookingModel.getNo_of_people() != null) {
            no_of_people.setText(bookingModel.getNo_of_people());
        }
        if (bookingModel.getNo_of_days() != null) {
            booking_days.setText(bookingModel.getNo_of_days());
        }
//        Toast.makeText(context, bookingModel.getNo_of_days()+"", Toast.LENGTH_SHORT).show();
        if (bookingModel.getNo_of_days().trim().equalsIgnoreCase("0")) {
            findViewById(R.id.dayslayout).setVisibility(View.GONE);
        }
        ///////////////////////////////////
        if (bookingModel.getPickup_date() != null) {
            date_text.setText(bookingModel.getPickup_date());
        }
        if (bookingModel.getDrop_date() != null) {
            booking_status.setText(bookingModel.getDrop_date());
        }
        if (bookingModel.getDrop_date().startsWith("0000")) {
            findViewById(R.id.dropdatelayout).setVisibility(View.GONE);
//            findViewById(R.id.dropview).setVisibility(View.GONE);
        }
        if (bookingModel.getPickup_address() != null) {
            pick_up_address_text.setText(bookingModel.getPickup_address());
        }
        if (bookingModel.getDriver_name() != null) {
            booking_driver_id.setText(bookingModel.getDriver_name());
        } else {
            booking_driver_lyt.setVisibility(View.GONE);
        }
        if (bookingModel.getCab_no() != null) {
            booking_cab_id.setText(bookingModel.getCab_no());
        } else {
            booking_driver_lyt.setVisibility(View.GONE);
        }
        if (bookingModel.getPickup_time() != null) {
            time_text.setText(bookingModel.getPickup_time());
        }
        if (bookingModel.getBooking_from() != null) {
            booking_from.setText(bookingModel.getBooking_from());
        }
        if (bookingModel.getBooking_to() != null) {
            booking_to.setText(bookingModel.getBooking_to());
        }

        /*CardView cardFrom = findViewById(R.id.cardFrom); // Replace with actual IDs
        CardView cardTo = findViewById(R.id.cardTo);

        ViewTreeObserver observer = cardFrom.getViewTreeObserver();
        observer.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                cardFrom.getViewTreeObserver().removeOnGlobalLayoutListener(this);

                int heightFrom = cardFrom.getHeight();
                int heightTo = cardTo.getHeight();

                int maxHeight = Math.max(heightFrom, heightTo);

                ViewGroup.LayoutParams paramsFrom = cardFrom.getLayoutParams();
                ViewGroup.LayoutParams paramsTo = cardTo.getLayoutParams();

                paramsFrom.height = maxHeight;
                paramsTo.height = maxHeight;

                cardFrom.setLayoutParams(paramsFrom);
                cardTo.setLayoutParams(paramsTo);
            }
        });*/


        if (bookingModel.getPrice() != null && !bookingModel.getPrice().trim().equalsIgnoreCase("0")) {
//            llprice.setVisibility(View.VISIBLE);
            booking_price.setText(context.getResources().getString(R.string.currency) + bookingModel.getPrice());
            if (bookingModel.getAdmin_commission() != null) {
                booking_admin_commision.setText(bookingModel.getAdmin_commission());
            }
        } else {
            llprice.setVisibility(View.GONE);
            findViewById(R.id.accept_btn).setVisibility(View.GONE);
            findViewById(R.id.tvVendorPrice).setVisibility(View.GONE);
            findViewById(R.id.tvTotalAmount).setVisibility(View.GONE);
        }

        if (bookingModel.getCab_type() != null) {
            booking_cab_type.setText(bookingModel.getCab_type());
        }

        if (bookingModel.getRemark() != null && !bookingModel.getRemark().trim().isEmpty()
                && !bookingModel.getRemark().equalsIgnoreCase("null")) {
            booking_remark.setText(bookingModel.getRemark());
        }else {
            remark_lyt.setVisibility(View.GONE);
        }

        if (bookingModel.getTrip_type() != null) {
            booking_trip_type.setText(bookingModel.getTrip_type());
        }
        /*if (bookingModel.getContact() != null) {
            customer_number.setText(bookingModel.getContact());
        }*/
        if (bookingModel.getLuggage() != null) {
            luggage_tv.setText(bookingModel.getLuggage());
        }
        if (bookingModel.getLuggage().trim().isEmpty()) {
            findViewById(R.id.baglayout).setVisibility(View.GONE);
        }
        if (bookingModel.getTax() != null) {
            if (bookingModel.getTax().equalsIgnoreCase("1")) {
                booking_tax.setText("Included");
            }/* else if (bookingModel.getTax().equalsIgnoreCase("0")) {
                booking_tax.setText("Excluded");
            }*/ else {
                booking_tax.setText("Excluded");
            }
        }
        if (bookingModel.getToll_tax() != null) {
            if (bookingModel.getToll_tax().equalsIgnoreCase("1")) {
                booking_toll_tax.setText("Included");
            } else if (bookingModel.getToll_tax().equalsIgnoreCase("0")) {
                booking_toll_tax.setText("Excluded");
            } else {
                booking_toll_tax.setText(bookingModel.getToll_tax());
            }
        }
        if (bookingModel.getExtra_price() != null) {
            booking_extra_price.setText("₹" + bookingModel.getExtra_price());
        }
        if (bookingModel.getExtra_price().trim().equalsIgnoreCase("0")) {
            findViewById(R.id.extralayout).setVisibility(View.GONE);
        }
        if (bookingModel.getParking() != null) {
            if (bookingModel.getParking().equalsIgnoreCase("1")) {
                booking_parking.setText("Included");
            } else if (bookingModel.getParking().equalsIgnoreCase("0")) {
                booking_parking.setText("Excluded");
            } else {
                booking_parking.setText(bookingModel.getParking());
            }
        }
        if (bookingModel.getNight_charge() != null) {
            if (bookingModel.getNight_charge().equalsIgnoreCase("1")) {
                booking_night_charge.setText("Including");
            } else if (bookingModel.getNight_charge().equalsIgnoreCase("0")) {
                booking_night_charge.setText("Excluded");
            } else {
                booking_night_charge.setText(bookingModel.getNight_charge());
            }
        }

        if (bookingModel.getAdmin_commission() != null) {
            int adminCommision = Integer.parseInt(bookingModel.getAdmin_commission());
            int totalAmount = Integer.parseInt(bookingModel.getPrice());
            tvTotalAmount.setText("Total Amount: " + context.getResources().getString(R.string.currency) + bookingModel.getPrice());
            tvVendorCommission.setText("Vendor Commission: " + context.getResources().getString(R.string.currency) + adminCommision);
            tvVendorPrice.setText("Vendor Amount: " + context.getResources().getString(R.string.currency) + (totalAmount - adminCommision));
        }

        picked.setVisibility(View.GONE);
        endBooking.setVisibility(View.GONE);
        cancel_ride.setVisibility(View.GONE);
        whatsapp_us.setVisibility(View.VISIBLE);
        share_btn.setVisibility(View.VISIBLE);
        contactLayout.setVisibility(View.GONE);
        vendor_contact_details.setVisibility(View.GONE);

        if (!Constant.getString(BookingDetail.this, Session.VENDOR_ID).equalsIgnoreCase(bookingModel.getPost_by_id())
        && !bookingModel.getStatus().equalsIgnoreCase("completed") && !bookingModel.getStatus().equalsIgnoreCase("cancelled")) {
            contactLayout.setVisibility(View.VISIBLE);
        }

        if (bookingModel.getCall_btn() != null && bookingModel.getCall_btn().equalsIgnoreCase("true")) {
            call.setVisibility(View.VISIBLE);
        } else {
            call.setVisibility(View.GONE);
        }

        if (bookingModel.getStatus() != null) {
            if (bookingModel.getStatus().equalsIgnoreCase("vendor_pass")) {
                booking_track_status.setText(context.getResources().getString(R.string.pending1));
                booking_track_status.setTextColor(context.getResources().getColor(R.color.yellow));
                accept_lyt.setVisibility(View.VISIBLE);
            } else if (bookingModel.getStatus().equalsIgnoreCase("confirmed")) {
                if (bookingModel.getDriver_id().equalsIgnoreCase("0")) {
                    booking_track_status.setText("Accepted");
                    booking_driver_lyt.setVisibility(View.GONE);
                } else {
                    booking_track_status.setText("Accepted & Assigned");
                    booking_track_status.setTextColor(context.getResources().getColor(R.color.green));
                    assign_ride.setText("Change Driver/Cab");
                }

                Log.d(TAG, "PickedStatus: " + bookingModel.getPicked());
                if (bookingModel.getPicked() != null && !bookingModel.getPicked().isEmpty()) {
                    if (bookingModel.getPicked().equalsIgnoreCase("0")) {
                        picked.setVisibility(View.VISIBLE);
                        cancel_ride.setVisibility(View.VISIBLE);
                        endBooking.setVisibility(View.GONE);
                    } else if (bookingModel.getPicked().equalsIgnoreCase("1")) {
                        endBooking.setVisibility(View.VISIBLE);
                        picked.setVisibility(View.GONE);
                        cancel_ride.setVisibility(View.GONE);
                    }
                }

                accept_lyt.setVisibility(View.GONE);
                booking_track_status.setTextColor(context.getResources().getColor(R.color.green));

                if (bookingModel.getVendor_id() != null && !bookingModel.getVendor_id().equalsIgnoreCase(Constant.getString(BookingDetail.this, Session.VENDOR_ID))) {
                    contactLayout.setVisibility(View.GONE);
                    vendor_contact_details.setVisibility(View.GONE);

                } else {
                    Log.d(TAG, "Name: " + bookingModel.getPost_vendor_name() + " Contact: " + bookingModel.getPost_vendor_contact());
                    if (bookingModel.getPost_vendor_name() != null && bookingModel.getPost_vendor_contact() != null) {
                        vendor_details.setText("Name:- " + bookingModel.getPost_vendor_name() + "\n" +
                                "Contact:- " + bookingModel.getPost_vendor_contact());
                        vendor_contact_details.setVisibility(View.GONE);
                    }else {vendor_contact_details.setVisibility(View.GONE);}
                }

            } else if (bookingModel.getStatus().equalsIgnoreCase("completed")) {
                booking_track_status.setText("Completed");
                booking_track_status.setTextColor(context.getResources().getColor(R.color.quantum_googgreen));
                accept_lyt.setVisibility(View.GONE);
            } else if (bookingModel.getStatus().equalsIgnoreCase("cancelled")) {
                booking_track_status.setText("Cancelled");
                booking_track_status.setTextColor(context.getResources().getColor(R.color.red));
                accept_lyt.setVisibility(View.GONE);
            }
            if (bookingModel.getStatus().equalsIgnoreCase("confirmed")) {
                assign_lyt.setVisibility(View.VISIBLE);
            } else {
                assign_lyt.setVisibility(View.GONE);
            }
        }

       /* call_customer.setOnClickListener(view -> {
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + bookingModel.getCustomer_contact()));
            if (ContextCompat.checkSelfPermission(BookingDetail.this,
                    Manifest.permission.CALL_PHONE)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(BookingDetail.this,
                        new String[]{Manifest.permission.CALL_PHONE},
                        MY_PERMISSIONS_REQUEST_CALL_PHONE);
            } else {
                //You already have permission
                try {
                    startActivity(callIntent);
                } catch (SecurityException e) {
                    e.printStackTrace();
                }
            }
        });*/

        /*booking_view_more.setOnClickListener(v -> {
            if (booking_view_more.getText().toString().equalsIgnoreCase("View More")) {
                booking_toll_tax.setVisibility(View.VISIBLE);
                booking_tax.setVisibility(View.VISIBLE);
                booking_admin_commision.setVisibility(View.VISIBLE);
                admin_lyt.setVisibility(View.VISIBLE);
                tax_lyt.setVisibility(View.VISIBLE);
                toll_lyt.setVisibility(View.VISIBLE);
                pick_up_lyt.setVisibility(View.VISIBLE);
                remark_lyt.setVisibility(View.VISIBLE);
                booking_view_more.setText("Show Less");
            } else {
                booking_toll_tax.setVisibility(View.GONE);
                booking_tax.setVisibility(View.GONE);
                booking_admin_commision.setVisibility(View.GONE);
                admin_lyt.setVisibility(View.GONE);
                tax_lyt.setVisibility(View.GONE);
                toll_lyt.setVisibility(View.GONE);
                remark_lyt.setVisibility(View.GONE);
                pick_up_lyt.setVisibility(View.GONE);
                booking_view_more.setText("View More");
            }
        });*/

        cancel_ride.setOnClickListener(v -> {
            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(context);
            String strDate = bookingModel.getAccept_Time();
            Log.e("TAG", "+Calendar minutes: " + "strDate: " + strDate);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date date = null;
            try {
                date = sdf.parse(strDate);
            } catch (ParseException e) {
                e.printStackTrace();
            }
            Date date1 = new Date();
            Log.e("TAG", "Calendar date: " + date + " |'/'| date2: " + date1);
            long diff = date1.getTime() - date.getTime();
            long seconds = diff / 1000;
            long minutes = seconds / 60;
            Log.e("TAG", "w \n\n\n\n\n\n w" + minutes + " minutes" + " w \n\n\n\n\n\n w");
            String charge_text;
            int perchantAmount = 0;
            if (minutes >= 0 && minutes < 30) {
                charge_text = "For cancellation After 0-30 Minutes, Penalty = ₹300";
                perchantAmount = 300;
            } else if (minutes >= 30 && minutes < 60) {
                charge_text = "For cancellation After 30-60 Minutes, Penalty = ₹400";
                perchantAmount = 400;
            } else if (minutes >= 60) {
                charge_text = "For cancellation After 60 Minutes, Penalty = ₹800";
                perchantAmount = 800;
            } else {
                charge_text = "penalty = ₹0";
            }

            int UserAmount = Integer.parseInt(Constant.getString(context, Session.WALLET_AMOUNT));
            int balanceLeft = UserAmount - perchantAmount;
            Log.d(TAG, "onClick: balance:- " + " UserAmount:- "+UserAmount+ " perchantAmount:- "+perchantAmount);
            Log.d(TAG, "onClick: balanceLeft" + balanceLeft);

            builder.setTitle("Cancel Booking?");
            builder.setMessage("Are you sure to Cancel this Booking?\n" + charge_text);
            builder.setCancelable(true);
            int finalPerchantAmount = perchantAmount;
            builder.setPositiveButton(
                    "Yes",
                    (dialog, id) -> CancelBooking(bookingModel.getId(),
                            String.valueOf(balanceLeft),
                            bookingModel.getAdmin_commission(),
                            String.valueOf(finalPerchantAmount)

                    )).setNegativeButton("No",
                    (dialog, which) -> dialog.dismiss()
            );
            androidx.appcompat.app.AlertDialog alert = builder.create();
            alert.show();
        });

        assign_ride.setOnClickListener(v -> assingToDriverDialog(false, bookingModel));

        acceptBtn.setOnClickListener(v ->  {
            if (progressDialog != null) {
                progressDialog.setTitle("Requesting for payment");
                progressDialog.setMessage("Please Wait.");
            }
            checkMemberShipStatus(bookingModel, "3");
        });

        bid_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                Toast.makeText(context, bookingModel.getAdmin_commission() + "", Toast.LENGTH_SHORT).show();
                if (checkSecurity()) {
                    if (bookingModel.getBidding_id().trim().isEmpty() || bookingModel.getBidding_id() == null) {
                        showBidDialog(bookingModel.getAdmin_commission());
                    } else {
                        showBidDialog(bookingModel.getAdmin_commission());
                    }
                } else {
                    showSecurityDialog();
                }
            }
        });

//        rejectBtn.setOnClickListener(v -> AcceptRejectBooking(booking_id, false, bookingModel.getAdmin_commission()));

        /*complete_ride.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                final AlertDialog.Builder builder1 = new AlertDialog.Builder(BookingDetail.this);
                builder1.setTitle("Are You Sure?");
                builder1.setMessage("Your Drive Will Be Marked Completed, Please Confirm!");
                builder1.setCancelable(true);
                builder1.setPositiveButton(
                        "Ok",
                        (dialog, id) -> completeride());
                builder1.setNegativeButton(
                        "Cancel",
                        (dialog, id) -> dialog.cancel());
                AlertDialog alert11 = builder1.create();
                alert11.show();

            }

            private void completeride() {
                String tag_json_obj = "json_login_req";
                Map<String, String> params = new HashMap<String, String>();

                params.put("status", "completed");
                params.put("booking_id", booking_id);
                Log.d("TAG0", "params" + params);
                CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                        BaseUrl.COMPLETE_RIDE, params, response -> {
                    Log.d("TAG001", response.toString());

                    try {
                        //                            BaseUrl.hideProgressDialog(progressDialog);
                        boolean status = response.getBoolean("status");
                        if (status) {
                            Constant.showToast(context, "Completed Successfully!", 1);
                            Intent myIntent = new Intent(BookingDetail.this, MainActivity.class);
                            startActivity(myIntent);
                            finish();
                        } else {
                            Constant.showToast(context, "Something Went Wrong Try Again", 1);
                        }
                        BaseUrl.hideProgressDialog(progressDialog);
                    } catch (JSONException e) {
                        //
                        e.printStackTrace();
                    }
                }, error -> {
                    error.printStackTrace();
                    VolleyLog.d("TAG002", "Error: " + error.getMessage());
                    BaseUrl.hideProgressDialog(progressDialog);
                    if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                        Constant.showToast(context, context.getResources().getString(R.string.connection_time_out), 1);
                    }
                });
                jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                        1000 * 30,
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

                // Adding request to request queue
                MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
            }
        });*/

        share_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String message = "🚖 BOOKING 🚖";

                if (!bookingModel.getPickup_address().isEmpty()) {
                    message += "\n📍 Pickup: " + bookingModel.getPickup_address();
                }
                if (!bookingModel.getBooking_to().isEmpty()) {
                    message += "\n📍 Drop: " + bookingModel.getBooking_to();
                }
                if (!bookingModel.getPickup_date().isEmpty()) {
                    message += "\n📅 Date: " + bookingModel.getPickup_date();
                }
                if (!bookingModel.getPickup_time().isEmpty()) {
                    message += "\n⏰ Time: " + bookingModel.getPickup_time();
                }
                if (!bookingModel.getCab_type().isEmpty()) {
                    message += "\n🚗 Car Type: " + bookingModel.getCab_type();
                }
                if (!bookingModel.getTrip_type().isEmpty()) {
                    message += "\n🛣️ Trip Type: " + bookingModel.getTrip_type();
                }
                if (!bookingModel.getPrice().isEmpty()) {
                    message += "\n💵 Booking Price: ₹" + bookingModel.getPrice();
                }
                if (!bookingModel.getAdmin_commission().isEmpty()) {
                    message += "\n📉 Admin Commission: ₹" + bookingModel.getAdmin_commission();
                }
                if (!booking_tax.getText().toString().isEmpty()) {
                    message += "\n🧾 GST: ₹" + booking_tax.getText().toString();
                }
                if (!booking_toll_tax.getText().toString().isEmpty()) {
                    message += "\n🚧 Toll: ₹" + booking_toll_tax.getText().toString();
                }
                if (!booking_parking.getText().toString().isEmpty()) {
                    message += "\n🅿️ Parking: " + booking_parking.getText().toString();
                }
                if (!booking_night_charge.getText().toString().isEmpty()) {
                    message += "\n🌙 Night Charge: ₹" + booking_night_charge.getText().toString();
                }
                if (!bookingModel.getNo_of_days().isEmpty() && !bookingModel.getNo_of_days().equalsIgnoreCase("0")) {
                    message += "\n📆 Days: " + bookingModel.getNo_of_days();
                }
                if (!bookingModel.getExtra_price().isEmpty() && !bookingModel.getExtra_price().equalsIgnoreCase("0")) {
                    message += "\n📊 Price/Extra Km: ₹" + bookingModel.getExtra_price();
                }
                message+="\n\n🚖 बुकिंग Accept करने के लिए Link पर क्लिक करें:"+"\n🔗 https://play.google.com/store/apps/details?id=" + getPackageName();

                // Creating new intent
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.setPackage("com.whatsapp");

                intent.putExtra(Intent.EXTRA_TEXT, message);
                if (intent.resolveActivity(getPackageManager()) == null) {
                    Toast.makeText(BookingDetail.this, "Please install WhatsApp first.", Toast.LENGTH_SHORT).show();
                    return;
                }
                // Starting WhatsApp
                startActivity(intent);
            }
        });
        BaseUrl.hideProgressDialog(progressDialog);
    }

    private void showBidDialog(final String adminCommision) {
        final Dialog dialog = new Dialog(BookingDetail.this, R.style.dialogtheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.bid_dialog);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setGravity(Gravity.CENTER);
        dialog.setCancelable(false);


        dialog.findViewById(R.id.background);
//        background.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                dialog.dismiss();
//            }
//        });
        AppCompatButton submitbtn = dialog.findViewById(R.id.submitbtn);
        EditText bidamount = dialog.findViewById(R.id.bidamount);
        ImageView closebtn = dialog.findViewById(R.id.closebtn);
        String bidamount1 = "0";
        if (!bidamount1.equalsIgnoreCase("0")) {
            bidamount.setText(bidamount1.trim());
        }
        bidamount.selectAll();
        bidamount.requestFocus();
        showkeyboard();
        submitbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bidamount.getText().toString().trim();
                if (TextUtils.isEmpty(bidamount.getText().toString().trim())) {
                    bidamount.setError("Enter Amount");
                    bidamount.requestFocus();
                    return;
                }
                if (bidamount.getText().toString().trim().equalsIgnoreCase("0")) {
                    bidamount.setError("Enter Correct Amount");
                    bidamount.requestFocus();
                    return;
                }


                dialog.dismiss();
                makeBiddingRequest(bidamount.getText().toString().trim());

            }
        });
        closebtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
//        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
//            @Override
//            public void onDismiss(DialogInterface dialogInterface) {
//
//
////                if (!Bidamount.trim().equalsIgnoreCase("0")) {
////                    bid_btn.setText("BID AGAIN");
////                    bidamt.setText("Your Bid Amount: ₹" + Bidamount);
////                    makeBiddingRequest(id, bidamount.getText().toString().trim(), true);
////
////                }
//            }
//        });
        dialog.show();
    }

    private void makeBiddingRequest(String price) {
        createProgressDialog();
        progressDialog.setTitle("Please Wait...");
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        if (bidprice.trim().isEmpty() || bidprice.trim().equalsIgnoreCase("0")) {
//            Toast.makeText(context, "make_bid*", Toast.LENGTH_SHORT).show();
            params.put("make_bid", "anything");
            params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
            params.put("price", price);
        } else {
//            Toast.makeText(context, "update_bid*"+biddingid, Toast.LENGTH_SHORT).show();
            params.put("update_bid", "anything");
            params.put("id", biddingid.trim());
            params.put("price", price);
        }


//        Log.e("TAG", "makeBiddingRequest: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.MAKE_BID, params, new Response.Listener<JSONObject>() {

            @Override
            public void onResponse(JSONObject response) {
                Toast.makeText(context, response.toString(), Toast.LENGTH_SHORT).show();
//                Log.d("TAG1234rt", response.toString());
                try {
                    BaseUrl.hideProgressDialog(progressDialog);
                    boolean status = response.getBoolean("status");
                    if (status) {
                        getMybid(Constant.getString(context, Session.VENDOR_ID));

//                        Constant.showToast(context, "Submit Successfully", 1);
//                        if (context instanceof BookingActivity) {
//                            ((BookingActivity) context).getBookingList(Constant.getString(context, Session.VENDOR_ID), false);
//                        } else {
//                            getBookingList(Constant.getString(context, Session.VENDOR_ID));
//                        }
//                        if (!isUpdate) {
//
//                        }
                    } else {
                        Constant.showToast(context, response.getString("message"), 1);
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
                VolleyLog.d("TAG", "Error: " + error.getMessage());
                BaseUrl.hideProgressDialog(progressDialog);
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(context, context.getResources().getString(R.string.connection_time_out), 1);
                }
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void getCabData(boolean isAccept, BookingModel bookingModel) {
        cab_type_list.clear();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_vendor_cab", "anything");
        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.CAB_LIST, params, response -> {
            Log.d("TAG", response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    cab_type_list.clear();
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        Log.e("TAG", "onSuccess: " + jsonObject);
                        CabListModel model = new CabListModel();
                        model.setId(jsonObject.getString("id"));
                        model.setCab_name(jsonObject.getString("cab_name"));
                        model.setType(jsonObject.getString("type"));
                        model.setRc_no(jsonObject.getString("rc_no"));
                        model.setCab_status(jsonObject.getString("cab_status"));
                        model.setIns_number(jsonObject.getString("in_id"));
                        cab_type_list.add(model);
                    }
                    getDriverData(isAccept, bookingModel);
                    //cabListAdapter.notifyDataSetChanged();
                } else {
                    BaseUrl.hideProgressDialog(progressDialog);
                    Constant.showToast(context, "You Have No Cab Add At least 1 Cab", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(context, context.getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void getDriverData(boolean isAccept, BookingModel bookingModel) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_vendor_driver", "anything");
        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.DRIVER_LIST_API, params, response -> {
            Log.d("TAG", response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    driverLists.clear();
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        Log.e("TAG", "onSuccess: " + jsonObject);
                        DriverList model = new DriverList();
                        model.setId(jsonObject.getString("id"));
                        model.setContact(jsonObject.getString("contact"));
                        model.setAlternate_contact(jsonObject.getString("alternate_contact"));
                        model.setD_l_no(jsonObject.getString("d_l_no"));
                        model.setDriver_name(jsonObject.getString("driver_name"));
                        model.setStatus(jsonObject.getString("driver_status"));
                        model.setVendor_id(jsonObject.getString("vendor_id"));
                        driverLists.add(model);
                    }
                    BaseUrl.hideProgressDialog(progressDialog);
                    if (isAccept) {
                        checkPaymentProcess();
                    } else {
                        showAssignDialog();
                    }
                    // driverAdapter.notifyDataSetChanged();
                } else {
                    BaseUrl.hideProgressDialog(progressDialog);
                    Constant.showToast(context, "You Have No Driver Add At least 1 Driver", 1);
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
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(context, context.getResources().getString(R.string.connection_time_out), 1);
                }
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void assingToDriverDialog(boolean isAccept, BookingModel bookingModel) {
        if (driverLists.isEmpty() || cab_type_list.isEmpty()) {
            getCabData(isAccept, bookingModel);
        } else if (!isAccept) {
            showAssignDialog();
        } else {
            checkPaymentProcess();
        }
    }

    public void checkPaymentProcess(){
        // Generate a random delay between 1 and 5 seconds
        int delayInSeconds = new Random().nextInt(8) + 1; // Random value between 1 and 5

// Convert to milliseconds
        int delayInMillis = delayInSeconds * 1000;

// Optional: You can log or show the delay value
        Log.d(TAG, "Delaying for " + delayInSeconds + " seconds");

// Use Handler to delay method execution
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // This will be called after the random delay
            Log.d(TAG, "checkAndSetBookingPaymentProcess run");

            String tag_json_obj = "json_login_req";
            Map<String, String> params = new HashMap<String, String>();
            params.put("check_assign_booking", "anything");
            params.put("vendor_id", Constant.getString(BookingDetail.this, Session.VENDOR_ID));
            params.put("booking_id", bookingModel.getId());

            Log.d(TAG, "checkAndSetBookingPaymentProcess params: " + params);

            /////////GETTING RAZORPAY KEY/////////////
            CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                    BaseUrl.CHECK_ASSIGN_BOOKING, params, response -> {
                Log.d(TAG, "checkAndSetBookingPaymentProcess response" + response.toString());
                try {

                    if (response.has("processing_status") && response.getString("processing_status").equalsIgnoreCase("1")) {
                        if (response.has("processing_time")) {
                            checkBookingPaymentProcessTime(BookingDetail.this, bookingModel, response.getString("processing_time"));
                        } else {
                            checkBookingPaymentProcessTime(BookingDetail.this, bookingModel, "");
                        }
                    } else {
                        showPaymentTypeDialog(bookingModel);
                    }

                } catch (JSONException e) {
                    hideProgressDialog();
                    BaseUrl.showBookingProcessDialog(BookingDetail.this, 0);
//                        Toast.makeText(BookingDetail.this, "You can't Accept this booking, another vendor is under process", Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
//                throw new RuntimeException(e);
                }
            }, error -> {
                hideProgressDialog();
                BaseUrl.showBookingProcessDialog(BookingDetail.this, 0);
//                    Toast.makeText(BookingDetail.this, "You can't Accept this booking, another vendor is under process", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "checkAndSetBookingPaymentProcess Volley Error: " + error.getMessage());
                    /*if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                        Constant.showToast(BookingDetail.this, getResources().getString(R.string.connection_time_out), 1);
                    }*/
            });
            jsonObjReq.setRetryPolicy(new
                    DefaultRetryPolicy(
                    1000 * 20,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

            // Adding request to request queue
            MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);

        }, delayInMillis);
    }

    public void checkBookingPaymentProcessTime(Activity activity, BookingModel bookingModel, String processTime) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("anything", "anything");

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.GET,
                BaseUrl.GET_CURRENT_TIME, params, response -> {
            Log.d(TAG, "checkBookingPaymentProcessTime current time response" + response.toString());
            try {
                if (response.has("time")) {
                    if (RazPayment.isTimeDifferenceEqual(response.getString("time"), processTime, RazPayment.differenceTime)) {
                        showPaymentTypeDialog(bookingModel);
                    } else {
                        hideProgressDialog();
                        BaseUrl.showBookingProcessDialog(activity, RazPayment.TimeDifferenceEqual(response.getString("time"), processTime, RazPayment.differenceTime));
//                        Toast.makeText(activity, "You can't Accept this booking, another vendor is under process", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    if (RazPayment.isTimeDifferenceEqual("", processTime, RazPayment.differenceTime)) {
                        showPaymentTypeDialog(bookingModel);
                    } else {
                        hideProgressDialog();
                        BaseUrl.showBookingProcessDialog(activity, 0);
//                        Toast.makeText(activity, "You can't Accept this booking, another vendor is under process", Toast.LENGTH_SHORT).show();
                    }
                }

            } catch (JSONException e) {
                e.printStackTrace();
                if (RazPayment.isTimeDifferenceEqual("", processTime, RazPayment.differenceTime)) {
                    showPaymentTypeDialog(bookingModel);
                } else {
                    hideProgressDialog();
                    BaseUrl.showBookingProcessDialog(activity, 0);
//                    Toast.makeText(activity, "You can't Accept this booking, another vendor is under process", Toast.LENGTH_SHORT).show();
                }
//                throw new RuntimeException(e);
            }
        }, error -> {
            if (RazPayment.isTimeDifferenceEqual("", processTime, RazPayment.differenceTime)) {
                showPaymentTypeDialog(bookingModel);
            } else {
                hideProgressDialog();
                BaseUrl.showBookingProcessDialog(activity, 0);
//                Toast.makeText(activity, "You can't Accept this booking, another vendor is under process", Toast.LENGTH_SHORT).show();
            }
            Log.d(TAG, "checkBookingPaymentProcessTime Volley Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(activity, activity.getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new
                DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void showPaymentTypeDialog(BookingModel bookingModel) {
        hideProgressDialog();
        RazPayment.checkAndSetBookingPaymentProcess(BookingDetail.this, bookingModel, progressDialog, true, false);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_payment_type_design, null);
        builder.setView(view);
        builder.setCancelable(false);
        AlertDialog dialog = builder.create();

// Views
        TextView timerTextView = view.findViewById(R.id.timerTextView);
        RadioGroup radioGroup = view.findViewById(R.id.radioGroup);
        RadioButton radioRazerPay = view.findViewById(R.id.radioRazerPay);
        RadioButton radioWallet = view.findViewById(R.id.radioWallet);
        Button btnSelect = view.findViewById(R.id.btnSelect);
        Button btnCancel = view.findViewById(R.id.btnCancel);
        TextView commissionAmount = view.findViewById(R.id.commissionAmount);
        TextView walletAmount = view.findViewById(R.id.walletAmount);

// Set text
        commissionAmount.setText("Commission Amount: " + getString(R.string.currency) + bookingModel.getAdmin_commission());
        walletAmount.setText("Wallet Amount: " + getString(R.string.currency) + Constant.getString(this, Session.WALLET_AMOUNT));

        if ((int)Double.parseDouble(Constant.getString(this, Session.WALLET_AMOUNT)) <= 0){
            radioWallet.setClickable(false);
            radioWallet.setTextColor(ContextCompat.getColor(context, R.color.gray_light3));
            walletAmount.setTextColor(ContextCompat.getColor(context, R.color.gray_light3));
        }

// Timer logic
        CountDownTimer countDownTimer = new CountDownTimer(2 * 60 * 1000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000;
                long minutes = seconds / 60;
                seconds = seconds % 60;
                String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds) + " left";
                timerTextView.setText(timeFormatted);
            }

            @Override
            public void onFinish() {
                if (dialog != null && dialog.isShowing()) {
                    dialog.dismiss();
                    BaseUrl.transactionFailed(TAG, BookingDetail.this, bookingModel.getAdmin_commission(), "Cab Payment","Payment Time Out.");
                    RazPayment.checkAndSetBookingPaymentProcess(BookingDetail.this, bookingModel, progressDialog, false, false);
                    hideProgressDialog();
                    Toast.makeText(BookingDetail.this, "Payment session expired.", Toast.LENGTH_SHORT).show();
                }
            }
        };
        countDownTimer.start();

// Button actions
        btnSelect.setOnClickListener(v -> {
            int selectedId = radioGroup.getCheckedRadioButtonId();
            if (selectedId == R.id.radioRazerPay) {
                paymentAttempt(bookingModel, "1");
                RazPayment.startPayment(BookingDetail.this, bookingModel, progressDialog);
            } else if (selectedId == R.id.radioWallet) {
                paymentAttempt(bookingModel, "0");
                walletPayment(bookingModel);
            }
            countDownTimer.cancel();
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> {
            BaseUrl.transactionFailed(TAG, context, bookingModel.getAdmin_commission(), "Cab Payment",  "Payment Canceled");
            RazPayment.checkAndSetBookingPaymentProcess(BookingDetail.this, bookingModel, progressDialog, false, false);
            hideProgressDialog();
            countDownTimer.cancel();
            dialog.dismiss();
        });

        dialog.show();
    }

    public void walletPayment(BookingModel bookingModel) {
        if (Integer.parseInt(Constant.getString(context, Session.WALLET_AMOUNT)) >= Integer.parseInt(bookingModel.getAdmin_commission())) {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Confirm Booking !");
            builder.setMessage("Are you sure to accept this Booking? ");
            builder.setCancelable(true);
            builder.setPositiveButton(
                    "Yes",
                    (dialog, id) ->
                            AcceptRejectBooking(booking_id, true, bookingModel.getAdmin_commission())).setNegativeButton(
                    "No",
                    (dialog, which) -> dialog.dismiss()
            );
            AlertDialog alert = builder.create();
            alert.show();
        } else {
            AlertDialog.Builder builder1 = new AlertDialog.Builder(context);
            builder1.setTitle("Add Rs" + bookingModel.getAdmin_commission() + " to accept this ride");
            builder1.setMessage("Add Money To Wallet");
            builder1.setCancelable(true);

            builder1.setPositiveButton(
                    "Add",
                    (dialog, id) -> {
                        dialog.cancel();
                        Constant.goToNextActivity(context, AccountActivity.class);
                    });

            AlertDialog alert11 = builder1.create();
            alert11.show();
        }
    }

    private void paymentAttempt(BookingModel bookingModel, String payment_type) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("payment_type", payment_type);
        params.put("vendor_id", Constant.getString(BookingDetail.this, Session.VENDOR_ID));
        params.put("booking_id", bookingModel.getId());

        Log.d(TAG, "paymentAttempt params: " + params);

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_PAYMENT_ATTEMPT, params, response -> {
            Log.d(TAG, "paymentAttempt response" + response.toString());

        }, error -> {
            hideProgressDialog();
            Log.d(TAG, "paymentAttempt Volley Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new
                DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void showAssignDialog() {
        Log.e("TAG", "showBlockDialog: dialog show");
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.assign_to_driver);
        Window window = dialog.getWindow();

        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);


        MaterialButton button = dialog.findViewById(R.id.assign_btn);
        Spinner driverSpiner = dialog.findViewById(R.id.driver_spinner);
        Spinner cabSpiner = dialog.findViewById(R.id.cab_spinner);
        ImageView cancel = dialog.findViewById(R.id.cancel_dialog);

        driverSpiner.setAdapter(new ArrayAdapter<DriverList>(context, R.layout.spinner_item, driverLists));
        driverSpiner.setSelection(0);

        cabSpiner.setAdapter(new ArrayAdapter<CabListModel>(context, R.layout.spinner_item, cab_type_list));
        cabSpiner.setSelection(0);

        driverSpiner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                driverId = driverLists.get(position).getId();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        cabSpiner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                cabId = cab_type_list.get(position).getId();
                cabType = cab_type_list.get(position).getType();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        button.setOnClickListener(v -> {
//                if (driverPosition == 0) {
//                    Constant.showToast(context, "Select Driver", 0);
//                    return;
//                }
//                if (cabPostion == 0) {
//                    Constant.showToast(context, "Select Cab", 0);
//                    return;
//                }

            assignConfirm();

            dialog.cancel();
            dialog.dismiss();
        });
        cancel.setOnClickListener(v -> {
            dialog.cancel();
            dialog.dismiss();
        });
        dialog.show();
    }

    private void assignConfirm() {
        progressDialog.setTitle("Assigning");
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("assign_driver", "anything");
        params.put("booking_id", booking_id);
        params.put("driver_id", driverId);
        params.put("cab_id", cabId);
        params.put("cab_type", cabType);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.ASSIGN_DRIVER, params, response -> {
            Log.d("TAG", response.toString());

            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    showGifDialog(BookingDetail.this, R.drawable.success_gif);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent intent = new Intent(context, BookingDetail.class);
                            intent.putExtra("booking_id", booking_id);
                            intent.putExtra("pickupdate", pickupdate.replace("-", ""));
                            intent.putExtra("booking_type", booking_type);
                            startActivity(intent);
                            finish();
                        }
                    }, 2000);


                } else {
                    Constant.showToast(context, "Something Went Wrong Try Again", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(context, context.getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private boolean checkSecurity() {
        String security_status = Constant.getString(context, Session.SECURITY);
        String membership_status = Constant.getString(context, Session.MEMBERSHIP);
        return !security_status.equalsIgnoreCase("0") || !membership_status.equalsIgnoreCase("0");
    }

    private void showSecurityDialog() {
        hideProgressDialog();
        Log.e("TAG", "showSecurityDialog: dialog show");
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.block_dialog);
        Window window = dialog.getWindow();

        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);

        MaterialButton button = dialog.findViewById(R.id.exit_btn);
        button.setVisibility(View.GONE);
        MaterialButton membership_btn = dialog.findViewById(R.id.membership_btn);
        TextView titleView = dialog.findViewById(R.id.title_text);
        TextView descView = dialog.findViewById(R.id.desc_text);

        titleView.setText("Buy a Membership Plan");
        descView.setText("By membership to use this service.");

        membership_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Constant.goToNextActivity(context, Membership.class);
                dialog.dismiss();
            }
        });

        ImageView closeBtn = dialog.findViewById(R.id.closeBtn);
        closeBtn.setOnClickListener(view1 -> dialog.dismiss());

        dialog.show();
    }

    private void createProgressDialog() {
        if (progressDialog == null) {
            progressDialog = new ProgressDialog(context);
            progressDialog.setTitle("Getting Data");
            progressDialog.setMessage("Please Wait...");
            progressDialog.setCancelable(false);
            progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        }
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

    public void CancelBooking(final String id, final String leftAmount, final String adminCommision, final String perchantAmount) {
        progressDialog.setTitle("Updating Data");
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("updated_api_booking", "anything");
        params.put("update_booking", "upd");
        params.put("booking_id", id);
        params.put("status", "cancelled");
        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d("TAG", response.toString());

            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    Constant.showToast(context, "Cancelled Successfully...", 1);
                    int total_amount = Integer.parseInt(leftAmount) + Integer.parseInt(adminCommision);
                    Log.e("TAG", "onClick: balanceLeft" + total_amount);
                    Constant.setString(context, Session.WALLET_AMOUNT, String.valueOf(total_amount));
                    Intent serviceIntent = new Intent(context, AddMoneyToWallet.class);
                    serviceIntent.putExtra("points", Constant.getString(context, Session.WALLET_AMOUNT));
                    serviceIntent.putExtra("action", "Refund Admin Commission Amount for Booking ID: " + id);
                    serviceIntent.putExtra("txn_type", "credit");
                    serviceIntent.putExtra("txn_amount", adminCommision);
                    context.startService(serviceIntent);

                    Intent serviceIntent1 = new Intent(context, AddMoneyToWallet.class);
                    serviceIntent1.putExtra("points", Constant.getString(context, Session.WALLET_AMOUNT));
                    serviceIntent1.putExtra("action", "Cut Amount for cancelling Booking ID: " + id);
                    serviceIntent1.putExtra("txn_type", "debit");
                    serviceIntent1.putExtra("txn_amount", perchantAmount);
                    context.startService(serviceIntent1);

                    getBookingList(id, true);
                } else {
                    Constant.showToast(context, "Not Updated Try Again...", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(context, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void AcceptRejectBooking(final String id, final boolean isAccept, final String adminCommision) {
        progressDialog.setTitle("Updating Data");
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("updated_api_booking", "anything");
        params.put("update_booking", "upd");
        params.put("booking_id", id);
        params.put("vendor_id", Constant.getString(BookingDetail.this, Session.VENDOR_ID));
        if (isAccept) {
            params.put("status", "confirmed");
        } else {
            params.put("status", "cancelled");
            showGifDialog(BookingDetail.this, R.drawable.cancel_gif);
        }

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d("TAG", response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    if (isAccept) {
                        Constant.showToast(BookingDetail.this, "Accept Successfully...", 1);
                        int UserAmount = Integer.parseInt(Constant.getString(BookingDetail.this, Session.WALLET_AMOUNT));
//                        Log.e("TAG", "onResponse: " + UserAmount);
                        int balanceLeft = UserAmount - Integer.parseInt(adminCommision);
//                        Log.e("TAG", "onResponse: " + balanceLeft);
                        Constant.setString(BookingDetail.this, Session.WALLET_AMOUNT, String.valueOf(balanceLeft));
                        Intent serviceIntent = new Intent(BookingDetail.this, AddMoneyToWallet.class);
                        serviceIntent.putExtra("points", Constant.getString(BookingDetail.this, Session.WALLET_AMOUNT));
                        serviceIntent.putExtra("action", "Admin Commission Amount for booking id: " + id);
                        serviceIntent.putExtra("txn_type", "debit");
                        serviceIntent.putExtra("txn_amount", adminCommision);
                        BookingDetail.this.startService(serviceIntent);

                        Intent intent = new Intent(context, BookingDetail.class);
                        intent.putExtra("booking_id", booking_id);
                        intent.putExtra("pickupdate", pickupdate.replace("-", ""));
                        intent.putExtra("booking_type", booking_type);
                        startActivity(intent);
                        finish();

                        accept_lyt.setVisibility(View.GONE);
                    } else {
                        Constant.showToast(BookingDetail.this, "Reject Successfully...", 1);
                    }
                    getBookingList(id, true);
                } else {
                    if (response.getString("message").equalsIgnoreCase("This Booking is Already Assign to Another Vendor")) {
                        Constant.showToast(BookingDetail.this, response.getString("message"), 1);
                        getBookingList(id, true);
                        return;
                    }
                    Constant.showToast(BookingDetail.this, "Not Updated Try Again...", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(BookingDetail.this, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void checkMemberShipStatus(BookingModel bookingModel, String checkType) {
        // 0 for chat, 1, 2 for call, 3 for accept booking
        showProgressDialog();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_items_membership", "get_items_membership");
//        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        Log.e(TAG, "checkMemberShipStatus params: " + params);

        @SuppressLint("NotifyDataSetChanged")
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.ITEM_MEMBERSHIP, params,
                response -> {
                    Log.e(TAG, "checkMemberShipStatus response: " + response);
                    try {
                        boolean status = response.getBoolean("status");
                        boolean ismMemberShipAvailable = false;
                        if (status) {
                            JSONArray jsonArray = response.getJSONArray("0");
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject = jsonArray.getJSONObject(i);
                                if ((!checkType.equalsIgnoreCase("3") && jsonObject.getString("name").equalsIgnoreCase("Booking Chat and Call")) ||
                                        (checkType.equalsIgnoreCase("3") && jsonObject.getString("name").equalsIgnoreCase("Booking Accept"))) {
                                    if (jsonObject.getString("status").equalsIgnoreCase("1")) {
                                        Log.d(TAG, "checkMemberShipStatus: "+ " type "+jsonObject.getString("name"));
                                        ismMemberShipAvailable = true;
                                        break;
                                    }
                                }
                            }
                        }

                        Log.d(TAG, "ismMemberShipAvailable: "+ismMemberShipAvailable);

                        if (ismMemberShipAvailable && !bookingModel.getStatus().equalsIgnoreCase("confirmed")) {
                            checkActiveMemberShipStatus(bookingModel, checkType);
                        } else {
                            if (checkType.equalsIgnoreCase("0")){
                                bookingContactCount(bookingModel.getId(), "1", "0");
                                Intent intent = new Intent(BookingDetail.this, ChatDetailsPage.class);
                                intent.putExtra("receiverId", bookingModel.getPost_by_id());
                                intent.putExtra("bookingId", bookingModel.getId());
                                intent.putExtra("userName", bookingModel.getPost_by_name());
                                context.startActivity(intent);
                            }else if (checkType.equalsIgnoreCase("1")){
                                bookingContactCount(bookingModel.getId(), "0", "1");
                                BaseUrl.call(BookingDetail.this, bookingModel.getCust_mob());
                            }else if (checkType.equalsIgnoreCase("2")){
                                BaseUrl.call(BookingDetail.this, bookingModel.getPost_vendor_contact());
                            }else if (checkType.equalsIgnoreCase("3")){
                                assingToDriverDialog(true, bookingModel);
                            }

                            if (!checkType.equalsIgnoreCase("3")) {
                                hideProgressDialog();
                            }
                        }
                    } catch (JSONException e) {
                        Toast.makeText(context, "Service is not available", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "checkMemberShipStatus error" + e);
                        hideProgressDialog();
                        e.printStackTrace();
                    }
                }, error -> {
            Toast.makeText(context, "Service is not available", Toast.LENGTH_SHORT).show();
            hideProgressDialog();
            Log.e(TAG, "Volley error: " + error);
            hideProgressDialog();
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void bookingContactCount(String bookingId, String ChatClickCountStatus, String callCountStatus) {
        String tag_json_obj = "json_leadsContactCount_req";
        Map<String, String> params = new HashMap<String, String>();

        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        params.put("booking_id", bookingId);
        params.put("chat", ChatClickCountStatus);
        params.put("call", callCountStatus);

        Log.e(TAG, "fetchSupportData: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.Booking_contact_click_count, params, response -> {
            Log.d(TAG, response.toString());

            try {
                response.getBoolean("status");
                response.getJSONObject("msg");
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            VolleyLog.d("TAG", "Error: " + error.getLocalizedMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(context, context.getResources().getString(R.string.connection_time_out), 1);
            }
            if (error instanceof ServerError) {
                VolleyLog.d("TAG", "Error: server Error");
            }
            if (error instanceof ParseError) {
                VolleyLog.d("TAG", "Error: ParseError Error");
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void checkActiveMemberShipStatus(BookingModel bookingModel, String checkType) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_active", "fetch");
        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        Log.e(TAG, "acceptBtn membership check: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.MEMBERSHIP, params, response -> {
            Log.d(TAG, response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    if (checkType.equalsIgnoreCase("0")){
                        Intent intent = new Intent(BookingDetail.this, ChatDetailsPage.class);
                        intent.putExtra("receiverId", bookingModel.getPost_by_id());
                        intent.putExtra("bookingId", bookingModel.getId());
                        intent.putExtra("userName", bookingModel.getPost_by_name());
                        context.startActivity(intent);
                    }else if (checkType.equalsIgnoreCase("1")){
                        BaseUrl.call(BookingDetail.this, bookingModel.getCust_mob());
                    }else if (checkType.equalsIgnoreCase("2")){
                        BaseUrl.call(BookingDetail.this, bookingModel.getPost_vendor_contact());
                    }else if (checkType.equalsIgnoreCase("3")){
                        assingToDriverDialog(true, bookingModel);
                    }
                    hideProgressDialog();
                } else {
                    showSecurityDialog();
                }
            } catch (JSONException e) {
                hideProgressDialog();
                Toast.makeText(context, "Server not responding", Toast.LENGTH_SHORT).show();
                hideProgressDialog();
                e.printStackTrace();
            }
        }, error -> {
            hideProgressDialog();
            error.printStackTrace();
            Log.d(TAG, "Volley Error: " + error.getMessage());
            Toast.makeText(context, "Server not responding", Toast.LENGTH_SHORT).show();
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(context, context.getResources().getString(R.string.connection_time_out), 1);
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