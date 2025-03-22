package com.pingo.partner.activity;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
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

public class CityActivity extends BaseActivity {

    private CityActivity activity;
    private Toolbar toolbar;
    private ProgressDialog progressDialog;
    ChipGroup chipsPrograms;
    private final List<String> cityList = new ArrayList<>();
    ArrayList<String> selected_cities = new ArrayList<>();

    CheckBox selectAllCities;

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
        getOldCity();
        getCityList();
        getAllCitiesStatus();

        selectAllCities.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b){
                    setAllCitiesStatus("1");
                }
                else {
                    setAllCitiesStatus("0");
                }
            }
        });

    }

    public void setAllCitiesStatus(String cityStatus){
        String tag_json_obj = "json_setAllCitiesStatus_req";
        Map<String, String> params = new HashMap<String, String>();
        Session session = new Session(CityActivity.this);
        params.put("update_manage_city", "update_manage_city");
        params.put("vendor_id", session.getUserDetails().get(Session.VENDOR_ID));
        params.put("city_type", cityStatus);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.Manage_city, params, response -> {
            Log.e("TAG", " GET_VENDOR_CITY Status : " + response.toString());
            /*try {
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
            }*/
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

    public void getAllCitiesStatus(){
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
            Log.e("TAG", " UPDATE_VENDOR_CITY : " + response.toString());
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
            VolleyLog.d("TAG", "Error: " + error.getMessage());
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
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }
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