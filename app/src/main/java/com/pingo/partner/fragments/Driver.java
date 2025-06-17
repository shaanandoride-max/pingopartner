package com.pingo.partner.fragments;

import static android.app.Activity.RESULT_CANCELED;
import static android.app.Activity.RESULT_OK;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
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
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.pingo.partner.R;
import com.pingo.partner.adapters.DriverAdapter;
import com.pingo.partner.helper.ApiCall;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.CompressFileData;
import com.pingo.partner.model.DriverList;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Text;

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

public class Driver extends Fragment {

    Activity activity;
    View view;
    private RecyclerView recyclerView;
    private ImageView dlPhoto;
    private String panCardPhotoPath, dlPhotoPath, adharfPath, adharbPath, selfiePath;
    private File panCardFile, dlFile, adharf_file, adharb_file, selfie_file;
    private ProgressDialog progressDialog;
    private final List<DriverList> driverLists = new ArrayList<>();
    private DriverAdapter driverAdapter;
    private final int DL_IMAGE_REQUEST_CODE = 101;
    private final int PAN_IMAGE_REQUEST_CODE = 102;
    private final int ADHARF_IMAGE_REQUEST_CODE = 103;
    private final int ADHARB_IMAGE_REQUEST_CODE = 104;
    private final int SELFIE_IMAGE_REQUEST_CODE = 105;
    private boolean isCamera = false;
    private String imgPath = "";
    private ShapeableImageView adharfront, selfie, adharback;

    String TAG = "DriverFragmentPageLogData";

    public Driver(Activity activity) {
        this.activity = activity;
    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_driver, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewCabList);
        driverAdapter = new DriverAdapter(driverLists, getContext(), this);
        LinearLayoutManager manager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(manager);
        recyclerView.setHasFixedSize(true);
        recyclerView.setAdapter(driverAdapter);
        MaterialButton floatingActionButton = view.findViewById(R.id.add_driver_btn);
        Toolbar toolbar = view.findViewById(R.id.toolbar);
        progressDialog = new ProgressDialog(getContext());
        progressDialog.setTitle("Getting Data");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);

        floatingActionButton.setOnClickListener(v -> showAddDriverDialog(
                "",
                "",
                "",
                "",
                Constant.getString(getContext(), Session.VENDOR_ID),
                Constant.getString(getContext(), Session.FULL_NAME),
                "", "", "", "",
                false, null));


        getDriverData(Constant.getString(getContext(), Session.VENDOR_ID), true);


        return view;
    }

    public void showAddDriverDialog(
            final String dlimage,
            final String adharfimage,
            final String adharbimage,
            final String selfieimage,
            final String id,
            final String vendor_name, String driver_name, String number,
            String alternative_number, String driver_dl_number,
            final boolean isUpdate, DriverList driverData) {
        final Dialog dialog = new Dialog(getContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.add_driver);

        Window window = dialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();

        wlp.gravity = Gravity.BOTTOM;
        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setAttributes(wlp);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);


        adharfront = dialog.findViewById(R.id.adharfront);
        adharback = dialog.findViewById(R.id.adharback);
        selfie = dialog.findViewById(R.id.selfie);
        adharfront.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isStoragePermissionGranted()) {
                    if (isCameraPermissionGranted())
                        showPictureDialog(ADHARF_IMAGE_REQUEST_CODE);
                }
            }
        });


        adharback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isStoragePermissionGranted()) {
                    if (isCameraPermissionGranted())
                        showPictureDialog(ADHARB_IMAGE_REQUEST_CODE);
                }
            }
        });
        selfie.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isStoragePermissionGranted()) {
                    if (isCameraPermissionGranted())
                        showPictureDialog(SELFIE_IMAGE_REQUEST_CODE);
                }
            }
        });
        AppCompatButton add_btn = dialog.findViewById(R.id.add_driver_dialog_btn);
        ImageView imageView = dialog.findViewById(R.id.cancel_dialog_image);
        final AppCompatEditText driverName = dialog.findViewById(R.id.driver_name_dialog);
        final AppCompatEditText driver_number_dialog = dialog.findViewById(R.id.driver_number_dialog);
        final AppCompatEditText driver_alternative_number_dialog = dialog.findViewById(R.id.driver_alternative_number_dialog);
        final AppCompatEditText driver_dl_number_dialog = dialog.findViewById(R.id.driver_dl_number_dialog);
        dlPhoto = dialog.findViewById(R.id.ivDlPhoto);
        driver_number_dialog.setText(number);
        driverName.setText(driver_name);
        driver_alternative_number_dialog.setText(alternative_number);
        driver_dl_number_dialog.setText(driver_dl_number);

        TextView ivDlVerificationTag = dialog.findViewById(R.id.ivDlVerificationTag);
        TextView ivDlVerificationReason = dialog.findViewById(R.id.ivDlVerificationReason);

        TextView selfieVerificationTag = dialog.findViewById(R.id.selfieVerificationTag);
        TextView selfieVerificationReason = dialog.findViewById(R.id.selfieVerificationReason);

        TextView adharfrontVerificationTag = dialog.findViewById(R.id.adharfrontVerificationTag);
        TextView adharfrontVerificationReason = dialog.findViewById(R.id.adharfrontVerificationReason);

        TextView adharbackVerificationTag = dialog.findViewById(R.id.adharbackVerificationTag);
        TextView adharbackVerificationReason = dialog.findViewById(R.id.adharbackVerificationReason);

        if (isUpdate && driverData != null){
            setDocumentStatus(driverData.getDl_img_status(), ivDlVerificationTag, ivDlVerificationReason, driverData.getDl_img_remark());
            setDocumentStatus(driverData.getPicture_status(), selfieVerificationTag, selfieVerificationReason, driverData.getPicture_remark());
            setDocumentStatus(driverData.getAadhar_front_status(), adharfrontVerificationTag, adharfrontVerificationReason, driverData.getAadhar_front_remark());
            setDocumentStatus(driverData.getAadhar_back_status(), adharbackVerificationTag, adharbackVerificationReason, driverData.getAadhar_back_remark());
        }


        if (!dlimage.trim().isEmpty()) {
            Glide.with(getContext()).load(BaseUrl.BASE_URL + dlimage)
                    .skipMemoryCache(false)
                    .placeholder(getResources().getDrawable(R.drawable.dl))
                    .into(dlPhoto);
        }
        if (!adharfimage.trim().isEmpty()) {
            Glide.with(getContext()).load(BaseUrl.BASE_URL + adharfimage)
                    .skipMemoryCache(false)
                    .placeholder(getResources().getDrawable(R.drawable.front))
                    .into(adharfront);
        }
        if (!adharbimage.trim().isEmpty()) {
            Glide.with(getContext()).load(BaseUrl.BASE_URL + adharbimage)
                    .skipMemoryCache(false)
                    .placeholder(getResources().getDrawable(R.drawable.back))
                    .into(adharback);
        }
        if (!selfieimage.trim().isEmpty()) {
            Glide.with(getContext()).load(BaseUrl.BASE_URL + selfieimage)
                    .skipMemoryCache(false)
                    .placeholder(getResources().getDrawable(R.drawable.dp))
                    .into(selfie);
        }

        dlPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isStoragePermissionGranted()) {
                    if (isCameraPermissionGranted())
                        showPictureDialog(DL_IMAGE_REQUEST_CODE);
                }
                /*
                Intent intent = new Intent();
                intent.setType("image/*");
                intent.setAction(Intent.ACTION_GET_CONTENT);
                startActivityForResult(Intent.createChooser(intent, "Select RC Photo"), DL_IMAGE_REQUEST_CODE);*/
            }
        });


        add_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TextUtils.isEmpty(driver_number_dialog.getText().toString().trim())) {
                    driver_number_dialog.setError("Enter Mobile number");
                    driver_number_dialog.requestFocus();
                    return;
                }
                if (driver_number_dialog.getText().toString().trim().length() != 10) {
                    driver_number_dialog.setError("Enter Correct number");
                    driver_number_dialog.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(driverName.getText().toString().trim())) {
                    driverName.setError("Enter Name");
                    driverName.requestFocus();
                    return;
                }
                if (!TextUtils.isEmpty(driver_alternative_number_dialog.getText().toString().trim())) {
                    if (driver_alternative_number_dialog.getText().toString().trim().length() != 10) {
                        driver_alternative_number_dialog.setError("Enter Mobile number");
                        driver_alternative_number_dialog.requestFocus();
                        return;
                    }
                }

                if (TextUtils.isEmpty(driver_dl_number_dialog.getText().toString().trim())) {
                    driver_dl_number_dialog.setError("Enter Rc number");
                    driver_dl_number_dialog.requestFocus();
                    return;
                }

                dialog.dismiss();
                dialog.cancel();
                addDriver(id, vendor_name, driver_number_dialog.getText().toString().trim(),
                        driverName.getText().toString().trim(),
                        driver_dl_number_dialog.getText().toString().trim(), isUpdate);

            }
        });

        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                dialog.cancel();
            }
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

    private void showPictureDialog(final int reqcode) {
        AlertDialog.Builder pictureDialog = new AlertDialog.Builder(getContext());
        pictureDialog.setTitle("Select Action");
        String[] pictureDialogItems = {
                "Select photo from gallery",
                "select photo from camera"};
        pictureDialog.setItems(pictureDialogItems,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which) {
                            case 0:
                                chooseImageFromGallary(reqcode);
                                break;
                            case 1:
                                takeImageFromCamera(reqcode);
                                break;
                        }
                    }
                });
        pictureDialog.show();
    }

    public void chooseImageFromGallary(int rescode) {
        isCamera = false;
        Intent galleryIntent = new Intent(Intent.ACTION_PICK);
        galleryIntent.setType("image/*");
        startActivityForResult(galleryIntent, rescode);

    }

    private void takeImageFromCamera(int reqcode) {
        isCamera = true;
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, setImageUri());
        startActivityForResult(intent, reqcode);
    }

    public void addDriver(String vendorId, String vendor_name, final String number, final String name,
                          String dlNumber, final boolean isUpdate) {
        if (isUpdate) {
            progressDialog.setTitle("Updating Driver");
        } else {
            progressDialog.setTitle("Adding Driver");
        }
        BaseUrl.showProgressDialog(progressDialog);
        MultipartBody.Builder multipartBody = new MultipartBody.Builder().setType(MultipartBody.FORM);
        if (dlFile != null) {
            RequestBody requestDlFile = RequestBody.create(dlFile, MediaType.parse(dlPhotoPath.substring(dlPhotoPath.lastIndexOf(".") + 1)));
            multipartBody.addFormDataPart("dl_img", dlPhotoPath.substring(dlPhotoPath.lastIndexOf("/") + 1), requestDlFile);
        }
        if (panCardFile != null) {
            RequestBody requestPanFile = RequestBody.create(panCardFile, MediaType.parse(panCardPhotoPath.substring(panCardPhotoPath.lastIndexOf(".") + 1)));
            multipartBody.addFormDataPart("pan_img", panCardPhotoPath.substring(panCardPhotoPath.lastIndexOf("/") + 1), requestPanFile);
        }
        if (adharf_file != null) {
            RequestBody requestPanFile = RequestBody.create(adharf_file, MediaType.parse(adharfPath.substring(adharfPath.lastIndexOf(".") + 1)));
            multipartBody.addFormDataPart("aadhar_front", adharfPath.substring(adharfPath.lastIndexOf("/") + 1), requestPanFile);

        }
        if (adharb_file != null) {
            RequestBody requestPanFile = RequestBody.create(adharb_file, MediaType.parse(adharbPath.substring(adharbPath.lastIndexOf(".") + 1)));
            multipartBody.addFormDataPart("aadhar_back", adharbPath.substring(adharbPath.lastIndexOf("/") + 1), requestPanFile);

        }
        if (selfie_file != null) {
            RequestBody requestPanFile = RequestBody.create(selfie_file, MediaType.parse(selfiePath.substring(selfiePath.lastIndexOf(".") + 1)));
            multipartBody.addFormDataPart("driver_img", selfiePath.substring(selfiePath.lastIndexOf("/") + 1), requestPanFile);

        }


        if (isUpdate) {
            multipartBody.addFormDataPart("update_driver", "anything");
            multipartBody.addFormDataPart("id", vendorId);

        } else {
            multipartBody.addFormDataPart("add_driver", "anything");
            multipartBody.addFormDataPart("vendor_id", vendorId);
        }
        multipartBody.addFormDataPart("vendor_name", vendor_name);
        multipartBody.addFormDataPart("driver_name", name);
        multipartBody.addFormDataPart("contact", number);
        multipartBody.addFormDataPart("dl_no", dlNumber);
//        multipartBody.addFormDataPart("alternate_contact", alternateNumber);

        Log.d(TAG, "\n addDriver: vendorId : " + vendorId +
                "\n addDriver: vendor_name : " + vendor_name +
                "\n addDriver: driver_name : " + name +
                "\n addDriver: number : " + number +
                "\n addDriver: dlNumber : " + dlNumber +
                "\n addDriver: dl_img : " + dlPhotoPath +
                "\n addDriver: aadhar_front : " + adharfPath +
                "\n addDriver: aadhar_back : " + adharbPath +
                "\n addDriver: driver_img : " + selfiePath +
                "\n addDriver: pan_img : " + panCardPhotoPath

        );
        MultipartBody requestBody = multipartBody.build();
        attemptPost(requestBody);

        /*String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        if (isUpdate) {
            params.put("update_driver", "anything");
            params.put("id", vendorId);
        } else {
            params.put("add_driver", "anything");
            params.put("vendor_id", vendorId);
        }
        params.put("driver_name", name);
        params.put("contact", number);
        params.put("dl_no", dlNumber);

        params.put("alternate_contact", alternateNumber);
        //progressDialog.show();
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.DRIVER_LIST_API, params, new Response.Listener<JSONObject>() {

            @Override
            public void onResponse(JSONObject response) {
                Log.d("TAG", response.toString());

                try {
                    BaseUrl.hideProgressDialog(progressDialog);
                    boolean status = response.getBoolean("status");
                    if (status) {
                        if (isUpdate) {
                            Constant.showToast(activity, "Driver Updated Successfully", 1);
                        } else {
                            Constant.showToast(activity, "Driver Added Successfully", 1);
                        }

                        getDriverData(Constant.getString(activity, Session.VENDOR_ID), false);
                    } else {
                        if (isUpdate) {
                            Constant.showToast(activity, "Driver not updated try again...", 1);
                        } else {
                            Constant.showToast(activity, "You Already added " + name + " with this " + number + " mobile number", 1);
                        }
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
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);*/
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

    private void getDriverData(String vendorID, boolean isShowing) {
        progressDialog.setTitle("Getting Data");
        if (isShowing) {
            BaseUrl.showProgressDialog(progressDialog);
        }
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_vendor_driver", "anything");
        params.put("vendor_id", vendorID);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.DRIVER_LIST_API, params, response -> {
            Log.d("TAG", response.toString());

            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    driverLists.clear();
                    driverAdapter.notifyDataSetChanged();
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        Log.e("TAGGAT", "onSuccess: " + jsonObject);
                        DriverList model = new DriverList();
                        model.setId(jsonObject.getString("id"));
                        model.setContact(jsonObject.getString("contact"));
                        model.setAlternate_contact(jsonObject.getString("alternate_contact"));
                        model.setD_l_no(jsonObject.getString("d_l_no"));
                        model.setDriver_name(jsonObject.getString("driver_name"));
                        model.setStatus(jsonObject.getString("driver_status"));
                        model.setVendor_id(jsonObject.getString("vendor_id"));
                        model.setDlimage(jsonObject.getString("dl_img"));
                        model.setAdharf(jsonObject.getString("aadhar_front"));
                        model.setAdharb(jsonObject.getString("aadhar_back"));
                        model.setSelfie(jsonObject.getString("picture"));
                        model.setAadhar_front_status(jsonObject.getString("aadhar_front_status"));
                        model.setAadhar_front_remark(jsonObject.getString("aadhar_front_remark"));
                        model.setAadhar_back_status(jsonObject.getString("aadhar_back_status"));
                        model.setAadhar_back_remark(jsonObject.getString("aadhar_back_remark"));
                        model.setDl_img_status(jsonObject.getString("dl_img_status"));
                        model.setDl_img_remark(jsonObject.getString("dl_img_remark"));
                        model.setPicture_status(jsonObject.getString("picture_status"));
                        model.setPicture_remark(jsonObject.getString("picture_remark"));
                        driverLists.add(model);
                    }
                    driverAdapter.notifyDataSetChanged();
                } else {
                    if (driverLists.isEmpty()) {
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
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                VolleyLog.d("TAG", "Error: " + error.getMessage());
                BaseUrl.hideProgressDialog(progressDialog);
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(getContext(), getResources().getString(R.string.connection_time_out), 1);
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

    public String getImagePath() {
        return imgPath;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_CANCELED) {
            return;
        }

        if (requestCode == DL_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            handleImagePick(data, isCamera, getImagePath(), getActivity(), dlPhoto, new FileCallback() {
                @Override
                public void onFileReady(File readyFile, String readyPath) {
                    dlFile = readyFile;
                    dlPhotoPath = readyPath;
                }
            });
        } else if (requestCode == ADHARF_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            handleImagePick(data, isCamera, getImagePath(), getActivity(), adharfront, new FileCallback() {
                @Override
                public void onFileReady(File readyFile, String readyPath) {
                    adharf_file = readyFile;
                    adharfPath = readyPath;
                }
            });

        } else if (requestCode == ADHARB_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            handleImagePick(data, isCamera, getImagePath(), getActivity(), adharback, new FileCallback() {
                @Override
                public void onFileReady(File readyFile, String readyPath) {
                    adharb_file = readyFile;
                    adharbPath = readyPath;
                }
            });
        } else if (requestCode == SELFIE_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            handleImagePick(data, isCamera, getImagePath(), getActivity(), selfie, new FileCallback() {
                @Override
                public void onFileReady(File readyFile, String readyPath) {
                    selfie_file = readyFile;
                    selfiePath = readyPath;
                }
            });
        }

        /*if (requestCode == DL_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            if (isCamera) {
                dlPhotoPath = getImagePath();
                dlPhoto.setImageBitmap(decodeFile(dlPhotoPath));
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    dlPhoto.setImageURI(uri);
                    dlPhotoPath = getAbsolutePath(data.getData());
                }
            }
            Log.e("PATH", "onActivityResult: " + dlPhotoPath);
            CompressFileData dlFrontCompressedImageData = BaseUrl.compressImage(new File(dlPhotoPath),1024);
            dlFile = dlFrontCompressedImageData.getFileFormat();


        }*/ /*else if (requestCode == PAN_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            if (isCamera) {
                panCardPhotoPath = getImagePath();
                panCardPhoto.setImageBitmap(decodeFile(panCardPhotoPath));
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    panCardPhoto.setImageURI(uri);
                    panCardPhotoPath = getAbsolutePath(data.getData());
                }
            }
            Log.e("PATH", "onActivityResult: " + panCardPhotoPath);
            CompressFileData panCompressedImageData = BaseUrl.compressImage(new File(panCardPhotoPath),1024);
            panCardFile = panCompressedImageData.getFileFormat();
        } */

        /*else if (requestCode == ADHARF_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            if (isCamera) {
                adharfPath = getImagePath();
                adharfront.setImageBitmap(decodeFile(adharfPath));
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    adharfront.setImageURI(uri);
                    adharfPath = getAbsolutePath(data.getData());
                }
            }
            Log.e("PATH", "onActivityResult: " + adharfPath);
            CompressFileData adharFrontCompressedImageData = BaseUrl.compressImage(new File(adharfPath),1024);
            adharf_file = adharFrontCompressedImageData.getFileFormat();

        }*/ /*else if (requestCode == ADHARB_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            if (isCamera) {
                adharbPath = getImagePath();
                adharback.setImageBitmap(decodeFile(adharbPath));
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    adharback.setImageURI(uri);
                    adharbPath = getAbsolutePath(data.getData());
                }
            }
            Log.e("PATH", "onActivityResult: " + adharbPath);
            CompressFileData adharBackCompressedImageData = BaseUrl.compressImage(new File(adharbPath),1024);
            adharb_file = adharBackCompressedImageData.getFileFormat();
        }*/
        /*else if (requestCode == SELFIE_IMAGE_REQUEST_CODE && resultCode == RESULT_OK) {
            if (isCamera) {
                selfiePath = getImagePath();
                selfie.setImageBitmap(decodeFile(selfiePath));
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    selfie.setImageURI(uri);
                    selfiePath = getAbsolutePath(data.getData());
                }
            }
            Log.e("PATH", "onActivityResult: " + selfiePath);
            selfie_file = new File(selfiePath);
            CompressFileData selfieCompressedImageData = BaseUrl.compressImage(new File(selfiePath), 1024);
            selfie_file = selfieCompressedImageData.getFileFormat();
        }*/

    }

    private void handleImagePick(Intent data, boolean isCamera, String cameraPath, Activity activity,
                                 ImageView imageView, FileCallback callback) {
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

    public Uri setImageUri() {
        // Store image in dcim
        File file = new File(Environment.getExternalStorageDirectory() + "/DCIM/", "image" + new Date().getTime() + ".png");
        Uri imgUri = Uri.fromFile(file);
        this.imgPath = file.getAbsolutePath();
        return imgUri;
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

    @SuppressLint("StaticFieldLeak")
    private void attemptPost(final RequestBody requestBody) {
        new AsyncTask<Void, Void, Void>() {
            @Override
            protected Void doInBackground(Void... voids) {
                try {
                    final String response = ApiCall.POST(BaseUrl.DRIVER_LIST_API, requestBody);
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
                                            getDriverData(Constant.getString(getContext(), Session.VENDOR_ID), false);
                                        } catch (JSONException e) {
                                            e.printStackTrace();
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
                                            e.printStackTrace();
                                        }
                                    }
                                });
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    BaseUrl.hideProgressDialog(progressDialog);
                                }
                            });
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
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

}