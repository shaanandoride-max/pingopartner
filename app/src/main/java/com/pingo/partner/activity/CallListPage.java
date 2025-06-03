package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.pingo.partner.R;
import com.pingo.partner.adapters.CallItemAdapter;
import com.pingo.partner.adapters.ForSaleTabItemAdapter;
import com.pingo.partner.databinding.ActivityCallListPageBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.CallListItemModel;
import com.pingo.partner.model.SaleItemModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONArray;
import org.json.JSONException;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class CallListPage extends AppCompatActivity implements CallItemAdapter.UpdateDataListener{

    String TAG = "CallListPageData";
    ActivityCallListPageBinding binding;
    CallItemAdapter CallItemAdapter;
    ArrayList<CallListItemModel> callListItemList;
    ProgressDialog progressDialog;

    boolean isNewList = true;

    private SwipeRefreshLayout refreshLayout;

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
        binding = ActivityCallListPageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = findViewById(R.id.toolbar);
        refreshLayout = findViewById(R.id.swipeRefreshLayout);

        try {
            setSupportActionBar(toolbar);
            Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Call List");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }

        progressDialog = BaseUrl.createProgressDialog(CallListPage.this);

        callListItemList = new ArrayList<>();
        CallItemAdapter = new CallItemAdapter(CallListPage.this, callListItemList, this);
        binding.callListItemsRecyclerView.setAdapter(CallItemAdapter);
        binding.callListItemsRecyclerView.setLayoutManager(new LinearLayoutManager(CallListPage.this));

        setPathRadio();
        getCallItems(true);

        refreshLayout.setOnRefreshListener(() -> {
//            refreshLayout.setRefreshing(true);
            getCallItems(isNewList);
        });


//        TabLayout.Tab ordersTab = binding.tabLayout.newTab().setText(getResources().getString(R.string.sale));
        TabLayout.Tab newItemsTab = binding.tabLayout.newTab().setText("New Items");
        TabLayout.Tab allItemsTab = binding.tabLayout.newTab().setText("All Items");

        binding.tabLayout.addTab(newItemsTab);
        binding.tabLayout.addTab(allItemsTab);
        binding.tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);

        final ForSaleTabItemAdapter adapter = new ForSaleTabItemAdapter(CallListPage.this,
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

    }

    private void setPathRadio() {
        RadioGroup radioGroup = findViewById(R.id.radio);
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> onCheckedChanged(checkedId));
    }

    private void onCheckedChanged(int checkedId) {
        if (checkedId == R.id.newItems) {
            isNewList = true;
            binding.newItems.setBackground(getDrawable(R.drawable.rb_bg_path_selected));
            binding.allItems.setBackground(null);
//            binding.pager.setCurrentItem(1);
            getCallItems(true);
        } else {
            isNewList = false;
            binding.allItems.setBackground(getDrawable(R.drawable.rb_bg_urgent_selected));
            binding.newItems.setBackground(null);
            getCallItems(false);
//            binding.pager.setCurrentItem(0);
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private void getCallItems(boolean isNewItems) {
        refreshLayout.setRefreshing(true);
//        BaseUrl.showProgressDialog(progressDialog);
        callListItemList.clear();
        CallItemAdapter.notifyDataSetChanged();
        String tag_json_obj = "json_getForSaleItems_req";
        Map<String, String> params = new HashMap<>();
        if (isNewItems) {
            params.put("new_item", "new_item");
        }else {
            params.put("clicked_item", "clicked_item");
        }
        params.put("vendor_id", Constant.getString(CallListPage.this, Session.VENDOR_ID));
        Log.d(TAG, "getCallItems: params : " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.CALL_LIST, params,
                response -> {
                    Log.d(TAG, "getCallItems getActive: " + response);
                    try {
                        boolean status = response.getBoolean("status");
                        if (status) {
                            JSONArray jsonArray = response.getJSONArray("data");

                            Gson gson = new Gson();
                            Type listType = new TypeToken<ArrayList<CallListItemModel>>() {}.getType();
                            ArrayList<CallListItemModel> productList = gson.fromJson(jsonArray.toString(), listType);

                            Log.d(TAG, "productList: "+productList.size());
                            callListItemList.addAll(productList);
                            CallItemAdapter.notifyDataSetChanged();

                            if (!callListItemList.isEmpty()){
                                binding.callListItemsRecyclerView.setVisibility(View.VISIBLE);
                                binding.emptyLayout.setVisibility(View.GONE);
                            }else {
                                binding.callListItemsRecyclerView.setVisibility(View.GONE);
                                binding.emptyLayout.setVisibility(View.VISIBLE);
                            }
                        }else {
                            binding.callListItemsRecyclerView.setVisibility(View.GONE);
                            binding.emptyLayout.setVisibility(View.VISIBLE);
                        }
                    } catch (JSONException e) {
                        binding.callListItemsRecyclerView.setVisibility(View.GONE);
                        binding.emptyLayout.setVisibility(View.VISIBLE);
                        e.printStackTrace();
                    }
//                    BaseUrl.hideProgressDialog(progressDialog);
                    refreshLayout.setRefreshing(false);
                },
                error -> {
                    refreshLayout.setRefreshing(false);
            binding.callListItemsRecyclerView.setVisibility(View.GONE);
            binding.emptyLayout.setVisibility(View.VISIBLE);
            Log.e(TAG, "Volley error: " + error);
//            BaseUrl.hideProgressDialog(progressDialog);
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

    @Override
    public void OnUpdateData() {
        getCallItems(isNewList);
    }
}