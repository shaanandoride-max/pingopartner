package com.pingo.partner.activity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.bumptech.glide.Glide;
import com.pingo.partner.R;
import com.pingo.partner.databinding.ActivityUserDocumentPageBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.CompressFileData;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class UserDocumentPage extends AppCompatActivity {

    String TAG = "UserDocumentPageData";
    ActivityUserDocumentPageBinding binding;

    int AADHARFRONT_IMAGE_REQUEST_CODE = 102;
    int AADHARBACK_IMAGE_REQUEST_CODE = 103;

    private String vendor_adhaar_front = "";
    private String vendor_adhaar_back = "";

    Session session;

    ProgressDialog progressDialog;

    private boolean isCamera = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUserDocumentPageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = findViewById(R.id.toolbar);
        session = new Session(UserDocumentPage.this);
        progressDialog = BaseUrl.createProgressDialog(UserDocumentPage.this);

        try {
            setSupportActionBar(toolbar);
            Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Update Documents");
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    BaseUrl.nextPage(UserDocumentPage.this, ProfileDetails.class);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (!session.getUserDetails().get(Session.Adhaar_front).trim().isEmpty() || session.getUserDetails().get(Session.Adhaar_front).equalsIgnoreCase("null")) {
            Glide.with(UserDocumentPage.this).load(BaseUrl.BASE_URL + session.getUserDetails().get(Session.Adhaar_front)).fitCenter().placeholder(R.drawable.front).into(binding.adharfront);
        }
        if (!session.getUserDetails().get(Session.Adhaar_back).trim().isEmpty() || session.getUserDetails().get(Session.Adhaar_back).equalsIgnoreCase("null")) {
            Glide.with(UserDocumentPage.this).load(BaseUrl.BASE_URL + session.getUserDetails().get(Session.Adhaar_back)).fitCenter().placeholder(R.drawable.back).into(binding.adharback);
        }

        binding.adharfront.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (BaseUrl.isStoragePermissionGranted(UserDocumentPage.this)) {
                    if (BaseUrl.isCameraPermissionGranted(UserDocumentPage.this))
                        BaseUrl.showPictureDialog(UserDocumentPage.this, AADHARFRONT_IMAGE_REQUEST_CODE, new BaseUrl.PictureDialogItemSelectedListener() {
                            @Override
                            public void onCameraItemClicked(boolean isCameraSelected) {
                                isCamera = isCameraSelected;
                            }
                        });
                }
            }
        });
        binding.adharback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (BaseUrl.isStoragePermissionGranted(UserDocumentPage.this)) {
                    if (BaseUrl.isCameraPermissionGranted(UserDocumentPage.this)){
                        BaseUrl.showPictureDialog(UserDocumentPage.this, AADHARBACK_IMAGE_REQUEST_CODE, new BaseUrl.PictureDialogItemSelectedListener() {
                            @Override
                            public void onCameraItemClicked(boolean isCameraSelected) {
                                isCamera = isCameraSelected;
                            }
                        });
                    }
                }
            }
        });

        binding.updateUserDocument.setOnClickListener(view -> {
            updateBankDetails();
        });
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_CANCELED) {
            return;
        }

        if (requestCode == AADHARFRONT_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            Log.d(TAG, "AADHARFRONT_IMAGE run isCamera:- "+isCamera);
            Bitmap aadharFrontImage = null;
            if (isCamera) {
                aadharFrontImage = (Bitmap) data.getExtras().get("data");
                if (aadharFrontImage != null) {
                    binding.adharfront.setImageBitmap(aadharFrontImage);

                } else {
                    Toast.makeText(this, "Image capture failed!", Toast.LENGTH_SHORT).show();
                }
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    binding.adharfront.setImageURI(uri);
                    try {
                        aadharFrontImage = BaseUrl.getBitmapFromUri(UserDocumentPage.this, uri);
                    } catch (IOException e) {
                        Log.d(TAG, "aadharFrontImage not found");
                    }

                }
            }
            if (aadharFrontImage != null) {
                CompressFileData aadharFrontImageData = BaseUrl.compressImage(BaseUrl.bitmapToFile(Objects.requireNonNull(aadharFrontImage), "aadhar_front_camera.jpg", UserDocumentPage.this), 1024);
                vendor_adhaar_front = aadharFrontImageData.getString64BaseFormat();
                Log.d(TAG, "vendor_adhaar_front :- "+vendor_adhaar_front);
            }
            else {
                Toast.makeText(UserDocumentPage.this, "Profile image not found", Toast.LENGTH_SHORT).show();
            }

        } else if (requestCode == AADHARBACK_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            Bitmap aadharBackImage = null;
            if (isCamera) {
                aadharBackImage = (Bitmap) data.getExtras().get("data");
                if (aadharBackImage != null) {
                    binding.adharback.setImageBitmap(aadharBackImage);

                } else {
                    Toast.makeText(this, "Image capture failed!", Toast.LENGTH_SHORT).show();
                }

                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    binding.adharback.setImageURI(uri);
                    try {
                        aadharBackImage = BaseUrl.getBitmapFromUri(UserDocumentPage.this, uri);
                    } catch (IOException e) {
                        Log.d(TAG, "aadharFrontImage not found");
                    }
                }
            }
            if (aadharBackImage != null) {
                CompressFileData aadharBackImageData = BaseUrl.compressImage(BaseUrl.bitmapToFile(Objects.requireNonNull(aadharBackImage), "aadhar_back.jpg", UserDocumentPage.this), 1024);
                vendor_adhaar_back = aadharBackImageData.getString64BaseFormat();
            }
            else {
                Toast.makeText(UserDocumentPage.this, "Profile image not found", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updateBankDetails() {
        // Tag used to cancel the request
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("profile", "anything");
        params.put("vendor_id", Constant.getString(UserDocumentPage.this, Session.VENDOR_ID));
        params.put("type", "3");
        params.put("vendor_adhaar_front", vendor_adhaar_front);
        params.put("vendor_adhaar_back", vendor_adhaar_back);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.UPDATE_PROFILE, params, response -> {
            Log.d(TAG, "updateBankDetails response:- " + response.toString());

            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    Constant.showToast(UserDocumentPage.this, "Profile Updated Successfully", 1);
                    JSONObject jsonArray = response.getJSONObject("data");

                    String adhaar_back = jsonArray.getString("adhaar_back");
                    String adhaar_front = jsonArray.getString("adhaar_front");

                    Session session = new Session(UserDocumentPage.this);
                    session.updateUserDocument(adhaar_front, adhaar_back);

                    checkOtherPages();
                } else {
                    Constant.showToast(UserDocumentPage.this, "Something Went Wrong...", 1);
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
                    Constant.showToast(UserDocumentPage.this, getResources().getString(R.string.connection_time_out), 1);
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
        /*if (!BaseUrl.checkProfileStages(UserDocumentPage.this, "1")){
            BaseUrl.nextPage(UserDocumentPage.this, ProfileActivity.class);
        } else*/ if (!BaseUrl.checkProfileStages(UserDocumentPage.this, "2")){
            BaseUrl.nextPage(UserDocumentPage.this, CompanyDetails.class);
        }else if (!BaseUrl.checkProfileStages(UserDocumentPage.this, "3")){
            BaseUrl.nextPage(UserDocumentPage.this, BankDetailsPage.class);
        }else BaseUrl.nextPage(UserDocumentPage.this, ProfileDetails.class);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        BaseUrl.nextPage(UserDocumentPage.this, ProfileDetails.class);
    }
}