package com.pingo.partner;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.media.ExifInterface;
import android.os.Build;
import android.text.Html;
import android.util.Base64;
import android.view.View;
import android.view.WindowInsetsController;
import androidx.appcompat.widget.Toolbar;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public interface CommonLogic {


    // to get compress image response.
    public static class CompressedImageResult {
        public Bitmap bitmap;
        public File file;
        public String base64;

        public CompressedImageResult(Bitmap bitmap, File file, String base64) {
            this.bitmap = bitmap;
            this.file = file;
            this.base64 = base64;
        }
    }

    public static CompressedImageResult compressImage(File originalFile, long maxSizeInBytes, String outputFileName) {
        try {
            // If original image is already smaller, return as is
            if (originalFile.length() <= maxSizeInBytes) {
                Bitmap bitmap = BitmapFactory.decodeFile(originalFile.getAbsolutePath());
                String base64 = Base64.encodeToString(readFileAsByteArray(originalFile.getAbsolutePath()), Base64.NO_WRAP);
                return new CompressedImageResult(bitmap, originalFile, base64);
            }

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = false;
            Bitmap bitmap = BitmapFactory.decodeFile(originalFile.getAbsolutePath(), options);

            // Handle orientation
            ExifInterface exif = new ExifInterface(originalFile.getAbsolutePath());
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            Matrix matrix = new Matrix();

            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    matrix.postRotate(90);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    matrix.postRotate(180);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    matrix.postRotate(270);
                    break;
            }

            if (!matrix.isIdentity()) {
                bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            }

            int quality = 100;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);

            // Reduce quality loop
            while (baos.toByteArray().length > maxSizeInBytes && quality > 10) {
                baos.reset();
                quality -= 5;
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);
            }

            // If quality isn't enough, try reducing dimensions
            if (baos.toByteArray().length > maxSizeInBytes) {
                int width = bitmap.getWidth();
                int height = bitmap.getHeight();
                while (baos.toByteArray().length > maxSizeInBytes && width > 200 && height > 200) {
                    width *= 0.9;
                    height *= 0.9;
                    bitmap = Bitmap.createScaledBitmap(bitmap, width, height, true);
                    baos.reset();
                    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);
                }
            }

            // Save to file
            File outputFile = new File(originalFile.getParent(), outputFileName);
            FileOutputStream fos = new FileOutputStream(outputFile);
            fos.write(baos.toByteArray());
            fos.flush();
            fos.close();

            // Convert to Base64
            String base64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);

            return new CompressedImageResult(bitmap, outputFile, base64);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static byte[] readFileAsByteArray(String filePath) throws IOException {
        File file = new File(filePath);
        FileInputStream fis = new FileInputStream(file);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = fis.read(buffer)) != -1) {
            bos.write(buffer, 0, bytesRead);
        }
        fis.close();
        return bos.toByteArray();
    }

    @SuppressLint("ResourceType")
    public static void changeActionBarAndStatusBarColor(Activity activity, int actionBarColor, int statusBarColor) {
        // Change ActionBar color, title, and icon color if available
        if (activity instanceof AppCompatActivity) {
            AppCompatActivity appCompatActivity = (AppCompatActivity) activity;
            ActionBar actionBar = appCompatActivity.getSupportActionBar();
            if (actionBar != null) {
                actionBar.setBackgroundDrawable(new ColorDrawable(actionBarColor));
                actionBar.setTitle(Html.fromHtml("<font color='#000000'>" + actionBar.getTitle() + "</font>")); // Set title color to black
            }
        }

        // Change Status Bar Color
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            activity.getWindow().setStatusBarColor(statusBarColor);
        }

        // Change Status Bar Icons to Dark (Black) when background is light (Android 6.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            activity.getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        // For Android 11+ (API 30), use WindowInsetsController
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = activity.getWindow().getInsetsController();
            if (controller != null) {
                controller.setSystemBarsAppearance(WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            }
        }

        // Set Toolbar text and icon color to black
        Toolbar toolbar = activity.findViewById(R.id.toolbar); // Ensure your activity has a Toolbar with this ID
        if (toolbar != null) {
            toolbar.setTitleTextColor(Color.BLACK);

            // Change navigation icon color (for back button, hamburger menu, etc.)
            Drawable navIcon = toolbar.getNavigationIcon();
            if (navIcon != null) {
                navIcon.setColorFilter(Color.BLACK, PorterDuff.Mode.SRC_IN); // Apply black tint
                toolbar.setNavigationIcon(navIcon);
            }
        }
    }


}
