package com.pingo.partner.activity;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;

import com.pingo.partner.R;
import com.pingo.partner.databinding.ActivityAddSaleItemBinding;
import com.pingo.partner.model.CompressFileData;
import com.pingo.partner.util.BaseUrl;

import java.io.File;
import java.util.Date;
import java.util.Objects;

public class AddSaleItem extends AppCompatActivity {

    ActivityAddSaleItemBinding binding;
    private boolean isCamera = false;
    int IMAGE1_REQUEST_CODE = 1, IMAGE2_REQUEST_CODE = 2, IMAGE3_REQUEST_CODE = 3, IMAGE4_REQUEST_CODE = 4;
    private String imgPath = "";
    String image1Path = "", image2Path = "", image3Path = "", image4Path = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddSaleItemBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = findViewById(R.id.toolbar);

        try {
            setSupportActionBar(toolbar);
            Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add Product");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }

        setImageButton(binding.image1, IMAGE1_REQUEST_CODE);
        setImageButton(binding.image2, IMAGE2_REQUEST_CODE);
        setImageButton(binding.image3, IMAGE3_REQUEST_CODE);
        setImageButton(binding.image4, IMAGE4_REQUEST_CODE);
    }

    public void setImageButton(ImageView imageView, int imageCode){
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isStoragePermissionGranted()) {
                    if (isCameraPermissionGranted())
                        showPictureDialog(imageCode);
                }
            }
        });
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
        Intent galleryIntent = new Intent(Intent.ACTION_PICK);
        galleryIntent.setType("image/*");
        startActivityForResult(galleryIntent, reqcode);
    }

    private void takeVideoFromCamera(int reqcode) {
        isCamera = true;
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, setImageUri());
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
        return imgPath;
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

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == IMAGE1_REQUEST_CODE && resultCode == RESULT_OK) {
            if (isCamera) {
                image1Path = getImagePath();
                binding.image1.setImageBitmap(decodeFile(image1Path));
                // CALL THIS METHOD TO GET THE ACTUAL PATH
            } else {
                if (data != null) {
                    Uri uri = data.getData();
                    binding.image1.setImageURI(uri);
                    image1Path = getAbsolutePath(data.getData());
                }
            }
            Log.e("PATH", "onActivityResult: " + image1Path);
            CompressFileData rcFrontCompressedImageData = BaseUrl.compressImage(new File(image1Path),1024);
        }
        else if (requestCode == IMAGE2_REQUEST_CODE && resultCode == RESULT_OK) {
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
            Log.e("PATH", "onActivityResult: " + image2Path);
            CompressFileData rcFrontCompressedImageData = BaseUrl.compressImage(new File(image2Path),1024);
        }
        else if (requestCode == IMAGE3_REQUEST_CODE && resultCode == RESULT_OK) {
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
            Log.e("PATH", "onActivityResult: " + image3Path);
            CompressFileData rcFrontCompressedImageData = BaseUrl.compressImage(new File(image3Path),1024);
        }
        else if (requestCode == IMAGE4_REQUEST_CODE && resultCode == RESULT_OK) {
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
            Log.e("PATH", "onActivityResult: " + image4Path);
            CompressFileData rcFrontCompressedImageData = BaseUrl.compressImage(new File(image4Path),1024);
        }
    }
}