package com.pingo.partner.activity;

import static android.content.pm.PackageManager.*;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.pingo.partner.R;
import com.pingo.partner.adapters.InvoiceHistoryAdapter;
import com.pingo.partner.databinding.ActivityInvoiceBinding;
import com.pingo.partner.databinding.ActivityInvoiceHistoryBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.InvoiceHistoryModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.CustomVolleyMultipartRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class InvoiceHistory extends AppCompatActivity {
    String TAG = "InvoiceHistoryData";
    ActivityInvoiceHistoryBinding binding;
    ArrayList<InvoiceHistoryModel> list;
    Session session;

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
        binding = ActivityInvoiceHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        try {
            Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Invoice History");
            toolbar.setNavigationOnClickListener(v -> back());
        } catch (Exception e) {
            e.printStackTrace();
        }

        session = new Session(InvoiceHistory.this);
        list = new ArrayList<>();
        getHistoryData();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 1);
        }

    }


    public void getHistoryData() {
        String tag_json_obj = "json_InvoiceData_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_invoice", "anything");
        params.put("vendor_id", session.getUserDetails().get(Session.VENDOR_ID));

        Log.d(TAG, "fetchSupportData: " + params);


        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.InvoiceData, params, response -> {
            Log.d(TAG, "json_InvoiceData_req:- "+ response.toString());

            try {
                boolean status = response.getBoolean("status");
                if (status) {

                    JSONArray dataArray = response.optJSONArray("msg");  // Access the array with key "0"
                    if (dataArray != null) {
                        for (int i = 0; i < dataArray.length(); i++) {
                            JSONObject dataObject = dataArray.getJSONObject(i);

                            InvoiceHistoryModel invoice = new InvoiceHistoryModel();
                            invoice.setId(dataObject.getString("id"));
                            invoice.setInvoice_id(dataObject.getString("invoice_id"));
                            invoice.setVendor_id(dataObject.getString("vendor_id"));
                            invoice.setFile_name(dataObject.getString("file_name"));
                            invoice.setFile(dataObject.getString("file"));
                            invoice.setTrip_type(dataObject.getString("trip_type"));
                            invoice.setInvoice_no(dataObject.getString("invoice_no"));
                            invoice.setPickup_address(dataObject.getString("pickup_address"));
                            invoice.setDrop_address(dataObject.getString("drop_address"));
                            invoice.setPickup_date(dataObject.getString("pickup_date"));
                            invoice.setDrop_date(dataObject.getString("drop_date"));
                            invoice.setCab_type(dataObject.getString("cab_type"));
                            invoice.setPrice(dataObject.getString("price"));
                            invoice.setPer_km(dataObject.getString("per_km"));
                            invoice.setDistance(dataObject.getString("distance"));
                            invoice.setToll_tax(dataObject.getString("toll_tax"));
                            invoice.setState_tax(dataObject.getString("state_tax"));
                            invoice.setWaiting_time(dataObject.getString("waiting_time"));
                            invoice.setWaiting_time(dataObject.getString("waiting_charge"));
                            invoice.setExtra_km_travelled(dataObject.getString("extra_km_travelled"));
                            invoice.setExtra_charge_per_km(dataObject.getString("extra_charge_per_km"));
                            invoice.setNo_of_night_days(dataObject.getString("no_of_night_days"));
                            invoice.setDriver_allowance(dataObject.getString("driver_allowance"));
                            invoice.setCustomer_name(dataObject.getString("customer_name"));
                            invoice.setCustomer_number(dataObject.getString("customer_number"));
                            invoice.setDriver_name(dataObject.getString("driver_name"));
                            invoice.setVehicle_number(dataObject.getString("vehicle_number"));
                            invoice.setBilling_date(dataObject.getString("billing_date"));
                            invoice.setCustomer_email(dataObject.getString("customer_email"));
                            invoice.setGst(dataObject.getString("gst"));
                            invoice.setOrder_no(dataObject.getString("order_no"));
                            invoice.setInvoice_status_value(dataObject.getString("invoice_status_value"));
                            invoice.setCustomer_address(dataObject.getString("customer_address"));
                            invoice.setParking_charge(dataObject.getString("parking_charge"));
                            invoice.setCreated_at(dataObject.getString("created_at"));
                            invoice.setInvoice_type(dataObject.getString("invoice_type"));

                            list.add(invoice);
                        }
                        InvoiceHistoryAdapter adapter = new InvoiceHistoryAdapter(InvoiceHistory.this, list);
                        binding.historyList.setAdapter(adapter);
                    }

                    // Use the list as needed, e.g., pass it to an adapter or save it in a field
                    Log.d(TAG, "Invoice List Parsed " + list.size() + " invoices.");

                } else {
                    Log.d(TAG, "Status is false");
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            Log.d(TAG, "Error: " + error.getMessage());
            VolleyLog.d("TAG", "Error: " + error.getLocalizedMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(InvoiceHistory.this, getResources().getString(R.string.connection_time_out), 1);
            }
            if (error instanceof ServerError) {
                VolleyLog.d("TAG", "Error: server Error");
            }
            if (error instanceof ParseError) {
                VolleyLog.d("TAG", "Error: ParseError Error");
            }
//            throw new RuntimeException(error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void back() {
        Intent back = new Intent(InvoiceHistory.this, InvoiceActivity.class);
        finish();
        startActivity(back);
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        back();
    }
}