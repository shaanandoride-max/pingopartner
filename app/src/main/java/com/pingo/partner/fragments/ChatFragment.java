package com.pingo.partner.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.pingo.partner.R;
import com.pingo.partner.adapters.VendorListAdapter;
import com.pingo.partner.databinding.FragmentChatBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.VendorListItemModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.MultiLanguageApp;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class ChatFragment extends Fragment {

    String TAG = "ChatFragmentLogData";
    FragmentChatBinding binding;
    int selectedTab = 0;

    ArrayList<VendorListItemModel> vendorListData;
    ArrayList<VendorListItemModel> totalVendorListData;
    VendorListAdapter vendorListAdapter;

    Handler handler = new Handler();
    Runnable runnable;

    @Override
    public void onResume() {
        super.onResume();
        // Start the runnable task
        handler.post(runnable);
    }

    @Override
    public void onPause() {
        super.onPause();
        // Stop the runnable task
        handler.removeCallbacks(runnable);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Clean up the handler to avoid memory leaks
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentChatBinding.inflate(getLayoutInflater(), container, false);
        vendorListData = new ArrayList<>();

        Constant.setString(getContext(), Session.SELECTED_TAB_CHAT_FRAGMENT, String.valueOf(selectedTab));
        vendorListAdapter = new VendorListAdapter(getContext(), vendorListData);
        binding.vendorRecyclerView.setAdapter(vendorListAdapter);

        // set TabLayout
        // Add tabs
        /*binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Posted"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Received"));*/

        binding.radio.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int checkedId) {
                if (binding.progressBar.getVisibility() != View.VISIBLE) {
                    binding.progressBar.setVisibility(View.VISIBLE);
                }

                binding.emptyText.setVisibility(View.GONE);
                binding.vendorRecyclerView.setVisibility(View.GONE);

                BaseUrl.hideKeyboard(requireContext(), binding.getRoot());
                if (checkedId == R.id.posted) {
                    binding.posted.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_path_selected));
                    binding.received.setBackground(null);
                    selectedTab = 0;
                } else {
                    binding.received.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_urgent_selected));
                    binding.posted.setBackground(null);
                    selectedTab = 1;
                }
                Constant.setString(getContext(), Session.SELECTED_TAB_CHAT_FRAGMENT, String.valueOf(selectedTab));
                getVendorList(true);
            }
        });

        binding.speedDialMainActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.searchLayout.setVisibility(View.VISIBLE);
                binding.speedDialMainActivity.setVisibility(View.GONE);
            }
        });

        binding.searchBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.searchLayout.setVisibility(View.GONE);
                binding.speedDialMainActivity.setVisibility(View.VISIBLE);
            }
        });

//        getVendorList();


        // Define the runnable task
        runnable = new Runnable() {
            @Override
            public void run() {
                try {
                    getVendorList(false);
                    handler.postDelayed(this, 3000); // 3000 milliseconds = 3 seconds
                } catch (Exception e) {
//                    throw new RuntimeException(e);
                }

            }
        };
        // Start the runnable task initially
        handler.post(runnable);

        if (binding.progressBar.getVisibility() != View.VISIBLE) {
            binding.progressBar.setVisibility(View.VISIBLE);
        }

        binding.swipeRefreshLayout.setOnRefreshListener(() -> {
            getVendorList(true);
        });

        /*// Set listener for tab selection
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(@NonNull TabLayout.Tab tab) {
                // Show toast with the selected tab's text
                Log.d(TAG, tab.getText() + " selected " + tab.getPosition());
                BaseUrl.hideKeyboard(requireContext(), binding.getRoot());
                selectedTab = tab.getPosition();
                Constant.setString(getContext(), Session.SELECTED_TAB_CHAT_FRAGMENT, String.valueOf(selectedTab));
                getVendorList();
            }

            @Override
            public void onTabUnselected(@NonNull TabLayout.Tab tab) {
                // Optional: handle tab unselected
            }

            @Override
            public void onTabReselected(@NonNull TabLayout.Tab tab) {
                // Optional: handle tab reselected
            }
        });*/

        binding.searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (!String.valueOf(charSequence).isEmpty()){
                    ArrayList<VendorListItemModel> tempList = filterListByName(vendorListData, String.valueOf(charSequence));
                    vendorListData.clear();
                    vendorListData.addAll(tempList);
                    vendorListAdapter.notifyDataSetChanged();
                }
                else {
                    vendorListData.clear();
                    vendorListData.addAll(totalVendorListData);
                    vendorListAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        return binding.getRoot();
    }

    private void getVendorList(boolean refresh) {
        String tag_json_obj = "json_VendorList_req";
        Map<String, String> params = new HashMap<>();
        if (selectedTab == 0) {
            params.put("get_posted_chat", "get_posted_chat");
            params.put("reciver_id", Constant.getString(getContext(), Session.VENDOR_ID));
        } else if (selectedTab == 1) {
            params.put("get_reciver_chat", "get_reciver_chat");
            params.put("sender_id", Constant.getString(getContext(), Session.VENDOR_ID));
        }
        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.VENDOR_CHAT, params, response -> {
            if (refresh) {
                binding.swipeRefreshLayout.setRefreshing(false);
            }
            try {
                ArrayList<VendorListItemModel> tempVendorListData = new ArrayList<>();

                // Check the "status" key in response
                Log.d(TAG, String.valueOf(response.getBoolean("status")));
                Log.d(TAG, String.valueOf(response));
                boolean status = response.getBoolean("status");

                if (status) {
                    // Get the vendor ID
                    String vendorId = Constant.getString(getContext(), Session.VENDOR_ID);

                    // Parse the JSON array under the key "0"
                    JSONArray jsonArray = response.getJSONArray("0");

                    // Loop through each JSON object in the array
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject itemObj = jsonArray.getJSONObject(i);
                        VendorListItemModel vendorItem = new VendorListItemModel();

                        if (selectedTab == 0 && itemObj.getString("post_by_id").equals(vendorId) ||
                                selectedTab == 1 && !itemObj.getString("post_by_id").equals(vendorId)) {
                            // Create and set up VendorListItemModel with the parsed values
                            vendorItem.setId(itemObj.getString("id"));
                            vendorItem.setBooking_id(itemObj.getString("booking_id"));
                            vendorItem.setSender_id(itemObj.getString("sender_id"));
                            vendorItem.setReciver_id(itemObj.getString("reciver_id"));
                            vendorItem.setMsg(itemObj.getString("msg"));
                            vendorItem.setFile(itemObj.getString("file"));
                            vendorItem.setView_id(itemObj.getString("view_id"));
                            vendorItem.setPost_by_booking(itemObj.getString("post_by_booking"));
                            vendorItem.setCreated_at(BaseUrl.getDayAndTimeOnly(itemObj.getString("created_at")));
                            vendorItem.setContact(itemObj.getString("contact"));
                            vendorItem.setFull_name(itemObj.getString("full_name"));
                            vendorItem.setProfile(itemObj.getString("profile"));
                            vendorItem.setPickup_date(BaseUrl.convertDateFormat(itemObj.getString("pickup_date"),  "dd-MM-yyyy"));
                            vendorItem.setPost_by_id(itemObj.getString("post_by_id"));

                            tempVendorListData.add(vendorItem);
                        }

                        // Add the item to vendorListData
                        Log.d(TAG, "selectedTab:" + selectedTab + " vendorId:" + vendorId + " post_by_id:" + itemObj.getString("post_by_id") + " vendorListData: " + vendorListData.size());
                    }

                }
                if (tempVendorListData.size() != vendorListData.size() || refresh) {
                    totalVendorListData = tempVendorListData;
                    vendorListData.clear();
                    vendorListData.addAll(tempVendorListData);
                    vendorListAdapter.notifyDataSetChanged();
                    checkListStatus();
                }
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(getContext(), "Parsing error", Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            if (refresh) {
                binding.swipeRefreshLayout.setRefreshing(false);
            }
            checkListStatus();
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(getActivity(), getResources().getString(R.string.connection_time_out), 1);
            }
        });

        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public ArrayList<VendorListItemModel> filterListByName(ArrayList<VendorListItemModel> originalList, String searchName) {
        // Convert the query to lowercase for case-insensitive comparison
        String lowerCaseQuery = searchName.toLowerCase();

        // Use Stream API to filter the list and collect results into an ArrayList
        return originalList.stream()
                .filter(item -> item.getFull_name() != null && item.getFull_name().toLowerCase().contains(lowerCaseQuery))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public void checkListStatus(){

        if (binding.progressBar.getVisibility() == View.VISIBLE) {
            binding.progressBar.setVisibility(View.GONE);
        }

        if (vendorListData.isEmpty()) {
            binding.vendorRecyclerView.setVisibility(View.GONE);
            binding.emptyText.setVisibility(View.VISIBLE);
        }
        else {
            binding.vendorRecyclerView.setVisibility(View.VISIBLE);
            binding.emptyText.setVisibility(View.GONE);
        }
    }
}