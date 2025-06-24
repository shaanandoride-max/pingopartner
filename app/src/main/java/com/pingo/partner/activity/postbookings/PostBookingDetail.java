package com.pingo.partner.activity.postbookings;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.pingo.partner.R;
import com.pingo.partner.activity.AccountActivity;
import com.pingo.partner.activity.BookingDetail;
import com.pingo.partner.activity.MainActivity;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.model.CabListModel;
import com.pingo.partner.model.DriverList;
import com.pingo.partner.service.AddMoneyToWallet;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.MultiLanguageApp;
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
import java.util.Map;
import java.util.Objects;

public class PostBookingDetail extends BaseActivity {

    String TAG = "PostBookingDetailData";

    private final static int MY_PERMISSIONS_REQUEST_CALL_PHONE = 23;
    private final List<CabListModel> cab_type_list = new ArrayList<>();
    private final List<DriverList> driverLists = new ArrayList<>();
    String pickupdate;
    String booking_id;
    String driverId;
    String cabId;
    String cabType;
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
    private TextView bookingId;
    private TextView pick_up_address_text;
    private MaterialButton edit_btn, pass_btn;
//    private MaterialButton cancel_ride;
    private MaterialButton call_customer;
    private LinearLayout booking_driver_lyt;
    private LinearLayout passEditActionLayout;

    private LinearLayout vendor_contact_details, booking_parking_lyt;

    private TextView booking_parking;

//    private TextView booking_hrs;
    private TextView distance_tv;
    private TextView no_of_people;
    private TextView booking_days, accepted_vendor_details;
    private CardView remark_lyt;

    BookingModel bookingModel;

    LinearLayout picked, share_btn,
            endBooking, cancel_ride;

    private Handler handler = new Handler();
    private Runnable runnable;

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(runnable);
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
        setContentView(R.layout.fragment_post_booking);
        this.context = this;
//        ImageView car_img = findViewById(R.id.car_img);
        this.booking_track_status = findViewById(R.id.booking_track_status);
        this.date_text = findViewById(R.id.date_text);
        this.bookingId = findViewById(R.id.booking_id);
        this.time_text = findViewById(R.id.time_text);
        this.booking_from = findViewById(R.id.booking_from);
        this.remark_lyt = findViewById(R.id.remark_lyt);

        this.accepted_vendor_details = findViewById(R.id.accepted_vendor_details);
        this.vendor_contact_details = findViewById(R.id.contact_details);

        this.booking_parking_lyt = findViewById(R.id.booking_parking_lyt);
        this.booking_parking = findViewById(R.id.booking_parking);
        this.call_customer = findViewById(R.id.call_customer);
        this.share_btn = findViewById(R.id.share_btn);

        picked = findViewById(R.id.picked);
        endBooking = findViewById(R.id.endBooking);

        this.booking_remark = findViewById(R.id.booking_remark);
//        LinearLayout remark_lyt = findViewById(R.id.remark_lyt);

        this.pick_up_address_text = findViewById(R.id.booking_pick_up_address);
//        LinearLayout pick_up_lyt = findViewById(R.id.booking_pickUpLyt);

        this.booking_cab_id = findViewById(R.id.booking_cab_id);

        pass_btn = findViewById(R.id.pass_btn);
        this.edit_btn = findViewById(R.id.edit_btn);
        this.cancel_ride = findViewById(R.id.cancel_btn);
        this.call_customer = findViewById(R.id.call_customer);
//        TextView customer_number = findViewById(R.id.customer_number);
//        LinearLayout cust_num_lyt = findViewById(R.id.cust_num_lyt);
        this.passEditActionLayout = findViewById(R.id.passEditActionLayout);

        this.booking_price = findViewById(R.id.booking_price);
        this.booking_status = findViewById(R.id.booking_status);
        this.booking_cab_type = findViewById(R.id.booking_cab_type);
        this.booking_trip_type = findViewById(R.id.booking_trip_type);
        this.booking_admin_commision = findViewById(R.id.booking_admin_commision);
        this.booking_tax = findViewById(R.id.booking_tax);
        this.booking_toll_tax = findViewById(R.id.booking_toll_tax);
        this.booking_driver_lyt = findViewById(R.id.booking_driver_lyt);
        this.booking_driver_id = findViewById(R.id.booking_driver_id);

        /////////////////
        this.distance_tv = findViewById(R.id.distance_tv);
//        this.booking_hrs = findViewById(R.id.booking_hrs);
        this.no_of_people = findViewById(R.id.no_of_people);
        this.booking_days = findViewById(R.id.booking_days);
        ///////////////////

        Intent intent = getIntent();
        booking_id = intent.getStringExtra("booking_id");
        pickupdate = intent.getStringExtra("pickupdate");

        picked.setOnClickListener(view -> {
            final AlertDialog.Builder builder1 = new AlertDialog.Builder(PostBookingDetail.this);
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

                final AlertDialog.Builder builder1 = new AlertDialog.Builder(PostBookingDetail.this);
                builder1.setTitle("Are You Sure?");
                builder1.setMessage("Your Drive Will Be Marked Completed, Please Confirm!");
                builder1.setCancelable(true);
                builder1.setPositiveButton(
                        "Ok",
                        (dialog, id) -> {
                            completeride();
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
                    getBookingList(Constant.getString(PostBookingDetail.this, Session.VENDOR_ID), false);
                    handler.postDelayed(this, 1000); // Re-run every 3 seconds
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };


        getBookingList(Constant.getString(this, Session.VENDOR_ID), true);
        setupview();
    }

    private void completeride() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();

        params.put("status", "completed");
        params.put("booking_id", booking_id);
        Log.d(TAG, "complete ride params" + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.COMPLETE_RIDE, params, response -> {
            Log.d(TAG, "complete ride response: " + response.toString());

            try {
                //                            BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    Constant.showToast(context, "Completed Successfully!", 1);
                    Intent myIntent = new Intent(PostBookingDetail.this, MainActivity.class);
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
            VolleyLog.d(TAG, "Error: " + error.getMessage());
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

    private void passengerPicked() {
        showProgressDialog();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("updated_api_booking", "anything");
        params.put("picked_ride", "picked_ride");
        params.put("booking_id", bookingModel.getId());
        Log.d(TAG, "passengerPicked params" + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d(TAG, "passengerPicked response: " + response.toString());

            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    Constant.showToast(context, "Picked Successfully!", 1);
                    Intent myIntent = new Intent(PostBookingDetail.this, MainActivity.class);
                    startActivity(myIntent);
                    finish();
                } else {
                    Constant.showToast(context, "Something Went Wrong Try Again", 1);
                }
                hideProgressDialog();
            } catch (JSONException e) {
                //
                Constant.showToast(context, "Picked Successfully!", 1);
                Intent myIntent = new Intent(PostBookingDetail.this, MainActivity.class);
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
            ImageView backIcon = findViewById(R.id.backIcon);
            backIcon.setOnClickListener(view -> {
                onBackPressed();
            });

            /*Toolbar toolbar;
            toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            String title = "Post Booking";
            getSupportActionBar().setTitle(title);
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
        params.put("updated_api_booking", "anything");
        params.put("get_post_booking_by_id", "fetch");
        params.put("vendor_id", string);
        params.put("booking_id", booking_id);
        Log.e("PostBookingDetail", "getBookingList: " + params);
        Log.e(TAG, "getBookingList params: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.e(TAG, "getBookingList response: " + response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        if (jsonObject.getString("id").equalsIgnoreCase(booking_id)) {

                            BookingModel model  = new Gson().fromJson(jsonObject.toString(), BookingModel.class);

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
                            model.setCab_type(jsonObject.getString("cab_type"));
                            model.setTrip_type(jsonObject.getString("trip_type"));
                            model.setToll_tax(jsonObject.getString("toll_tax"));
                            model.setDriver_id(jsonObject.getString("driver_id"));
                            model.setDrop_date(jsonObject.getString("drop_date"));
                            model.setCab_id(jsonObject.getString("cab_id"));
                            model.setAdmin_commission(jsonObject.getString("admin_commission"));
                            model.setTax(jsonObject.getString("tax"));
                            if (jsonObject.has("driver_name"))
                                model.setDriver_name(jsonObject.getString("driver_name"));
                            if (jsonObject.has("driver_status"))
                                model.setStatus(jsonObject.getString("driver_status"));
                            if (jsonObject.has("cab_no"))
                                model.setCab_no(jsonObject.getString("cab_no"));
                            if (jsonObject.has("user_contact"))
                                model.setContact(jsonObject.getString("user_contact"));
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
                            if (jsonObject.has("cab_image"))
                                model.setCab_img(jsonObject.getString("cab_image"));
                            if (jsonObject.has("luggage"))
                                model.setLuggage(jsonObject.getString("luggage"));
                            if (jsonObject.has("remark"))
                                model.setRemark(jsonObject.getString("remark"));
                            if (jsonObject.has("night_charge"))
                                model.setNight_charge(jsonObject.getString("night_charge"));
                            if (jsonObject.has("parking"))
                                model.setParking(jsonObject.getString("parking"));
                            if (jsonObject.has("extra_price"))
                                model.setExtra_price(jsonObject.getString("extra_price"));
                            if (jsonObject.has("customer_contact"))
                                model.setCustomer_contact(jsonObject.getString("customer_contact"));*/

                            if (isReset) {
                                bookingModel = model;
                                setdata(bookingModel);
                            }else {
                                try {
                                    if ((bookingModel != null && !bookingModel.getStatus().equalsIgnoreCase(model.getStatus())) ||
                                            (Objects.requireNonNull(bookingModel).getPicked() != null && !bookingModel.getPicked().equalsIgnoreCase(model.getPicked()))) {
                                        getBookingList(Constant.getString(this, Session.VENDOR_ID), true);
                                    }
                                } catch (Exception e) {
                                    Log.d(TAG, "getBookingList error: "+e);
//                                    throw new RuntimeException(e);
                                }
                            }
                        }
                    }
                } else {
                    BaseUrl.hideProgressDialog(progressDialog);
                    Constant.showToast(context, response.getString("message"), 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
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

    @SuppressLint("SetTextI18n")
    private void setdata(BookingModel bookingModel) {
        if (booking_id != null) {
            bookingId.setText("Booking id: " + pickupdate + booking_id);
        } else {
            bookingId.setText("No Booking Id");
        }

        if (bookingModel.getAccept_vendor_name() != null && bookingModel.getAccept_vendor_contact() != null) {
            accepted_vendor_details.setText("Name:- " + bookingModel.getAccept_vendor_name() + "\n" +
                    "Contact:- " + bookingModel.getAccept_vendor_contact());
        }

        //////////////////////////////////
        if (bookingModel.getDistance() != null) {
            Log.e("TAG", "onBindViewHolder getDistance : " + bookingModel.getDistance());
            distance_tv.setText(bookingModel.getDistance() + "Kms");
        }

        /*if (bookingModel.getBooking_hrs() != null) {
            booking_hrs.setText(bookingModel.getBooking_hrs());
        }*/
        /*if (bookingModel.getBooking_hrs().trim().isEmpty()) {
            findViewById(R.id.bookinghrsview).setVisibility(View.GONE);
            findViewById(R.id.bookinghrslayout).setVisibility(View.GONE);
        }*/
        if (bookingModel.getLuggage().trim().isEmpty()){
            findViewById(R.id.baglayout).setVisibility(View.GONE);
//            findViewById(R.id.bagview).setVisibility(View.GONE);
        }
        if (bookingModel.getNo_of_people() != null) {
            no_of_people.setText(bookingModel.getNo_of_people());
        }
        if (bookingModel.getNo_of_days() != null) {
            booking_days.setText(bookingModel.getNo_of_days());
        }
        if (bookingModel.getNo_of_days().trim().equalsIgnoreCase("0")) {
            findViewById(R.id.dayslayout).setVisibility(View.GONE);
//            findViewById(R.id.daysview).setVisibility(View.GONE);
        }
        if (bookingModel.getExtra_price().trim().equalsIgnoreCase("0")) {
            findViewById(R.id.extralayout).setVisibility(View.GONE);
        }
        ///////////////////////////////////

        picked.setVisibility(View.GONE);
        endBooking.setVisibility(View.GONE);
        cancel_ride.setVisibility(View.GONE);
        vendor_contact_details.setVisibility(View.GONE);
        share_btn.setVisibility(View.GONE);

        booking_driver_lyt.setVisibility(View.GONE);
        if (bookingModel.getStatus() != null) {
            if (bookingModel.getStatus().equalsIgnoreCase("Expired")) {
                booking_track_status.setText("Expired");
                booking_track_status.setTextColor(context.getResources().getColor(R.color.red));
            }else if (bookingModel.getStatus().equalsIgnoreCase("completed")) {
                booking_track_status.setText("Completed");
                booking_track_status.setTextColor(context.getResources().getColor(R.color.colorPrimary));
            } else if (bookingModel.getStatus().equalsIgnoreCase("vendor_pass")) {
                booking_track_status.setText(context.getResources().getString(R.string.pending1));
                booking_track_status.setTextColor(context.getResources().getColor(R.color.yellow));
                passEditActionLayout.setVisibility(View.VISIBLE);
                pass_btn.setVisibility(View.GONE);
                edit_btn.setVisibility(View.VISIBLE);
                share_btn.setVisibility(View.VISIBLE);
            } else if (bookingModel.getStatus().equalsIgnoreCase("confirmed")) {
                share_btn.setVisibility(View.VISIBLE);
                if (bookingModel.getDriver_id().equalsIgnoreCase("0")) {
                    booking_track_status.setText("Accepted");
                } else {
                    booking_track_status.setText("Accepted & Assigned");
                    booking_track_status.setTextColor(context.getResources().getColor(R.color.green));
                    booking_driver_lyt.setVisibility(View.VISIBLE);
                }

                if (bookingModel.getPicked().equalsIgnoreCase("0")) {
                    picked.setVisibility(View.VISIBLE);
                    cancel_ride.setVisibility(View.VISIBLE);
                    endBooking.setVisibility(View.GONE);
                } else if (bookingModel.getPicked().equalsIgnoreCase("1")) {
                    endBooking.setVisibility(View.VISIBLE);
                    picked.setVisibility(View.GONE);
                    cancel_ride.setVisibility(View.GONE);
                }

                vendor_contact_details.setVisibility(View.VISIBLE);
                booking_track_status.setTextColor(context.getResources().getColor(R.color.green));
                passEditActionLayout.setVisibility(View.VISIBLE);
                pass_btn.setVisibility(View.GONE);
                edit_btn.setVisibility(View.GONE);
            } else if (bookingModel.getStatus().equalsIgnoreCase("cancelled")) {
                booking_track_status.setText("Cancelled");
                booking_track_status.setTextColor(context.getResources().getColor(R.color.red));
                passEditActionLayout.setVisibility(View.GONE);
            } else if (bookingModel.getStatus().equalsIgnoreCase("booked")) {
                booking_track_status.setText("Pending");
                booking_track_status.setTextColor(context.getResources().getColor(R.color.quantum_orange500));
                passEditActionLayout.setVisibility(View.VISIBLE);
            }
        }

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
        }
        if (bookingModel.getCab_no() != null) {
            booking_cab_id.setText(bookingModel.getCab_no());
        }
        if (bookingModel.getPickup_time() != null) {
            time_text.setText(bookingModel.getPickup_time());
        }
        if (bookingModel.getBooking_from() != null) {
            booking_from.setText(bookingModel.getBooking_from());
        }
        /*if (bookingModel.getBooking_to() != null) {
            booking_to.setText(bookingModel.getBooking_to());
        }*/

        if (bookingModel.getPrice() != null && !bookingModel.getPrice().equalsIgnoreCase("0")) {
            booking_price.setText(context.getResources().getString(R.string.currency) + bookingModel.getPrice());
            if (bookingModel.getAdmin_commission() != null) {
                booking_admin_commision.setText(bookingModel.getAdmin_commission());
            }
        } else {
//            llPrice.setVisibility(View.GONE);
            findViewById(R.id.accept_btn).setVisibility(View.GONE);
            try {
                findViewById(R.id.tvVendorPrice).setVisibility(View.GONE);
                findViewById(R.id.tvTotalAmount).setVisibility(View.GONE);
            } catch (Exception e) {
//                throw new RuntimeException(e);
            }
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
       /* if (bookingModel.getContact() != null) {
            customer_number.setText(bookingModel.getContact());
        }*/
        if (bookingModel.getTax() != null) {
            if (bookingModel.getTax().equalsIgnoreCase("1")) {
                booking_tax.setText("Included");
            } else if (bookingModel.getTax().equalsIgnoreCase("0")) {
                booking_tax.setText("Excluded");
            } else {
                booking_tax.setText(bookingModel.getTax());
            }
        }

      /*  if (bookingModel.getNight_charge() != null) {
            if (bookingModel.getNight_charge().equalsIgnoreCase("1")) {
                booking_night_charge.setText("Included");
            } else if (bookingModel.getNight_charge().equalsIgnoreCase("0")) {
                booking_night_charge.setText("Excluded");
            } else {
                booking_night_charge.setText(bookingModel.getNight_charge());
            }
        } else {
            booking_night_charge.setVisibility(View.GONE);
        }*/

        Log.d(TAG, String.valueOf(bookingModel.getParking()));
        if (bookingModel.getParking() != null) {
            if (bookingModel.getParking().equalsIgnoreCase("1")) {
                booking_parking.setText("Included");
            } else if (bookingModel.getParking().equalsIgnoreCase("0")) {
                booking_parking.setText("Excluded");
            } else {
                booking_parking.setText(bookingModel.getParking());
            }
        } else {
            booking_parking_lyt.setVisibility(View.GONE);
        }

        if (bookingModel.getToll_tax() != null) {
            if (bookingModel.getToll_tax().equalsIgnoreCase("1")) {
                booking_toll_tax.setText("Including");
            } else if (bookingModel.getToll_tax().equalsIgnoreCase("0")) {
                booking_toll_tax.setText("Excluded");
            } else {
                booking_toll_tax.setText(bookingModel.getToll_tax());
            }
        }
        call_customer.setOnClickListener(view -> {
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + bookingModel.getCustomer_contact()));
            if (ContextCompat.checkSelfPermission(context,
                    Manifest.permission.CALL_PHONE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions((Activity) context,
                        new String[]{Manifest.permission.CALL_PHONE},
                        MY_PERMISSIONS_REQUEST_CALL_PHONE);
            } else {
                try {
                    context.startActivity(callIntent);
                } catch (SecurityException e) {
                    e.printStackTrace();
                }
            }
        });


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


            int UserAmount = Integer.parseInt(Constant.getString(context, Session.WALLET_AMOUNT));
            Log.d(TAG, "onClick: UserAmount" + UserAmount);

            builder.setTitle("Cancel Booking?");
            builder.setMessage("Are you sure to Cancel this booking?");
            builder.setCancelable(true);
            builder.setPositiveButton(
                    "Yes",
                    (dialog, id) -> {
                        CancelAssignBooking(bookingModel.getId(), bookingModel.getAdmin_commission());
                    }).setNegativeButton(
                    "No",
                    (dialog, which) -> dialog.dismiss()
            );
            androidx.appcompat.app.AlertDialog alert = builder.create();
            alert.show();
        });

        /*cancel_ride.setOnClickListener(v -> {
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

            Log.d(TAG, "onClick: perchantAmount :- " + perchantAmount);
            int UserAmount = Integer.parseInt(Constant.getString(context, Session.WALLET_AMOUNT));
            Log.d(TAG, "onClick: UserAmount" + UserAmount);
            int balanceLeft = UserAmount - perchantAmount;
            Log.d(TAG, "onClick: balanceLeft" + balanceLeft);

            builder.setTitle("Cancel Booking?");
            builder.setMessage("Are you sure to Cancel this booking?\n" + charge_text);
            builder.setCancelable(true);
            int finalPerchantAmount = perchantAmount;
            builder.setPositiveButton(
                    "Yes",
                    (dialog, id) -> {
                        CancelAssignBooking(bookingModel.getId(), String.valueOf(balanceLeft), bookingModel.getAdmin_commission(), String.valueOf(finalPerchantAmount));
                    }).setNegativeButton(
                    "No",
                    (dialog, which) -> dialog.dismiss()
            );
            androidx.appcompat.app.AlertDialog alert = builder.create();
            alert.show();
        });*/

        pass_btn.setOnClickListener(v -> {
            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(context);
            builder.setTitle("Pass Booking?");
            builder.setMessage("Are you sure to Pass this booking?");
            builder.setCancelable(true);
            builder.setPositiveButton(
                    "Yes",
                    (dialog, id) -> {
                        PassBooking(booking_id);
                    }).setNegativeButton(
                    "No",
                    (dialog, which) -> dialog.dismiss()
            );
            androidx.appcompat.app.AlertDialog alert = builder.create();
            alert.show();
        });
        edit_btn.setOnClickListener(v -> {
            Intent intent = new Intent(PostBookingDetail.this, PostNewRide.class);
            intent.putExtra("bookingModel", bookingModel);
            finish();
            startActivity(intent);
        });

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
                /*if (!booking_night_charge.getText().toString().isEmpty()) {
                    message += "\n🌙 Night Charge: ₹" + booking_night_charge.getText().toString();
                }*/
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
                    Toast.makeText(PostBookingDetail.this, "Please install WhatsApp first.", Toast.LENGTH_SHORT).show();
                    return;
                }
                // Starting WhatsApp
                startActivity(intent);
            }
        });

        BaseUrl.hideProgressDialog(progressDialog);
    }

    public void PassBooking(final String id) {
        progressDialog.setTitle("Updating Data");
        BaseUrl.showProgressDialog(progressDialog);

        Volley.newRequestQueue(context).add(new StringRequest(Request.Method.GET,
                BaseUrl.POST_BOOKING + "?booking_id=" + id + "&status=vendor_pass&booking_pass=op", response -> {
            Log.d("POST_BOOKING_PASS_TAG", response);

            BaseUrl.hideProgressDialog(progressDialog);
            getBookingList(Constant.getString(PostBookingDetail.this, Session.VENDOR_ID), true);
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("POST_BOOKING_PASS_TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(PostBookingDetail.this, getResources().getString(R.string.connection_time_out), 1);
            }
        })).setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
    }

    private void getCabData() {
        BaseUrl.showProgressDialog(progressDialog);
        cab_type_list.clear();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_vendor_cab", "anything");
        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.CAB_LIST, params, response -> {
            Log.d("TAG", response.toString());

            try {
                // BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    cab_type_list.clear();
                    //cabListAdapter.notifyDataSetChanged();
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
                    getDriverData();
                    //cabListAdapter.notifyDataSetChanged();
                } else {
                    BaseUrl.hideProgressDialog(progressDialog);
                    Constant.showToast(context, "You Have No Cab Add At least 1 Cab", 1);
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
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void getDriverData() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_vendor_driver", "anything");
        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.DRIVER_LIST_API, params, new Response.Listener<JSONObject>() {

            @Override
            public void onResponse(JSONObject response) {
                Log.d("TAG", response.toString());

                try {
                    boolean status = response.getBoolean("status");
                    if (status) {
                        driverLists.clear();
                        // driverAdapter.notifyDataSetChanged();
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
                        showAssignDialog();
                        // driverAdapter.notifyDataSetChanged();
                    } else {
                        BaseUrl.hideProgressDialog(progressDialog);
                        Constant.showToast(context, "You Have No Driver Add At least 1 Driver", 1);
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
                    Constant.showToast(context, "Assign Successfully", 1);
                } else {
                    Constant.showToast(context, "Something Went Wrong Try Again", 1);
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

    private void showSecurityDialog() {
        Log.e("TAG", "showSecurityDialog: dialog show");
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.block_dialog);
        Window window = dialog.getWindow();

        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);

        MaterialButton button = dialog.findViewById(R.id.exit_btn);
        TextView titleView = dialog.findViewById(R.id.title_text);
        TextView descView = dialog.findViewById(R.id.desc_text);
        titleView.setText("Please Add Security Deposit!");
        descView.setText("Add Security Deposit To Accept Bookings.");

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.cancel();
                dialog.dismiss();
                dialog.cancel();
                Constant.goToNextActivity(context, AccountActivity.class);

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

    public void CancelAssignBooking(final String id, final String leftAmount, final String adminCommision,final String perchantAmount) {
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
                    int total_amount;
                    try {
                        if (bookingModel != null && !bookingModel.getPost_by_id().equalsIgnoreCase(Constant.getString(PostBookingDetail.this, Session.VENDOR_ID))) {
                            total_amount = Integer.parseInt(leftAmount) + Integer.parseInt(adminCommision);
                        }
                        else {
                            total_amount = Integer.parseInt(leftAmount);
                        }
                    } catch (NumberFormatException e) {
                        total_amount = 0;
                    }

                    Log.e("TAG", "onClick: balanceLeft" + total_amount);
                    /*Constant.setString(context, Session.WALLET_AMOUNT, String.valueOf(total_amount));
                    Intent serviceIntent = new Intent(context, AddMoneyToWallet.class);
                    serviceIntent.putExtra("points", Constant.getString(context, Session.WALLET_AMOUNT));
                    serviceIntent.putExtra("action", "Refund Admin Commission Amount for booking ID: " + id);
                    serviceIntent.putExtra("txn_type", "credit");
                    serviceIntent.putExtra("txn_amount", adminCommision);
                    context.startService(serviceIntent);*/

                    Log.d(TAG, "onClick: perchantAmount :- " + perchantAmount);
                    Intent serviceIntent1 = new Intent(context, AddMoneyToWallet.class);
                    serviceIntent1.putExtra("points", Constant.getString(context, Session.WALLET_AMOUNT));
                    serviceIntent1.putExtra("action", "Cut Amount for cancelling booking id: " + id);
                    serviceIntent1.putExtra("txn_type", "debit");
                    serviceIntent1.putExtra("txn_amount", perchantAmount);
                    context.startService(serviceIntent1);

                    getBookingList(Constant.getString(context, Session.VENDOR_ID), true);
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

    public void CancelAssignBooking(final String id, String adminCommision) {
        progressDialog.setTitle("Updating Data");
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("updated_api_booking", "anything");
        params.put("update_booking", "upd");
        params.put("booking_id", id);
        params.put("status", "cancelled");
        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));

        Log.d(TAG, "CancelAssignBooking params: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d(TAG, "CancelAssignBooking response" + response.toString());

            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    Constant.showToast(context, "Cancelled Successfully...", 1);

                    getBookingList(Constant.getString(context, Session.VENDOR_ID), true);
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

}