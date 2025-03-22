package com.pingo.partner.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.pingo.partner.R;
import com.pingo.partner.adapters.adapterNotification;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.modelNotification;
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
import java.util.Map;

public class inboxActivity extends BaseActivity {

    RecyclerView recyclerView;
    Toolbar toolbar;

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
        setContentView(R.layout.activity_inbox);
        toolbar = findViewById(R.id.toolbar);
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.notification));
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }
        recyclerView = findViewById(R.id.notification_recyclerView);
        getNotification();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void getNotification() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_notification", "get_notification");
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.GET_NOTIFICATION, params, response -> {
            Log.d("TAG", response.toString());
            Log.e("inbox", "onResponse: " + response);

            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    ArrayList<modelNotification> arrayList = new ArrayList<>();
                    arrayList.clear();
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        Log.e("TAG", "onSuccess: " + jsonObject);
                        arrayList.add(new modelNotification(
                                jsonObject.getString("img"),
                                jsonObject.getString("title"),
                                jsonObject.getString("msg"),
                                jsonObject.getString("timestamp"),
                                jsonObject.getString("id"))
                        );
                        recyclerView.setLayoutManager(new LinearLayoutManager(inboxActivity.this));
                        recyclerView.setHasFixedSize(true);
                        adapterNotification adapter_product = new adapterNotification(arrayList, inboxActivity.this);
                        recyclerView.setAdapter(adapter_product);
                    }
                } else {
                    Constant.showToast(inboxActivity.this, "No Notifications Yet", 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(inboxActivity.this, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    @Override
    public void onBackPressed() {
        Intent intent = getIntent();
        if (!intent.hasExtra("Flag")) {
            super.onBackPressed();
        } else {
            Intent i = new Intent(inboxActivity.this, SplashActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        }
        finish();
    }

}