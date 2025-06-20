package com.pingo.partner.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Application;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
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
import com.google.android.material.snackbar.Snackbar;
import com.pingo.partner.R;
import com.pingo.partner.ads.AdsHelper;
import com.pingo.partner.ads.OpenAds;
import com.pingo.partner.databinding.ActivityLeadsBookingDetailBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.InternetConnection;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONException;

import java.util.HashMap;
import java.util.Map;

public class LeadsBookingDetail extends AppCompatActivity {

    ActivityLeadsBookingDetailBinding binding;
    Intent callIntent;
    private final static int MY_PERMISSIONS_REQUEST_CALL_PHONE = 23;
    boolean isCallClicked = true;
    private Toolbar toolbar;
    String chatContact;
    private ProgressDialog progressDialog;
    BookingModel bookingModel;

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

        try {
            bookingModel = (BookingModel) getIntent().getSerializableExtra("bookingData");

        } catch (Exception e) {
//            throw new RuntimeException(e);
        }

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
            });

            binding.whatsappUs.setOnClickListener(view -> {
                isCallClicked = false;
                chatContact = bookingModel.getContact();
                check();
            });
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

    private void check() {
        if (InternetConnection.checkConnection(this)) {
            // Replace `view` with a suitable view in your adapter.
            Snackbar.make(binding.getRoot(), "No internet connection available", Snackbar.LENGTH_INDEFINITE)
                    .setAction("Retry", v -> check())
                    .show();
        } else {
            timer();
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
            // Check if WhatsApp is installed
            Intent intent = new Intent(Intent.ACTION_VIEW);
            String url = "https://wa.me/" + phoneNumber;  // URL to open WhatsApp chat
            intent.setPackage("com.whatsapp");
            intent.setData(Uri.parse(url));

            // Verify that the intent will resolve to an activity
            if (intent.resolveActivity(getPackageManager()) != null) {
               startActivity(intent);
            } else {
                Toast.makeText(this, "WhatsApp is not installed", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to open WhatsApp", Toast.LENGTH_SHORT).show();
        }
    }
}