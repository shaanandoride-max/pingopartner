package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.bumptech.glide.Glide;
import com.pingo.partner.R;
import com.pingo.partner.adapters.DonationAdapter;
import com.pingo.partner.databinding.ActivityDonationPageBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.DonationModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class DonationPage extends AppCompatActivity implements PaymentResultListener {

    String TAG = "DonationPageData";

    ActivityDonationPageBinding binding;

    String message = "Payment For Donation";
    String donationAmount;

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
        binding = ActivityDonationPageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        @SuppressLint({"MissingInflatedId", "LocalSuppress"}) Toolbar toolbar = findViewById(R.id.toolbar);
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Donation");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }

        setPriceHint(binding.priceHint1);
        setPriceHint(binding.priceHint2);
        setPriceHint(binding.priceHint3);
        setPriceHint(binding.priceHint4);
        setPriceHint(binding.priceHint5);
        setPriceHint(binding.priceHint6);

        setDonationData();

        binding.donate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                donationAmount = Objects.requireNonNull(binding.donationAmount.getText()).toString().trim();
                if (donationAmount.isEmpty()){
                    Toast.makeText(DonationPage.this, "Please add amount first", Toast.LENGTH_SHORT).show();
                    binding.donationAmount.setError("Add amount");
                    return;
                }
                else {
                    donate(donationAmount);
                }
            }
        });

    }

    public void donate(String ActualPrice){
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("anything", "1");
        params.put("amount", ActualPrice);

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.razorpayOrder, params, response -> {
            Log.d(TAG, "response" + response.toString());
            try {
                // Parse the response string into a JSONObject
                JSONObject responseObject = new JSONObject(String.valueOf(response));
                if (responseObject.getJSONObject("orders").has("error")){
                    Log.d(TAG, "attemptWallet response error");
                    Constant.showToast(DonationPage.this, "Server not responding, please try after some time", 1);
                    BaseUrl.transactionFailed(TAG, DonationPage.this, ActualPrice, "Donation", "razorpay key not working");
                    return;
                }

                boolean status = response.getBoolean("status");
                if (status) {

                    // Get the "orders" JSONObject from the response
                    JSONObject ordersObject = responseObject.getJSONObject("orders");

                    // Extract the "id" field from the "orders" object
                    String orderId = ordersObject.getString("id");
                    String amount = ordersObject.getString("amount");
                    GetApiKey(amount, orderId);
                } else {
                    Constant.showToast(DonationPage.this, "Something went wrong... Please Try Again Later!", 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(DonationPage.this, getResources().getString(R.string.connection_time_out), 1);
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

    private void GetApiKey(final String Amount, String orderId) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("anything", "anything");

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.PAYMENT_METHOD, params, response -> {
            Log.d("TAG", "response" + response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    String rzr_pay_key = response.getString("msg");
                    if (rzr_pay_key.length() > 7) {
                       getPaymentMethod(Constant.getString(DonationPage.this, Session.FULL_NAME),
                                Amount,
                                Constant.getString(DonationPage.this, Session.EMAIL),
                                Constant.getString(DonationPage.this, Session.CONTACT),
                                rzr_pay_key,
                                message,
                               orderId);
                    } else Constant.showToast(DonationPage.this, "Something went wrong...", 1);
                } else {
                    Constant.showToast(DonationPage.this, "Something went wrong... Please Try Again Later!", 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(DonationPage.this, getResources().getString(R.string.connection_time_out), 1);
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

    public void getPaymentMethod(String name, String amount, String email, String phone, String key, String description, String orderId) {
        final Checkout co = new Checkout();
        co.setKeyID(key);
        try {
            JSONObject options = new JSONObject();

            options.put("name", name);
            options.put("description", description);
            //You can omit the image option to fetch the image from dashboard
            options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.png");
            options.put("currency", "INR");

            options.put("amount", amount);
            options.put("order_id", orderId);

            JSONObject preFill = new JSONObject();

            preFill.put("email", email);

            preFill.put("contact", phone);

            options.put("prefill", preFill);

            co.open(DonationPage.this, options);

        } catch (Exception e) {
            Constant.showToast(this, "Error in payment: " + e.getMessage(), 1);
            e.printStackTrace();
        }
    }

    @Override
    public void onPaymentSuccess(String s) {
        try {
            binding.donationAmount.setText("");
            showThankYouDialog();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onPaymentError(int i, String s) {
//        Constant.showToast(DonationPage.this, "Payment canceled", 1);
        Constant.showToast(DonationPage.this, "Payment has been cancelled or failed ", 1);
        BaseUrl.transactionFailed(TAG, DonationPage.this, donationAmount, "Donation",  "Transaction failed or Cancelled");
    }

    public void showThankYouDialog() {
        // Inflate the custom layout
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.thank_you_dialog, null);

        // Build the dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Set up the views
        dialogView.findViewById(R.id.imageViewThankYou);
        dialogView.findViewById(R.id.textViewThankYouMessage);
        Button buttonOk = dialogView.findViewById(R.id.buttonOk);

        // Set click listener for the OK button
        buttonOk.setOnClickListener(v -> dialog.dismiss());

        // Show the dialog
        dialog.show();
    }



    private void setDonationData() {
        String tag_json_obj = "json_setDonationData_req";
        Map<String, String> params = new HashMap<String, String>();

        params.put("get_donation", "fetch");
        Log.d(TAG, "params" + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.DONATION, params, response -> {
            Log.d(TAG, " Donation Api response "+response.toString());

            try {
                // Parse banner and message
                String banner = "";
                if (response.has("msg")) {
                    JSONArray msgArray = response.getJSONArray("msg");
                    if (msgArray.length() > 0) {
                        JSONObject msgObject = msgArray.getJSONObject(0);
                        banner = msgObject.optString("banner");
                        Glide.with(DonationPage.this).load(BaseUrl.BASE_URL + banner).into(binding.topBanner);
                        message = msgObject.optString("message");
                    }
                }

                // Parse donation_list
                ArrayList<DonationModel> donationList = new ArrayList<>();
                if (response.has("donation_list")) {
                    JSONArray donationArray = response.getJSONArray("donation_list");
                    for (int i = 0; i < donationArray.length(); i++) {
                        JSONObject donationObject = donationArray.getJSONObject(i);

                        // Extract data from each donation object
                        String d_id = donationObject.optString("d_id");
                        String donation_id = donationObject.optString("donation_id");
                        String image = donationObject.optString("image");
                        String description = donationObject.optString("description");

                        // Add to donation list
                        DonationModel donation = new DonationModel(d_id, donation_id, image, description);
                        donationList.add(donation);
                    }

                    DonationAdapter donationAdapter = new DonationAdapter(DonationPage.this, donationList);
                    binding.donationRecyclerview.setAdapter(donationAdapter);
                }

                // Log or use the data
                Log.d("TAG_BANNER", "Banner: " + banner);
                Log.d("TAG_MESSAGE", "Message: " + message);
                Log.d("TAG_DONATION_LIST", "Donation List: " + donationList.toString());

            } catch (JSONException e) {
                e.printStackTrace();
                Log.e("TAG_JSON_ERROR", "Error parsing JSON: " + e.getMessage());
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG002", "Error: " + error.getMessage());

            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(DonationPage.this, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void setPriceHint(TextView hint){
        hint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.donationAmount.setText(hint.getText().toString());
            }
        });
    }
}