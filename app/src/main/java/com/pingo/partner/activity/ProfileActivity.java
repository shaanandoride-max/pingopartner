package com.pingo.partner.activity;

import static com.pingo.partner.App.TAG;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.VectorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;
import com.pingo.partner.R;
import com.pingo.partner.activity.postbookings.PostBookingDetail;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.CompressFileData;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileActivity extends BaseActivity {

    String TAG = "ProfileActivityData";
    Session session;
    private ProfileActivity activity;
    private TextInputEditText nameEditText, numberEditText, emailEditText, pinCodeEditText, addressEditTExt;
    private Spinner stateSpinner, citySpinner;
    private AppCompatButton updateBtn;
    private ProgressDialog progressDialog;
    private Toolbar toolbar;
    private final List<String> stateList = new ArrayList<>();
    private final List<String> cityList = new ArrayList<>();
    private String stateName, cityName;
    private String membership = "0";



    private CircleImageView ProfilePic;

    String imageEncoded = "";
    private boolean isCamera = false;
    private String imgPath = "";
    int PROFILE_IMAGE_REQUEST_CODE = 101;


    TextView tvDeleteAccount;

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
        setContentView(R.layout.activity_profile);
        activity = this;
        toolbar = findViewById(R.id.toolbar);
        session = new Session(activity);
        nameEditText = findViewById(R.id.name_edit_text);
        emailEditText = findViewById(R.id.email_edit_text);
        numberEditText = findViewById(R.id.contact_edit_text);
        pinCodeEditText = findViewById(R.id.pin_edit_text);
        addressEditTExt = findViewById(R.id.address_edit_text);
        tvDeleteAccount = findViewById(R.id.tvDeleteAccount);
        stateSpinner = findViewById(R.id.state_spinner);
        citySpinner = findViewById(R.id.city_spinner);
        updateBtn = findViewById(R.id.update_profile);
        ProfilePic = findViewById(R.id.ProfilePic);
        progressDialog = new ProgressDialog(activity);
        progressDialog.setTitle("Getting Data");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setIcon(ContextCompat.getDrawable(activity, R.drawable.ic_person));
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);

        setUptextEditText();
        setUpSpinnerState();


        ProfilePic.setOnClickListener(v -> {

            if (BaseUrl.isStoragePermissionGranted(ProfileActivity.this)) {
                if (BaseUrl.isCameraPermissionGranted(ProfileActivity.this))
                    BaseUrl.showPictureDialog(ProfileActivity.this, PROFILE_IMAGE_REQUEST_CODE, new BaseUrl.PictureDialogItemSelectedListener() {
                        @Override
                        public void onCameraItemClicked(boolean isCameraSelected) {
                            isCamera = isCameraSelected;
                        }
                    });
            }
          /*  if (isCameraPermissionGranted())
                openOption();*/


        });

        tvDeleteAccount.setOnClickListener(v -> {
            deleteAccount();
        });
    }

    private void deleteAccount() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Alert!");
        builder.setMessage("Are you sure you want to delete your account?");
        builder.setPositiveButton("OK", (dialog, which) -> {
            BaseUrl.showProgressDialog(progressDialog);

            Volley.newRequestQueue(ProfileActivity.this).add(new StringRequest(Request.Method.GET,
                    BaseUrl.DELETE_ACCOUNT + "?delete_profile=1" + "&vendor_id=" + Session.VENDOR_ID, response -> {
                Log.d("POST_BOOKING_PASS_TAG", response);
                userLogout();
            }, error -> {
                error.printStackTrace();
                VolleyLog.d("POST_BOOKING_PASS_TAG", "Error: " + error.getMessage());
                BaseUrl.hideProgressDialog(progressDialog);
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(ProfileActivity.this, getResources().getString(R.string.connection_time_out), 1);
                }
            })).setRetryPolicy(new DefaultRetryPolicy(
                    1000 * 20,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        });

        builder.setNegativeButton("CANCEL", (dialog, which) -> {
        });
        final AlertDialog dialog = builder.create();
        dialog.show();

    }

    private void userLogout() {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Deleting Account");
        progressDialog.setMessage("Please wait...");
        progressDialog.setCancelable(false);
        progressDialog.show();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("vendor_id", session.getString(Session.VENDOR_ID));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.LOGOUT_USER, params, response -> {
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    progressDialog.dismiss();
                    session.logout(ProfileActivity.this);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            progressDialog.dismiss();
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(ProfileActivity.this, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(1000 * 20, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }



    private Uri setImageUri() {
        // Store image in dcim
        File file = new File(Environment.getExternalStorageDirectory() + "/DCIM/", "image" + new Date().getTime() + ".png");
        Uri imgUri = Uri.fromFile(file);
        this.imgPath = file.getAbsolutePath();
        return imgUri;
    }


    private void setUpSpinnerState() {
        BaseUrl.showProgressDialog(progressDialog);
        stateList.clear();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("state", "fetch");
        //progressDialog.show();
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.STATE_CITY_DATA_API, params, new Response.Listener<JSONObject>() {

            @Override
            public void onResponse(JSONObject response) {
                Log.d("TAG", response.toString());

                try {
                    BaseUrl.hideProgressDialog(progressDialog);
                    boolean status = response.getBoolean("status");
                    if (status) {
                        JSONArray jsonArray = response.getJSONArray("0");
                        stateList.add(0, getString(R.string.select_state));
                        int statePos = 0;
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            Log.e("TAG", "onSuccess: " + jsonObject);
                            if (Objects.requireNonNull(session.getUserDetails().get(Session.STATE)).equalsIgnoreCase(jsonObject.getString("state")))
                                statePos = i + 1;
                            stateList.add(jsonObject.getString("state"));
                        }
                        stateSpinner.setAdapter(new ArrayAdapter<String>(activity, R.layout.spinner_item, stateList));
                        stateSpinner.setSelection(statePos);
                    } else {
                        Constant.showToast(activity, "Something Went Wrong...", 1);
                    }
                } catch (JSONException e) {
                    BaseUrl.hideProgressDialog(progressDialog);
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                VolleyLog.d("TAG", "Error: " + error.getMessage());
                BaseUrl.hideProgressDialog(progressDialog);
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
                }
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void setUpSpinnerCity(String cityName) {
        BaseUrl.showProgressDialog(progressDialog);
        cityList.clear();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("city", "fetch");
        params.put("statename", cityName);
        //progressDialog.show();
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.STATE_CITY_DATA_API, params, response -> {
            Log.d("TAG", response.toString());

            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    cityList.add(0, getString(R.string.select_city));
                    int cityPos = 0;
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        Log.e("TAG", "onSuccess: " + jsonObject);
                        cityList.add(jsonObject.getString("city"));
                        if (Objects.requireNonNull(session.getUserDetails().get(Session.CITY)).equalsIgnoreCase(jsonObject.getString("city")))
                            cityPos = i + 1;
                    }
                    citySpinner.setAdapter(new ArrayAdapter<String>(activity, R.layout.spinner_item, cityList));
                    citySpinner.setSelection(cityPos);
                } else {
                    Constant.showToast(activity, "Something Went Wrong...", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                VolleyLog.d("TAG", "Error: " + error.getMessage());
                BaseUrl.hideProgressDialog(progressDialog);
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
                }
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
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


    private void setUptextEditText() {

        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Update Profile");
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    BaseUrl.nextPage(ProfileActivity.this, ProfileDetails.class);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }


        nameEditText.setText(session.getUserDetails().get(Session.FULL_NAME));
        numberEditText.setText(session.getUserDetails().get(Session.CONTACT));
        emailEditText.setText(session.getUserDetails().get(Session.EMAIL));

        pinCodeEditText.setText(session.getUserDetails().get(Session.PINCODE));
        addressEditTExt.setText(session.getUserDetails().get(Session.ADDRESS));
        if (!session.getUserDetails().get(Session.PROFILE_IMAGE).isEmpty()) {
            String ulr = BaseUrl.BASE_URL+session.getUserDetails().get(Session.PROFILE_IMAGE);
            Glide.with(this).load(ulr).into(ProfilePic);
        }




//         if (!session.getUserDetails().get(Session.UPIID).equalsIgnoreCase("null")) {

//         }


//        panCardNumberEditText.setText(session.getUserDetails().get(Session.PAN_NUMBER));
//        nameOnPan.setText(session.getUserDetails().get(Session.PAN_ON_NAME));

        updateBtn.setOnClickListener(v -> attemptUpdate());

        stateSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    position = 1;
                }
                stateName = stateList.get(position);
                Log.e("TAG", "onItemSelected: " + stateName);
                setUpSpinnerCity(stateName);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        citySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                cityName = cityList.get(position);
                Log.e("TAG", "onItemSelected: " + cityName);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


    }

    private void attemptUpdate() {
        if (TextUtils.isEmpty(nameEditText.getText().toString().trim())) {
            nameEditText.setError("Enter Name");
            nameEditText.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(numberEditText.getText().toString().trim())) {
            numberEditText.setError("Enter Number");
            numberEditText.requestFocus();
            return;
        }
        if (numberEditText.getText().toString().trim().length() != 10) {
            numberEditText.setError("Enter Correct Number");
            numberEditText.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(emailEditText.getText().toString().trim())) {
            emailEditText.setError("Enter Email");
            emailEditText.requestFocus();
            return;
        }

        if (!isEmailValid(emailEditText.getText().toString().trim())) {
            emailEditText.setError("Please Enter Email");
            emailEditText.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(pinCodeEditText.getText().toString().trim()) || pinCodeEditText.getText().toString().trim().equals("0")) {
            pinCodeEditText.setError("Enter PinCode");
            pinCodeEditText.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(addressEditTExt.getText().toString().trim())) {
            addressEditTExt.setError("Enter Address");
            addressEditTExt.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(stateName)) {
            Constant.showToast(activity, "Something went wrong", 0);
            return;
        }
        if (TextUtils.isEmpty(cityName)) {
            Constant.showToast(activity, "Something went wrong", 0);
            return;
        }

        if (stateName.equalsIgnoreCase(getResources().getString(R.string.select_state))) {
            Constant.showToast(activity, "Select State", 0);
            return;
        }
        if (cityName.equalsIgnoreCase(getResources().getString(R.string.select_city))) {
            Constant.showToast(activity, "Select City", 0);
            return;
        }

        hideKeyboard();
        updateProfile(nameEditText.getText().toString().trim(), numberEditText.getText().toString().trim(),
                emailEditText.getText().toString().trim(), pinCodeEditText.getText().toString().trim(),
                addressEditTExt.getText().toString().trim(),
                stateName, cityName, session.getUserDetails().get(Session.VENDOR_ID));
    }

    private void updateProfile(String name, String number, String email, String pinCode, String address
            , String state, String city, String vendorId) {
        // Tag used to cancel the request
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("profile", "anything");
        params.put("type", "0");
        params.put("vendor_id", vendorId);
        params.put("username", name);
        params.put("email", email);
        params.put("contact", number);
        params.put("address", address);
        params.put("city", city);
        params.put("state", state);
        params.put("pincode", pinCode);
        params.put("profile_image", imageEncoded);
        System.out.println("PARMAS: " + params);
        Log.d(TAG ,"updateProfile params:- " + params.toString());
        //progressDialog.show();
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.UPDATE_PROFILE, params, response -> {
            Log.d(TAG, "updateProfile response:- " + response.toString());

            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
//                    Log.e("response123",response.toString());
                    if (response.getString("message").equals("Profile Updated")) {
                        Constant.showToast(activity, "Profile Updated Successfully", 1);
                        JSONObject jsonArray = response.getJSONObject("data");
                        String id = jsonArray.getString("id");
                        String contact = jsonArray.getString("contact");
                        String email1 = jsonArray.getString("email");
                        String timestamp = jsonArray.getString("timestamp");

                        String status1 = jsonArray.getString("status");
                        String vendor_id = jsonArray.getString("vendor_id");
                        String full_name = jsonArray.getString("full_name");
                        String company_name = jsonArray.getString("company_name");

                        String alternate_contact = jsonArray.getString("alternate_contact");
                        String address1 = jsonArray.getString("address");
                        String city1 = jsonArray.getString("city");
                        String state1 = jsonArray.getString("state");
                        String pincode = jsonArray.getString("pincode");

                        String account_no = jsonArray.getString("account_no");
                        String benificiary_name = jsonArray.getString("benificiary_name");
                        String bank_name = jsonArray.getString("bank_name");
                        String bank_branch = jsonArray.getString("bank_branch");
                        String ifsc_code = jsonArray.getString("ifsc_code");
                        String upi_id = jsonArray.getString("upi_id");
                        String adhaar_back = jsonArray.getString("adhaar_back");
                        String adhaar_front = jsonArray.getString("adhaar_front");

                        String acc_type = jsonArray.getString("acc_type");
                        String pan_no = jsonArray.getString("pan_no");
                        String pan_on_name = jsonArray.getString("pan_on_name");
                        String dob = jsonArray.getString("dob");
                        String profile_status = jsonArray.getString("profile_status");
                        String w_amount = jsonArray.getString("w_amount");
                        String security = jsonArray.getString("security");
                        String gst_number = "";
                        if (jsonArray.has("gst_no")) {
                            gst_number = jsonArray.getString("gst_no");
                        }
                        if (jsonArray.has("membership")) {
                            membership = jsonArray.getString("membership");
                        }
                        Session session = new Session(activity);
                        session.createLoginSession(id, email1
                                , full_name, contact, timestamp, w_amount, security, membership, company_name, pincode, alternate_contact,
                                address1, city1, status1, state1, account_no, benificiary_name, bank_name, bank_branch, ifsc_code, upi_id, adhaar_front, adhaar_back,
                                acc_type, pan_no, pan_on_name, dob, profile_status, vendor_id, gst_number, jsonArray);

                        checkOtherPages();

                    } else {
                        Log.e("TAG", "onResponse: errooooooooorrrr");
                    }
                } else {
                    Constant.showToast(activity, "Something Went Wrong...", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                Log.d(TAG, "Error: " + error.getMessage());
                BaseUrl.hideProgressDialog(progressDialog);
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
                }
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void checkOtherPages() {
        if (!BaseUrl.checkProfileStages(ProfileActivity.this, "2")){
            BaseUrl.nextPage(ProfileActivity.this, CompanyDetails.class);
        }else if (!BaseUrl.checkProfileStages(ProfileActivity.this, "3")){
            BaseUrl.nextPage(ProfileActivity.this, BankDetailsPage.class);
        }else if (!BaseUrl.checkProfileStages(ProfileActivity.this, "4")){
            BaseUrl.nextPage(ProfileActivity.this, UserDocumentPage.class);
        }else BaseUrl.nextPage(ProfileActivity.this, ProfileDetails.class);
    }

    private boolean isEmailValid(String email) {
        //TODO: Replace this with your own logic
        return email.contains("@");
    }

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager manager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            manager.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        BaseUrl.nextPage(ProfileActivity.this, ProfileDetails.class);
    }


   /* ActivityResultLauncher<Intent> someActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                System.out.println("RESULT: " + result);
                if (result.getResultCode() == Activity.RESULT_OK) {
                    // There are no request codes
                    Bundle extras = result.getData().getExtras();
                    Intent data = result.getData();
                    System.out.println("DATA: " + extras.getParcelable("data"));
                    Bitmap photo = extras.getParcelable("data");
                    encodeTobase64(photo);
                    System.out.println("DATA2: " + extras);
                }
            });*/


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_CANCELED) {
            return;
        }

        if (requestCode == PROFILE_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            Bitmap profileImage = null;
            if (isCamera) {
                profileImage = (Bitmap) data.getExtras().get("data");
                if (profileImage != null) {
                    ProfilePic.setImageBitmap(profileImage);

                } else {
                    Toast.makeText(this, "Image capture failed!", Toast.LENGTH_SHORT).show();
                }
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    ProfilePic.setImageURI(uri);
                    try {
                        profileImage = BaseUrl.getBitmapFromUri(ProfileActivity.this, uri);
                    } catch (IOException e) {
                        Log.d(TAG, "profileImage not found");
                    }
                }
            }
            if (profileImage != null ) {
                CompressFileData profileImageData = BaseUrl.compressImage(BaseUrl.bitmapToFile(Objects.requireNonNull(profileImage), "user_image.jpg", ProfileActivity.this), 1024);
                imageEncoded = profileImageData.getString64BaseFormat();
            }
            else {
                Toast.makeText(activity, "Profile image not found", Toast.LENGTH_SHORT).show();
            }
        }
    }
}