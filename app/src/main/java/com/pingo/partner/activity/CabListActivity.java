package com.pingo.partner.activity;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.pingo.partner.R;
import com.pingo.partner.adapters.CabListAdapter;
import com.pingo.partner.helper.ApiCall;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.CabListModel;
import com.pingo.partner.model.CabTypeModel;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class CabListActivity extends BaseActivity {

    String path,path_back;
    String path_cf;
    String path_cb;
    ImageView ivRcPhoto, cabRcbackImage;
    private CabListActivity activity;
    private RecyclerView recyclerView;
    private MaterialButton floatingActionButton;
    private Toolbar toolbar;
    private File file,file_back;
    private File file_cf;
    private File file_cb;
    private CabListAdapter cabListAdapter;
    private ProgressDialog progressDialog;
    private final List<CabListModel> cabListModelsList = new ArrayList<>();
    private final List<CabTypeModel> cab_type_list = new ArrayList<>();
    private String cab_id;
    private int postion;
    private final int IMAGE_REQUEST_CODE = 1001;
    private final int IMAGEBACK_REQUEST_CODE = 1002;
    private boolean isCamera = false;
    private ShapeableImageView cabfront, cabback;
    private String imgPath = "";


    ActivityResultLauncher<Intent> updatefront = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null) {

                        Uri uri = data.getData();
                        cabfront.setImageURI(uri);
                        path_cf = getAbsolutePath(data.getData());
                        Log.e("PATH", "onActivityResult: " + path_cf);
                        file_cf = new File(path_cf);

                    }
                }
            });
    ActivityResultLauncher<Intent> updateback = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null) {

                        Uri uri = data.getData();
                        cabback.setImageURI(uri);
                        path_cb = getAbsolutePath(data.getData());
                        Log.e("PATH", "onActivityResult: " + path_cb);
                        file_cb = new File(path_cb);

                    }
                }
            });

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
        setContentView(R.layout.activity_cab_list);
        activity = this;
        recyclerView = findViewById(R.id.recyclerViewCabList);
        floatingActionButton = findViewById(R.id.add_cab_btn);
        toolbar = findViewById(R.id.toolbar);
        progressDialog = new ProgressDialog(activity);
        progressDialog.setTitle("Getting Data");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        seUpView();
    }

    private void seUpView() {
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("MY CABS");
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onBackPressed();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

        cabListAdapter = new CabListAdapter(cabListModelsList, activity);
        LinearLayoutManager manager = new LinearLayoutManager(activity);
        recyclerView.setLayoutManager(manager);
        recyclerView.setHasFixedSize(true);
        recyclerView.setAdapter(cabListAdapter);
        floatingActionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddCabDialog("", "", "", "", Constant.getString(activity, Session.VENDOR_ID), "", "", false);
            }
        });

        getSpinnerItems();
        getCabList(Constant.getString(activity, Session.VENDOR_ID), true);
    }

    public void showAddCabDialog(final String rcimage, final String rcbackimage, final String cabfrontimage, final String cabbackimage, final String id, String cabmodel, String rcnumber, final boolean isUpdate) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.add_cab_dialog);
        Window window = dialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();
//        Toast.makeText(activity,rcimage+ "", Toast.LENGTH_SHORT).show();
//        Toast.makeText(activity,cabfrontimage+ "", Toast.LENGTH_SHORT).show();
//        Toast.makeText(activity,cabbackimage+ "", Toast.LENGTH_SHORT).show();
        wlp.gravity = Gravity.BOTTOM;
        wlp.flags &= ~WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setAttributes(wlp);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
//        window.getAttributes().windowAnimations = R.style.PauseDialogAnimation;

        cabfront = dialog.findViewById(R.id.cabfront);
        cabback = dialog.findViewById(R.id.cabback);

        cabfront.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent();
                intent.setType("image/*");
                intent.setAction(Intent.ACTION_GET_CONTENT);
                updatefront.launch(intent);
            }
        });
        cabback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent();
                intent.setType("image/*");
                intent.setAction(Intent.ACTION_GET_CONTENT);
                updateback.launch(intent);
            }
        });
        AppCompatButton add_btn = dialog.findViewById(R.id.add_cab_dialog_btn);
        ImageView imageView = dialog.findViewById(R.id.cancel_dialog_image);
        Spinner spinner = dialog.findViewById(R.id.spinner_add_cab);
        spinner.setAdapter(new ArrayAdapter<CabTypeModel>(activity, R.layout.spinner_item, cab_type_list));
        spinner.setSelection(0);
        final AppCompatEditText cab_model = dialog.findViewById(R.id.cab_name);
        final AppCompatEditText rc_number = dialog.findViewById(R.id.rc_number);
        ivRcPhoto = dialog.findViewById(R.id.cabRcImage);
        cabRcbackImage = dialog.findViewById(R.id.cabRcbackImage);


        if (!rcimage.trim().isEmpty()) {
            Glide.with(activity).load(BaseUrl.BASE_URL + rcimage).fitCenter().into(ivRcPhoto);
        }
        if (!rcbackimage.trim().isEmpty()) {
            Glide.with(activity).load(BaseUrl.BASE_URL + rcbackimage).fitCenter().into(cabRcbackImage);
        }
        if (!cabfrontimage.trim().isEmpty()) {
            Glide.with(activity).load(BaseUrl.BASE_URL + cabfrontimage).fitCenter().into(cabfront);
        }
        if (!cabbackimage.trim().isEmpty()) {
            Glide.with(activity).load(BaseUrl.BASE_URL + cabbackimage).fitCenter().into(cabback);
        }

        cab_model.setText(cabmodel);
        rc_number.setText(rcnumber);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                cab_id = cab_type_list.get(position).getId();
                postion = position;
                Log.e("TAG", "onItemSelected: " + cab_id);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        imageView.setOnClickListener(v -> {
            dialog.dismiss();
            dialog.cancel();
        });

        ivRcPhoto.setOnClickListener(v -> {
            if (isStoragePermissionGranted()) {
                if (isCameraPermissionGranted())
                    showPictureDialog(IMAGE_REQUEST_CODE);
            } else {
            }
        });
        cabRcbackImage.setOnClickListener(v -> {
            if (isStoragePermissionGranted()) {
                if (isCameraPermissionGranted())
                    showPictureDialog(IMAGEBACK_REQUEST_CODE);
            } else {
            }
        });

        add_btn.setOnClickListener(v -> {
            if (TextUtils.isEmpty(cab_id)) {
                Constant.showToast(activity, "Something went wrong", 0);
                return;
            }
            if (postion == 0) {
                Constant.showToast(activity, "Select Cab Type", 0);
                return;
            }
            if (TextUtils.isEmpty(cab_model.getText().toString().trim())) {
                cab_model.setError("Enter Model number");
                cab_model.requestFocus();
                return;
            }
            if (TextUtils.isEmpty(rc_number.getText().toString().trim())) {
                cab_model.setError("Enter Rc number");
                cab_model.requestFocus();
                return;
            }
            /*if (TextUtils.isEmpty(in_number.getText().toString().trim())) {
                in_number.setError("Enter Insurance number");
                in_number.requestFocus();
                return;
            }*/
            if (!isUpdate) {
                if (file == null) {
                    Toast.makeText(activity, "Please Select Rc Photo", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (file_cf == null) {
                    Toast.makeText(activity, "Please Select Cab Front Photo", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (file_cb == null) {
                    Toast.makeText(activity, "Please Select Cab Back Photo", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            dialog.dismiss();
            dialog.cancel();
            addCab(id, cab_id, cab_model.getText().toString().trim(), rc_number.getText().toString().trim(), isUpdate);
        });

        dialog.show();
    }

    public boolean isStoragePermissionGranted() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED) {
                Log.v("TAG", "Permission is granted");
                return true;
            } else {
                Log.v("TAG", "Permission is revoked");
                ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 102);
                return false;
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                Log.v("TAG", "Permission is granted");
                return true;
            } else {
                Log.v("TAG", "Permission is revoked");
                ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 102);
                return false;
            }
        } else {
            Log.v("TAG", "Permission is granted");
            return true;
        }
    }


    private void addCab(String vendorId, String cabId, final String cabModel, String rc_number, final boolean isUpdate) {
        if (isUpdate) {
            progressDialog.setTitle("Updating Cab");
        } else {
            progressDialog.setTitle("Adding Cab");
        }
        BaseUrl.showProgressDialog(progressDialog);
        MultipartBody.Builder multipartBody = new MultipartBody.Builder().setType(MultipartBody.FORM);
        if (isUpdate) {
            if (file != null) {
                RequestBody requestFile = RequestBody.create(file, MediaType.parse(path.substring(path.lastIndexOf(".") + 1)));
                RequestBody requestFileback = RequestBody.create(file_back, MediaType.parse(path_back.substring(path_back.lastIndexOf(".") + 1)));
                RequestBody requestFile2 = RequestBody.create(file_cf, MediaType.parse(path_cf.substring(path_cf.lastIndexOf(".") + 1)));
                RequestBody requestFile3 = RequestBody.create(file_cb, MediaType.parse(path_cb.substring(path_cb.lastIndexOf(".") + 1)));
                multipartBody.addFormDataPart("rc_img", path.substring(path.lastIndexOf("/") + 1), requestFile);
                multipartBody.addFormDataPart("rc_img_back", path_back.substring(path_back.lastIndexOf("/") + 1), requestFileback);
                multipartBody.addFormDataPart("cab_img", path_cf.substring(path_cf.lastIndexOf("/") + 1), requestFile2);
                multipartBody.addFormDataPart("cab_back_img", path_cb.substring(path_cb.lastIndexOf("/") + 1), requestFile3);
            }
            multipartBody.addFormDataPart("update_cab", "anything")
                    .addFormDataPart("vendor_id", vendorId)
                    .addFormDataPart("cab_id", cabId)
                    .addFormDataPart("cab_model", cabModel)
                    .addFormDataPart("rc_no", rc_number);
        } else {
            if (path != null) {
                RequestBody requestFile = RequestBody.create(file, MediaType.parse(path.substring(path.lastIndexOf(".") + 1)));
                RequestBody requestFileback = RequestBody.create(file_back, MediaType.parse(path_back.substring(path_back.lastIndexOf(".") + 1)));
                RequestBody requestFile2 = RequestBody.create(file_cf, MediaType.parse(path_cf.substring(path_cf.lastIndexOf(".") + 1)));
                RequestBody requestFile3 = RequestBody.create(file_cb, MediaType.parse(path_cb.substring(path_cb.lastIndexOf(".") + 1)));
                multipartBody
                        .addFormDataPart("rc_img", path.substring(path.lastIndexOf("/") + 1), requestFile)
                        .addFormDataPart("rc_img_back", path_back.substring(path_back.lastIndexOf("/") + 1), requestFileback)
                        .addFormDataPart("cab_img", path_cf.substring(path_cf.lastIndexOf("/") + 1), requestFile2)
                        .addFormDataPart("cab_back_img", path_cb.substring(path_cb.lastIndexOf("/") + 1), requestFile3)
                        .addFormDataPart("add_cab", "anything")
                        .addFormDataPart("vendor_id", vendorId)
                        .addFormDataPart("cab_id", cabId)
                        .addFormDataPart("cab_model", cabModel)
                        .addFormDataPart("rc_no", rc_number);
            }
        }
        MultipartBody requestBody = multipartBody.build();
        attemptPost(requestBody);
    }

    private void getSpinnerItems() {
        BaseUrl.showProgressDialog(progressDialog);
        cab_type_list.clear();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("cab_type", "anything");
        //progressDialog.show();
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

    private void getCabList(String vendorID, boolean isShowProgress) {
        progressDialog.setTitle("Getting Data");
        if (isShowProgress) {
            BaseUrl.showProgressDialog(progressDialog);
        }
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_vendor_cab", "anything");
        params.put("vendor_id", vendorID);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.CAB_LIST, params, response -> {
            Log.d("TAGert", response.toString());

            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    cabListModelsList.clear();
                    cabListAdapter.notifyDataSetChanged();
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        Log.e("TAG", "onSuccess: " + jsonObject);
                        CabListModel model = new CabListModel();
                        model.setId(jsonObject.getString("id"));
                        model.setCab_name(jsonObject.getString("cab_name"));
                        model.setType(jsonObject.getString("type"));
                        model.setRc_no(jsonObject.getString("rc_no"));
                        model.setCab_status(jsonObject.getString("cab_status"));
                        model.setIns_number(jsonObject.getString("in_id"));
                        model.setRc_image(jsonObject.getString("rc_img"));
                        model.setRc_back(jsonObject.getString("rc_img_back"));
                        model.setCarfront(jsonObject.getString("cab_img"));
                        model.setCarback(jsonObject.getString("cab_back_img"));
                        cabListModelsList.add(model);
                    }
                    cabListAdapter.notifyDataSetChanged();
                } else {
                    if (cabListModelsList.isEmpty()) {
                        findViewById(R.id.notfound).setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        findViewById(R.id.notfound).setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            if (isCamera) {
                path = getImagePath();
                ivRcPhoto.setImageBitmap(decodeFile(path));
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    ivRcPhoto.setImageURI(uri);
                    path = getAbsolutePath(data.getData());
                }
            }
            Log.e("PATH", "onActivityResult: " + path);
            file = new File(path);
        } else if (requestCode == IMAGEBACK_REQUEST_CODE && resultCode == RESULT_OK) {
            if (isCamera) {
                path_back = getImagePath();
                cabRcbackImage.setImageBitmap(decodeFile(path_back));
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    cabRcbackImage.setImageURI(uri);
                    path_back = getAbsolutePath(data.getData());
                }
            }
            Log.e("PATH", "onActivityResult: " + path_back);
            file_back = new File(path_back);
        }
    }

    public String getImagePath() {
        return imgPath;
    }

    private void attemptPost(final RequestBody requestBody) {
        new AsyncTask<Void, Void, Void>() {
            @Override
            protected Void doInBackground(Void... voids) {
                try {
                    final String response = ApiCall.POST(BaseUrl.CAB_LIST, requestBody);
                    Log.e("TAG", "doInBackground: " + response);
                    if (response.isEmpty()) {
                        Handler handler = new Handler(getMainLooper());
                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                Constant.showToast(CabListActivity.this, "Some thing went wrong Try Again...", 0);
                            }
                        });

                    } else {
                        try {
                            final JSONObject jsonObject = new JSONObject(response);
                            boolean status = jsonObject.getBoolean("status");
                            if (status) {
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        BaseUrl.hideProgressDialog(progressDialog);
                                        try {
                                            Constant.showToast(CabListActivity.this, jsonObject.getString("message"), 0);
                                            getCabList(Constant.getString(activity, Session.VENDOR_ID), false);
                                        } catch (JSONException e) {
                                            runOnUiThread(new Runnable() {
                                                @Override
                                                public void run() {
                                                    BaseUrl.hideProgressDialog(progressDialog);
                                                }
                                            });
                                        }
                                    }
                                });
                            } else {
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        BaseUrl.hideProgressDialog(progressDialog);
                                        try {
                                            Constant.showToast(CabListActivity.this, jsonObject.getString("message"), 0);
                                        } catch (JSONException e) {
                                            runOnUiThread(new Runnable() {
                                                @Override
                                                public void run() {
                                                    BaseUrl.hideProgressDialog(progressDialog);
                                                }
                                            });
                                        }
                                    }
                                });
                            }
                        } catch (JSONException e) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    BaseUrl.hideProgressDialog(progressDialog);
                                }
                            });
                        }
                    }
                } catch (IOException e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            BaseUrl.hideProgressDialog(progressDialog);
                        }
                    });
                }
                return null;
            }
        }.execute();
    }

    public void chooseVideoFromGallary(int reqcode) {
        isCamera = false;
        Intent galleryIntent = new Intent(Intent.ACTION_PICK);
        galleryIntent.setType("image/*");
        startActivityForResult(galleryIntent, reqcode);

    }

    public String getAbsolutePath(Uri uri) {
        String[] projection = {MediaStore.MediaColumns.DATA};
        @SuppressWarnings("deprecation")
        Cursor cursor = managedQuery(uri, projection, null, null, null);
        if (cursor != null) {
            int column_index = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATA);
            cursor.moveToFirst();
            return cursor.getString(column_index);
        } else
            return null;
    }


    public Uri setImageUri() {
        // Store image in dcim
        File file = new File(Environment.getExternalStorageDirectory() + "/DCIM/", "image" + new Date().getTime() + ".png");
        Uri imgUri = Uri.fromFile(file);
        this.imgPath = file.getAbsolutePath();
        Log.e("IMAGEPATH", "setImageUri: " + imgPath);
        return imgUri;
    }

    private void takeVideoFromCamera(int reqcode) {
        isCamera = true;
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, setImageUri());
        startActivityForResult(intent, reqcode);
    }

    private void showPictureDialog(int reqcode) {
        AlertDialog.Builder pictureDialog = new AlertDialog.Builder(activity);
        pictureDialog.setTitle("Select Action");
        String[] pictureDialogItems = {
                "Select photo from gallery",
                "select photo from camera"};
        pictureDialog.setItems(pictureDialogItems,
                (dialog, which) -> {
                    switch (which) {
                        case 0:
                            chooseVideoFromGallary(reqcode);
                            break;
                        case 1:
                            takeVideoFromCamera(reqcode);
                            break;
                    }
                });
        pictureDialog.show();
    }

    public Bitmap decodeFile(String path) {
        try {
            // Decode image size
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, o);
            // The new size we want to scale to
            final int REQUIRED_SIZE = 70;

            // Find the correct scale value. It should be the power of 2.
            int scale = 1;
            while (o.outWidth / scale / 2 >= REQUIRED_SIZE && o.outHeight / scale / 2 >= REQUIRED_SIZE)
                scale *= 2;

            // Decode with inSampleSize
            BitmapFactory.Options o2 = new BitmapFactory.Options();
            o2.inSampleSize = scale;
            return BitmapFactory.decodeFile(path, o2);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return null;

    }

    public boolean isCameraPermissionGranted() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                Log.v("TAG", "Permission is granted");
                return true;
            } else {
                Log.v("TAG", "Permission is revoked");
                ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.CAMERA}, 102);
                return false;
            }
        } else {
            Log.v("TAG", "Permission is granted");
            return true;
        }
    }

}