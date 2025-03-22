package com.pingo.partner.activity.availablecars;

import static com.android.volley.VolleyLog.TAG;
import static com.pingo.partner.util.AppUtils.showGifDialog;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.common.api.Status;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.CabTypeModel;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AvailNewCar extends BaseActivity {

    private final List<CabTypeModel> cab_type_list = new ArrayList<>();
    String sType;
    EditText remark_et;
    EditText et_pick_up_address;
    EditText et_reciver_address;
    EditText et_pickup_date;
    EditText et_pickup_time;
    DatePickerDialog datePickerDialog;
    String response;
    String parsedDistance;
    String meterDistance;
    private AvailNewCar activity;
    private String date = "";
    String time = "";
    private int flag = 0;
    private Spinner spinner;
    private String cab_id = "";
    private ProgressDialog progressDialog;

    private String GoogleAPIKEY;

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

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_avail);
        activity = this;
        Toolbar toolbar = findViewById(R.id.toolbar);
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Available Cabs");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.et_pick_up_address = findViewById(R.id.et_pick_address);
        this.et_reciver_address = findViewById(R.id.et_reciver_address);
        this.et_pickup_date = findViewById(R.id.et_pick_date);
        this.remark_et = findViewById(R.id.remark_et);
        // google api initialize
        getGoogleApiKey();
        this.spinner = findViewById(R.id.spinner_add_cab);
        Button button = findViewById(R.id.submit_btn);
        this.et_pickup_time = findViewById(R.id.et_pick_time);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                cab_id = cab_type_list.get(position).getType();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        getSpinnerItems();

        button.setOnClickListener(v -> {

            if (TextUtils.isEmpty(et_pick_up_address.getText().toString())) {
                et_pick_up_address.setError("Pickup Address Required!");
                Constant.showToast(activity, "Pick Address Required!", 0);
                return;
            }
            if (TextUtils.isEmpty(et_reciver_address.getText().toString())) {
                et_reciver_address.setError("Drop Address Required!");
                Constant.showToast(activity, "Drop Address Required!", 0);
                return;
            }
            if (TextUtils.isEmpty(date)) {
                et_pickup_date.setError("Pick Date Required!");
                Constant.showToast(activity, "Pick Date Required", 0);
                return;
            }
            if (TextUtils.isEmpty(time)) {
                et_pickup_time.setError("Pickup Time Required!");
                Constant.showToast(activity, "Pickup Time Required", 0);
                return;
            }
            if (TextUtils.isEmpty(cab_id)) {
                spinner.performClick();
                Constant.showToast(activity, "Cab Type Required", 0);
                return;
            }

            attemptOrder();
        });
        /*//intialize places
        Places.initialize(this, "AIzaSyAsZG3qrY25FooRhY9G41wDfeO1l6gZLgU");*/
        //set edit text non focusable
        et_pick_up_address.setFocusable(false);
        et_pick_up_address.setOnClickListener(v -> {
            sType = "source";
            List<Place.Field> fields = Arrays.asList(Place.Field.ADDRESS, Place.Field.LAT_LNG);
            Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fields).build(AvailNewCar.this);
            startActivityForResult(intent, 100);
        });
        //set edit text non focusable
        et_reciver_address.setFocusable(false);
        et_reciver_address.setOnClickListener(v -> {
            sType = "destination";
            List<Place.Field> fields = Arrays.asList(Place.Field.ADDRESS, Place.Field.LAT_LNG);
            Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fields).build(AvailNewCar.this);
            startActivityForResult(intent, 100);
        });

        et_pickup_date.setOnClickListener(v -> {
            // calender class's instance and get current date , month and year from calender
            final Calendar c = Calendar.getInstance();
            int mYear = c.get(Calendar.YEAR); // current year
            int mMonth = c.get(Calendar.MONTH); // current month
            int mDay = c.get(Calendar.DAY_OF_MONTH); // current day
            // date picker dialog
            datePickerDialog = new DatePickerDialog(AvailNewCar.this, (view, year, monthOfYear, dayOfMonth) -> {

                date = year + "-" + (monthOfYear + 1) + "-" + dayOfMonth;
                et_pickup_date.setText(dayOfMonth + "/"
                        + (monthOfYear + 1) + "/" + year);
            }, mYear, mMonth, mDay);
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
            datePickerDialog.show();
        });
        Calendar calendar;
        final String[] amPm = new String[1];
        calendar = Calendar.getInstance();
        Calendar now = calendar;
        Date min_time = calendar.getTime();
        Calendar min_time_calender = Calendar.getInstance();
        min_time_calender.setTime(min_time);

        et_pickup_time.setOnClickListener(v -> {
            if (date.isEmpty()) {
                Toast.makeText(activity, "Select Pickup Date First!", Toast.LENGTH_SHORT).show();
            } else {
                com.wdullaer.materialdatetimepicker.time.TimePickerDialog tpd = com.wdullaer.materialdatetimepicker.time.TimePickerDialog.newInstance((view1, hour, minute, second) -> {
                            int hourr;
                            if (hour > 12) {
                                amPm[0] = "PM";
                                hourr = (hour - 12);
                            } else if (hour == 12) {
                                amPm[0] = "PM";
                                hourr = hour;
                            } else {
                                amPm[0] = "AM";
                                hourr = hour;
                            }
                            et_pickup_time.setText(String.format("%02d:%02d", hourr, minute) + " " + amPm[0]);
                            time = hour + ":" + minute + ":" + second;
                        },
                        now.get(Calendar.HOUR_OF_DAY),
                        now.get(Calendar.MINUTE),
                        false
                );
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-M-dd", Locale.ENGLISH);
                try {
                    Date strDate = sdf.parse(date);
                    Log.e(TAG, "onCreate: WAS:::> " + date + "  NOW:::> " + strDate + " > " + new Date());
                    if (!strDate.after(new Date())) {
                        tpd.setMinTime(min_time_calender.get(Calendar.HOUR_OF_DAY), min_time_calender.get(Calendar.MINUTE), 0); // MIN: hours, minute, secconds
                    } else {
                        tpd.setMinTime(0, 0, 0);
                    }
                } catch (ParseException e) {
                    tpd.setMinTime(0, 0, 0);
                    e.printStackTrace();
                }


                tpd.show(AvailNewCar.this.getFragmentManager(), "TimePickerDialog");
            }
        });

        createProgressDialog();
    }

    private void createProgressDialog() {
        if (progressDialog == null) {
            progressDialog = new ProgressDialog(AvailNewCar.this);
            progressDialog.setTitle("Processing");
            progressDialog.setMessage("Please Wait...");
            progressDialog.setCancelable(false);
            progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);

        }
    }

    private void attemptOrder() {
        new makeAddOrderRequestnew().execute();
    }


    private void getSpinnerItems() {
        BaseUrl.showProgressDialog(progressDialog);
        cab_type_list.clear();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("cab_type", "anything");
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.CAB_LIST, params, response -> {
            Log.d("TAG", response.toString());

            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    CabTypeModel cabTypeModel = new CabTypeModel();
                    cabTypeModel.setId("0");
                    cabTypeModel.setType(getString(R.string.select_cab));
                    cab_type_list.add(0, cabTypeModel);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        CabTypeModel cabTypeModel1 = new CabTypeModel();
                        cabTypeModel1.setId(jsonObject.getString("id"));
                        cabTypeModel1.setType(jsonObject.getString("type"));
                        Log.e("TAG", "onResponse: " + jsonObject.getString("id"));
                        Log.e("TAG", "onResponse: " + jsonObject.getString("type"));
                        cab_type_list.add(cabTypeModel1);
                    }
                    ArrayAdapter adapter = new ArrayAdapter<>(activity, R.layout.spinner_item, cab_type_list);
                    adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                    spinner.setAdapter(adapter);
                    spinner.setSelection(0);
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
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK) {
            Place place = Autocomplete.getPlaceFromIntent(data);
            if (sType.equals("source")) {
                flag++;
                et_pick_up_address.setText(place.getAddress());

                String sSource = String.valueOf(place.getLatLng());
                sSource = sSource.replaceAll("lat/lng: ", "");
                sSource = sSource.replace("(", "");
                sSource = sSource.replace(")", "");
                String[] split = sSource.split(",");

            } else {
                flag++;
                et_reciver_address.setText(place.getAddress());
                String sDestination = String.valueOf(place.getLatLng());
                sDestination = sDestination.replaceAll("lat/lng: ", "");
                sDestination = sDestination.replace("(", "");
                sDestination = sDestination.replace(")", "");
                String[] split = sDestination.split(",");
            }
        } else if (requestCode == AutocompleteActivity.RESULT_ERROR) {

            Status status = Autocomplete.getStatusFromIntent(data);
            Toast.makeText(AvailNewCar.this, status.getStatusMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private class makeAddOrderRequestnew extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            String url = BaseUrl.AVAIL_API;
            StringRequest jsonObjReq = new StringRequest(Request.Method.POST,
                    url,
                    response -> {
                        Log.e(TAG, "onResponse: " + response);
                        try {
                            JSONObject json = new JSONObject(response);
                            Boolean status = json.getBoolean("status");
                            if (status) {
                                final MediaPlayer mediaPlayer = MediaPlayer.create(AvailNewCar.this, R.raw.success);
                                mediaPlayer.start();
                                mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.stop());
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        showGifDialog(AvailNewCar.this, R.drawable.success_gif);
                                        new CountDownTimer(2000, 2000) {
                                            @Override
                                            public void onTick(long l) {

                                            }

                                            @Override
                                            public void onFinish() {
                                                finish();
                                            }
                                        }.start();
                                    }
                                });
//                                CustomDialog.build()
//                                        .setCustomView(new OnBindView<CustomDialog>(R.layout.layout_custom_dialog) {
//                                            @Override
//                                            public void onBind(final CustomDialog dialog, View v) {
//                                                Button btnOk;
//                                                btnOk = v.findViewById(R.id.btn_ok);
//                                                btnOk.setOnClickListener(v1 -> {
//                                                    dialog.dismiss();
//                                                    finish();
//                                                });
//                                            }
//                                        }).setMaskColor(activity.getResources().getColor(R.color.dim_color))
//                                        .show();
                            } else {
                                Toast.makeText(AvailNewCar.this, "There was an error creating your Booking", Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }, error -> {
                Log.d(TAG, "doInBackground: "+error);
            }) {

                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put("add_car", "add_car");
                    params.put("vendor_id", Constant.getString(AvailNewCar.this, Session.VENDOR_ID));
                    params.put("remark", remark_et.getText().toString());
                    params.put("from", et_pick_up_address.getText().toString());
                    params.put("to", et_reciver_address.getText().toString());
                    params.put("date", date);
                    params.put("time", time);
                    params.put("cab_type", cab_id);
                    Log.e(TAG, "getParams: " + params);
                    return params;
                }
            };
            MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq);
            jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                    10000,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            return null;
        }

        @Override
        protected void onPostExecute(String result) {
            //to add spacing between cards
            if (this != null) {
            }
        }

        @Override
        protected void onPreExecute() {
        }
    }


    private void getGoogleApiKey() {
        Volley.newRequestQueue(this).add(new StringRequest(Request.Method.POST,
                BaseUrl.GOOGLE_API_KEY , response -> {
            try {
                JSONObject jsonObject = new JSONObject(response);
                GoogleAPIKEY = jsonObject.optString("msg");
                //intialize places
                Places.initialize(getApplicationContext(), GoogleAPIKEY);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }, error -> {
            progressDialog.dismiss();
            error.printStackTrace();
            VolleyLog.d("POST_BOOKING_PASS_TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(AvailNewCar.this, getResources().getString(R.string.connection_time_out), 1);
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("get_google_api_key", "0");  // Add your param here
                return params;
            }
        }).setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
    }

}
