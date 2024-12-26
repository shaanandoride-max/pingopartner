package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;

import org.json.JSONException;

import java.util.HashMap;
import java.util.Map;

public class WebViewActivity extends AppCompatActivity {
    public ProgressBar prgLoading;
    public WebView mWebView;
    public String type;
    public Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_view);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        type = getIntent().getStringExtra("type");
        prgLoading = findViewById(R.id.prgLoading);
        mWebView = findViewById(R.id.webView1);
        mWebView.getSettings().setJavaScriptEnabled(true);
        mWebView.setWebViewClient(new WebViewClient());
        Session session = new Session(this);
        try {
            switch (type) {
                case "privacy":
                    getSupportActionBar().setTitle(getString(R.string.privacy_policy));
                    getContent("get_privacy", type);
                    break;
                case "refund":
                    getSupportActionBar().setTitle(getString(R.string.refund_policy));
                    getContent("get_refund", type);
                    break;
                case "youtube":
                    getSupportActionBar().setTitle(getString(R.string.training_videos));
                    mWebView.loadUrl("https://www.youtube.com/watch?v=xvFZjo5PgG0&ab_channel=Duran");
                    prgLoading.setVisibility(View.GONE);
                    break;
                case "Free Digital VCard":
                    getSupportActionBar().setTitle(type);
                    mWebView.loadUrl(session.getString(Session.DIGITAL_CARD));
                    prgLoading.setVisibility(View.GONE);
                    break;
                case "Taxi Billing Software":
                    getSupportActionBar().setTitle(type);
                    mWebView.loadUrl(session.getString(Session.TAXI_BILLING));
                    prgLoading.setVisibility(View.GONE);
                    break;
                case "Taxi Fleet Manager":
                    getSupportActionBar().setTitle(type);
                    mWebView.loadUrl(session.getString(Session.TAXI_FLEET));
                    prgLoading.setVisibility(View.GONE);
                    break;
                case "Slider":
                    mWebView.loadUrl(getIntent().getStringExtra("url"));
                    prgLoading.setVisibility(View.GONE);
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + type);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void getContent(final String type, final String key) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("settings", "settings");
        params.put(type, type);
        Log.e("TAG", "SETTINGS params : " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.SETTINGS, params, response -> {
            Log.e("TAG", "SETTINGS response : " + response);

            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    String Str = response.getString(key);
                    mWebView.setVerticalScrollBarEnabled(true);
                    Log.e("TAG", "onSuccess: " + Str);
                    if (type.equalsIgnoreCase("get_urgent_path")) {
                        mWebView.loadUrl(Str);
                    } else {
                        mWebView.loadDataWithBaseURL("", Str, "text/html", "UTF-8", "");
                    }
                } else {
                    Toast.makeText(getApplicationContext(), response.getString("message"), Toast.LENGTH_LONG).show();
                }
                prgLoading.setVisibility(View.GONE);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(WebViewActivity.this, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    @SuppressLint("NewApi")
    @Override
    protected void onResume() {
        super.onResume();
        mWebView.onResume();
    }

    @SuppressLint("NewApi")
    @Override
    protected void onPause() {
        mWebView.onPause();
        super.onPause();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            if (keyCode == KeyEvent.KEYCODE_BACK) {
                if (mWebView.canGoBack()) {
                    mWebView.goBack();
                } else {
                    finish();
                }
                return true;
            }

        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        return true;
    }

    @Override
    public void onBackPressed() {
        finish();
        super.onBackPressed();

    }
}
