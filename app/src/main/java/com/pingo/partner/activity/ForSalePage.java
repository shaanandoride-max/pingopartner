package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.viewpager.widget.ViewPager;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.pingo.partner.R;
import com.pingo.partner.adapters.ForSaleItemAdapter;
import com.pingo.partner.adapters.ForSaleTabItemAdapter;
import com.pingo.partner.databinding.ActivityForSalePageBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.SaleItemModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ForSalePage extends AppCompatActivity {

    String TAG = "ForSalePageData";
    ActivityForSalePageBinding binding;
    ForSaleItemAdapter forSaleItemAdapter;
    ArrayList<SaleItemModel> forSaleItemList;
    ProgressDialog progressDialog;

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
        binding = ActivityForSalePageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = findViewById(R.id.toolbar);

        try {
            setSupportActionBar(toolbar);
            Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("For Sale");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }

        progressDialog = BaseUrl.createProgressDialog(ForSalePage.this);

        forSaleItemList = new ArrayList<>();
        forSaleItemAdapter = new ForSaleItemAdapter(ForSalePage.this, forSaleItemList);
        binding.forSaleItemsRecyclerView.setAdapter(forSaleItemAdapter);
        binding.forSaleItemsRecyclerView.setLayoutManager(new LinearLayoutManager(ForSalePage.this));

        setPathRadio();
        getForSaleItems(BaseUrl.FOR_SALE, false);


//        TabLayout.Tab ordersTab = binding.tabLayout.newTab().setText(getResources().getString(R.string.sale));
        TabLayout.Tab ordersTab = binding.tabLayout.newTab().setText("My Items");
        TabLayout.Tab parcelTab = binding.tabLayout.newTab().setText("All Items");

        binding.tabLayout.addTab(ordersTab);
        binding.tabLayout.addTab(parcelTab);
        binding.tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);

        final ForSaleTabItemAdapter adapter = new ForSaleTabItemAdapter(ForSalePage.this,
                getSupportFragmentManager(), binding.tabLayout.getTabCount());
        binding.pager.setAdapter(adapter);
        wrapTabIndicatorToTitle(binding.tabLayout, 80, 80);
        binding.pager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(binding.tabLayout));
        binding.tabLayout.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                binding.pager.setCurrentItem(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });

        binding.addSaleItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent addSaleItemPage = new Intent(ForSalePage.this, AddSaleItem.class);
                finish();
                startActivity(addSaleItemPage);
            }
        });



    }

    private void setPathRadio() {
        RadioGroup radioGroup = findViewById(R.id.radio);
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> onCheckedChanged(checkedId));
    }

    private void onCheckedChanged(int checkedId) {
        if (checkedId == R.id.myItems) {
            binding.myItems.setBackground(getDrawable(R.drawable.rb_bg_urgent_selected));
            binding.allItems.setBackground(null);
//            binding.pager.setCurrentItem(1);
            getForSaleItems(BaseUrl.FOR_SALE, true);
        } else {
            binding.allItems.setBackground(getDrawable(R.drawable.rb_bg_path_selected));
            binding.myItems.setBackground(null);
            getForSaleItems(BaseUrl.FOR_SALE, false);
//            binding.pager.setCurrentItem(0);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        forSaleItemAdapter.cleanup();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void getForSaleItems(String url, boolean isMyItems) {
        BaseUrl.showProgressDialog(progressDialog);
        forSaleItemList.clear();
        forSaleItemAdapter.notifyDataSetChanged();
        String tag_json_obj = "json_getForSaleItems_req";
        Map<String, String> params = new HashMap<>();
        if (isMyItems) {
            params.put("get_my_for_sale", "anything");
        }else {
            params.put("get_other_for_sale", "anything");
        }
        params.put("vendor_id", Constant.getString(ForSalePage.this, Session.VENDOR_ID));
        Log.d(TAG, "getForSaleItems: params : " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, url, params,
                response -> {
                    Log.d(TAG, "ForSaleItems getActive: " + response);
                    try {
                        boolean status = response.getBoolean("status");
                        if (status) {
                            JSONArray jsonArray = response.getJSONArray("message");

                            Gson gson = new Gson();
                            Type listType = new TypeToken<ArrayList<SaleItemModel>>() {}.getType();
                            ArrayList<SaleItemModel> productList = gson.fromJson(jsonArray.toString(), listType);

                            for (SaleItemModel item : productList) {
                                // Convert img1 from JSON string to an ArrayList
                                ArrayList<String> imageList = new ArrayList<>();
                                try {
                                    JSONArray imgArray = new JSONArray(item.getImg1()); // Convert string to JSON array
                                    for (int i = 0; i < imgArray.length(); i++) {
                                        imageList.add(BaseUrl.BASE_URL+ imgArray.getString(i)); // Add each image URL to list
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }

                                // Set downloaded files in the model
                                item.setImageFilesUrl(imageList);
                            }

                            forSaleItemList.addAll(productList);
                            forSaleItemAdapter.notifyDataSetChanged();

                            if (!forSaleItemList.isEmpty()){
                                binding.forSaleItemsRecyclerView.setVisibility(View.VISIBLE);
                                binding.emptyLayout.setVisibility(View.GONE);
                            }else {
                                binding.forSaleItemsRecyclerView.setVisibility(View.GONE);
                                binding.emptyLayout.setVisibility(View.VISIBLE);
                            }
                        }else {
                            binding.forSaleItemsRecyclerView.setVisibility(View.GONE);
                            binding.emptyLayout.setVisibility(View.VISIBLE);
                        }
                    } catch (JSONException e) {
                        binding.forSaleItemsRecyclerView.setVisibility(View.GONE);
                        binding.emptyLayout.setVisibility(View.VISIBLE);
                        e.printStackTrace();
                    }
                    BaseUrl.hideProgressDialog(progressDialog);
                }, error -> {
            binding.forSaleItemsRecyclerView.setVisibility(View.GONE);
            binding.emptyLayout.setVisibility(View.VISIBLE);
            Log.e("Volley", "" + error);
            BaseUrl.hideProgressDialog(progressDialog);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }



    public void wrapTabIndicatorToTitle(TabLayout tabLayout, int externalMargin, int internalMargin) {
        View tabStrip = tabLayout.getChildAt(0);
        if (tabStrip instanceof ViewGroup) {
            ViewGroup tabStripGroup = (ViewGroup) tabStrip;
            int childCount = ((ViewGroup) tabStrip).getChildCount();
            for (int i = 0; i < childCount; i++) {
                View tabView = tabStripGroup.getChildAt(i);
                tabView.setMinimumWidth(0);
                tabView.setPadding(0, tabView.getPaddingTop(), 0, tabView.getPaddingBottom());
                if (tabView.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams layoutParams = (ViewGroup.MarginLayoutParams) tabView.getLayoutParams();
                    if (i == 0) {
                        setMargin(layoutParams, externalMargin, internalMargin);
                    } else if (i == childCount - 1) {
                        setMargin(layoutParams, internalMargin, externalMargin);
                    } else {
                        setMargin(layoutParams, internalMargin, internalMargin);
                    }
                }
            }

            tabLayout.requestLayout();
        }
    }

    private void setMargin(ViewGroup.MarginLayoutParams layoutParams, int start, int end) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            layoutParams.setMarginStart(start);
            layoutParams.setMarginEnd(end);
        } else {
            layoutParams.leftMargin = start;
            layoutParams.rightMargin = end;
        }
    }
}