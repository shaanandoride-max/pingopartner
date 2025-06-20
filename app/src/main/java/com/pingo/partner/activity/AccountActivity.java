package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.kongzue.dialogx.dialogs.CustomDialog;
import com.kongzue.dialogx.interfaces.OnBindView;
import com.pingo.partner.R;
import com.pingo.partner.ads.Admob;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.service.AddMoneyToWallet;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class AccountActivity extends BaseActivity implements PaymentResultListener {

    String TAG = "AccountActivityData";

    public static String gst;
    @SuppressLint("StaticFieldLeak")
    private static TextView gst_tv;
    CardView active_lyt;

    TextView price;
    TextView planName;
    TextView start;
    TextView end;
    TextView validity;
    Session session;
    private AccountActivity activity;
    private AppCompatEditText amountEditText;
    private AppCompatButton add_wallet_btn;
    private TextView wallet_amountTextVIew;
    private ProgressDialog progressDialog;
    private String addedAmount;
    private Toolbar toolbar;
    private TextView days_left_tv;


    ImageView paytm;


    @Override
    public void onPaymentError(int i, String s) {
//        Constant.showToast(activity, "Error in payment: " + s, 1);
        Constant.showToast(AccountActivity.this, "Payment has been cancelled or failed ", 1);
        BaseUrl.transactionFailed(TAG, AccountActivity.this, addedAmount, "Wallet","Transaction failed or Cancelled");
    }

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
        setContentView(R.layout.activity_account);
        activity = this;
        toolbar = findViewById(R.id.toolbar);
        session = new Session(activity);

        active_lyt = findViewById(R.id.active_lyt);
        price = findViewById(R.id.prices);
        planName = findViewById(R.id.plan_name);
        validity = findViewById(R.id.duration);
        start = findViewById(R.id.start);
        end = findViewById(R.id.end);

        paytm = findViewById(R.id.paytm);

        wallet_amountTextVIew = findViewById(R.id.wallet_amount_textView);
        AppCompatButton wallet_history = findViewById(R.id.wallet_history);
        AppCompatButton commission_history = findViewById(R.id.commission_history);
        gst_tv = findViewById(R.id.gst_tv);
        amountEditText = findViewById(R.id.addAmountEditText);
        add_wallet_btn = findViewById(R.id.add_money_btn);

//        renew_membership = findViewById(R.id.renew_membership);
        days_left_tv = findViewById(R.id.days_left_tv);
//        add_money_now = findViewById(R.id.add_money_now);
//        commission_add_now = findViewById(R.id.commission_add_now);
//        debit_req_now = findViewById(R.id.debit_req_now);

        if (Constant.getString(AccountActivity.this, Session.WALLET_ADS_STATUS).equalsIgnoreCase("1")) {
            Admob.setBanner(this, findViewById(R.id.banner));
        }

        progressDialog = new ProgressDialog(activity);
        progressDialog.setTitle("Getting Data");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setIcon(ContextCompat.getDrawable(activity, R.drawable.ic_person));
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
//        getActive();
        setUpViews();
        GetGst();
//        getCommissionData();
        wallet_history.setOnClickListener(view -> {
            overridePendingTransition(R.anim.enter, R.anim.exit);
            Intent intent = new Intent(activity, TransHistoryActivity.class);
            intent.putExtra("type", "wallet");
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        });

        paytm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Toast.makeText(activity, "Coming Soon", Toast.LENGTH_LONG).show();
               /* isRazorPay = false;
                if (TextUtils.isEmpty(amountEditText.getText().toString().trim())) {
                    amountEditText.setError("Enter Amount");
                    amountEditText.requestFocus();
                    return;
                }
                if (amountEditText.getText().toString().trim().equalsIgnoreCase("0")) {
                    amountEditText.setError("Enter Correct Amount");
                    amountEditText.requestFocus();
                    return;
                }
                addedAmount = amountEditText.getText().toString().trim();
                Double GSTT = Double.parseDouble(addedAmount) * Double.parseDouble(gst) / 100;
                Double AMOOUNT = Double.parseDouble(addedAmount) + GSTT;

//                payUsingPaytm("Rahul Kumar","9837802987@ybl",String.valueOf(AMOOUNT),"Order Payment");
                initiateUPIPayment("Rahul Kumar","9837802987@ybl",String.valueOf(AMOOUNT),"Order Payment", "PINGO"+ UUID.randomUUID().toString().replace("-", ""), "");
*/
            }
        });

        /*debit_history.setOnClickListener(view -> {
            Intent intent = new Intent(activity, TransHistoryActivity.class);
            intent.putExtra("type", "commission");
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        });*/
        commission_history.setOnClickListener(view -> {
            Intent intent = new Intent(activity, TransHistoryActivity.class);
            intent.putExtra("type", "commission");
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        });
    }


    private void setUpViews() {

        wallet_amountTextVIew.setText("₹" + Constant.getString(activity, Session.WALLET_AMOUNT));

        add_wallet_btn.setOnClickListener(v -> attemptWallet());

//        renew_membership.setOnClickListener(v -> Toast.makeText(AccountActivity.this, "In Development!", Toast.LENGTH_SHORT).show());        //TODO CLICKS FOR THESE BUTTONs


//        add_money_now.setOnClickListener(v -> Toast.makeText(AccountActivity.this, "In Development!", Toast.LENGTH_SHORT).show());        //TODO CLICKS FOR THESE BUTTONs


//        commission_add_now.setOnClickListener(v -> Toast.makeText(AccountActivity.this, "In Development!", Toast.LENGTH_SHORT).show());        //TODO CLICKS FOR THESE BUTTONs


//        debit_req_now.setOnClickListener(v -> Toast.makeText(AccountActivity.this, "In Development!", Toast.LENGTH_SHORT).show());        //TODO CLICKS FOR THESE BUTTONs

        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Account");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void GetGst() {
        // Tag used to cancel the request
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put(getString(R.string.anything), getString(R.string.anything));

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.GST, params, response -> {
            Log.d("TAG", "response + GST : " + response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    gst = response.getString("msg");
                    gst_tv.setText(gst + "% Transaction Fee. ");
                } else {
                    Constant.showToast(activity, "Something went wrong... Please Try Again Later!", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(activity, AccountActivity.this.getResources().getString(R.string.connection_time_out), 1);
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

    /*private void getCommissionData() {
        // Tag used to cancel the request
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put(getString(R.string.anything), getString(R.string.anything));
        params.put("vendor_id", Constant.getString(AccountActivity.this, Session.VENDOR_ID));
        Log.e("COMMISSION", "response + COMMISSION : " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.COMMISSION, params, response -> {
            Log.e("COMMISSION", "response + COMMISSION : " + response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    String credit = response.getString("credit");
                    commision_credit.setText("₹" + credit);
                    String withdrawal = response.getString("withdrawal");
                    commision_withdrawl.setText("₹" + withdrawal);
                } else {
                    Constant.showToast(activity, "Something went wrong... Please Try Again Later!", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            VolleyLog.d("COMMISSION", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(activity, AccountActivity.this.getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new
                DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }*/

    private void attemptWallet() {
        if (TextUtils.isEmpty(amountEditText.getText().toString().trim())) {
            amountEditText.setError("Enter Amount");
            amountEditText.requestFocus();
            return;
        }
        if (amountEditText.getText().toString().trim().equalsIgnoreCase("0")) {
            amountEditText.setError("Enter Correct Amount");
            amountEditText.requestFocus();
            return;
        }
        addedAmount = amountEditText.getText().toString().trim();
        Double GSTT = Double.parseDouble(addedAmount) * Double.parseDouble(gst) / 100;
//        Toast.makeText(activity, "GSTT = " + GSTT, Toast.LENGTH_SHORT).show();
        Double AMOOUNT = Double.parseDouble(addedAmount) + GSTT;

//        GetApiKey(String.valueOf(AMOOUNT), true);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("anything", "1");
        params.put("amount", String.valueOf(AMOOUNT));
        Log.d(TAG, "attemptWallet params:- " + params);

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.razorpayOrder, params, response -> {
            Log.d(TAG, "attemptWallet response" + response.toString());
            try {
                // Parse the response string into a JSONObject
                JSONObject responseObject = new JSONObject(String.valueOf(response));
                if (responseObject.getJSONObject("orders").has("error")){
                    Log.d(TAG, "attemptWallet response error");
                    Constant.showToast(AccountActivity.this, "Server not responding, please try after some time", 1);
                    BaseUrl.transactionFailed(TAG, AccountActivity.this, addedAmount, "Wallet", "razorpay key not working");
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
                    Constant.showToast(AccountActivity.this, "Something went wrong... Please Try Again Later!", 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(AccountActivity.this, AccountActivity.this.getResources().getString(R.string.connection_time_out), 1);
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
        Log.d(TAG, "GetApiKey params:- " + params);

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.PAYMENT_METHOD, params, response -> {
            Log.d(TAG, "response" + response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    String rzr_pay_key = response.getString("msg");

                    if (rzr_pay_key.length() > 7) {
                        String amount = Amount;
                        String description = "Adding to Wallet";
                        if (!(Boolean) true) {
                            amount = "";
                            description = "Security Deposit";
                        }
                        AccountActivity.this.getPaymentMethod(Constant.getString(activity, Session.FULL_NAME), amount
                                , Constant.getString(activity, Session.EMAIL),
                                Constant.getString(activity, Session.CONTACT), orderId,rzr_pay_key, description);
                    } else
                        Constant.showToast(AccountActivity.this, "Something went wrong...", 1);
                } else {
                    Constant.showToast(AccountActivity.this, "Something went wrong... Please Try Again Later!", 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(AccountActivity.this, AccountActivity.this.getResources().getString(R.string.connection_time_out), 1);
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

    /*private void GetApiKey(final String Amount, final Boolean wallet) {
        // Tag used to cancel the request
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("anything", "anything");

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.PAYMENT_METHOD, params, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                Log.d("TAG", "response" + response.toString());
                try {
                    BaseUrl.hideProgressDialog(progressDialog);
                    boolean status = response.getBoolean("status");
                    if (status) {
                        String rzr_pay_key = response.getString("msg");
                        if (rzr_pay_key.length() > 7) {
                            String amount = Amount;
                            String description = "Adding to Wallet";
                            if (!wallet) {
                                amount = security_amount;
                                description = "Security Deposit";
                            }
                            AccountActivity.this.getPaymentMethod(Constant.getString(activity, Session.FULL_NAME), amount
                                    , Constant.getString(activity, Session.EMAIL),
                                    Constant.getString(activity, Session.CONTACT), rzr_pay_key, description);
                        } else Constant.showToast(activity, "Something went wrong...", 1);
                    } else {
                        Constant.showToast(activity, "Something went wrong... Please Try Again Later!", 1);
                    }
                } catch (JSONException e) {
                    BaseUrl.hideProgressDialog(progressDialog);
                    e.printStackTrace();
                }
            }
        }, error -> {
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(activity, AccountActivity.this.getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new
                DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }*/

    private void getPaymentMethod(String name, String amount, String email, String phone, String orderId, String Key, String description) {
        Log.d(TAG ,"payment Values: "+ "name:- " +name +" amount:- "+amount+" email:- "+email+" phone:- " +phone+ " orderId:- "+orderId +"Key:- "+Key);
        final Checkout co = new Checkout();
        co.setKeyID(Key);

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

            co.open(activity, options);

            /*JSONObject options = new JSONObject();
            options.put("name", name);
            options.put("description", "Adding to Wallet");
            options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.png");
            options.put("currency", "INR");
            options.put("amount", Double.parseDouble(amount) * 100);
            options.put("order_id", orderId);

            JSONObject preFill = new JSONObject();
            preFill.put("email", email);
            preFill.put("contact", phone);

            options.put("prefill", preFill);
            co.open(activity, options);*/

        } catch (Exception e) {
            Constant.showToast(activity, "Error in payment: " + e.getMessage(), 1);
            Log.d("Error in payment: ",  e.getMessage());
            e.printStackTrace();
        }
    }

    /*private void getPaymentMethod(String name, String amount, String email, String phone, String key, String description) {
        final Checkout co = new Checkout();
        co.setKeyID(key);
        try {
            JSONObject options = new JSONObject();

            options.put("name", name);
            options.put("description", description);
            //You can omit the image option to fetch the image from dashboard
            options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.png");
            options.put("currency", "INR");

            options.put("amount", Double.valueOf(amount) * 100);

            JSONObject preFill = new JSONObject();

            preFill.put("email", email);

            preFill.put("contact", phone);

            options.put("prefill", preFill);

            co.open(this, options);

        } catch (Exception e) {
            Constant.showToast(activity, "Error in payment: " + e.getMessage(), 1);
            e.printStackTrace();
        }
    }*/

    @Override
    public void onPaymentSuccess(String s) {
        try {
            String pendingAmount = Constant.getString(activity, Session.WALLET_AMOUNT);
            double finalAmount = Double.parseDouble(addedAmount);
            double totalAmount = Double.parseDouble(pendingAmount) + finalAmount;
            Log.e("TAG", "attemptWallet: " + totalAmount);
            session.setString(Session.WALLET_AMOUNT, String.valueOf(totalAmount));
            wallet_amountTextVIew.setText("₹" + Constant.getString(activity, Session.WALLET_AMOUNT));
            showSuccessDialog();
            Intent serviceIntent = new Intent(activity, AddMoneyToWallet.class);
            serviceIntent.putExtra("points", Constant.getString(activity, Session.WALLET_AMOUNT));
            serviceIntent.putExtra("action", "Adding Money to Wallet");
            serviceIntent.putExtra("txn_type", "Credit");
            serviceIntent.putExtra("txn_amount", String.valueOf(finalAmount));
            activity.startService(serviceIntent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void audioPlayer() {
        final MediaPlayer mediaPlayer = MediaPlayer.create(AccountActivity.this, R.raw.alarm1);
        mediaPlayer.start();
        mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.stop());
    }

    private void showSuccessDialog() {
        audioPlayer();
        CustomDialog.build()
                .setCustomView(new OnBindView<CustomDialog>(R.layout.dialog_payment_success) {
                    @Override
                    public void onBind(final CustomDialog dialog, View v) {
                        Button btnOk;
                        btnOk = v.findViewById(R.id.btn_ok);
                        btnOk.setOnClickListener(view -> dialog.dismiss());
                    }
                }).setMaskColor(AccountActivity.this.getResources().getColor(R.color.dim_color))
                .setCancelable(false)
                .show();
    }


    private void setActiveMembership(JSONObject jsonObject) throws JSONException {
        Constant.setString(AccountActivity.this, Session.MEMBERSHIP, jsonObject.getString("id"));
        planName.setText(jsonObject.getString("name"));
        validity.setText(jsonObject.getString("duration"));
        price.setText(jsonObject.getString("price"));
        start.setText(Constant.getDateTime(jsonObject.getString("start")));
        end.setText(Constant.getDateTime(jsonObject.getString("end")));
        days_left_tv.setText(MessageFormat.format("{0}", Constant.getTimeDiff(jsonObject.getString("end"))));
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

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    private String generateSignature(Uri uri) {
        try {
            // Get the query parameters as a string
            String data = uri.getQuery();

            // Merchant's private key for signing (replace with your actual key)
            String secretKey = "your-merchant-private-key";

            // Create HMAC-SHA256 signature
            SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(), "HmacSHA256");
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes());

            // Convert to Base64 string
            return Base64.encodeToString(hash, Base64.NO_WRAP);
        } catch (Exception e) {
            e.printStackTrace();
            return null; // Return null in case of failure
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1) { // UPI Payment request code
            if (data != null) {
                String response = data.getStringExtra("response");
                Log.d(TAG,"UPI Payment Response:- "+ response != null ? response : "No response");
                parseUPIResponse(response);
            } else {
                Toast.makeText(this, "Transaction cancelled by the user.", Toast.LENGTH_SHORT).show();
            }
        }

        if (requestCode == 2) { // Paytm UPI Payment request code
            if (data != null) {
                String response = data.getStringExtra("response");
                Log.d("Paytm UPI Response", response != null ? response : "No response");
                if (response != null) {
                    parseUPIResponse(response);
                } else {
                    Toast.makeText(this, "Transaction failed. Please try again.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Transaction cancelled by user.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void parseUPIResponse(String response) {
        if (response == null || response.isEmpty()) {
            Toast.makeText(this, "No response received. Transaction failed.", Toast.LENGTH_SHORT).show();
            return;
        }

        String status = "";
        String txnRef = "";
        String[] responseArray = response.split("&");
        for (String param : responseArray) {
            String[] keyValue = param.split("=");
            if (keyValue.length >= 2) {
                if ("Status".equalsIgnoreCase(keyValue[0])) {
                    status = keyValue[1];
                } else if ("txnRef".equalsIgnoreCase(keyValue[0])) {
                    txnRef = keyValue[1];
                }
            }
        }

        if ("SUCCESS".equalsIgnoreCase(status)) {
            Toast.makeText(this, "Transaction Successful! Ref: " + txnRef, Toast.LENGTH_SHORT).show();
        } else if ("FAILURE".equalsIgnoreCase(status)) {
            Toast.makeText(this, "Transaction failed. Please try again.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Transaction cancelled or unknown error occurred.", Toast.LENGTH_SHORT).show();
        }
    }

}