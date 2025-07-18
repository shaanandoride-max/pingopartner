package com.pingo.partner.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Application;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.pingo.partner.MultiLanguageApp;
import com.pingo.partner.R;
import com.pingo.partner.ads.AdsConstants;
import com.pingo.partner.ads.AdsHelper;
import com.pingo.partner.ads.OpenAds;
import com.pingo.partner.databinding.ActivityLeadsBookingDetailBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Pref;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.Constants;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.InternetConnection;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class LeadsBookingDetail extends AppCompatActivity {
    String TAG = "LeadsBookingDetailData";
    ActivityLeadsBookingDetailBinding binding;
    Intent callIntent;
    private final static int MY_PERMISSIONS_REQUEST_CALL_PHONE = 23;
    boolean isCallClicked = true;
    private Toolbar toolbar;
    String chatContact;
    private ProgressDialog progressDialog;
    BookingModel bookingModel;

    String notificationBookingId = "";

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

    @SuppressLint({"SetTextI18n", "ResourceType"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLeadsBookingDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        toolbar = findViewById(R.id.toolbar);
        setUpViews();

        progressDialog = new ProgressDialog(LeadsBookingDetail.this);
        progressDialog.setTitle("Please Wait...");
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);

        try {
            notificationBookingId = getIntent().getStringExtra("bookingId");
//            bookingModel = (BookingModel) getIntent().getSerializableExtra("bookingData");

        } catch (Exception e) {
//            throw new RuntimeException(e);
        }

        getLeadsBookingList();
    }


    private void checkMemberShipStatus(BookingModel bookingModel, String checkType) {
        // 0 for chat, 1 for call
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
                                Log.d(TAG, "checkMemberShipStatus: "+" type "+jsonObject.getString("name") + " status: " + jsonObject.getString("status"));
                                if (jsonObject.getString("name").equalsIgnoreCase("Leads booking")) {
                                    if (jsonObject.getString("status").equalsIgnoreCase("1")) {
                                        ismMemberShipAvailable = true;
                                        break;
                                    }
                                }
                            }
                        }

                        if (ismMemberShipAvailable) {
                            checkActiveMemberShipStatus(bookingModel, checkType);
                        } else {
                            hideProgressDialog();
                            if (checkType.equalsIgnoreCase("0")){
                                isCallClicked = false;
                                chatContact = bookingModel.getContact();
                                check();
                            }else if (checkType.equalsIgnoreCase("1")){
                                callIntent = new Intent(Intent.ACTION_CALL);
                                callIntent.setData(Uri.parse("tel:" + bookingModel.getContact()));
                                if (ContextCompat.checkSelfPermission(this,
                                        Manifest.permission.CALL_PHONE)
                                        != PackageManager.PERMISSION_GRANTED) {

                                    ActivityCompat.requestPermissions(this,
                                            new String[]{Manifest.permission.CALL_PHONE},
                                            MY_PERMISSIONS_REQUEST_CALL_PHONE);

                                    // MY_PERMISSIONS_REQUEST_CALL_PHONE is an
                                    // app-defined int constant. The callback method gets the
                                    // result of the request.
                                } else {
                                    //You already have permission
                                    try {
                                        isCallClicked = true;
                                        check();
                                    } catch (SecurityException e) {
                                        e.printStackTrace();
                                    }
                                }
                            }
                        }
                    } catch (JSONException e) {
                        Toast.makeText(LeadsBookingDetail.this, "Service is not available", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "checkMemberShipStatus error" + e);
                        hideProgressDialog();
                        e.printStackTrace();
                    }
                }, error -> {
            Toast.makeText(LeadsBookingDetail.this, "Service is not available", Toast.LENGTH_SHORT).show();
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

    private void checkActiveMemberShipStatus(BookingModel bookingModel, String checkType) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_active", "fetch");
        params.put("vendor_id", Constant.getString(LeadsBookingDetail.this, Session.VENDOR_ID));
        Log.e(TAG, "acceptBtn membership check: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.MEMBERSHIP, params, response -> {
            Log.d(TAG, response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    hideProgressDialog();
                    if (checkType.equalsIgnoreCase("0")){
                        isCallClicked = false;
                        chatContact = bookingModel.getContact();
                        check();
                    }else if (checkType.equalsIgnoreCase("1")){
                        callIntent = new Intent(Intent.ACTION_CALL);
                        callIntent.setData(Uri.parse("tel:" + bookingModel.getContact()));
                        if (ContextCompat.checkSelfPermission(this,
                                Manifest.permission.CALL_PHONE)
                                != PackageManager.PERMISSION_GRANTED) {

                            ActivityCompat.requestPermissions(this,
                                    new String[]{Manifest.permission.CALL_PHONE},
                                    MY_PERMISSIONS_REQUEST_CALL_PHONE);

                            // MY_PERMISSIONS_REQUEST_CALL_PHONE is an
                            // app-defined int constant. The callback method gets the
                            // result of the request.
                        } else {
                            //You already have permission
                            try {
                                isCallClicked = true;
                                check();
                            } catch (SecurityException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                } else {
                    showSecurityDialog();
                }
            } catch (JSONException e) {
                hideProgressDialog();
                Toast.makeText(LeadsBookingDetail.this, "Server not responding", Toast.LENGTH_SHORT).show();
                hideProgressDialog();
                e.printStackTrace();
            }
        }, error -> {
            hideProgressDialog();
            error.printStackTrace();
            Log.d(TAG, "Volley Error: " + error.getMessage());
            Toast.makeText(LeadsBookingDetail.this, "Server not responding", Toast.LENGTH_SHORT).show();
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(LeadsBookingDetail.this, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void showSecurityDialog() {
        hideProgressDialog();
        final Dialog dialog = new Dialog(LeadsBookingDetail.this);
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

        titleView.setText("Buy a Membership Plan");
        descView.setText("By membership to use this service.");

        membership_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Constant.goToNextActivity(LeadsBookingDetail.this, Membership.class);
                dialog.dismiss();
            }
        });

        ImageView closeBtn = dialog.findViewById(R.id.closeBtn);
        closeBtn.setOnClickListener(view1 -> dialog.dismiss());


        dialog.show();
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

    private void setUpViews() {
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Leads Details");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private void getLeadsBookingList() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_lead", "fetch");

        Log.e(TAG, "getLeadsBookingList: " + params);

        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.Leads, params, response -> {
            Log.d(TAG, "getLeadsBookingList: " + response.toString());

            try {
                // Check if the status is true
                if (response.getBoolean("status")) {
                    // Get the msg array from the response
                    JSONArray msgArray = response.getJSONArray("msg");
                    ArrayList<BookingModel> tempDataList = new ArrayList<>();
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


                        if (!notificationBookingId.isEmpty() && notificationBookingId.equalsIgnoreCase(leadJson.getString("id"))) {
                            Log.d(TAG, "LeadsNewBookingId: " + "id:- " + leadJson.getString("id") + " notificationBookingId:- " + notificationBookingId);
                            Log.d(TAG, "LeadsNewBookingId: " + "Received data: " + " id:- " + model.getId() + " pickup_address:- " +
                                    model.getBooking_from() + " drop_address:- " + model.getBooking_to() + " message:- " + model.getMessage());
                            bookingModel = model;
                            setLeadsData();
                            return;
                        }
                    }

                }

            } catch (JSONException e) {
                e.printStackTrace();
                Log.e(TAG, "JSON Parsing error: " + e.getMessage());
            }
        }, error -> {
            error.printStackTrace();
            /*if (isAll) {
                getOtherAppsUrlLiat(false, isAll);
            }*/
            Log.d(TAG, "Volley Error: " + error.getMessage());
           /* if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(getContext(), getResources().getString(R.string.connection_time_out), 1);
            }*/
        });

        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    @SuppressLint("ResourceType")
    private void setLeadsData() {
        if (bookingModel != null) {
            if (bookingModel.getStatus().equalsIgnoreCase("0")){
                binding.contactLayout.setVisibility(View.VISIBLE);
                binding.status.setVisibility(View.GONE);
            }else if (bookingModel.getStatus().equalsIgnoreCase("1")){
                binding.status.setText("Booked");
                binding.status.setBackgroundColor(Color.parseColor(getString(R.color.green)));
            }else if (bookingModel.getStatus().equalsIgnoreCase("2")){
                binding.status.setText("cancelled");
                binding.status.setBackgroundColor(Color.parseColor(getString(R.color.red)));
            }
            binding.carType.setText(bookingModel.getCab_type());
            binding.createdAt.setText(bookingModel.getCreated_at());
            binding.from.setText(bookingModel.getBooking_from());
            binding.to.setText(bookingModel.getBooking_to());
            binding.message.setText(bookingModel.getMessage());

            binding.call.setOnClickListener(view -> {
                checkMemberShipStatus(bookingModel, "1");
            });

            binding.whatsappUs.setOnClickListener(view -> {
                checkMemberShipStatus(bookingModel, "0");
            });
        }
    }

    private void check() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_mob", "anything");
        Log.e(TAG, "fetchSupportData: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.AdsSettings, params, response -> {
            Log.d(TAG, response.toString());

            try {
                boolean status = response.getBoolean("status");
                JSONObject data = response.getJSONObject("msg");
                runLeadsContact(status && data.getString("status").equalsIgnoreCase("1") &&
                        !data.getString("lead_status").equalsIgnoreCase("null") &&
                        data.getString("lead_status").equalsIgnoreCase("1"));
            } catch (JSONException e) {
                e.printStackTrace();
                runLeadsContact(false);
            }
        }, error -> {
            error.printStackTrace();
            runLeadsContact(false);
            Log.d(TAG, "Volley Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void runLeadsContact(boolean showAds){
        if (showAds) {
            if (InternetConnection.checkConnection(this)) {
                // Replace `view` with a suitable view in your adapter.
                Snackbar.make(binding.getRoot(), "No internet connection available", Snackbar.LENGTH_INDEFINITE)
                        .setAction("Retry", v -> runLeadsContact(showAds))
                        .show();
            }else {
                timer();
            }
        }else {
            if (isCallClicked) {
                leadsContactCount(bookingModel.getId(), "0", "1");
                startActivity(callIntent);
            } else {
                openWhatsAppChat(chatContact);
            }
        }
    }

    private void timer() {
        try {
            if (AdsHelper.getIsAds(LeadsBookingDetail.this) && AdsHelper.getOpenId(LeadsBookingDetail.this).length() > 5) {
                // Step 1: Show the ProgressDialog
                progressDialog = new ProgressDialog(this);
                progressDialog.setMessage("Loading ad...");
                progressDialog.setCancelable(false);
                progressDialog.show();

                new Handler(Looper.getMainLooper()).postDelayed(() -> runOnUiThread(() -> {
                    Application application = getApplication();
                    ((OpenAds) application).showAdIfAvailable(LeadsBookingDetail.this, () -> {
                        // Step 2: Dismiss the ProgressDialog once ad is shown
                        if (progressDialog != null && progressDialog.isShowing()) {
                            progressDialog.dismiss();
                        }

                        // Optional: perform actions after the ad is shown
                        if (isCallClicked) {
                            leadsContactCount(bookingModel.getId(), "0", "1");
                            startActivity(callIntent);
                        } else {
                            openWhatsAppChat(chatContact);
                        }
                    });
                }), 3500);
            } else {
                // Dismiss ProgressDialog if there's an error
                if (progressDialog != null && progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                // Optional: perform actions after the ad is shown
                if (isCallClicked) {
                    leadsContactCount(bookingModel.getId(), "0", "1");
                    startActivity(callIntent);
                } else {
                    openWhatsAppChat(chatContact);
                }
            }
        } catch (Exception e) {
            // Dismiss ProgressDialog if there's an error
            if (progressDialog != null && progressDialog.isShowing()) {
                progressDialog.dismiss();
            }
            // Optional: perform actions after the ad is shown
            if (isCallClicked) {
                leadsContactCount(bookingModel.getId(), "0", "1");
                startActivity(callIntent);
            } else {
                openWhatsAppChat(chatContact);
            }
        }
    }

    public void leadsContactCount(String leadsId, String whatsAppCountStatus, String callCountStatus) {
        String tag_json_obj = "json_leadsContactCount_req";
        Map<String, String> params = new HashMap<String, String>();

        params.put("vendor_id", Constant.getString(LeadsBookingDetail.this, Session.VENDOR_ID));
        params.put("lead_id", leadsId);
        params.put("whatsapp", whatsAppCountStatus);
        params.put("call", callCountStatus);

        Log.e("TAG", "fetchSupportData: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.Leads_contact_count, params, response -> {
            Log.d("TAG", response.toString());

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
                Constant.showToast(LeadsBookingDetail.this, getResources().getString(R.string.connection_time_out), 1);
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

    public void openWhatsAppChat(String phoneNumber) {
        leadsContactCount(bookingModel.getId(), "1", "0");
        try {
            String message = "Dear Sir \uD83D\uDE4F \n\n" +
                    "Mein aapki lead \uD83D\uDE97 mein interested hun, jo aapne Pingo Partner app \uD83D\uDCF1 par dali hai\n";

            if (!bookingModel.getPickup_address().isEmpty()) {
                message += "\n📍 Pickup: " + bookingModel.getBooking_from();
            }
            if (!bookingModel.getBooking_to().isEmpty()) {
                message += "\n📍 Drop: " + bookingModel.getBooking_to();
            }
            if (!bookingModel.getCab_type().isEmpty()) {
                message += "\n🚗 Car Type: " + bookingModel.getCab_type();
            }
            if (!bookingModel.getMessage().isEmpty()) {
                message += "\n🧾 Message: " + bookingModel.getMessage();
            }

            message += "\n\nPingo Partner app download kariye:\n🔗 https://play.google.com/store/apps/details?id=" + getPackageName();

            // Clean the phone number (remove +, -, spaces, etc.)
            phoneNumber = phoneNumber.replaceAll("[^\\d]", "");

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://api.whatsapp.com/send?phone=" + phoneNumber + "&text=" + Uri.encode(message)));
            intent.setPackage("com.whatsapp");

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "Please install WhatsApp first.", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to open WhatsApp", Toast.LENGTH_SHORT).show();
        }
    }

    /*public void openWhatsAppChat(String phoneNumber) {
        leadsContactCount(bookingModel.getId(), "1", "0");
        try {
            String message = "Dear Sir \uD83D\uDE4F \n\n" +
                    "Mein aapki lead \uD83D\uDE97 mein interested hun, jo aapne Pingo Partner app \uD83D\uDCF1 par dali hai\n";

            if (!bookingModel.getPickup_address().isEmpty()) {
                message += "\n📍 Pickup: " + bookingModel.getBooking_from();
            }
            if (!bookingModel.getBooking_to().isEmpty()) {
                message += "\n📍 Drop: " + bookingModel.getBooking_to();
            }
            if (!bookingModel.getCab_type().isEmpty()) {
                message += "\n🚗 Car Type: " + bookingModel.getCab_type();
            }
            if (!bookingModel.getMessage().isEmpty()) {
                message += "\n🧾 Message: " + bookingModel.getMessage();
            }

            message += "\n\nPingo Partner app download kariye:\n🔗 https://play.google.com/store/apps/details?id=" + getPackageName();

            // Creating new intent
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.setPackage("com.whatsapp");

            intent.putExtra(Intent.EXTRA_TEXT, message);
            if (intent.resolveActivity(getPackageManager()) == null) {
                Toast.makeText(LeadsBookingDetail.this, "Please install WhatsApp first.", Toast.LENGTH_SHORT).show();
                return;
            }
            // Starting WhatsApp
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to open WhatsApp", Toast.LENGTH_SHORT).show();
        }
    }*/
}