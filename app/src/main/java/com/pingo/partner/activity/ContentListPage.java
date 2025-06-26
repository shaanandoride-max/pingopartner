package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.pingo.partner.CommonLogic;
import com.pingo.partner.MultiLanguageApp;
import com.pingo.partner.R;
import com.pingo.partner.adapters.ContentItemAdapter;
import com.pingo.partner.databinding.ActivityContentListPageBinding;
import com.pingo.partner.model.ContentItem;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.ObjIntConsumer;

public class ContentListPage extends AppCompatActivity {
    String TAG = "ContentListPageData";
    ArrayList<ContentItem> list, nearByList;
    ContentItemAdapter itemAdapter, nearByItemAdapter;

    ActivityContentListPageBinding binding;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityContentListPageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = findViewById(R.id.toolbar);

        list = new ArrayList<>();
        nearByList = new ArrayList<>();


        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Services");
            toolbar.setNavigationOnClickListener(v -> back());
        } catch (Exception e) {
            e.printStackTrace();
        }

        CommonLogic.changeActionBarAndStatusBarColor(ContentListPage.this, getColor(R.color.white), getColor(R.color.white));


// Set adapter
        itemAdapter = new ContentItemAdapter(ContentListPage.this, list);

/*// Calculate number of columns based on screen width
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        float screenWidthPx = displayMetrics.widthPixels;
        float itemWidthPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 120, displayMetrics);
        int numColumns = (int) (screenWidthPx / itemWidthPx);

        if (numColumns < 1) numColumns = 1; // safety check*/

// Set up layout manager
        GridLayoutManager layoutManager = new GridLayoutManager(this, 4);
        binding.contentRecyclerViewHome.setLayoutManager(layoutManager);
        binding.contentRecyclerViewHome.setAdapter(itemAdapter);


        // Set adapter
        nearByItemAdapter = new ContentItemAdapter(ContentListPage.this, nearByList);

// Set up layout manager
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 4);
        binding.nearByContentRecyclerView.setLayoutManager(gridLayoutManager);
        binding.nearByContentRecyclerView.setAdapter(nearByItemAdapter);

        getContentList();
    }

    public void back() {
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
        nearByList.clear();
        showProgress(binding.progressBar);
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
                    if (response.has("service_banner") && response.has("service_banner_status")
                            && response.getString("service_banner_status").equalsIgnoreCase("1")) {
                        Log.d(TAG, "banner: " + BaseUrl.BASE_URL + response.getString("service_banner"));
                        Glide.with(ContentListPage.this)
                                .load(BaseUrl.BASE_URL + response.getString("service_banner"))
                                .listener(new RequestListener<Drawable>() {
                                    @Override
                                    public boolean onLoadFailed(@Nullable GlideException e, Object model,
                                                                @NonNull Target<Drawable> target, boolean isFirstResource) {
                                        Log.d(TAG, "Image load failed", e);
                                        binding.banner.setVisibility(View.GONE);
                                        // Optionally handle visibility or fallback UI here
                                        return false; // Let Glide handle setting the error image
                                    }

                                    @Override
                                    public boolean onResourceReady(@NonNull Drawable resource, @NonNull Object model,
                                                                   Target<Drawable> target, DataSource dataSource,
                                                                   boolean isFirstResource) {
                                        Log.d(TAG, "Image loaded successfully");
                                        binding.banner.setVisibility(View.VISIBLE);
                                        // Optionally do something when image loads
                                        return false; // Let Glide handle setting the image
                                    }
                                })
                                .into(binding.banner);

                    } else {
                        binding.banner.setVisibility(View.GONE);
                    }

                    boolean status = response.getBoolean("status");
                    if (status) {
                        JSONArray jsonArray = response.getJSONArray("msg");

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            ContentItem model = new ContentItem();
                            if (jsonObject.getString("status").equalsIgnoreCase("1")) {
                                model.setId(jsonObject.getString("id"));
                                model.setTitle(jsonObject.getString("title"));
                                model.setIcon(jsonObject.getString("icon"));
                                model.setBanner(jsonObject.getString("banner"));
                                model.setStatus(jsonObject.getString("status"));
                                model.setService_type_title(jsonObject.getString("service_type_title"));
                                model.setSlug(jsonObject.getString("slug"));
                                if (jsonObject.has("near_by") && jsonObject.getString("near_by").equalsIgnoreCase("True")) {
                                    model.setNear_by(true);
                                    nearByList.add(model);
                                } else {
                                    list.add(model);
                                }
                            }
                        }

                        if (!list.isEmpty()) {
                            setContent(true);
                            itemAdapter.notifyDataSetChanged();
                        } else {
                            setContent(false);
                        }

                    } else {
                        setContent(false);
                    }
                    hideProgress(binding.progressBar);
                } catch (JSONException e) {
                    setContent(false);
                    hideProgress(binding.progressBar);
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                setContent(false);
                error.printStackTrace();
                VolleyLog.d("TAG", "Error: " + error.getMessage());
                hideProgress(binding.progressBar);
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

    public void hideProgress(ProgressBar progressBar) {
        if (progressBar.getVisibility() == View.VISIBLE) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    progressBar.setVisibility(View.GONE);
                    binding.mainLayout.setVisibility(View.VISIBLE);
                } catch (Exception e) {
                    Log.d("BaseUrlData", "hideProgressDialog Error:- " + e.getMessage());
                }
            }, 1000); // 2-second delay

        }
    }

    public void showProgress(ProgressBar progressBar) {
        if (progressBar.getVisibility() != View.VISIBLE) {
            progressBar.setVisibility(View.VISIBLE);
        }
        binding.mainLayout.setVisibility(View.GONE);
    }

    private void setContent(boolean showData) {
        if (showData) {
//            binding.emptyLayout.setVisibility(View.GONE);
            binding.contentRecyclerViewHome.setVisibility(View.VISIBLE);
        } else {
//            binding.emptyLayout.setVisibility(View.VISIBLE);
            binding.contentRecyclerViewHome.setVisibility(View.GONE);
        }

        if (nearByList.isEmpty()) {
            binding.nearByLayout.setVisibility(View.GONE);
        } else {
            binding.nearByLayout.setVisibility(View.VISIBLE);
        }
    }
}