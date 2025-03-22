package com.pingo.partner.activity;

import static com.android.volley.VolleyLog.TAG;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.ProgressDialog;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;
import com.kongzue.dialogx.dialogs.CustomDialog;
import com.kongzue.dialogx.dialogs.PopMenu;
import com.kongzue.dialogx.interfaces.OnBindView;
import com.pingo.partner.R;
import com.pingo.partner.activity.postbookings.MyPostBookings;
import com.pingo.partner.activity.postbookings.PostNewRide;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CreateJobPostActivity extends AppCompatActivity {

    private String type = "";
    private TextView tvJobType, tvCity;
    private EditText edtStatus, edtName, edtPhone;
    private ProgressDialog progressDialog;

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
        setContentView(R.layout.activity_create_job_post);
        type = getIntent().getStringExtra("type");
        Toolbar toolbar = findViewById(R.id.toolbar);
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(type.equals("My Jobs") ? "Need A Job" : "Create A Job");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }

        LinearLayout llNeedAJob = findViewById(R.id.llNeedJob);
        LinearLayout llCreateAJob = findViewById(R.id.llCreateAJob);
        tvJobType = findViewById(R.id.textViewJobType);
        tvCity = findViewById(R.id.textViewJobCity);
        edtStatus = findViewById(R.id.editStatus);
        edtName = findViewById(R.id.edtName);
        edtPhone = findViewById(R.id.edtPhone);
        Button btCreateJob = findViewById(R.id.buttonPostJob);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Please wait...");

        if (type.equals("My Jobs")) {
            llNeedAJob.setVisibility(View.VISIBLE);
            llCreateAJob.setVisibility(View.GONE);
        } else {
            tvCity.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    List<Place.Field> fields = Arrays.asList(Place.Field.ADDRESS, Place.Field.LAT_LNG);
                    Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fields).build(CreateJobPostActivity.this);
                    startActivityIfNeeded(intent, 100);
                }
            });
        }

        setJobType();
        btCreateJob.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (tvJobType.getText().toString().equalsIgnoreCase("Select Job Type")) {
                    Constant.showToast(CreateJobPostActivity.this, "Please select job type", 1);
                } else if (!type.equals("My Jobs")) {
                    if (tvCity.getText().toString().equalsIgnoreCase("Select City")) {
                        Constant.showToast(CreateJobPostActivity.this, "Please select city", 1);
                    } else if (edtStatus.getText().toString().trim().isEmpty()) {
                        Constant.showToast(CreateJobPostActivity.this, "Please enter job description", 1);
                    } else {
                        createJob();
                    }
                } else if (edtName.getText().toString().trim().isEmpty()) {
                    Constant.showToast(CreateJobPostActivity.this, "Please enter name", 1);
                } else if (edtPhone.getText().toString().trim().length() < 10) {
                    Constant.showToast(CreateJobPostActivity.this, "Please enter phone number", 1);
                } else if (edtStatus.getText().toString().trim().isEmpty()) {
                    Constant.showToast(CreateJobPostActivity.this, "Please enter job description", 1);
                } else {
                    createNeedAJob();
                }
            }
        });
    }

    private void createNeedAJob() {
        progressDialog.show();
        StringRequest jsonObjReq = new StringRequest(Request.Method.POST,
                BaseUrl.NEED_A_JOB,
                response -> {
                    Log.e(TAG, "onResponse: " + response);
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONObject msg = json.getJSONObject("msg");
                        String etat = msg.getString("etat");
                        String message = msg.getString("message");
                        Log.e(TAG, "onResponse: " + etat + "message : " + message);
                        if (etat.equalsIgnoreCase("1")) {
                            final MediaPlayer mediaPlayer = MediaPlayer.create(CreateJobPostActivity.this, R.raw.success);
                            mediaPlayer.start();
                            mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.stop());
                            progressDialog.dismiss();
                            CustomDialog.build()
                                    .setCustomView(new OnBindView<CustomDialog>(R.layout.layout_custom_dialog) {
                                        @Override
                                        public void onBind(final CustomDialog dialog, View v) {
                                            Button btnOk;
                                            btnOk = v.findViewById(R.id.btn_ok);
                                            btnOk.setOnClickListener(v1 -> {
                                                dialog.dismiss();
                                                finish();
                                            });
                                        }
                                    }).setMaskColor(getResources().getColor(R.color.dim_color))
                                    .show();
                        } else {
                            Toast.makeText(CreateJobPostActivity.this, "There was an error creating your Booking", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }, error -> {
        }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("add", "add");
                params.put("vendor_id", Constant.getString(CreateJobPostActivity.this, Session.VENDOR_ID));
                params.put("job_type", tvJobType.getText().toString());
                params.put("name", edtName.getText().toString().trim());
                params.put("phone", edtPhone.getText().toString().trim());
                return params;
            }

        };
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq);
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
    }

    private void createJob() {
        progressDialog.show();
        StringRequest jsonObjReq = new StringRequest(Request.Method.POST,
                BaseUrl.CREATE_JOB,
                response -> {
                    Log.e(TAG, "onResponse: " + response);
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONObject msg = json.getJSONObject("msg");
                        String etat = msg.getString("etat");
                        String message = msg.getString("message");
                        Log.e(TAG, "onResponse: " + etat + "message : " + message);
                        if (etat.equalsIgnoreCase("1")) {
                            final MediaPlayer mediaPlayer = MediaPlayer.create(CreateJobPostActivity.this, R.raw.success);
                            mediaPlayer.start();
                            mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.stop());
                            progressDialog.dismiss();
                            CustomDialog.build()
                                    .setCustomView(new OnBindView<CustomDialog>(R.layout.layout_custom_dialog) {
                                        @Override
                                        public void onBind(final CustomDialog dialog, View v) {
                                            Button btnOk;
                                            btnOk = v.findViewById(R.id.btn_ok);
                                            btnOk.setOnClickListener(v1 -> {
                                                dialog.dismiss();
                                                finish();
                                            });
                                        }
                                    }).setMaskColor(getResources().getColor(R.color.dim_color))
                                    .show();
                        } else {
                            Toast.makeText(CreateJobPostActivity.this, "There was an error creating your Booking", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }, error -> {
        }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("add", "add");
                params.put("vendor_id", Constant.getString(CreateJobPostActivity.this, Session.VENDOR_ID));
                params.put("job_type", tvJobType.getText().toString());
                params.put("city", tvCity.getText().toString());
                params.put("remark", edtStatus.getText().toString().trim());
                return params;
            }

        };
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq);
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
    }

    private void setJobType() {
        PopupMenu menu = new PopupMenu(this, tvJobType);
        menu.getMenu().add("Full Time");
        menu.getMenu().add("Part Time");
        menu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem menuItem) {
                tvJobType.setText(menuItem.getTitle().toString());
                return false;
            }
        });
        tvJobType.setOnClickListener(view -> menu.show());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK) {
            Place place = Autocomplete.getPlaceFromIntent(data);
            tvCity.setText(place.getAddress());
        }
    }
}