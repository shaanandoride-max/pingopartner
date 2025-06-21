package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.onesignal.OneSignal;
import com.pingo.partner.App;
import com.pingo.partner.R;
import com.pingo.partner.activity.postbookings.PostNewRide;
import com.pingo.partner.adapters.NotificationCabListAdapter;
import com.pingo.partner.adapters.NotificationTripTypeListAdapter;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.NotificationCabListItem;
import com.pingo.partner.model.NotificationTripTypeListItem;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CityActivity extends BaseActivity {
    String TAG = "CityActivityData";
    private CityActivity activity;
    private Toolbar toolbar;
    private ProgressDialog progressDialog;
    ChipGroup chipsPrograms;
    private final List<String> cityList = new ArrayList<>();
    ArrayList<String> selected_cities = new ArrayList<>();

    CheckBox selectAllCities;
    boolean soundStatus = true, notificationStatus = true, oneWayStatus = true, roundTripStatus = true;

    Switch soundSwitchBtn, notificationStatusSwitch;
//    , oneWaySwitchBtn, roundTripSwitchBtn;
    LinearLayout soundButton, notificationBlockBtn;
//    , oneWayLayout, roundTripLayout;

    NotificationCabListAdapter notificationCabListAdapter;
    NotificationTripTypeListAdapter notificationTripTypeListAdapter;

    ArrayList<NotificationCabListItem> cab_type_list;
    ArrayList<NotificationTripTypeListItem> trip_type_list;

    String selectedCabs = "";
    String selectedTripType = "";

    RecyclerView cabList, tripTypeList;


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
        setContentView(R.layout.activity_city);
        activity = this;
        toolbar = findViewById(R.id.toolbar);
        progressDialog = new ProgressDialog(activity);
        progressDialog.setTitle("Getting Data");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        selectAllCities = findViewById(R.id.selectAllCities);

        seUpView();
        chipsPrograms = findViewById(R.id.chipsPrograms);
        soundSwitchBtn = findViewById(R.id.soundSwitchBtn);
        soundButton = findViewById(R.id.notificationSoundLayout);
        notificationStatusSwitch = findViewById(R.id.notificationStatusSwitch);
        cabList = findViewById(R.id.cabList);
        tripTypeList = findViewById(R.id.tripTypeList);
        notificationBlockBtn = findViewById(R.id.notificationBlockBtn);
//        oneWayLayout = findViewById(R.id.oneWayLayout);
//        roundTripLayout = findViewById(R.id.roundTripLayout);
//        oneWaySwitchBtn = findViewById(R.id.oneWaySwitchBtn);
//        roundTripSwitchBtn = findViewById(R.id.roundTripSwitchBtn);


        cab_type_list = new ArrayList<>();
        notificationCabListAdapter = new NotificationCabListAdapter(CityActivity.this, cab_type_list);
        cabList.setAdapter(notificationCabListAdapter);

        trip_type_list = new ArrayList<>();
        notificationTripTypeListAdapter = new NotificationTripTypeListAdapter(CityActivity.this, trip_type_list);
        tripTypeList.setAdapter(notificationTripTypeListAdapter);

        getOldCity();
        getCityList();
        getAllCitiesStatus();
        getNotificationData();

        selectAllCities.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    setAllCitiesStatus("1");
                } else {
                    setAllCitiesStatus("0");
                }
            }
        });

        try {
            notificationStatus = Constant.getBoolean(CityActivity.this, Session.NOTIFICATION_STATUS);

            soundStatus = Constant.getBoolean(CityActivity.this, Session.NOTIFICATION_SOUND) && notificationStatus;

            notificationCabListAdapter.setAllCabsStatus(notificationStatus);
            notificationTripTypeListAdapter.setAllTripTypeStatus(notificationStatus);
            oneWayStatus = Constant.getBoolean(CityActivity.this, Session.ONEWAY_STATUS) && notificationStatus;
            roundTripStatus = Constant.getBoolean(CityActivity.this, Session.ROUND_TRIP_STATUS) && notificationStatus;
        } catch (Exception e) {
            Constant.setBoolean(CityActivity.this, Session.NOTIFICATION_SOUND, soundStatus);
            soundStatus = Constant.getBoolean(CityActivity.this, Session.NOTIFICATION_SOUND);
        }

        soundSwitchBtn.setChecked(soundStatus);
        notificationStatusSwitch.setChecked(notificationStatus);
//        oneWaySwitchBtn.setChecked(oneWayStatus);
//        roundTripSwitchBtn.setChecked(roundTripStatus);


        soundButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                soundStatus = !soundStatus;
                soundSwitchBtn.setChecked(soundStatus);
                Constant.setBoolean(CityActivity.this, Session.NOTIFICATION_SOUND, soundStatus);
            }
        });

        notificationBlockBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                notificationStatus = !notificationStatus;
                notificationStatusSwitch.setChecked(notificationStatus);
                Constant.setBoolean(CityActivity.this, Session.NOTIFICATION_STATUS, notificationStatus);
                Log.d(TAG, "notificationStatus: " + notificationStatus);
                if (notificationStatus) {
                    notificationCabListAdapter.setAllCabsStatus(notificationStatus);
                    notificationTripTypeListAdapter.setAllTripTypeStatus(notificationStatus);
                    getNotificationData();
                    fetchOneSignalAppId();
                } else {
                    blockNotification();
                }
            }
        });

        /*oneWayLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                oneWayStatus = !oneWayStatus;
                oneWaySwitchBtn.setChecked(oneWayStatus);
                saveNotificationData("0", String.valueOf(oneWayStatus));
            }
        });*/
/*
        roundTripLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                roundTripStatus = !roundTripStatus;
                roundTripSwitchBtn.setChecked(roundTripStatus);
                saveNotificationData("1", String.valueOf(roundTripStatus));
            }
        });*/
    }

    private void blockNotification() {
        OneSignal.setAppId("");
        boolean statusValue = false;

        soundSwitchBtn.setChecked(statusValue);
        Constant.setBoolean(CityActivity.this, Session.NOTIFICATION_SOUND, statusValue);

       /* oneWaySwitchBtn.setChecked(statusValue);
        saveNotificationData("0", String.valueOf(statusValue));

        roundTripSwitchBtn.setChecked(statusValue);
        saveNotificationData("1", String.valueOf(statusValue));*/

        notificationCabListAdapter.setAllCabsStatus(statusValue);
        notificationTripTypeListAdapter.setAllTripTypeStatus(statusValue);
    }

    private void fetchOneSignalAppId() {
        // 0 for oneway
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_onesignal_id", "true");
        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.VENDOR_NOTIFICATION, params, response -> {
            Log.d(TAG, response.toString());
            try {
                if (response.getBoolean("status")) {
                    String oneSignalAppId = response.getString("msg");
                    Log.d("oneSignalAppId", oneSignalAppId);
                    OneSignal.setAppId(oneSignalAppId);
                } else {
                    Log.e(TAG, "Failed to fetch OneSignal App ID: Status is false");
                }
            } catch (JSONException e) {
//                throw new RuntimeException(e);
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d(TAG, "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void saveNotificationData(String dataType, String value) {
        // 0 for oneway
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("save_vendor_notification", "save_vendor_notification");
        params.put("vendor_id", Constant.getString(CityActivity.this, Session.VENDOR_ID));
        if (dataType.equalsIgnoreCase("0")) {
            params.put("one_way", value);
        }
        if (dataType.equalsIgnoreCase("1")) {
            params.put("round_trip", value);
        }
        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.VENDOR_NOTIFICATION, params, response -> {
            Log.d(TAG, response.toString());

        }, error -> {
            error.printStackTrace();
            VolleyLog.d(TAG, "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void getNotificationData() {
        // 0 for oneway
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_vendor_notification", "get_vendor_notification");
        params.put("vendor_id", Constant.getString(CityActivity.this, Session.VENDOR_ID));

        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.VENDOR_NOTIFICATION, params, response -> {
            Log.d(TAG, response.toString());

            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    selectedCabs = response.getJSONObject("data").getString("cabtype");
                    selectedTripType = response.getJSONObject("data").getString("triptype");
                    oneWayStatus = response.getJSONObject("data").getBoolean("one_way");
                    roundTripStatus = response.getJSONObject("data").getBoolean("round_trip");
//                    oneWaySwitchBtn.setChecked(oneWayStatus);
//                    roundTripSwitchBtn.setChecked(roundTripStatus);
                    Log.d(TAG, "selectedCabs: " + selectedCabs);
                }
            } catch (JSONException e) {
//                throw new RuntimeException(e);
            }
            getCabItems();
            getTripType();

        }, error -> {
            getCabItems();
            getTripType();
            error.printStackTrace();
            VolleyLog.d(TAG, "Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    @SuppressLint("NotifyDataSetChanged")
    private void getTripType() {
        trip_type_list.clear();
        Volley.newRequestQueue(CityActivity.this).add(new StringRequest(Request.Method.GET,
                BaseUrl.TRIP_TYPE + "?get_trip_type=1", response -> {
            try {
                JSONObject jsonObject = new JSONObject(response);
                Log.d(TAG, "getTripType response: "+jsonObject);
                if (jsonObject.getBoolean("status")) {
                    JSONArray jsonArray = jsonObject.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject objSet = jsonArray.getJSONObject(i);
                        Log.d(TAG, "getTripType object: "+objSet);
                        NotificationTripTypeListItem item = new NotificationTripTypeListItem();
                        item.setId(objSet.optString("id"));
                        item.setParent_id(objSet.optString("parent_id"));
                        item.setType(objSet.optString("type"));
                        item.setStatus(objSet.optString("status"));
                        if (selectedTripType.contains(objSet.getString("type"))) {
                            item.setChecked(true);
                        }
                        trip_type_list.add(item);

                    }
                    notificationTripTypeListAdapter.notifyDataSetChanged();
                } else {
                    Constant.showToast(activity, "Something Went Wrong...", 1);
                }
            } catch (Exception e) {
                Log.d(TAG, "getTripType error: "+e);
                e.printStackTrace();
            }

        }, error -> {
            error.printStackTrace();
            Log.d(TAG, "Volley Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
        })).setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
    }


    private void getCabItems() {
        BaseUrl.showProgressDialog(progressDialog);
        cab_type_list.clear();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("cab_type", "anything");
        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.CAB_LIST, params, response -> {
            Log.d(TAG, response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        NotificationCabListItem cabTypeModel = new NotificationCabListItem();
                        cabTypeModel.setId(jsonObject.getString("id"));
                        cabTypeModel.setType(jsonObject.getString("type"));
                        cabTypeModel.setImg(jsonObject.getString("img"));
                        if (selectedCabs.contains(jsonObject.getString("type"))) {
                            cabTypeModel.setChecked(true);
                        }
                        Log.e(TAG, "onResponse: " + jsonObject.getString("id") + " type: " + jsonObject.getString("type"));
                        cab_type_list.add(cabTypeModel);
                    }
                    notificationCabListAdapter.notifyDataSetChanged();
                } else {
                    Constant.showToast(activity, "Something Went Wrong...", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d(TAG, "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void setAllCitiesStatus(String cityStatus) {
        String tag_json_obj = "json_setAllCitiesStatus_req";
        Map<String, String> params = new HashMap<String, String>();
        Session session = new Session(CityActivity.this);
        params.put("update_manage_city", "update_manage_city");
        params.put("vendor_id", session.getUserDetails().get(Session.VENDOR_ID));
        params.put("city_type", cityStatus);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.Manage_city, params, response -> {
            Log.e("TAG", " GET_VENDOR_CITY Status : " + response.toString());
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "GET_VENDOR_CITY Error: " + error.getMessage());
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

    public void getAllCitiesStatus() {
        String tag_json_obj = "json_setAllCitiesStatus_req";
        Map<String, String> params = new HashMap<String, String>();
        Session session = new Session(CityActivity.this);
        params.put("get_manage_city", "get_manage_city");
        params.put("vendor_id", session.getUserDetails().get(Session.VENDOR_ID));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.Manage_city, params, response -> {
            Log.e("TAG", " GET_VENDOR_CITY Status : " + response.toString());
            try {
                boolean status = response.getBoolean("status");
                JSONObject data = response.getJSONObject("message");
                if (status) {
                    selectAllCities.setChecked(!data.getString("city_type").equalsIgnoreCase("0"));
                } else {
                    Constant.showToast(activity, "No City Added yet!", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "GET_VENDOR_CITY Error: " + error.getMessage());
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

    private void getOldCity() {
        BaseUrl.showProgressDialog(progressDialog);
        cityList.clear();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        Session session = new Session(CityActivity.this);
        params.put("get_vendor_city", "get_vendor_city");
        params.put("vendor_id", session.getUserDetails().get(Session.VENDOR_ID));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.GET_VENDOR_CITY, params, response -> {
            Log.e("TAG", " GET_VENDOR_CITY : " + response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        Log.e("TAG", "onSuccess: " + jsonObject);
                        selected_cities.add(jsonObject.getString("city_id"));
                    }
                    setCategoryChips(selected_cities);
                } else {
                    Constant.showToast(activity, "No City Added yet!", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "GET_VENDOR_CITY Error: " + error.getMessage());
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

    private void setCity(String update, String city) {
        String tag_json_obj = "json_login_req";
        Session session = new Session(CityActivity.this);
        Map<String, String> params = new HashMap<>();
        params.put(update, update);
        params.put("city", city);
        params.put("vendor_id", session.getUserDetails().get(Session.VENDOR_ID));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.UPDATE_VENDOR_CITY, params, response -> {
            Log.e(TAG, " UPDATE_VENDOR_CITY : " + response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    Toast.makeText(activity, "UPDATED", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(activity, "NOT UPDATED", Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            Log.d(TAG, "Volley Error: " + error.getMessage());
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

    private void getCityList() {
        BaseUrl.showProgressDialog(progressDialog);
        cityList.clear();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("city", "fetch");
        params.put("statename", "");
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.STATE_CITY_DATA_API, params, response -> {
            Log.d("TAG", " STATE_CITY_DATA_API : " + response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        Log.e("TAG", "onSuccess: " + jsonObject);
                        cityList.add(jsonObject.getString("city"));
                    }
                    EditText editText = findViewById(R.id.edit_text);
                    ListView listView = findViewById(R.id.list_view);
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(CityActivity.this, android.R.layout.simple_list_item_1, cityList);
                    listView.setAdapter(adapter);
                    editText.addTextChangedListener(new TextWatcher() {
                        @Override
                        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                        }

                        @Override
                        public void onTextChanged(CharSequence s, int start, int before, int count) {
                            if (count == 0) {
                                listView.setVisibility(View.GONE);
                            } else {
                                listView.setVisibility(View.VISIBLE);
                            }
                            adapter.getFilter().filter(s);
                        }

                        @Override
                        public void afterTextChanged(Editable s) {

                        }
                    });
                    listView.setOnItemClickListener((parent, view, position, id) -> {
                        if (!selected_cities.contains(adapter.getItem(position))) {
                            selected_cities.add(adapter.getItem(position));
                            ArrayList<String> new_city = new ArrayList<>();
                            new_city.add(adapter.getItem(position));
                            setCategoryChips(new_city);
                            editText.setText(adapter.getItem(position));
                            editText.setSelection(editText.getText().length());
                            setCity("add", adapter.getItem(position));
                        }
                    });
                } else {
                    Constant.showToast(activity, "Something Went Wrong...", 1);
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

    private void seUpView() {
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Manage Cities");
            toolbar.setNavigationOnClickListener(v -> back());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        back();
    }

    private void back() {
        Intent mainPage = new Intent(CityActivity.this, MainActivity.class);
        startActivity(mainPage);
        finish();
    }

    public void setCategoryChips(ArrayList<String> categorys) {
        for (String category : categorys) {
            Chip mChip = (Chip) this.getLayoutInflater().inflate(R.layout.item_chip_category, null, false);
            mChip.setText(category);
            int paddingDp = (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 10,
                    getResources().getDisplayMetrics()
            );
            mChip.setPadding(paddingDp, 0, paddingDp, 0);
            mChip.setOnCloseIconClickListener(view -> {
                setCity("delete", category);
                chipsPrograms.removeView(view);
                selected_cities.remove(category);
            });
            mChip.setOnCheckedChangeListener((compoundButton, b) -> {
            });
            mChip.setCheckable(false);
            chipsPrograms.addView(mChip);
        }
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

}