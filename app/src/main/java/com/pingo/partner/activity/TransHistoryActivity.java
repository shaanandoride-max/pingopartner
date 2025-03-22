package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.google.android.material.button.MaterialButton;
import com.pingo.partner.R;
import com.pingo.partner.adapters.TransHistoryAdapter;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.TranscationHistory;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TransHistoryActivity extends BaseActivity {
    private TransHistoryActivity activity;
    private RecyclerView recyclerView;
    private TransHistoryAdapter transHistoryAdapter;
    private final List<TranscationHistory> historyList = new ArrayList<>();
    private ProgressDialog progressDialog;
    RadioGroup radioGroup2;
    RadioButton WALLET;
    RadioButton COMMISSION;
    MaterialButton edit_account;
   TextView balance_tv;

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
        setContentView(R.layout.activity_trans_history);
        activity = this;

        Toolbar toolbar = findViewById(R.id.toolbar);
        transHistoryAdapter = new TransHistoryAdapter(historyList, activity);
        recyclerView = findViewById(R.id.trans_history_recyclerView);
        LinearLayoutManager manager = new LinearLayoutManager(activity);
        recyclerView.setLayoutManager(manager);
        recyclerView.setHasFixedSize(true);
        recyclerView.setAdapter(transHistoryAdapter);
        progressDialog = new ProgressDialog(activity);
        progressDialog.setTitle("Getting Data");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        balance_tv = findViewById(R.id.balance_tv);
        edit_account = findViewById(R.id.edit_account);
        edit_account.setOnClickListener(view -> Toast.makeText(activity, "In Development!", Toast.LENGTH_SHORT).show());
        Session session =  new Session(this);
        balance_tv.setText(session.getUserDetails().get(Session.WALLET_AMOUNT));
        radioGroup2 = findViewById(R.id.radio2);
        COMMISSION = findViewById(R.id.COMMISSION);
        WALLET = findViewById(R.id.WALLET);
        radioGroup2.setOnCheckedChangeListener((group, checkedId) -> onCheckedChanged2(checkedId));
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Transaction History");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }
        String data = getIntent().getStringExtra("type");
        if(!TextUtils.isEmpty(data)){
            if (data.equalsIgnoreCase("commission")){
                COMMISSION.performClick();
            }
        }
        getHistory(Constant.getString(activity, Session.VENDOR_ID));
    }

    private void onCheckedChanged2(int checkedId) {
        switch (checkedId) {
            case R.id.WALLET:
                WALLET.setBackground(getDrawable(R.drawable.rb_bg_path_selected));
                COMMISSION.setBackground(null);
                getHistory(Constant.getString(activity, Session.VENDOR_ID));
                break;
            case R.id.COMMISSION:
                COMMISSION.setBackground(getDrawable(R.drawable.rb_bg_urgent_selected));
                WALLET.setBackground(null);
                getCommissionHistory(Constant.getString(activity, Session.VENDOR_ID));
                break;
        }
    }

    private void getHistory(String vendorId) {
        progressDialog.setTitle("Getting Data");
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_transaction", "fetch");
        params.put("vendor_id", vendorId);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.TRANSACTION_API, params, response -> {
                    Log.d("TAG", response.toString());
                    try {
                        BaseUrl.hideProgressDialog(progressDialog);
                        boolean status = response.getBoolean("status");
                        if (status) {
                            recyclerView.setVisibility(View.VISIBLE);
                            historyList.clear();
                            transHistoryAdapter.notifyDataSetChanged();
                            JSONArray jsonArray = response.getJSONArray("0");
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject = jsonArray.getJSONObject(i);
                                Log.e("TAG", "onSuccess: " + jsonObject);
                                TranscationHistory model = new TranscationHistory();
                                model.setAmount(jsonObject.getString("amount"));
                                model.setAction(jsonObject.getString("action"));
                                model.setTime(jsonObject.getString("time"));
                                model.setTxn_type(jsonObject.getString("txn_type"));
                                historyList.add(model);
                            }
                            transHistoryAdapter.notifyDataSetChanged();
                        } else {
                            recyclerView.setVisibility(View.GONE);
                            Constant.showToast(activity, "No Recode Found", 1);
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
                    Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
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
    private void getCommissionHistory(String vendorId) {
        progressDialog.setTitle("Getting Data");
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_commission", "fetch");
        params.put("vendor_id", vendorId);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.TRANSACTION_API, params, response -> {
                    Log.d("TAG", response.toString());
                    try {
                        BaseUrl.hideProgressDialog(progressDialog);
                        boolean status = response.getBoolean("status");
                        if (status) {
                            recyclerView.setVisibility(View.VISIBLE);
                            historyList.clear();
                            transHistoryAdapter.notifyDataSetChanged();
                            JSONArray jsonArray = response.getJSONArray("0");
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject = jsonArray.getJSONObject(i);
                                Log.e("TAG", "onSuccess: " + jsonObject);
                                TranscationHistory model = new TranscationHistory();
                                model.setAmount(jsonObject.getString("amount"));
                                model.setAction(jsonObject.getString("action"));
                                model.setTime(jsonObject.getString("time"));
                                model.setTxn_type(jsonObject.getString("txn_type"));
                                historyList.add(model);
                            }
                            transHistoryAdapter.notifyDataSetChanged();
                        } else {
                            recyclerView.setVisibility(View.GONE);
                            Constant.showToast(activity, "No Recode Found", 1);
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
                        Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.filter_menu, menu);
        return true;
    }


    @SuppressLint("NonConstantResourceId")
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        switch (id) {
            case R.id.local_english:
                Toast.makeText(activity, "In Progress", Toast.LENGTH_SHORT).show();
                return true;
            case R.id.local_hindi:
                Toast.makeText(activity, "In Progress", Toast.LENGTH_SHORT).show();
                return true;
            default:
                Log.d("Default", "default");
        }
        return super.onOptionsItemSelected(item);
    }

}