package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.StringRequest;
import com.kongzue.dialogx.dialogs.CustomDialog;
import com.kongzue.dialogx.interfaces.OnBindView;
import com.pingo.partner.App;
import com.pingo.partner.R;
import com.pingo.partner.adapters.MembershipAdapter;
import com.pingo.partner.adapters.MembershipSliderAdapter;
import com.pingo.partner.ads.Admob;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.MembershipModel;
import com.pingo.partner.model.Slider;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;
import com.pingo.partner.util.VerticalSpaceItemDecoration;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

public class Membership extends BaseActivity implements PaymentResultListener {
    private static final String TAG = "MembershipData";
    ArrayList<MembershipModel> list;
    MembershipAdapter membershipAdapter;
    RecyclerView recycler;
    LinearLayoutManager layoutManager;
    CardView active_lyt;
    String membership_id = "";
    String start_datetime = "";
    String end_datetime = "";
    LinearLayout parentLayout;
    LinearLayout parentLayout2;
    TextView price;
    TextView planName, planStatus;
    TextView start;
    TextView days_left_tv, dayTitle;
    TextView end;
    TextView validity;

    private ViewPager mPager;
    private ArrayList<Slider> sliderArrayList;
    private LinearLayout mMarkersLayout;
    private int size;
    private Handler handler;
    private Runnable Update;
    private int currentPage = 0;
    private Timer swipeTimer;
    private ProgressDialog progressDialog;

    String memberShipPlanAmount;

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
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_membership);
        Toolbar toolbar = findViewById(R.id.toolbar);
        active_lyt = findViewById(R.id.active_lyt);
        recycler = findViewById(R.id.membership_recycler);

        parentLayout = findViewById(R.id.tv_lyt);
        parentLayout2 = findViewById(R.id.iv_lyt);

        price = findViewById(R.id.prices);
        planName = findViewById(R.id.plan_name);
        planStatus = findViewById(R.id.planStatus);
        validity = findViewById(R.id.duration);
        start = findViewById(R.id.start);
        days_left_tv = findViewById(R.id.days_left_tv);
        dayTitle = findViewById(R.id.dayTitle);
        end = findViewById(R.id.end);

        progressDialog = BaseUrl.createProgressDialog(Membership.this);

        list = new ArrayList<>();
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recycler.setHasFixedSize(true);
        membershipAdapter = new MembershipAdapter(this, list, this);
        recycler.setLayoutManager(layoutManager);
        recycler.addItemDecoration(new VerticalSpaceItemDecoration(15));
        recycler.setAdapter(membershipAdapter);

        if (Constant.getString(Membership.this, Session.MEMBERSHIP_ADS_STATUS).equalsIgnoreCase("1")) {
            Admob.setBanner(this, findViewById(R.id.banner));
        }

        setToolBar(toolbar);
        getData();
        getSlider();
        getActive();
    }

    private void setToolBar(Toolbar toolbar) {
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Membership");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void getSlider() {
        String url = BaseUrl.BASE_URL + "get_membership_slider.php";
        Log.e("GetSlider", "GetSlider START");
        StringRequest jsonObjReq = new StringRequest(Request.Method.POST,
                url,
                response -> {
                    try {
                        sliderArrayList = new ArrayList<>();
                        Log.e("GetSlider", "onResponse: " + response);
                        JSONObject json = new JSONObject(response);
                        JSONObject msg = json.getJSONObject("msg");
                        String etat = msg.getString("etat");
                        if (etat.equals("1")) {
                            for (int i = 0; i < (msg.length() - 1); i++) {
                                JSONObject jsonObject = msg.getJSONObject(String.valueOf(i));
                                sliderArrayList.add(new Slider("membership_slider", "" + i,"type_" + i, jsonObject.getString("image"), null));
                            }
                            mMarkersLayout = findViewById(R.id.layout_markers);
                            mPager = findViewById(R.id.pager);
                            mPager.setAdapter(new MembershipSliderAdapter(sliderArrayList, Membership.this, R.layout.lyt_slider, "home"));
                            size = msg.length();

                            App.addMarkers(0, sliderArrayList, mMarkersLayout, Membership.this);
                            handler = new Handler();
                            Update = () -> {
                                if (currentPage == size) {
                                    currentPage = 0;
                                }
                                try {
                                    mPager.setCurrentItem(currentPage++, true);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            };
                            swipeTimer = new Timer();
                            swipeTimer.schedule(new TimerTask() {
                                @Override
                                public void run() {
                                    handler.post(Update);
                                }
                            }, 3000, 3000);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> { Log.e("GetSlider error:", "Check Your Internet Connection!" + error.getMessage());}) {
            @Override
            protected Map<String, String> getParams() {
                return new HashMap<>();
            }
        };
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq);
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        Log.e("GetSlider", "GetSlider END");
    }


    private void getData() {
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_memberships", "anything");
        params.put("vendor_id", Constant.getString(Membership.this, Session.VENDOR_ID));
        Log.e(TAG, "getData: params : " + params);

        @SuppressLint("NotifyDataSetChanged")
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.MEMBERSHIP, params,
                response -> {
                    Log.e(TAG, "MEMBERSHIP getData: " + response);
                    try {
                        boolean status = response.getBoolean("status");
                        if (status) {
                            JSONArray jsonArray = response.getJSONArray("0");
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject = jsonArray.getJSONObject(i);
                                MembershipModel model = new MembershipModel();
                                model.setId(jsonObject.getString("id"));
                                model.setPlan_id(jsonObject.getString("plan_id"));
                                model.setMembership_name(jsonObject.getString("name"));
                                model.setPrice(jsonObject.getString("price"));
                                model.setduration(jsonObject.getString("duration"));
                                model.setDescription(jsonObject.getString("description"));
                                model.setGst_status(jsonObject.getString("gst"));
                                model.setGst_amount(jsonObject.getString("gst_amount"));
                                model.setStatus(jsonObject.getString("status"));

                                if (model.getPlan_id() != null && !model.getPlan_id().trim().isEmpty() && !model.getPlan_id().equalsIgnoreCase("null")) {
                                    list.add(model);
                                }
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    membershipAdapter.notifyDataSetChanged();
                    BaseUrl.hideProgressDialog(progressDialog);
                }, error -> {
            Log.e("Volley", "" + error);
            BaseUrl.hideProgressDialog(progressDialog);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    /*private void getData() {
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_plan", "anything");
        Log.e(TAG, "getData: params : " + params);

        @SuppressLint("NotifyDataSetChanged")
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.GET_PLANS, params,
                response -> {
                    Log.e(TAG, "MEMBERSHIP getData: " + response);
                    try {
                        boolean status = response.getBoolean("status");
                        if (status) {
                            JSONArray jsonArray = response.getJSONObject("msg").getJSONArray("items");
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject = jsonArray.getJSONObject(i);
                                MembershipModel model = new MembershipModel();
                                model.setId(jsonObject.getString("id"));
                                model.setduration(jsonObject.getString("period"));

                                JSONObject dataSet = jsonObject.getJSONObject("item");
                                model.setMembership_name(dataSet.getString("name"));
                                model.setPrice(String.valueOf(Integer.parseInt(dataSet.getString("amount")) / 100));
//                                model.setPrice(String.valueOf(Integer.parseInt(dataSet.getString("amount"))));

                                model.setDescription(dataSet.getString("description"));
                                *//*model.setGst_status(jsonObject.getString("gst"));
                                model.setGst_amount(jsonObject.getString("gst_amount"));*//*
                                model.setStatus(dataSet.getString("active"));
                                list.add(model);
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    membershipAdapter.notifyDataSetChanged();
                    BaseUrl.hideProgressDialog(progressDialog);
                }, error -> {
            Log.e(TAG, "Volley " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }*/

    private void getActive() {
        final ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.show();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_active", "anything");
        params.put("vendor_id", Constant.getString(Membership.this, Session.VENDOR_ID));
        Log.e(TAG, "getActive: params : " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.MEMBERSHIP, params,
                response -> {
                    Log.e(TAG, "MEMBERSHIP getActive: " + response);
                    try {

                        JSONArray jsonArray2 = response.getJSONArray("0");
                        JSONObject jsonObject = jsonArray2.getJSONObject(0);
                        setActiveMembership(jsonObject);
                        active_lyt.setVisibility(View.VISIBLE);

                        /*boolean status = response.getBoolean("status");
                        if (status) {

                        } else {
                            active_lyt.setVisibility(View.GONE);
                        }*/
                    } catch (JSONException e) {
                        active_lyt.setVisibility(View.GONE);
                        e.printStackTrace();
                    }
                    progressDialog.dismiss();
                }, error -> {
            active_lyt.setVisibility(View.GONE);
            Log.e(TAG, "Volley error" + error);
            progressDialog.dismiss();
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void setActiveMembership(JSONObject jsonObject) throws JSONException {

        Constant.setString(Membership.this, Session.MEMBERSHIP, jsonObject.getString("id"));
        planName.setText(jsonObject.getString("name"));
        validity.setText(jsonObject.getString("duration"));
        price.setText(jsonObject.getString("price"));
        start.setText(Constant.getDateTime(jsonObject.getString("start")));
        end.setText(Constant.getDateTime(jsonObject.getString("end")));
        String[] descriptions = jsonObject.getString("description").split("/");
        setDescription(descriptions);
        days_left_tv.setText(MessageFormat.format("{0}", Constant.getTimeDiff(jsonObject.getString("end"))));

        if (jsonObject.getString("status").equalsIgnoreCase("1")){
            planStatus.setText("(Active)");
            planStatus.setTextColor(Color.GREEN);
        }else {
            planStatus.setText("(Expired)");
            planStatus.setTextColor(Color.RED);
            dayTitle.setText("Days Ago");
        }
    }

    private void setDescription(String[] descriptions) {
        for (int i = 0; i < descriptions.length && i < 5; i++) {
            TextView v = (TextView) parentLayout.getChildAt(i);
            v.setText(descriptions[i]);
            v.setVisibility(View.VISIBLE);
            ImageView v2 = (ImageView) parentLayout2.getChildAt(i);
            v2.setVisibility(View.VISIBLE);
        }
    }

    /*public void getPaymentMethod(String name, String amount, String email, String phone,
                                 String key, String description, String id, String duration,
                                 String subscriptionShortUrl, String startDate, String endDate) {

        memberShipPlanAmount = amount;
        membership_id = id;
        start_datetime = startDate;
        end_datetime = endDate;

        Log.e(TAG, "getPaymentMethod: Start : " + start_datetime + " End : " + end_datetime);

        try {
            if (subscriptionShortUrl != null && !subscriptionShortUrl.isEmpty()) {
                // Launch hosted Razorpay page in browser for UPI and all methods
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(subscriptionShortUrl));
                Membership.this.startActivity(browserIntent);
            } else {
                Constant.showToast(this, "Subscription link is missing.", 1);
            }
        } catch (Exception e) {
            Constant.showToast(this, "Error in opening payment link: " + e.getMessage(), 1);
            e.printStackTrace();
        }
    }*/


    public void getPaymentMethod(String name, String amount, String email, String phone,
                                 String key, String description, String id, String duration,
                                 String subscriptionId, String startDate, String endDate, ProgressDialog paymentProgressDialog) {

        memberShipPlanAmount = amount;
        membership_id = id;
        start_datetime = startDate;
        end_datetime =  endDate;
        Log.e(TAG, "\n\n\n\n\ngetPaymentMethod: "+ "Start : " + start_datetime + " End : " + end_datetime );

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
            Log.d(TAG, "memberShip purchase amount: " + amount);

//            options.put("order_id", orderId);

            options.put("subscription_id", subscriptionId);

            JSONObject preFill = new JSONObject();

            preFill.put("email", email);

            preFill.put("contact", phone);

            options.put("prefill", preFill);

            options.put("method", new JSONObject().put("upi", true));

            co.open(Membership.this, options);

            if (paymentProgressDialog != null && paymentProgressDialog.isShowing()) {
                paymentProgressDialog.dismiss();
            }

        } catch (Exception e) {
            if (paymentProgressDialog != null && paymentProgressDialog.isShowing()) {
                paymentProgressDialog.dismiss();
            }
            Constant.showToast(this, "Error in payment: " + e.getMessage(), 1);
            e.printStackTrace();
        }
    }

    /*public void getPaymentMethod(String name, String amount, String email, String phone, String key, String description, String id, String duration) {
        membership_id = id;
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        start_datetime = format.format(cal.getTime());
        try{
            if(duration.split(" ")[1].equalsIgnoreCase("Month") || duration.split(" ")[1].equalsIgnoreCase("Months")){
                cal.add(Calendar.MONTH, Integer.parseInt(duration.split(" ")[0]));
            }else if(duration.split(" ")[1].equalsIgnoreCase("Year") || duration.split(" ")[1].equalsIgnoreCase("Years")){
                cal.add(Calendar.YEAR, Integer.parseInt(duration.split(" ")[0]));
            }
        } catch (NumberFormatException e) {

            Log.e(TAG, "\n\n\n\n\ngetPaymentMethod: "+ " ERRORRR : " + e );
            e.printStackTrace();
        }
        end_datetime =  format.format(cal.getTime());
        Log.e(TAG, "\n\n\n\n\ngetPaymentMethod: "+ "Start : " + start_datetime + " End : " + end_datetime );

        final Checkout co = new Checkout();
        co.setKeyID(key);
//        co.setKeyID("rzp_test_KLLJQdygNsFm9S");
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

            co.open(Membership.this, options);

        } catch (Exception e) {
            Constant.showToast(this, "Error in payment: " + e.getMessage(), 1);
            e.printStackTrace();
        }
    }*/

    @Override
    public void onPaymentSuccess(String s) {
        try {
            audioPlayer();
            Toast.makeText(this, "Plan purchased successfully", Toast.LENGTH_SHORT).show();


            /*showSuccessDialog();
            String tag_json_obj = "json_login_req";
            Map<String, String> params = new HashMap<String, String>();
            params.put("add_membership", "anything");
            params.put("membership_id", membership_id);
            params.put("start", start_datetime);
            params.put("end", end_datetime);
            params.put("vendor_id", Constant.getString(Membership.this, Session.VENDOR_ID));

            CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.MEMBERSHIP, params, response -> {
                Log.e("TAG", "response" + response.toString());
                try {
                    boolean status = response.getBoolean("status");
                    if (status) {
                        Constant.setString(Membership.this, Session.MEMBERSHIP, membership_id);
                    } else {
                        Constant.showToast(Membership.this, "Something went wrong... Please Try Again Later!", 1);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }, error -> {
                VolleyLog.d("TAG", "Error: " + error.getMessage());
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(Membership.this, Membership.this.getResources().getString(R.string.connection_time_out), 1);
                }
            });
            jsonObjReq.setRetryPolicy(new
                    DefaultRetryPolicy(
                    1000 * 20,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

            // Adding request to request queue
            MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);*/

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void audioPlayer(){
        final MediaPlayer mediaPlayer = MediaPlayer.create(Membership.this, R.raw.alarm1);
        mediaPlayer.start();
        mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.stop());
    }

    private void showSuccessDialog() {
        CustomDialog.build()
                .setCustomView(new OnBindView<CustomDialog>(R.layout.dialog_payment_success) {
                    @Override
                    public void onBind(final CustomDialog dialog, View v) {
                        Button btnOk;
                        btnOk = v.findViewById(R.id.btn_ok);
                        btnOk.setOnClickListener(view -> dialog.dismiss());
                    }
                }).setMaskColor(Membership.this.getResources().getColor(R.color.dim_color))
                .setCancelable(false)
                .show();
    }

    @Override
    public void onPaymentError(int i, String s) {
//        Constant.showToast(Membership.this, "Error in payment: " + s, 1);
        Constant.showToast(Membership.this, "Payment has been cancelled or failed ", 1);
        BaseUrl.transactionFailed(TAG, Membership.this, memberShipPlanAmount,"Membership","Transaction failed or Cancelled");
    }


}