package com.pingo.partner.fragments;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.pingo.partner.R;
import com.pingo.partner.activity.MainActivity;
import com.pingo.partner.adapters.ForSaleItemAdapter;
import com.pingo.partner.databinding.FragmentForSaleMyItemsBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.SaleItemModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ForSaleMyItems extends Fragment {
    String TAG = "ForSaleMyItemsData";
    FragmentForSaleMyItemsBinding binding;
    ForSaleItemAdapter forSaleItemAdapter;
    ArrayList<SaleItemModel> forSaleItemList;

    public ForSaleMyItems() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding =  FragmentForSaleMyItemsBinding.inflate(getLayoutInflater(), container, false);

        forSaleItemList = new ArrayList<>();
        forSaleItemAdapter = new ForSaleItemAdapter(getActivity(), forSaleItemList);
        binding.forSaleMyItemsRecyclerView.setAdapter(forSaleItemAdapter);
        binding.forSaleMyItemsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        getForSaleItems();

        return binding.getRoot();
    }

    private void getForSaleItems() {
        final ProgressDialog progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Loading...");
        progressDialog.show();
        String tag_json_obj = "json_getForSaleItems_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_my_for_sale", "anything");
        params.put("vendor_id", Constant.getString(getContext(), Session.VENDOR_ID));
        Log.d(TAG, "getForSaleItems: params : " + params);

        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.FOR_SALE, params,
                response -> {
                    Log.d(TAG, "ForSaleItems getActive: " + response);
                    try {
                        boolean status = response.getBoolean("status");
                        if (status) {
                            JSONArray jsonArray = response.getJSONArray("message");
                            // Convert JSON Array to List using Gson
                            Gson gson = new Gson();
                            Type listType = new TypeToken<ArrayList<SaleItemModel>>() {}.getType();
                            ArrayList<SaleItemModel> productList = gson.fromJson(jsonArray.toString(), listType);
                            forSaleItemList.clear();
                            forSaleItemList.addAll(productList);
                            forSaleItemAdapter.notifyDataSetChanged();

                        } /*else {
                            active_lyt.setVisibility(View.GONE);
                        }*/
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    progressDialog.dismiss();
                }, error -> {
            Log.e("Volley", "" + error);
            progressDialog.dismiss();
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }
}