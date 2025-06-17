package com.pingo.partner.fragments;

import static android.app.Activity.RESULT_OK;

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
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.pingo.partner.R;
import com.pingo.partner.adapters.CabListAdapter;
import com.pingo.partner.helper.ApiCall;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.CabListModel;
import com.pingo.partner.model.CabTypeModel;
import com.pingo.partner.model.CompressFileData;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;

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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class Cabs extends Fragment {
    Activity activity;
    View view;

    String rcImagePath, path_back;
    String path_cf;
    String path_cb;
    ImageView ivRcPhoto, cabRcbackImage;
    private RecyclerView recyclerView;
    private MaterialButton floatingActionButton;
    private File rcFile, file_back, file_cf, file_cb;
    private CabListAdapter cabListAdapter;
    private ProgressDialog progressDialog;
    private final List<CabListModel> cabListModelsList = new ArrayList<>();
    private final List<CabTypeModel> cab_type_data_list = new ArrayList<>();
    private final List<String> cab_type_list = new ArrayList<>();
    private String cab_id;
    private int postion;
    private boolean isCamera = false;
    private ShapeableImageView cabfront, cabback;
    private String imgPath = "";

    int RCFRONT_IMAGE_REQUEST_CODE = 101;
    int RCBACK_IMAGE_REQUEST_CODE = 102;
    int CABFRONT_IMAGE_REQUEST_CODE = 103;
    int CABBACK_IMAGE_REQUEST_CODE = 104;


    public Cabs(Activity activity) {
        this.activity = activity;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_cabs, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewCabList);
        floatingActionButton = view.findViewById(R.id.add_cab_btn);
        Toolbar toolbar = view.findViewById(R.id.toolbar);
        progressDialog = new ProgressDialog(getContext());
        progressDialog.setTitle("Getting Data");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        seUpView();

        return view;
    }


    private void seUpView() {
        cabListAdapter = new CabListAdapter(cabListModelsList, getContext(), this);
        LinearLayoutManager manager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(manager);
        recyclerView.setHasFixedSize(true);
        recyclerView.setAdapter(cabListAdapter);
        floatingActionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddCabDialog("", "", "", "",
                        Constant.getString(getContext(), Session.VENDOR_ID),
                        "", "", false, "", null);
            }
        });

        getSpinnerItems();
        getCabList(Constant.getString(getContext(), Session.VENDOR_ID), true);
    }

    public void showAddCabDialog(final String rcimage, final String rcbackimage,
                                 final String cabfrontimage, final String cabbackimage,
                                 final String id, String cabmodel, String rcnumber,
                                 final boolean isUpdate, String cabType, CabListModel cabData) {
        final Dialog dialog = new Dialog(getContext());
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

        AppCompatButton add_btn = dialog.findViewById(R.id.add_cab_dialog_btn);
        ImageView imageView = dialog.findViewById(R.id.cancel_dialog_image);
        Spinner spinner = dialog.findViewById(R.id.spinner_add_cab);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(getContext(), R.layout.spinner_item, cab_type_list);
        spinner.setAdapter(adapter);
        spinner.setSelection(adapter.getPosition(cabType));
        final AppCompatEditText cab_model = dialog.findViewById(R.id.cab_name);
        final AppCompatEditText rc_number = dialog.findViewById(R.id.rc_number);
        ivRcPhoto = dialog.findViewById(R.id.cabRcImage);
        cabRcbackImage = dialog.findViewById(R.id.cabRcbackImage);


        TextView cabRcImageVerificationTag = dialog.findViewById(R.id.cabRcImageVerificationTag);
        TextView cabRcImageVerificationReason = dialog.findViewById(R.id.cabRcImageVerificationReason);

        TextView cabRcbackVerificationTag = dialog.findViewById(R.id.cabRcbackVerificationTag);
        TextView cabRcbackVerificationReason = dialog.findViewById(R.id.cabRcbackVerificationReason);

        TextView cabfrontVerificationTag = dialog.findViewById(R.id.cabfrontVerificationTag);
        TextView cabfrontVerificationReason = dialog.findViewById(R.id.cabfrontVerificationReason);

        TextView cabbackVerificationTag = dialog.findViewById(R.id.cabbackVerificationTag);
        TextView cabbackVerificationReason = dialog.findViewById(R.id.cabbackVerificationReason);

        if (isUpdate && cabData != null){
            setDocumentStatus(cabData.getRc_img_status(), cabRcImageVerificationTag, cabRcImageVerificationReason, cabData.getRc_img_remark());
            setDocumentStatus(cabData.getRc_img_back_status(), cabRcbackVerificationTag, cabRcbackVerificationReason, cabData.getRc_img_back_remark());
            setDocumentStatus(cabData.getCab_img_status(), cabfrontVerificationTag, cabfrontVerificationReason, cabData.getCab_back_img_remark());
            setDocumentStatus(cabData.getCab_back_img_status(), cabbackVerificationTag, cabbackVerificationReason, cabData.getCab_back_img_remark());
        }


        if (!rcimage.trim().isEmpty()) {
            Glide.with(getContext()).load(BaseUrl.BASE_URL + rcimage).fitCenter().into(ivRcPhoto);
        }
        if (!rcbackimage.trim().isEmpty()) {
            Glide.with(getContext()).load(BaseUrl.BASE_URL + rcbackimage).fitCenter().into(cabRcbackImage);
        }
        if (!cabfrontimage.trim().isEmpty()) {
            Glide.with(getContext()).load(BaseUrl.BASE_URL + cabfrontimage).fitCenter().into(cabfront);
        }
        if (!cabbackimage.trim().isEmpty()) {
            Glide.with(getContext()).load(BaseUrl.BASE_URL + cabbackimage).fitCenter().into(cabback);
        }

        cab_model.setText(cabmodel);
        rc_number.setText(rcnumber);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                cab_id = cab_type_data_list.get(position).getId();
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
                    showPictureDialog(RCFRONT_IMAGE_REQUEST_CODE);
            }
        });
        cabRcbackImage.setOnClickListener(v -> {
            if (isStoragePermissionGranted()) {
                if (isCameraPermissionGranted())
                    showPictureDialog(RCBACK_IMAGE_REQUEST_CODE);
            }
        });

        cabfront.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isStoragePermissionGranted()) {
                    if (isCameraPermissionGranted())
                        showPictureDialog(CABFRONT_IMAGE_REQUEST_CODE);
                }

                /*Intent intent = new Intent();
                intent.setType("image/*");
                intent.setAction(Intent.ACTION_GET_CONTENT);
                updatefront.launch(intent);*/
            }
        });
        cabback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isStoragePermissionGranted()) {
                    if (isCameraPermissionGranted())
                        showPictureDialog(CABBACK_IMAGE_REQUEST_CODE);
                }

                /*Intent intent = new Intent();
                intent.setType("image/*");
                intent.setAction(Intent.ACTION_GET_CONTENT);
                updateback.launch(intent);*/
            }
        });

        add_btn.setOnClickListener(v -> {
            if (TextUtils.isEmpty(cab_id)) {
                Constant.showToast(getContext(), "Something went wrong", 0);
                return;
            }
            if (postion == 0) {
                Constant.showToast(getContext(), "Select Cab Type", 0);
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
                if (file_cf == null) {
                    Toast.makeText(getContext(), "Please Select Cab Front Photo", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (file_cb == null) {
                    Toast.makeText(getContext(), "Please Select Cab Back Photo", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            dialog.dismiss();
            dialog.cancel();
            addCab(id, cab_id, cab_model.getText().toString().trim(), rc_number.getText().toString().trim(), isUpdate);
        });

        dialog.show();
    }

    private void setDocumentStatus(String status, TextView documentStatus, TextView tvReason, String reason){
        if (status != null && !status.isEmpty() &&
                !status.equalsIgnoreCase("null")){
            documentStatus.setVisibility(View.VISIBLE);
            if (status.equalsIgnoreCase("1")){
                documentStatus.setText("Approved");
                documentStatus.setTextColor(ContextCompat.getColor(getContext(), R.color.green));
            }else if (status.equalsIgnoreCase("2")){
                documentStatus.setText("Rejected");
                documentStatus.setTextColor(ContextCompat.getColor(getContext(), R.color.red));

                if (reason != null && !reason.isEmpty()){
                    tvReason.setVisibility(View.VISIBLE);
                    tvReason.setText(reason);
                }
            }else {documentStatus.setVisibility(View.GONE);}
        }
    }

    public boolean isStoragePermissionGranted() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (activity.checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED) {
                Log.v("TAG", "Permission is granted");
                return true;
            } else {
                Log.v("TAG", "Permission is revoked");
                ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 102);
                return false;
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (activity.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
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

        if (file_back != null) {
            RequestBody requestFile1 = RequestBody.create(rcFile, MediaType.parse(rcImagePath.substring(rcImagePath.lastIndexOf(".") + 1)));
            multipartBody.addFormDataPart("rc_img", rcImagePath.substring(rcImagePath.lastIndexOf("/") + 1), requestFile1);
        }if (file_back != null) {
            RequestBody requestFile2 = RequestBody.create(file_back, MediaType.parse(path_back.substring(path_back.lastIndexOf(".") + 1)));
            multipartBody.addFormDataPart("rc_img_back", path_back.substring(path_back.lastIndexOf("/") + 1), requestFile2);
        }
        if (file_cf != null) {
            RequestBody requestFile3 = RequestBody.create(file_cf, MediaType.parse(path_cf.substring(path_cf.lastIndexOf(".") + 1)));
            multipartBody.addFormDataPart("cab_image", path_cf.substring(path_cf.lastIndexOf("/") + 1), requestFile3);
        }

        if (file_cb != null) {
            RequestBody requestFile4 = RequestBody.create(file_cb, MediaType.parse(path_cb.substring(path_cb.lastIndexOf(".") + 1)));
            multipartBody.addFormDataPart("cab_back_img", path_cb.substring(path_cb.lastIndexOf("/") + 1), requestFile4);
        }

        if (isUpdate) {
            multipartBody.addFormDataPart("update_cab", "anything")
                    .addFormDataPart("id", vendorId);
        } else {
            multipartBody.addFormDataPart("add_cab", "anything")
                    .addFormDataPart("vendor_id", vendorId);
        }

        multipartBody.addFormDataPart("cab_id", cabId);
        multipartBody.addFormDataPart("cab_model", cabModel);
        multipartBody.addFormDataPart("rc_no", rc_number);
        MultipartBody requestBody = multipartBody.build();
        attemptPost(requestBody);
    }

    private void getSpinnerItems() {
        BaseUrl.showProgressDialog(progressDialog);
        cab_type_data_list.clear();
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
                    cab_type_list.add(getString(R.string.select_cab));
                    cab_type_data_list.add(0, cabTypeModel);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        CabTypeModel cabTypeModel1 = new CabTypeModel();
                        cabTypeModel1.setId(jsonObject.getString("id"));
                        cabTypeModel1.setType(jsonObject.getString("type"));
                        cab_type_list.add(jsonObject.getString("type"));
                        Log.e("TAG", "onResponse: " + jsonObject.getString("id"));
                        Log.e("TAG", "onResponse: " + jsonObject.getString("type"));
                        cab_type_data_list.add(cabTypeModel1);
                    }

                } else {
                    Constant.showToast(getContext(), "Something Went Wrong...", 1);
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
                Constant.showToast(getContext(), getResources().getString(R.string.connection_time_out), 1);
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
                        model.setCab_img_status(jsonObject.getString("cab_img_status"));
                        model.setCab_img_remark(jsonObject.getString("cab_img_remark"));
                        model.setCab_back_img_status(jsonObject.getString("cab_back_img_status"));
                        model.setCab_back_img_remark(jsonObject.getString("cab_back_img_remark"));
                        model.setRc_img_status(jsonObject.getString("rc_img_status"));
                        model.setRc_img_remark(jsonObject.getString("rc_img_remark"));
                        model.setRc_img_back_status(jsonObject.getString("rc_img_back_status"));
                        model.setRc_img_back_remark(jsonObject.getString("rc_img_back_remark"));
                        cabListModelsList.add(model);
                    }
                    cabListAdapter.notifyDataSetChanged();
                } else {
                    if (cabListModelsList.isEmpty()) {
                        view.findViewById(R.id.notfound).setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        view.findViewById(R.id.notfound).setVisibility(View.GONE);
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
                Constant.showToast(getContext(), getResources().getString(R.string.connection_time_out), 1);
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
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RCFRONT_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            handleImagePick(data, isCamera, getImagePath(), getActivity(), ivRcPhoto, new Driver.FileCallback() {
                @Override
                public void onFileReady(File readyFile, String readyPath) {
                    rcFile = readyFile;
                    rcImagePath = readyPath;
                }
            });
        } else if (requestCode == RCBACK_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            handleImagePick(data, isCamera, getImagePath(), getActivity(), cabRcbackImage, new Driver.FileCallback() {
                @Override
                public void onFileReady(File readyFile, String readyPath) {
                    file_back = readyFile;
                    path_back = readyPath;
                }
            });
        } else if (requestCode == CABFRONT_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            handleImagePick(data, isCamera, getImagePath(), getActivity(), cabfront, new Driver.FileCallback() {
                @Override
                public void onFileReady(File readyFile, String readyPath) {
                    file_cf = readyFile;
                    path_cf = readyPath;
                }
            });
        } else if (requestCode == CABBACK_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            handleImagePick(data, isCamera, getImagePath(), getActivity(), cabback, new Driver.FileCallback() {
                @Override
                public void onFileReady(File readyFile, String readyPath) {
                    file_cb = readyFile;
                    path_cb = readyPath;
                }
            });
        }


        /*if (requestCode == RCFRONT_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            if (isCamera) {
                rcImagePath = getImagePath();
                ivRcPhoto.setImageBitmap(decodeFile(rcImagePath));
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    ivRcPhoto.setImageURI(uri);
                    rcImagePath = getAbsolutePath(data.getData());
                }
            }
            Log.e("PATH", "onActivityResult: " + rcImagePath);
            CompressFileData rcFrontCompressedImageData = BaseUrl.compressImage(new File(rcImagePath),1024);

        } else if (requestCode == RCBACK_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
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

            CompressFileData rcBackCompressedImageData = BaseUrl.compressImage(new File(path_back),1024);
            file_back = rcBackCompressedImageData.getFileFormat();

        }
        else if (requestCode == CABFRONT_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            if (isCamera) {
                path_cf = getImagePath();
                cabfront.setImageBitmap(decodeFile(path_cf));
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    cabfront.setImageURI(uri);
                    path_cf = getAbsolutePath(data.getData());
                }
            }
            Log.e("PATH", "onActivityResult: " + path_cf);

            CompressFileData CBFrontCompressedImageData = BaseUrl.compressImage(new File(path_cf), 1024);
            file_cf = CBFrontCompressedImageData.getFileFormat();

        }
        else if (requestCode == CABBACK_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            if (isCamera) {
                path_cb = getImagePath();
                cabback.setImageBitmap(decodeFile(path_cb));
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    cabback.setImageURI(uri);
                    path_cb = getAbsolutePath(data.getData());
                }
            }
            Log.e("PATH", "onActivityResult: " + path_cb);

            CompressFileData CBBackCompressedImageData = BaseUrl.compressImage(new File(path_cb), 1024);
            file_cb = CBBackCompressedImageData.getFileFormat();
        }*/
    }

    private void handleImagePick(Intent data, boolean isCamera, String cameraPath, Activity activity,
                                 ImageView imageView, Driver.FileCallback callback) {
        // Show progress dialog
        progressDialog = new ProgressDialog(activity);
        progressDialog.setMessage("Loading image...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            String path;
            if (isCamera) {
                path = cameraPath;
            } else {
                path = getAbsolutePath(data.getData());
            }

            File imageFile = new File(path);

            if (imageFile.length() > 1024 * 1024) {
                imageFile = BaseUrl.compressImage(imageFile, 1024 * 1024).getFileFormat();
            }

            File finalFile = imageFile;
            String finalPath = path;

            handler.post(() -> {
                // Load image with Glide and handle progress dialog dismissal
                Glide.with(activity)
                        .load(finalFile)
                        .listener(new RequestListener<Drawable>() {
                            @Override
                            public boolean onLoadFailed(@Nullable GlideException e, Object model,
                                                        Target<Drawable> target, boolean isFirstResource) {
                                if (progressDialog.isShowing()) progressDialog.dismiss();
                                Toast.makeText(activity, "Failed to load image", Toast.LENGTH_SHORT).show();
                                return false;
                            }

                            @Override
                            public boolean onResourceReady(Drawable resource, Object model,
                                                           Target<Drawable> target,
                                                           DataSource dataSource, boolean isFirstResource) {
                                if (progressDialog.isShowing()) progressDialog.dismiss();
                                return false;
                            }
                        })
                        .into(imageView);

                if (callback != null) {
                    callback.onFileReady(finalFile, finalPath);
                }
            });
        });
    }


    interface FileCallback {
        void onFileReady(File readyFile, String readyPath);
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
                        Handler handler = new Handler(activity.getMainLooper());
                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                Constant.showToast(getContext(), "Some thing went wrong Try Again...", 0);
                            }
                        });

                    } else {
                        try {
                            final JSONObject jsonObject = new JSONObject(response);
                            boolean status = jsonObject.getBoolean("status");
                            if (status) {
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        BaseUrl.hideProgressDialog(progressDialog);
                                        try {
                                            Constant.showToast(getContext(), jsonObject.getString("message"), 0);
                                            getCabList(Constant.getString(getContext(), Session.VENDOR_ID), false);
                                        } catch (JSONException e) {
                                            activity.runOnUiThread(new Runnable() {
                                                @Override
                                                public void run() {
                                                    BaseUrl.hideProgressDialog(progressDialog);
                                                }
                                            });
                                        }
                                    }
                                });
                            } else {
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        BaseUrl.hideProgressDialog(progressDialog);
                                        try {
                                            Constant.showToast(getContext(), jsonObject.getString("message"), 0);
                                        } catch (JSONException e) {
                                            activity.runOnUiThread(new Runnable() {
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
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    BaseUrl.hideProgressDialog(progressDialog);
                                }
                            });
                        }
                    }
                } catch (IOException e) {
                    activity.runOnUiThread(new Runnable() {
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
        Cursor cursor = activity.managedQuery(uri, projection, null, null, null);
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
        AlertDialog.Builder pictureDialog = new AlertDialog.Builder(getContext());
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
            if (activity.checkSelfPermission(Manifest.permission.CAMERA)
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