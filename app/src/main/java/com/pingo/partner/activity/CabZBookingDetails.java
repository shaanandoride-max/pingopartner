package com.pingo.partner.activity;

import android.Manifest;
import android.annotation.SuppressLint;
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
import android.view.Gravity;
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

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.model.CabListModel;
import com.pingo.partner.model.DriverList;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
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
import java.util.concurrent.TimeUnit;

public class CabZBookingDetails extends AppCompatActivity {

    private final static int MY_PERMISSIONS_REQUEST_CALL_PHONE = 23;
    private final List<CabListModel> cab_type_list = new ArrayList<>();
    private final List<DriverList> driverLists = new ArrayList<>();
    String booking_id;
    String driverId;
    String driverName;
    String cabId;
    String cabType;
    String cabNo;

    String cabzBookingUrl = "", cabzAssignUrl = "";

    BookingModel bookingDetails;

    private ProgressDialog progressDialog;
    private Context context;
    private TextView booking_track_status;
    private TextView date_text;
    private TextView time_text;
    private TextView booking_from;
    private TextView booking_price;
    private TextView vendor_price;
    private TextView booking_status;
    private TextView booking_cab_type;
    private TextView booking_trip_type;
    private TextView booking_admin_commision;
    private TextView booking_remark;
    private TextView booking_driver_id;
    private TextView tvMembership;
    private TextView booking_tax;
    private TextView booking_toll_tax;
    private TextView booking_parking;
    private TextView booking_extra_price;
    private TextView booking_night_charge;
    private TextView booking_view_more;
    private TextView booking_to,booking_stops;
    private TextView bookingId;
    private TextView pick_up_address_text;
    private TextView customer_number;
    private TextView call_customer;
    private ImageView car_img;
    private ImageView imgStatus;
    private MaterialButton shareBtn;
    private MaterialButton acceptBtn;
    private MaterialButton rejectBtn;
    private MaterialButton assign_ride;
    private MaterialButton cancel_ride;
    private MaterialButton complete_ride;
    private LinearLayout tax_lyt;
    private LinearLayout toll_lyt;

    private LinearLayout accept_lyt;
    private LinearLayout assign_lyt;
    private LinearLayout package_km_layout;

    private LinearLayout booking_driver_lyt;
    private LinearLayout pick_up_lyt;
    private LinearLayout remark_lyt;
    private LinearLayout pet_charges_layout;
    private LinearLayout luggageLayout;
    private LinearLayout extra_requirements_layout;

    private TextView booking_hrs, pet_charges, luggage_charges_text;
    private TextView booking_carrier;
    private TextView distance_tv;
    private TextView no_of_people;
    private TextView booking_days;
    private TextView booking_package_km;
    private TextView extra_requirement;
    View dropDateLine;
    LinearLayout dropDateLayout;
    private TextView luggage_tv;

    String TAG = "CabZBookingDetailsData";


    private TextView tvName,tvNumber;
    View luggage_view_line, ivDotedLine;
    private ImageView to_icon;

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
        setContentView(R.layout.activity_cab_zbooking_details);
        this.context = this;
        this.car_img = findViewById(R.id.car_img);
        this.dropDateLine = findViewById(R.id.dropDateLine);
        this.dropDateLayout = findViewById(R.id.dropDateLayout);
        this.ivDotedLine = findViewById(R.id.ivDotedLine);
        this.to_icon = findViewById(R.id.to_icon);
        this.imgStatus = findViewById(R.id.imgStatus);
        this.booking_track_status = findViewById(R.id.booking_track_status);
        this.date_text = findViewById(R.id.date_text);
        this.bookingId = findViewById(R.id.booking_id);
        this.time_text = findViewById(R.id.time_text);
        this.booking_from = findViewById(R.id.booking_from);
        MaterialButton post_new_ride_btn = findViewById(R.id.post_new_ride_btn);
        this.booking_to = findViewById(R.id.booking_to);
        this.booking_stops = findViewById(R.id.booking_stops);
        this.accept_lyt = findViewById(R.id.accept_lyt);
        this.acceptBtn = findViewById(R.id.accept_btn);
        this.shareBtn = findViewById(R.id.shareBtn);
        this.rejectBtn = findViewById(R.id.reject_btn);
        LinearLayout mainView = findViewById(R.id.mainView);
        this.booking_package_km = findViewById(R.id.booking_package_km);
        this.package_km_layout = findViewById(R.id.package_km_layout);


        this.pet_charges_layout = findViewById(R.id.pet_charges_layout);
        this.pet_charges = findViewById(R.id.pet_charges);
        this.luggageLayout = findViewById(R.id.luggageLayout);
        this.luggage_charges_text = findViewById(R.id.luggage_charges_text);
        this.luggage_view_line = findViewById(R.id.luggage_view_line);
        this.extra_requirements_layout = findViewById(R.id.extra_requirements_layout);

        this.extra_requirement = findViewById(R.id.extra_requirement);

        this.booking_carrier = findViewById(R.id.booking_carrier);

        this.booking_remark = findViewById(R.id.booking_remark);
        this.remark_lyt = findViewById(R.id.remark_lyt);
        this.vendor_price = findViewById(R.id.vendor_price);

        this.pick_up_address_text = findViewById(R.id.booking_pick_up_address);
        this.pick_up_lyt = findViewById(R.id.booking_pickUpLyt);

        this.cancel_ride = findViewById(R.id.cancel_ride_btn);
        this.complete_ride = findViewById(R.id.complete_ride_btn);
        this.assign_ride = findViewById(R.id.assign_drive_btn);
        this.customer_number = findViewById(R.id.customer_number);
        this.tvMembership = findViewById(R.id.tvMembership);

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
        this.call_customer = findViewById(R.id.call_customer);
        this.booking_view_more = findViewById(R.id.booking_view_more);

        this.tax_lyt = findViewById(R.id.booking_tax_lyt);
        this.toll_lyt = findViewById(R.id.booking_toll_lyt);
        findViewById(R.id.booking_box);
        this.assign_lyt = findViewById(R.id.assine_lyt);
        LinearLayout llContact = findViewById(R.id.llContact);
        this.booking_driver_lyt = findViewById(R.id.booking_driver_lyt);
        this.booking_driver_id = findViewById(R.id.booking_driver_id);
        LinearLayout main_lyt = findViewById(R.id.main_lyt);

        /////////////////
        this.distance_tv = findViewById(R.id.distance_tv);
        this.booking_hrs = findViewById(R.id.booking_hrs);
        this.no_of_people = findViewById(R.id.no_of_people);
        this.booking_days = findViewById(R.id.booking_days);
        this.luggage_tv = findViewById(R.id.luggage_tv);

        this.tvName = findViewById(R.id.tvName);
        this.tvNumber = findViewById(R.id.tvNumber);

        getCabZ4youUrlLiat();

        try {
            bookingDetails = (BookingModel) getIntent().getSerializableExtra("BookingData");
            booking_id = bookingDetails.getId();
            setdata(bookingDetails);
        } catch (Exception e) {
//            throw new RuntimeException(e);
        }

        setupview();

    }

    @SuppressLint("ResourceType")
    private void setupview() {
        try {
            Toolbar toolbar;
            toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getString(R.string.booking);
            getSupportActionBar().setTitle("Booking Detail");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @SuppressLint("SetTextI18n")
    private void setdata(BookingModel bookingModel) {

        if (bookingModel.getBooking_type().equalsIgnoreCase("Website")){
            if (!bookingModel.getPet().isEmpty() && !bookingModel.getPet().equals("0")){
                pet_charges_layout.setVisibility(View.VISIBLE);
                pet_charges.setText(bookingModel.getPet());
            }
            if (!bookingModel.getLuggage().isEmpty() && !bookingModel.getLuggage().equals("0")){
                luggageLayout.setVisibility(View.VISIBLE);
                luggage_view_line.setVisibility(View.VISIBLE);
                luggage_charges_text.setText(bookingModel.getLuggage());
            }
        }

        if (bookingModel.getTrip_type().equalsIgnoreCase("round trip")){
            dropDateLine.setVisibility(View.VISIBLE);
            dropDateLayout.setVisibility(View.VISIBLE);
        }
        else {
            dropDateLine.setVisibility(View.GONE);
            dropDateLayout.setVisibility(View.GONE);
        }

        if (bookingModel.getCarrier() != null) {
            if (bookingModel.getCarrier().equalsIgnoreCase("0")) {
                booking_carrier.setText("No");
            } else {
                booking_carrier.setText("Yes");
            }

        }

        if (bookingModel.getExtra_requirement() != null && !bookingModel.getExtra_requirement().isEmpty()) {
            extra_requirements_layout.setVisibility(View.VISIBLE);
            extra_requirement.setText(bookingModel.getExtra_requirement());
        }

        if (booking_id != null) {
            bookingId.setText("Booking id: "+ booking_id);
        } else {
            bookingId.setText("No Booking Id");
        }
        //////////////////////////////////
        if (bookingModel.getDistance() != null) {
            Log.e("TAG", "onBindViewHolder getDistance : " + bookingModel.getDistance());
            distance_tv.setText(bookingModel.getDistance() + "Kms");
        }
        if (bookingModel.getBooking_hrs() != null) {
            booking_hrs.setText(bookingModel.getBooking_hrs());
        }
        if (bookingModel.getNo_of_people() != null) {
            no_of_people.setText(bookingModel.getNo_of_people());
        }
        if (bookingModel.getBooking_days() != null) {
            booking_days.setText(bookingModel.getBooking_days());
        }
        if (bookingModel.getCab_image() != null && !bookingModel.getCab_image().trim().isEmpty()) {
            Glide.with(context).load("https://Cabz4you.com/admin/" + bookingModel.getCab_image())
                    .into(car_img);
        }
        if (bookingModel.getImage() != null && !bookingModel.getImage().trim().isEmpty()) {
            imgStatus.setVisibility(View.VISIBLE);
            Glide.with(context).load("https://cabz4you.com/cabzvendor_api/" + bookingModel.getImage()).into(imgStatus);
        } else {
            imgStatus.setVisibility(View.GONE);
        }
        ///////////////////////////////////
        if (bookingModel.getPickup_date() != null) {
            date_text.setText(bookingModel.getPickup_date());
        }
        if (bookingModel.getDistance() != null) {
            booking_package_km.setText(bookingModel.getDistance());
            package_km_layout.setVisibility(View.VISIBLE);
        }else {package_km_layout.setVisibility(View.GONE);}
        if (bookingModel.getDrop_date() != null) {
            booking_status.setText(bookingModel.getDrop_date());
        }
        if (bookingModel.getDrop_add() != null) {
            pick_up_address_text.setText(bookingModel.getDrop_add());
        }
        if (bookingModel.getDriver_name() != null) {
            booking_driver_id.setText(bookingModel.getDriver_name());
        } else {
            booking_driver_lyt.setVisibility(View.GONE);
            call_customer.setVisibility(View.GONE);
        }
        booking_driver_lyt.setVisibility(View.GONE);
        call_customer.setVisibility(View.GONE);

        if (bookingModel.getPickup_time() != null) {
            if (bookingModel.getPickup_time().contains("AM") || bookingModel.getPickup_time().contains("am") ||
                    bookingModel.getPickup_time().contains("PM") || bookingModel.getPickup_time().contains("pm")) {
                time_text.setText(Constant.getTimeOnly(context, bookingModel.getPickup_date() + " " + bookingModel.getPickup_time()));
            } else {
                time_text.setText(BaseUrl.convert24FormatTo12Format(bookingModel.getPickup_time()));
            }
        }
        if (bookingModel.getBooking_from() != null) {

            if (bookingModel.getTrip_type().equalsIgnoreCase("LOCAL")){
                booking_from.setText(bookingModel.getBooking_from()+"\n"+bookingModel.getBooking_to());
            }else {
                booking_from.setText(bookingModel.getBooking_from());
            }
        }
        if (bookingModel.getBooking_to() != null) {
            System.out.println("TRIP : "+ bookingModel.getPid());
            if (bookingModel.getTrip_type().equalsIgnoreCase("Local")) {
                booking_to.setText(bookingModel.getPid());
                to_icon.setVisibility(View.INVISIBLE);
                ivDotedLine.setVisibility(View.INVISIBLE);
            }else {
                booking_to.setText(bookingModel.getBooking_to());
                to_icon.setVisibility(View.VISIBLE);
                ivDotedLine.setVisibility(View.VISIBLE);
            }
        }
        if ((bookingModel.getBooking_stops() != null) && (!bookingModel.getBooking_stops().isEmpty()) && (!bookingModel.getBooking_stops().equals("\n"))){
            booking_stops.setVisibility(View.VISIBLE);
            booking_stops.setText(bookingModel.getBooking_stops().replace("\n",""));
        }
        else{
            booking_stops.setVisibility(View.GONE);
        }
        if (bookingModel.getPrice() != null) {
            booking_price.setText(context.getResources().getString(R.string.currency) + (Integer.parseInt(bookingModel.getPrice())));
            vendor_price.setText(context.getResources().getString(R.string.currency) + (Integer.parseInt(bookingModel.getPrice()) - Integer.parseInt(bookingModel.getAdmin_commission())));
        }
        if (bookingModel.getCab_type() != null) {
            booking_cab_type.setText(bookingModel.getCab_type());
        }
        if (bookingModel.getRemark() != null) {
            booking_remark.setText(bookingModel.getRemark());
        }
        if (bookingModel.getTrip_type() != null) {
            booking_trip_type.setText(bookingModel.getTrip_type());
        }
        if (bookingModel.getAdmin_commission() != null) {
            booking_admin_commision.setText(bookingModel.getAdmin_commission());
        }
        if (bookingModel.getContact() != null) {
            customer_number.setText(bookingModel.getContact());
        }
        if (bookingModel.getLuggage() != null) {
            luggage_tv.setText(bookingModel.getLuggage());
        } else {
            luggage_tv.setText("0");
        }
        if (bookingModel.getTax() != null) {
            if (bookingModel.getTax().equalsIgnoreCase("0")) {
                booking_tax.setText("Included");
            } else {
                booking_tax.setText("Excluded");
            }
        }
        if (bookingModel.getToll_tax() != null) {
            if (bookingModel.getToll_tax().equalsIgnoreCase("0")) {
                booking_toll_tax.setText("Included");
            } else {
                booking_toll_tax.setText("Excluded");
            }
        }
        if (bookingModel.getExtra_price() != null) {
            booking_extra_price.setText("Extra km rate: ₹" + bookingModel.getExtra_price());
        }
        if (bookingModel.getParking() != null) {
            if (bookingModel.getParking().equalsIgnoreCase("0")) {
                booking_parking.setText("Included");
            } else {
                booking_parking.setText("Excluded");
            }
        }
        if (bookingModel.getNight_charge() != null) {
            if (bookingModel.getNight_charge().equalsIgnoreCase("0")) {
                booking_night_charge.setText("Including");
            } else {
                booking_night_charge.setText("Excluding ₹" + bookingModel.getNight_charge());
            }
        }

        if (bookingModel.getStatus() != null) {
            System.out.println("STATUS: "+bookingModel.getStatus());
            if (bookingModel.getStatus().equalsIgnoreCase("vendor_pass")) {
                booking_track_status.setText("New Booking");
                booking_track_status.setTextColor(context.getResources().getColor(R.color.yellow));
                accept_lyt.setVisibility(View.VISIBLE);
                if (new Session(context).getUserDetails().get("membership") == null ||
                        new Session(context).getUserDetails().get("membership").toString().equalsIgnoreCase("0") ||
                        new Session(context).getUserDetails().get("membership").toString().isEmpty()) {
                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        Date apiDate = sdf.parse(bookingModel.getTime_stamp());
                        long timeDifferenceMillis = System.currentTimeMillis() - apiDate.getTime();
                        TimeUnit.MILLISECONDS.toMinutes(timeDifferenceMillis);
                       /* if (timeDifferenceMinutes < 5) {
                            accept_lyt.setVisibility(View.GONE);
                            tvMembership.setVisibility(View.VISIBLE);
                            new CountDownTimer(5 * 60 * 1000 - timeDifferenceMillis, 1000) {
                                @Override
                                public void onTick(long millisUntilFinished) {
                                    long remainingSeconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished);
                                    tvMembership.setText("Accept in " + remainingSeconds + " seconds and become a premium member to accept immediately");
                                }

                                @Override
                                public void onFinish() {
                                    accept_lyt.setVisibility(View.VISIBLE);
                                    tvMembership.setVisibility(View.GONE);
                                }
                            }.start();
                        } else {
                            accept_lyt.setVisibility(View.VISIBLE);
                            tvMembership.setVisibility(View.GONE);
                        }*/

                        accept_lyt.setVisibility(View.VISIBLE);
                        tvMembership.setVisibility(View.GONE);
                    } catch (ParseException e) {
                        e.printStackTrace();
                        return;
                    }
                } else {
                    accept_lyt.setVisibility(View.VISIBLE);
                    tvMembership.setVisibility(View.GONE);
                }
            }
            else if (bookingModel.getStatus().equalsIgnoreCase("confirmed")) {
                if (bookingModel.getDriver_id().equalsIgnoreCase("0")) {
                    booking_track_status.setText("Accepted");
                    booking_driver_lyt.setVisibility(View.GONE);
                    call_customer.setVisibility(View.GONE);
                    complete_ride.setVisibility(View.GONE);
                    if (new Session(this).getUserDetails().get(Session.VENDOR_ID).equalsIgnoreCase(bookingModel.getVendor_id())) {
                        assign_ride.setVisibility(View.VISIBLE);
                        cancel_ride.setVisibility(View.GONE);
                        shareBtn.setVisibility(View.VISIBLE);
                        //  llContact.setVisibility(View.VISIBLE);
                    } else {
                        assign_ride.setVisibility(View.GONE);
                        cancel_ride.setVisibility(View.GONE);
                        shareBtn.setVisibility(View.GONE);
                    }
                } else {
                    booking_track_status.setText("Accepted & Assigned");
                    booking_track_status.setTextColor(context.getResources().getColor(R.color.green));
                    assign_ride.setText("Change Driver");
                    complete_ride.setVisibility(View.VISIBLE);
                }
                accept_lyt.setVisibility(View.GONE);
                booking_track_status.setTextColor(context.getResources().getColor(R.color.green));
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

            if (booking_track_status.getText().toString().equalsIgnoreCase("Accepted & Assigned")){
                assign_lyt.setVisibility(View.GONE);
            }

        }

        call_customer.setOnClickListener(view -> {
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + bookingModel.getCustomer_contact()));
            if (ContextCompat.checkSelfPermission(CabZBookingDetails.this,
                    Manifest.permission.CALL_PHONE)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(CabZBookingDetails.this,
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
        });

        booking_view_more.setOnClickListener(v -> {
            if (booking_view_more.getText().toString().equalsIgnoreCase("View More")) {
                booking_toll_tax.setVisibility(View.VISIBLE);
                booking_tax.setVisibility(View.VISIBLE);
                booking_admin_commision.setVisibility(View.VISIBLE);
                tax_lyt.setVisibility(View.VISIBLE);
                toll_lyt.setVisibility(View.VISIBLE);
                pick_up_lyt.setVisibility(View.VISIBLE);
                remark_lyt.setVisibility(View.VISIBLE);
                booking_view_more.setText("Show Less");
            } else {
                booking_toll_tax.setVisibility(View.GONE);
                booking_tax.setVisibility(View.GONE);
                booking_admin_commision.setVisibility(View.GONE);
                tax_lyt.setVisibility(View.GONE);
                toll_lyt.setVisibility(View.GONE);
                remark_lyt.setVisibility(View.GONE);
                pick_up_lyt.setVisibility(View.GONE);
                booking_view_more.setText("View More");
            }
        });

        cancel_ride.setOnClickListener(v -> {
            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(context);
            String strDate = bookingModel.getAccept_time();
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
                charge_text = "For cancellation After 0-30 Minutes, Penalty = ₹150";
                perchantAmount = 150;
            } else if (minutes >= 30 && minutes < 60) {
                charge_text = "For cancellation After 30-60 Minutes, Penalty = ₹200";
                perchantAmount = 200;
            } else if (minutes >= 60 && minutes < 300) {
                charge_text = "For cancellation After 60 Minutes, Penalty = ₹400";
                perchantAmount = 400;
            } else if (minutes >= 300) {
                charge_text = "For cancellation After 5 Hours, Penalty = ₹800";
                perchantAmount = 800;
            } else {
                charge_text = "penalty = ₹800";
                perchantAmount = 800;
            }

            int UserAmount = Integer.parseInt(Constant.getString(context, Session.WALLET_AMOUNT));
            int balanceLeft = UserAmount - perchantAmount;
            Log.e("TAG", "onClick: balanceLeft" + balanceLeft);

            builder.setTitle(getString(R.string.rejected));
            builder.setMessage("Are you sure to Cancel this booking?\n" + charge_text);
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
        assign_ride.setOnClickListener(v -> assingToDriverDialog());
        shareBtn.setOnClickListener(v -> {
            String message = "Booking~~ Cabz4U Service " +
                    "\nPickup :" + bookingModel.getPickup_address() +
                    "\nDrop : " + bookingModel.getBooking_to() +
                    "\nDate :  " + bookingModel.getPickup_date() +
                    "\nTime :  " + bookingModel.getPickup_time() +
                    "\nCab Type :  " + bookingModel.getCab_type() +
                    "\nTrip Type :  " + bookingModel.getTrip_type() +
                    "\nBooking Price : ₹" + bookingModel.getPrice() +
                    "\nAdmin Commission : ₹" + bookingModel.getAdmin_commission() +
                    "\nGST : ₹" + booking_tax.getText().toString() +
                    "\nToll : ₹" + booking_toll_tax.getText().toString() +
                    "\nParking : " + booking_parking.getText().toString() +
                    "\nNight Charge : ₹" + booking_night_charge.getText().toString() +
                    "\nDistance : " + bookingModel.getDistance() +
                    "\nNo of Passengers : " + bookingModel.getNo_of_people() +
                    "\nDays : " + bookingModel.getBooking_days() +
                    "\n Price/Extra Km : ₹" + bookingModel.getExtra_price() +
                    "\nYou can also book your taxi from Cabz4U Vendor App and register your vehicle from the below link" +
                    "\nhttps://play.google.com/store/apps/details?id=" + getPackageName();
            // Creating new intent
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.setPackage("com.whatsapp");

            intent.putExtra(Intent.EXTRA_TEXT, message);
            if (intent.resolveActivity(getPackageManager()) == null) {
                Toast.makeText(this, "Please install whatsapp first.", Toast.LENGTH_SHORT).show();
                return;
            }
            // Starting Whatsapp
            startActivity(intent);
        });


        acceptBtn.setOnClickListener(v -> {
            if (checkSecurity()) {
                if (Integer.parseInt(Constant.getString(context, Session.WALLET_AMOUNT)) >= Integer.parseInt(bookingModel.getAdmin_commission())) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(context);
                    builder.setTitle(getString(R.string.accept));
                    builder.setMessage("Are you sure to accept this booking? ");
                    builder.setCancelable(true);
                    builder.setPositiveButton(
                            "Yes",
                            (dialog, id) -> {
                                if (cabzBookingUrl != null && !cabzBookingUrl.isEmpty()) {
                                    AcceptRejectBooking(booking_id, true, bookingModel.getAdmin_commission());
                                }else {
                                    Toast.makeText(context, "server is not working", Toast.LENGTH_SHORT).show();
                                }
                            }).setNegativeButton(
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
            }else {
                showSecurityDialog();
            }

        });
        rejectBtn.setOnClickListener(v -> {
            if (cabzBookingUrl != null && !cabzBookingUrl.isEmpty()) {
                AcceptRejectBooking(booking_id, false, bookingModel.getAdmin_commission());
            }else {
                Toast.makeText(context, "server is not working", Toast.LENGTH_SHORT).show();
            }
        });
        complete_ride.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                final AlertDialog.Builder builder1 = new AlertDialog.Builder(CabZBookingDetails.this);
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
                            Intent myIntent = new Intent(CabZBookingDetails.this, MainActivity.class);
                            startActivity(myIntent);
                            finish();
                        } else {
                            Constant.showToast(context, "Something Went Wrong Try Again", 1);
                        }
                        BaseUrl.hideProgressDialog(progressDialog);
                    } catch (JSONException e) {
                        //
                        Constant.showToast(context, "Completed Successfully!", 1);
                        Intent myIntent = new Intent(CabZBookingDetails.this, MainActivity.class);
                        startActivity(myIntent);
                        finish();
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
        });
        BaseUrl.hideProgressDialog(progressDialog);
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
        MaterialButton membership_btn = dialog.findViewById(R.id.membership_btn);
        TextView titleView = dialog.findViewById(R.id.title_text);
        TextView descView = dialog.findViewById(R.id.desc_text);
        titleView.setText("Buy a Membership Plan!");
        descView.setText("Membership To Accept Bookings.");

        button.setOnClickListener(v -> {
            dialog.cancel();
//            dialog.dismiss();
//            dialog.cancel();
//            Constant.goToNextActivity(context, MainActivity.class);
            finish();
        });
        membership_btn.setOnClickListener(v -> {
            dialog.cancel();
            dialog.dismiss();
            dialog.cancel();
            Constant.goToNextActivity(context, Membership.class);
            finish();
        });

        ImageView closeBtn = dialog.findViewById(R.id.closeBtn);
        closeBtn.setOnClickListener(view1 -> dialog.dismiss());

        dialog.show();
    }

    private boolean checkSecurity() {
        String security_status = Constant.getString(context, Session.SECURITY);
        String membership_status = Constant.getString(context, Session.MEMBERSHIP);
        return !security_status.equalsIgnoreCase("0") || !membership_status.equalsIgnoreCase("0");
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


    private void assingToDriverDialog() {
        createProgressDialog();
        if (driverLists.isEmpty() || cab_type_list.isEmpty()) {
            getCabData();
        } else {
            showAssignDialog();
        }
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
                driverName = driverLists.get(position).getDriver_name();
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
                cabNo = cab_type_list.get(position).getRc_no();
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

            if (cabzAssignUrl != null && !cabzAssignUrl.isEmpty()) {
                assignConfirm();
            }else {
                Toast.makeText(context, "server is not working", Toast.LENGTH_SHORT).show();
            }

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
        params.put("drivername", driverName);
        params.put("cabno", cabNo);
        Log.d(TAG, " assignConfirm params:- "+ String.valueOf(params));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                cabzAssignUrl, params, response -> {
            Log.d(TAG, " assignConfirm response:- "+response.toString());

            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    Constant.showToast(context, "Assign Successfully", 1);
                } else {
                    Constant.showToast(context, "Something Went Wrong Try Again", 1);
                }
                getBookingList(new Session(this).getUserDetails().get(Session.VENDOR_ID));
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
//            getBookingList(new Session(this).getUserDetails().get(Session.VENDOR_ID));
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }


    public void getBookingList(String string) {
        createProgressDialog();
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("updated_api_booking", "anything");
        params.put("get_booking", "fetch");
        params.put("vendor_id", string);
        params.put("booking_id", booking_id);
        params.put("screen", "details");
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d("TAG", response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        if (jsonObject.getString("id").equalsIgnoreCase(booking_id)) {
                            Log.e("TAG", "onSuccess: " + jsonObject);
                            System.out.println("SUCESS "+jsonObject);
                            BookingModel model = new Gson().fromJson(jsonObject.toString(), BookingModel.class);
                            model.setId(jsonObject.getString("id"));
                            model.setStatus(jsonObject.getString("status"));
                            model.setBooking_from(jsonObject.getString("booking_from"));
                            model.setBooking_to(jsonObject.getString("booking_to"));
                            model.setBooking_stops(jsonObject.getString("booking_stops"));
                            model.setPickup_date(jsonObject.getString("pickup_date"));
                            model.setPickup_time(jsonObject.getString("pickup_time"));
                            model.setPickup_address(jsonObject.getString("pickup_address"));
                            model.setPrice(jsonObject.getString("price"));
                            model.setCab_type(jsonObject.getString("cab_type"));
                            model.setTrip_type(jsonObject.getString("trip_type"));
                            model.setToll_tax(jsonObject.getString("toll_tax"));
                            model.setDriver_id(jsonObject.getString("driver_id"));
                            model.setDrop_date(jsonObject.getString("drop_date"));
                            model.setCarrier(jsonObject.getString("carrier"));
                            model.setCab_id(jsonObject.getString("cab_id"));
                            model.setAdmin_commission(jsonObject.getString("admin_commission"));
                            if (jsonObject.has("extra_requirement"))
                                model.setExtra_requirement(jsonObject.getString("extra_requirement"));
                            if (jsonObject.has("driver_name"))
                                model.setDriver_name(jsonObject.getString("driver_name"));
                            if (jsonObject.has("cab_no"))
                                model.setCab_no(jsonObject.getString("cab_no"));
                            if (jsonObject.has("user_contact"))
                                model.setContact(jsonObject.getString("user_contact"));
                            if (jsonObject.has("accept_time"))
                                model.setAccept_time(jsonObject.getString("accept_time"));
                            if (jsonObject.has("booking_days"))
                                model.setBooking_days(jsonObject.getString("booking_days"));
                            if (jsonObject.has("number_of_passenger"))
                                model.setNo_of_people(jsonObject.getString("number_of_passenger"));
                            if (jsonObject.has("booking_hrs"))
                                model.setBooking_hrs(jsonObject.getString("booking_hrs"));
                            if (jsonObject.has("distance"))
                                model.setDistance(jsonObject.getString("distance"));
                            model.setTax(jsonObject.getString("tax"));
                            if (jsonObject.has("cab_image"))
                                model.setCab_img(jsonObject.getString("cab_image"));
                            if (jsonObject.has("luggage"))
                                model.setLuggage(jsonObject.getString("luggage"));
                            if (jsonObject.has("booking_type"))
                                model.setBooking_type(jsonObject.getString("booking_type"));
                            if (jsonObject.has("pet"))
                                model.setPet(jsonObject.getString("pet"));
                            if (jsonObject.has("remark"))
                                model.setRemark(jsonObject.getString("remark"));
                            if (jsonObject.has("night_charge"))
                                model.setNight_charge(jsonObject.getString("night_charge"));
                            if (jsonObject.has("parking"))
                                model.setParking(jsonObject.getString("parking"));
                            if (jsonObject.has("extra_price"))
                                model.setExtra_price(jsonObject.getString("extra_price"));
                            if (jsonObject.has("user_contact"))
                                model.setCustomer_contact(jsonObject.getString("user_contact"));
                           /* if (model.getStatus().equalsIgnoreCase("completed") || model.getStatus().equalsIgnoreCase("Reject")){
                               llContact.setVisibility(View.GONE);
                            }else{
                                llContact.setVisibility(View.VISIBLE);

                            }*/

                            tvName.setText("CUSTOMER NAME\n"+jsonObject.getString("name"));
                            tvNumber.setText("CUSTOMER NUMBER\n"+jsonObject.getString("contact"));


                            bookingDetails = model;
                            setdata(bookingDetails);



                            tvNumber.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent intent = new Intent(Intent.ACTION_DIAL);
                                    intent.setData(Uri.parse("tel:"+tvNumber.getText().toString()));
                                    context.startActivity(intent);
                                }
                            });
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
                    Intent serviceIntent = new Intent(context, AccountActivity.class);
                    serviceIntent.putExtra("points", Constant.getString(context, Session.WALLET_AMOUNT));
                    serviceIntent.putExtra("action", "Refund Admin Commission Amount for booking id: " + id);
                    serviceIntent.putExtra("txn_type", "credit");
                    serviceIntent.putExtra("txn_amount", adminCommision);
                    context.startService(serviceIntent);

                    Intent serviceIntent1 = new Intent(context, AccountActivity.class);
                    serviceIntent1.putExtra("points", Constant.getString(context, Session.WALLET_AMOUNT));
                    serviceIntent1.putExtra("action", "Cut Amount for cancelling booking id: " + id);
                    serviceIntent1.putExtra("txn_type", "debit");
                    serviceIntent1.putExtra("txn_amount", perchantAmount);
                    context.startService(serviceIntent1);

//                    getBookingList(Constant.getString(context, Session.VENDOR_ID));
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

    public void AcceptRejectBooking(final String id, final boolean isAccept, final String adminCommission) {
        createProgressDialog();
        progressDialog.setTitle("Updating Data");
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("update_booking", "upd");
        params.put("booking_id", id);
        params.put("company_type", getString(R.string.company_type));
        params.put("vendor_id", Constant.getString(CabZBookingDetails.this, Session.VENDOR_ID));
        if (isAccept) {
            params.put("status", "confirmed");
            params.put("vendor_name", Constant.getString(CabZBookingDetails.this, Session.FULL_NAME));
            params.put("vendor_phone", Constant.getString(CabZBookingDetails.this, Session.CONTACT));
            showAcceptedDialog(this);
        } else {
            params.put("status", "cancelled");
        }

        Log.d(TAG, " AcceptRejectBooking:- "+String.valueOf(params));

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                cabzBookingUrl, params, response -> {
            Log.d("TAG", response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    if (isAccept) {
                        Constant.showToast(CabZBookingDetails.this, "Accept Successfully...", 1);
                        int UserAmount = Integer.parseInt(Constant.getString(CabZBookingDetails.this, Session.WALLET_AMOUNT));
                        Log.e("TAG", "onResponse: " + UserAmount);
                        int balanceLeft = UserAmount - Integer.parseInt(adminCommission);
                        Log.e("TAG", "onResponse: " + balanceLeft);
                        Constant.setString(CabZBookingDetails.this, Session.WALLET_AMOUNT, String.valueOf(balanceLeft));
                        Intent serviceIntent = new Intent(CabZBookingDetails.this, AccountActivity.class);
                        serviceIntent.putExtra("points", Constant.getString(CabZBookingDetails.this, Session.WALLET_AMOUNT));
                        serviceIntent.putExtra("action", "Admin Commission Amount for booking id: " + id);
                        serviceIntent.putExtra("txn_type", "debit");
                        serviceIntent.putExtra("txn_amount", adminCommission);
                        CabZBookingDetails.this.startService(serviceIntent);
                        accept_lyt.setVisibility(View.GONE);
                    } else {
                        Constant.showToast(CabZBookingDetails.this, "Reject Successfully...", 1);
                    }

                    getBookingList(Constant.getString(CabZBookingDetails.this, Session.VENDOR_ID));
                } else {
                    if (response.getString("message").equalsIgnoreCase("This Booking is Already Assign to Another Vendor")) {
                        Constant.showToast(CabZBookingDetails.this, response.getString("message"), 1);

                        getBookingList(Constant.getString(CabZBookingDetails.this, Session.VENDOR_ID));
                        return;
                    }
                    Constant.showToast(CabZBookingDetails.this, "Not Updated Try Again...", 1);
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
                Constant.showToast(CabZBookingDetails.this, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public static void showAcceptedDialog(Context context) {
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.accepted_dialog);
        Window window = dialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();

        wlp.gravity = Gravity.CENTER;
        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setAttributes(wlp);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);

        ImageView imgSuccess = dialog.findViewById(R.id.imageSuccess);
        Glide.with(context)
                .asGif()
                .load(R.drawable.booking_accept).into(imgSuccess);
        dialog.show();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                dialog.dismiss();
            }
        }, 2000);
    }


    private void getCabZ4youUrlLiat() {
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

                        // Check for company_name and booking
                        String companyName = outputObject.getString("company_name");
                        if ("Cabz4you".equals(companyName) && outputObject.has("booking")) {
                            // Save booking data in a string
                            String bookingUrl = outputObject.getString("booking");
                            Log.d("BOOKING_URL", "Booking URL: " + bookingUrl);

                            // Save the URL in a variable (if needed)
                            cabzBookingUrl = bookingUrl;
                        }
                        if ("Cabz4you".equals(companyName) && outputObject.has("assign_driver")) {
                            // Save booking data in a string
                            String assignDriverUrl = outputObject.getString("assign_driver");
                            Log.d("BOOKING_URL", "Booking URL: " + assignDriverUrl);

                            // Save the URL in a variable (if needed)
                            cabzBookingUrl = assignDriverUrl;
                        }
                    }
                } else {
                    Constant.showToast(CabZBookingDetails.this, response.getString("message"), 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(CabZBookingDetails.this, getResources().getString(R.string.connection_time_out), 1);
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