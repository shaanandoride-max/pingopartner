package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.google.gson.Gson;
import com.pingo.partner.R;
import com.pingo.partner.adapters.ContentItemAdapter;
import com.pingo.partner.databinding.ActivityContentListPageBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.model.ContentItem;
import com.pingo.partner.service.AddMoneyToWallet;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ContentListPage extends AppCompatActivity {
    String TAG = "ContentListPageData";
    ArrayList<ContentItem> list;
    ContentItemAdapter itemAdapter;
    private ProgressDialog progressDialog;

    ActivityContentListPageBinding binding;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityContentListPageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = findViewById(R.id.toolbar);

        list = new ArrayList<>();

        progressDialog = new ProgressDialog(ContentListPage.this);
        progressDialog.setTitle("Updating Data");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);

        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Services");
            toolbar.setNavigationOnClickListener(v -> back());
        } catch (Exception e) {
            e.printStackTrace();
        }


// Set adapter
        itemAdapter = new ContentItemAdapter(ContentListPage.this, list);

// Calculate number of columns based on screen width
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        float screenWidthPx = displayMetrics.widthPixels;
        float itemWidthPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 120, displayMetrics);
        int numColumns = (int) (screenWidthPx / itemWidthPx);

        if (numColumns < 1) numColumns = 1; // safety check

// Set up layout manager
        GridLayoutManager layoutManager = new GridLayoutManager(this, numColumns);
        binding.contentRecyclerViewHome.setLayoutManager(layoutManager);
        binding.contentRecyclerViewHome.setAdapter(itemAdapter);

        getContentList();
    }

    public void back(){
        Intent mainPage = new Intent(ContentListPage.this, MainActivity.class);
        startActivity(mainPage);
        finish();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        back();
    }

    public void getContentList() {
        list.clear();
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_services", "get_services");

        Log.e(TAG, "AcceptRejectBooking: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.SERVICES, params, new Response.Listener<JSONObject>() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onResponse(JSONObject response) {
                Log.d(TAG, response.toString());
                try {
                    BaseUrl.hideProgressDialog(progressDialog);
                    boolean status = response.getBoolean("status");
                    if (status) {
                        JSONArray jsonArray = response.getJSONArray("msg");

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            ContentItem model = new ContentItem();
                            if (jsonObject.getString("status").equalsIgnoreCase("1")){
                               model.setId(jsonObject.getString("id"));
                               model.setTitle(jsonObject.getString("title"));
                               model.setIcon(jsonObject.getString("icon"));
                               model.setBanner(jsonObject.getString("banner"));
                               model.setStatus(jsonObject.getString("status"));
                            }
                            list.add(model);
                            /*list.add(model);
                            list.add(model);
                            list.add(model);
                            list.add(model);
                            list.add(model);
                            list.add(model);*/
                        }

                        if (!list.isEmpty()){
                            setContent(true);
                            itemAdapter.notifyDataSetChanged();
                        }else {
                            setContent(false);
                        }

                    } else {
                        setContent(false);
                    }
                } catch (JSONException e) {
                    setContent(false);
                    BaseUrl.hideProgressDialog(progressDialog);
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                setContent(false);
                error.printStackTrace();
                VolleyLog.d("TAG", "Error: " + error.getMessage());
                BaseUrl.hideProgressDialog(progressDialog);
               /* if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
                }*/
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void setContent(boolean showData){
        if (showData){
            binding.emptyLayout.setVisibility(View.GONE);
            binding.contentRecyclerViewHome.setVisibility(View.VISIBLE);
        }else {
            binding.emptyLayout.setVisibility(View.VISIBLE);
            binding.contentRecyclerViewHome.setVisibility(View.GONE);
        }
    }
}