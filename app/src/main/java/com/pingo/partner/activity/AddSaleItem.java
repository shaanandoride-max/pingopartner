package com.pingo.partner.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.github.dhaval2404.imagepicker.ImagePicker;
import com.pingo.partner.R;
import com.pingo.partner.adapters.ForSaleImageAdapter;
import com.pingo.partner.databinding.ActivityAddSaleItemBinding;
import com.pingo.partner.fragments.Driver;
import com.pingo.partner.helper.ApiCall;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.CompressFileData;
import com.pingo.partner.model.SaleItemModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.UserStatusChecker;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class AddSaleItem extends AppCompatActivity implements ForSaleImageAdapter.RemoveImageListener{

    String TAG = "AddSaleItemData";

    ActivityAddSaleItemBinding binding;
    private boolean isCamera = false;
    int STORAGE_PERMISSION_REQUEST_CODE = 99;
    int CAMARA_PERMISSION_REQUEST_CODE = 100;
    int IMAGE1_REQUEST_CODE = 1, IMAGE2_REQUEST_CODE = 2, IMAGE3_REQUEST_CODE = 3, IMAGE4_REQUEST_CODE = 4;
    private String imgPath = "";
    String image1Path = "", image2Path = "", image3Path = "", image4Path = "";
    private ProgressDialog progressDialog;

    CompressFileData carImage1CompressedImageData;
    CompressFileData carImage2CompressedImageData;
    CompressFileData carImage3CompressedImageData;
    CompressFileData carImage4CompressedImageData;
    String vendorId;
    boolean isUpdate = false;
    SaleItemModel saleItem;
    File image1File, image2File, image3File, image4File;

    ArrayList<File> imageFileList;

    ForSaleImageAdapter forSaleImageAdapter;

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
        binding = ActivityAddSaleItemBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        imageFileList = new ArrayList<>();

        vendorId = Constant.getString(AddSaleItem.this, Session.VENDOR_ID);

        forSaleImageAdapter = new ForSaleImageAdapter(AddSaleItem.this, imageFileList, this);
        binding.selectedImagesRecyclerView.setAdapter(forSaleImageAdapter);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        binding.selectedImagesRecyclerView.setLayoutManager(layoutManager);

        try {
            isUpdate = getIntent().getBooleanExtra("isUpdate", false);
            if (isUpdate){
                saleItem = (SaleItemModel) getIntent().getSerializableExtra("forSaleItem");
                if (saleItem != null) {
                    binding.productName.setText(saleItem.getProduct_name());
                    binding.description.setText(saleItem.getDescription());
                    binding.price.setText(saleItem.getPrice());

                    imageFileList.clear(); // Clear old images

                    for (String url : saleItem.getImageFilesUrl()) {
                        downloadImageInBackground(url, imageFile -> {
                            if (imageFile != null) {
                                imageFileList.add(imageFile);
                                forSaleImageAdapter.notifyDataSetChanged(); // Update RecyclerView
                            } else {
                                Log.e(TAG, "Failed to download image: " + url);
                            }
                        });
                    }

                    /*Picasso.get().load(BaseUrl.BASE_URL + saleItem.getImg1()).placeholder(R.drawable.app_logo).into(binding.image1);
                    Picasso.get().load(BaseUrl.BASE_URL + saleItem.getImg2()).placeholder(R.drawable.app_logo).into(binding.image2);
                    Picasso.get().load(BaseUrl.BASE_URL + saleItem.getImg3()).placeholder(R.drawable.app_logo).into(binding.image3);
                    Picasso.get().load(BaseUrl.BASE_URL + saleItem.getImg4()).placeholder(R.drawable.app_logo).into(binding.image4);*/


                    vendorId = saleItem.getId();
                    forSaleImageAdapter.notifyDataSetChanged();
                }
                else {
                    Toast.makeText(this, "There is a problem while updating, Please try Again", Toast.LENGTH_SHORT).show();
                    vendorId = Constant.getString(AddSaleItem.this, Session.VENDOR_ID);
                    isUpdate = false;
                }
            }
        } catch (Exception e) {
            vendorId = Constant.getString(AddSaleItem.this, Session.VENDOR_ID);
            isUpdate = false;
        }


        Toolbar toolbar = findViewById(R.id.toolbar);

        try {
            setSupportActionBar(toolbar);
            Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add Product");
            toolbar.setNavigationOnClickListener(v -> back());
        } catch (Exception e) {
            e.printStackTrace();
        }

        progressDialog = new ProgressDialog(AddSaleItem.this);
        progressDialog.setTitle("Getting Data");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);


        binding.addImage.setOnClickListener(view -> {
            Log.d(TAG, "ImageClicked");
            if (isStoragePermissionGranted()) {
                Log.d(TAG, "storage permission granted");
                if (isCameraPermissionGranted()) {
//                    chooseVideoFromGallary(IMAGE1_REQUEST_CODE);
                        showPictureDialog(IMAGE1_REQUEST_CODE);
                    Log.d(TAG, "camera permission granted");
                } else requestCameraPermission();
            } else {
                requestStoragePermission();
            }
        });

        /*setImageButton(binding.image1, IMAGE1_REQUEST_CODE);
        setImageButton(binding.image2, IMAGE2_REQUEST_CODE);
        setImageButton(binding.image3, IMAGE3_REQUEST_CODE);
        setImageButton(binding.image4, IMAGE4_REQUEST_CODE);*/

        binding.submit.setOnClickListener(view -> {
            if (binding.productName.getText().toString().trim().isEmpty()) {
                binding.productName.setError("Filed cant be empty");
                return;
            }
            if (binding.description.getText().toString().trim().isEmpty()) {
                binding.description.setError("Filed cant be empty");
                return;
            }
            if (binding.price.getText().toString().trim().isEmpty()) {
                binding.price.setError("Filed cant be empty");
                return;
            }
            if (imageFileList.size() < 2) {
                Toast.makeText(this, "Please add at least 2 image", Toast.LENGTH_SHORT).show();
                return;
            }

            addItemForSale(vendorId, binding.productName.getText().toString().trim(),
                    binding.description.getText().toString().trim(), binding.price.getText().toString().trim(), isUpdate);
        });
    }

    private void downloadImageInBackground(String imageUrl, Consumer<File> callback) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                URL url = new URL(imageUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setDoInput(true);
                connection.connect();

                InputStream input = connection.getInputStream();
                Bitmap bitmap = BitmapFactory.decodeStream(input);

                // Save bitmap to file
                File storageDir = new File(getCacheDir(), "images");
                if (!storageDir.exists()) {
                    storageDir.mkdirs();
                }

                File imageFile = new File(storageDir, "image_" + System.currentTimeMillis() + ".jpg");
                FileOutputStream fos = new FileOutputStream(imageFile);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
                fos.flush();
                fos.close();

                new Handler(Looper.getMainLooper()).post(() -> {
                    callback.accept(imageFile);
                });

            } catch (Exception e) {
                e.printStackTrace();
                new Handler(Looper.getMainLooper()).post(() -> {
                    callback.accept(null); // Handle failure case
                });
            }
        });
    }


    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        back();
    }

    private void back() {
        Intent ForSalePageIntent = new Intent(AddSaleItem.this, ForSalePage.class);
        finish();
        startActivity(ForSalePageIntent);
    }

    public void setImageButton(ImageView imageView, int imageCode) {
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d(TAG, "ImageClicked");
                if (isStoragePermissionGranted()) {
                    Log.d(TAG, "storage permission granted");
                    if (isCameraPermissionGranted()) {
                        chooseVideoFromGallary(imageCode);
//                        showPictureDialog(imageCode);
                        Log.d(TAG, "camera permission granted");
                    } else requestCameraPermission();
                } else {
                    requestStoragePermission();
                }
            }
        });
    }

    // Method to request storage permission
    private void requestStoragePermission() {
        Log.d(TAG, "requestStoragePermission Run");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Check if permissions are already granted
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_VIDEO)
                            != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO)
                            != PackageManager.PERMISSION_GRANTED) {

                // Request permissions
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission.READ_MEDIA_IMAGES,
                                Manifest.permission.READ_MEDIA_VIDEO,
                                Manifest.permission.READ_MEDIA_AUDIO
                        },
                        STORAGE_PERMISSION_REQUEST_CODE
                );
            } else {
                Log.d(TAG, "Permissions already granted for Android 14+");
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Check if READ_EXTERNAL_STORAGE is granted for older versions
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {

                // Request permission
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        STORAGE_PERMISSION_REQUEST_CODE
                );
            } else {
                Log.d(TAG, "Permissions already granted for Android M+");
            }
        } else {
            Log.d(TAG, "No permissions required for Android versions below M");
        }
    }


    /*// Method to request storage permission
    private void requestStoragePermission() {
        Log.d(TAG, "requestStoragePermission Run");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Check if permissions are already granted
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_VIDEO)
                            != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO)
                            != PackageManager.PERMISSION_GRANTED) {

                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_MEDIA_IMAGES) ||
                        ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_MEDIA_VIDEO) ||
                        ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_MEDIA_AUDIO)) {

                    // Show rationale before requesting permission
                    new AlertDialog.Builder(this)
                            .setTitle("Permission Needed")
                            .setMessage("This app needs access to your media files to function properly.")
                            .setPositiveButton("OK", (dialog, which) -> {
                                // Request the permissions again
                                ActivityCompat.requestPermissions(
                                        this,
                                        new String[]{
                                                Manifest.permission.READ_MEDIA_IMAGES,
                                                Manifest.permission.READ_MEDIA_VIDEO,
                                                Manifest.permission.READ_MEDIA_AUDIO
                                        },
                                        STORAGE_PERMISSION_REQUEST_CODE
                                );
                            })
                            .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                            .create()
                            .show();
                } else {
                    // Permission permanently denied, redirect to app settings
                    Log.d(TAG, "Permissions permanently denied. Showing settings dialog.");
                    showSettingsDialog();
                }
            } else {
                // Request permissions directly
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission.READ_MEDIA_IMAGES,
                                Manifest.permission.READ_MEDIA_VIDEO,
                                Manifest.permission.READ_MEDIA_AUDIO
                        },
                        STORAGE_PERMISSION_REQUEST_CODE
                );
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Check for older Android versions
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {

                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_EXTERNAL_STORAGE)) {
                    new AlertDialog.Builder(this)
                            .setTitle("Permission Needed")
                            .setMessage("This app needs storage permission to select images.")
                            .setPositiveButton("OK", (dialog, which) ->
                                    ActivityCompat.requestPermissions(
                                            this,
                                            new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                                            STORAGE_PERMISSION_REQUEST_CODE
                                    )
                            )
                            .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                            .create()
                            .show();
                } else {
                    // Permission permanently denied, redirect to settings
                    Log.d(TAG, "Permissions permanently denied for older versions. Showing settings dialog.");
                    showSettingsDialog();
                }
            } else {
                Log.d(TAG, "Permissions already granted for Android M+");
            }
        } else {
            Log.d(TAG, "No permissions required for Android versions below M");
        }
    }

    // Show settings dialog when permissions are permanently denied
    private void showSettingsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Permission Denied")
                .setMessage("You have permanently denied this permission. Please enable it in App Settings.")
                .setPositiveButton("Go to Settings", (dialog, which) -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .create()
                .show();
    }*/


    // Method to explicitly request camera permission
    private void requestCameraPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMARA_PERMISSION_REQUEST_CODE
            );
        }
    }

    private void showPictureDialog(int reqcode) {
        AlertDialog.Builder pictureDialog = new AlertDialog.Builder(AddSaleItem.this);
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

    public void chooseVideoFromGallary(int reqcode) {
        isCamera = false;
        /*Intent galleryIntent = new Intent(Intent.ACTION_PICK);
        galleryIntent.setType("image/*");
        startActivityForResult(galleryIntent, reqcode);*/

        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.setType("image/*");
        startActivityForResult(intent, reqcode);
    }

    private void takeVideoFromCamera(int reqcode) {
        isCamera = true;
        /*Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, setImageUri());
        startActivityForResult(intent, reqcode);*/

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, reqcode);
    }

    public Uri setImageUri() {
        // Store image in dcim
        File file = new File(Environment.getExternalStorageDirectory() + "/DCIM/", "image" + new Date().getTime() + ".png");
        Uri imgUri = Uri.fromFile(file);
        this.imgPath = file.getAbsolutePath();
        Log.e("IMAGEPATH", "setImageUri: " + imgPath);
        return imgUri;
    }

    public boolean isCameraPermissionGranted() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                Log.v("TAG", "Permission is granted");
                return true;
            } else {
                Log.v("TAG", "Permission is revoked");
                ActivityCompat.requestPermissions(AddSaleItem.this, new String[]{Manifest.permission.CAMERA}, 102);
                return false;
            }
        } else {
            Log.v("TAG", "Permission is granted");
            return true;
        }
    }

    public boolean isStoragePermissionGranted() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED) {
                Log.v("TAG", "Permission is granted");
                return true;
            } else {
                Log.v("TAG", "Permission is revoked");
                ActivityCompat.requestPermissions(AddSaleItem.this, new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 102);
                return false;
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                Log.v("TAG", "Permission is granted");
                return true;
            } else {
                Log.v("TAG", "Permission is revoked");
                ActivityCompat.requestPermissions(AddSaleItem.this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 102);
                return false;
            }
        } else {
            Log.v("TAG", "Permission is granted");
            return true;
        }
    }

    public String getImagePath() {
        return  imgPath;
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
        Cursor cursor = managedQuery(uri, projection, null, null, null);
        if (cursor != null) {
            int column_index = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATA);
            cursor.moveToFirst();
            return cursor.getString(column_index);
        } else
            return null;
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == IMAGE1_REQUEST_CODE && resultCode == RESULT_OK) {
            BaseUrl.handleImagePick(data, isCamera, getImagePath(), AddSaleItem.this, null, null, new BaseUrl.FileCallback() {
                @Override
                public void onFileReady(File readyFile, String readyPath) {
//                    rcFile = readyFile;
//                    rcImagePath = readyPath;
                    imageFileList.add(readyFile);
                }
            });

            Log.d(TAG, "imageFileList Size:- "+imageFileList.size());
            forSaleImageAdapter.notifyDataSetChanged();

            /*if (isCamera) {
                *//*image1Path = getImagePath();
                binding.image1.setImageBitmap(decodeFile(image1Path));*//*
                // Handle single image from Camera

                Bitmap photo = (Bitmap) data.getExtras().get("data");
                Uri tempUri = getImageUri(this, photo);
                File imageFile = new File(getRealPathFromURI(tempUri));
                imageFileList.add(imageFile);
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {

                if (Objects.requireNonNull(data).getClipData() != null) {
                    // Multiple images selected
                    int count = data.getClipData().getItemCount();
                    for (int i = 0; i < count; i++) {
                        Uri imageUri = data.getClipData().getItemAt(i).getUri();
                        File imageFile = new File(getRealPathFromURI(imageUri));
                        imageFileList.add(imageFile);
                    }
                } else if (data.getData() != null) {
                    // Single image selected
                    Uri imageUri = data.getData();
                    File imageFile = new File(getRealPathFromURI(imageUri));
                    imageFileList.add(imageFile);
                }
                Log.d(TAG, "imageFileList Size:- "+imageFileList.size());

                *//*if (data != null) {
                    Uri uri = data.getData();
                    binding.image1.setImageURI(uri);
                    image1Path = getAbsolutePath(data.getData());
                }*//*
            }*/


            /*image1File = new File(image1Path);
            Log.d(TAG, "image1Path: " + image1Path);
            carImage1CompressedImageData = BaseUrl.compressImage(new File(image1Path), 1024);*/
//            Log.d(TAG, "File  carImage1CompressedImageData :- "+ String.valueOf(carImage1CompressedImageData.getFileFormat())+ " Path:- "+ String.valueOf(carImage1CompressedImageData.getFileFormat().getAbsolutePath()));
        } /*else if (requestCode == IMAGE2_REQUEST_CODE && resultCode == RESULT_OK) {
            if (isCamera) {
                image2Path = getImagePath();
                binding.image2.setImageBitmap(decodeFile(image2Path));
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    binding.image2.setImageURI(uri);
                    image2Path = getAbsolutePath(data.getData());
                }
            }
            image2File = new File(image2Path);
            Log.e(TAG, "image2Path: " + image2Path);
            carImage2CompressedImageData = BaseUrl.compressImage(new File(image2Path), 1024);
        } else if (requestCode == IMAGE3_REQUEST_CODE && resultCode == RESULT_OK) {
            if (isCamera) {
                image3Path = getImagePath();
                binding.image3.setImageBitmap(decodeFile(image3Path));
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    binding.image3.setImageURI(uri);
                    image3Path = getAbsolutePath(data.getData());
                }
            }
            Log.e(TAG, "image3Path: " + image3Path);
            image3File = new File(image3Path);
            carImage3CompressedImageData = BaseUrl.compressImage(new File(image3Path), 1024);
        } else if (requestCode == IMAGE4_REQUEST_CODE && resultCode == RESULT_OK) {
            if (isCamera) {
                image4Path = getImagePath();
                binding.image4.setImageBitmap(decodeFile(image4Path));
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    binding.image4.setImageURI(uri);
                    image4Path = getAbsolutePath(data.getData());
                }
            }
            Log.e(TAG, "image4Path: " + image4Path);
            image4File = new File(image4Path);
            carImage4CompressedImageData = BaseUrl.compressImage(new File(image4Path), 1024);
        }*/
    }

    private Uri getImageUri(Context context, Bitmap bitmap) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        String path = MediaStore.Images.Media.insertImage(context.getContentResolver(), bitmap, "Title", null);
        return Uri.parse(path);
    }


    private String getRealPathFromURI(Uri uri) {
        String filePath = null;
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        if (cursor == null) {
            filePath = uri.getPath();
        } else {
            cursor.moveToFirst();
            int index = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
            filePath = cursor.getString(index);
            cursor.close();
        }
        return filePath;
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

    /*public void addItemForSale(String vendorId, final String description, final String productName, final boolean isUpdate) {
        try {
            if (isUpdate) {
                progressDialog.setTitle("Updating Sale Item");
            } else {
                progressDialog.setTitle("Adding Sale Item");
            }
            BaseUrl.showProgressDialog(progressDialog);
            MultipartBody.Builder multipartBody = new MultipartBody.Builder().setType(MultipartBody.FORM);
            if (image1File != null) {
                RequestBody requestImage1File = RequestBody.create(image1File, MediaType.parse(image1Path.substring(image1Path.lastIndexOf(".") + 1)));
                multipartBody.addFormDataPart("img1", image1Path.substring(image1Path.lastIndexOf("/") + 1), requestImage1File);
            }
            if (image2File != null) {
                RequestBody requestImage2File = RequestBody.create(image2File, MediaType.parse(image2Path.substring(image2Path.lastIndexOf(".") + 1)));
                multipartBody.addFormDataPart("img2", image2Path.substring(image2Path.lastIndexOf("/") + 1), requestImage2File);
            }

            if (image3File != null) {
                RequestBody requestImage3File = RequestBody.create(image3File, MediaType.parse(image3Path.substring(image3Path.lastIndexOf(".") + 1)));
                multipartBody.addFormDataPart("img3", image3Path.substring(image3Path.lastIndexOf("/") + 1), requestImage3File);

            }

            if (image4File != null) {
                RequestBody requestImage4File = RequestBody.create(image4File, MediaType.parse(image4Path.substring(image4Path.lastIndexOf(".") + 1)));
                multipartBody.addFormDataPart("img4", image4Path.substring(image4Path.lastIndexOf("/") + 1), requestImage4File);

            }


            if (isUpdate) {
                multipartBody.addFormDataPart("update_for_sale", "anything");
                multipartBody.addFormDataPart("id", vendorId);
            } else {
                multipartBody.addFormDataPart("add_for_sale", "add_for_sale");
                multipartBody.addFormDataPart("vendor_id", vendorId);
            }
            multipartBody.addFormDataPart("product_name", productName);
            multipartBody.addFormDataPart("description", description);

            String logMessage = "\n addDriver: vendorId or Id : " + vendorId +
            "\n addDriver: isUpdate : " + isUpdate +
                    "\n addDriver: driver_name : " + productName +
                    "\n addDriver: number : " + description;
            if (!isUpdate){
                logMessage = logMessage + "\n addDriver: image1 : " + image1Path +
                        "\n addDriver: image2 : " + image2Path +
                        "\n addDriver: image3 : " + image3Path+
                        "\n addDriver: image4 : " + image4Path;
            }

            Log.d(TAG, logMessage);
            MultipartBody requestBody = multipartBody.build();
            attemptPost(requestBody);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }*/

    public void addItemForSale(String vendorId, final String description, final String productName, final String productPrice, final boolean isUpdate) {
        try {
            if (isUpdate) {
                progressDialog.setTitle("Updating Sale Item");
            } else {
                progressDialog.setTitle("Adding Sale Item");
            }
            BaseUrl.showProgressDialog(progressDialog);

            MultipartBody.Builder multipartBody = new MultipartBody.Builder().setType(MultipartBody.FORM);

            /*// Create a list of image files
            List<File> imageFiles = new ArrayList<>();
            if (image1File != null) imageFiles.add(image1File);
            if (image2File != null) imageFiles.add(image2File);
            if (image3File != null) imageFiles.add(image3File);
            if (image4File != null) imageFiles.add(image4File);*/

            // Attach all images as img1[]
            for (int i = 0; i < imageFileList.size(); i++) {
                File file = imageFileList.get(i);
                RequestBody requestFile = RequestBody.create(file, MediaType.parse("image/*"));
                multipartBody.addFormDataPart("img1[]", file.getName(), requestFile);
            }

            if (isUpdate) {
                multipartBody.addFormDataPart("update_for_sale", "anything");
                multipartBody.addFormDataPart("id", vendorId);
            } else {
                multipartBody.addFormDataPart("add_for_sale", "add_for_sale");
                multipartBody.addFormDataPart("vendor_id", vendorId);
            }
            multipartBody.addFormDataPart("product_name", productName);
            multipartBody.addFormDataPart("description", description);
            multipartBody.addFormDataPart("price", productPrice);

            Log.d(TAG, "Sending Images: " + imageFileList.size());

            MultipartBody requestBody = multipartBody.build();
            attemptPost(requestBody);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @SuppressLint("StaticFieldLeak")
    private void attemptPost(final RequestBody requestBody) {
        new AsyncTask<Void, Void, Void>() {
            @Override
            protected Void doInBackground(Void... voids) {
                try {
                    final String response = ApiCall.POST(BaseUrl.FOR_SALE, requestBody);
                    Log.d(TAG, "doInBackground: " + response);
                    if (response.isEmpty()) {
                        Handler handler = new Handler(getMainLooper());
                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                BaseUrl.hideProgressDialog(progressDialog);
                                Constant.showToast(AddSaleItem.this, "Some thing went wrong Try Again...", 0);
                            }
                        });

                    } else {
                        try {
                            final JSONObject jsonObject = new JSONObject(response);
                            boolean status = jsonObject.getBoolean("status");
                            Log.d(TAG, "Response :-" + jsonObject.toString());
                            if (status) {
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        BaseUrl.hideProgressDialog(progressDialog);
                                        try {
                                            Constant.showToast(AddSaleItem.this, jsonObject.getString("message"), 0);
                                            back();
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        }
                                    }
                                });
                            } else {
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        BaseUrl.hideProgressDialog(progressDialog);
                                        try {
                                            Constant.showToast(AddSaleItem.this, jsonObject.getString("message"), 0);
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        }
                                    }
                                });
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    BaseUrl.hideProgressDialog(progressDialog);
                                }
                            });
                            throw new RuntimeException(e);
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            BaseUrl.hideProgressDialog(progressDialog);
                        }
                    });
                    throw new RuntimeException(e);

                }
                return null;
            }
        }.execute();
    }

    @Override
    public void OnItemRemoved(ArrayList<File> imageList) {
        imageFileList = imageList;
        Log.d(TAG, "imageFileList Size:- "+imageList.size());
    }
}