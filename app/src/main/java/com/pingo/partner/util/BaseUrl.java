package com.pingo.partner.util;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.location.Address;
import android.location.Geocoder;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Html;
import android.text.Spanned;
import android.util.Base64;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.android.material.button.MaterialButton;
import com.pingo.partner.R;
import com.pingo.partner.activity.AnotherLogin;
import com.pingo.partner.activity.LoginActivity;
import com.pingo.partner.activity.MainActivity;
import com.pingo.partner.MultiLanguageApp;
import com.pingo.partner.fragments.Driver;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.CompressFileData;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BaseUrl {

    public static final String BASE_URL = "https://pingotravels.in/pingovendor_api/";
    public static final String IMAGE_URL = "https://pingotravels.in/";
    public static final String ADMIN_URL = "https://pingotravels.in/admin/";

    public static final String LOGIN_API = BASE_URL + "send_otp.php";
    public static final String REGISTER_API = BASE_URL + "register.php";
    public static final String MAKE_BID = BASE_URL + "bid.php";
    public static final String STATE_CITY_DATA_API = BASE_URL + "state_city.php";
    public static final String UPDATE_VENDOR_CITY = BASE_URL + "update_vendor_city.php";
    public static final String GET_VENDOR_CITY = BASE_URL + "get_vendor_city.php";
    public static final String INSERT_PROFILE = BASE_URL + "insert_profile.php";
    public static final String UPDATE_PROFILE = BASE_URL + "update_profile.php";
    public static final String ADD_WALLET_AMOUNT = BASE_URL + "wallet.php";
    public static final String SETTINGS = BASE_URL + "settings.php";
    public static final String APP_SETTINGS = BASE_URL + "app_setting.php";
    public static final String BOOKING_CLICK_COUNT = BASE_URL + "booking_click_count.php";
    public static final String CAB_LIST = BASE_URL + "cab_list.php";
    public static final String VENDOR_NOTIFICATION = BASE_URL + "vendor_notification.php";
    public static final String DRIVER_LIST_API = BASE_URL + "add_driver.php";
    public static final String BOOKING_API = BASE_URL + "booking.php";

    public static final String UPDATE_BOOKING_PRICE = BASE_URL + "update_booking_price.php";
    public static final String SERVICES = BASE_URL + "services.php";
    public static final String LOAN = BASE_URL + "loan.php";
    public static final String INSURANCE = BASE_URL + "insurance.php";
    public static final String HOME_ICONS = BASE_URL + "home_icon.php";
    public static final String BOOKING_REPORT = BASE_URL + "booking_report.php";
    public static final String AVAIL_API = BASE_URL + "avail.php";
    public static final String DRIVER_JOBS = BASE_URL + "driver_job.php";
    public static final String TRANSACTION_API = BASE_URL + "transaction.php";
    public static final String ASSIGN_DRIVER = BASE_URL + "assign_driver.php";
    public static final String PAYMENT_METHOD = BASE_URL + "payment_method.php";
    public static final String GST = BASE_URL + "get_gst.php";
    public static final String CREATE_GST = BASE_URL + "create_gst.php";
    public static final String CREATE_MSME = BASE_URL + "create_msme.php";
    public static final String GET_NOTIFICATION = BASE_URL + "get_notification.php";
    public static final String GET_REFER = BASE_URL + "get_referal.php";
    public static final String POST_BOOKING = BASE_URL + "post_booking.php";
    public static final String POST_BOOKING_EDIT = BASE_URL + "post_booking_edit.php";
    public static final String MEMBERSHIP = BASE_URL + "get_membership.php";
    public static final String GET_PLANS = BASE_URL + "get_plans.php";
    public static final String VENDOR_ACTIVITY = BASE_URL + "vendor_activity.php";
    public static final String ITEM_MEMBERSHIP = BASE_URL + "get_items_membership.php";
    public static final String SUPPORT_DETAILS = BASE_URL + "vendor_support.php";
    public static final String COMPLETE_RIDE = BASE_URL + "complete_ride.php";
    public static final String LOGOUT_USER = BASE_URL + "logout.php";
    public static final String VENDOR_SERVICE = BASE_URL + "get_vendor_service.php";
    public static final String CREATE_JOB = BASE_URL + "driver_job.php";
    public static final String NEED_A_JOB = BASE_URL + "available_driver.php";
    public static final String TRIP_TYPE = BASE_URL + "trip_type_list.php";
    public static final String DELETE_ACCOUNT = BASE_URL + "delete_profile.php";

    public static final String VENDOR_RATING = BASE_URL + "app_rating.php";

    public static final String GOOGLE_API_KEY = BASE_URL + "google_api_key.php";
    public static final String oneSignalId = BASE_URL + "onesignal_id.php";
    public static final String razorpayOrder = BASE_URL + "razorpay.php";
    public static final String createSubscription = BASE_URL + "create_subscription.php";
    public static final String GET_CITY = BASE_URL + "get_vendor_city.php";
    public static final String get_version = BASE_URL + "get_version.php";
    public static final String AdsSettings = BASE_URL + "admob.php";
    public static final String InvoiceData = BASE_URL + "invoice_data.php";
    public static final String Leads = BASE_URL + "leads.php";
    public static final String Vendor_app_version = BASE_URL + "vendor_app_version.php";
    public static final String App_rating = BASE_URL + "app_rating.php";
    public static final String Manage_city = BASE_URL + "manage_city.php";
    public static final String Leads_contact_count = BASE_URL + "leads_contact_count.php";
    public static final String Booking_contact_click_count = BASE_URL + "booking_contact_click_count.php";
    public static final String Service_click_count = BASE_URL + "service_click_count.php";
    public static final String CONTACT_COUNT = BASE_URL + "contact_count.php";
    public static final String FAILED_TRANSACTION = BASE_URL + "failed_transaction.php";

    public static final String VENDOR_CHAT = BASE_URL + "vendor_chat.php";
    public static final String OTHER_API = BASE_URL + "other_api.php";
    public static final String DONATION = BASE_URL + "donation.php";
    public static final String FOR_SALE = BASE_URL + "for_sale.php";
    public static final String CALL_LIST = BASE_URL + "call_list.php";
    public static final String LOGIN_TYPE = BASE_URL + "login_type.php";
    public static final String LOGIN_KEY = BASE_URL + "login_key.php";
    public static final String GET_SLIDER = BASE_URL + "get_slider.php";

    public static final String CHECK_ASSIGN_BOOKING = BASE_URL + "check_assign_booking.php";
    public static final String GET_CURRENT_TIME = BASE_URL + "get_current_time.php";
    public static final String BOOKING_PAYMENT_ATTEMPT = BASE_URL + "booking_payment_attempt.php";


    public static void contactCount(String logText, Context context, String id, String whatsAppCountStatus,
                                    String callCountStatus, String type) {
        String tag_json_obj = "json_leadsContactCount_req";
        Map<String, String> params = new HashMap<String, String>();

        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        params.put("id", id);
        params.put("whatsapp", whatsAppCountStatus);
        params.put("call", callCountStatus);
        params.put("type", type);

        Log.e(logText, "contactCount: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.CONTACT_COUNT, params, response -> {
            Log.d(logText, "contactCount response:- " + response.toString());

            try {
                response.getBoolean("status");
                response.getJSONObject("msg");
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d(logText, "Error: " + error.getMessage());
            VolleyLog.d(logText, "Error: " + error.getLocalizedMessage());

            if (error instanceof ServerError) {
                VolleyLog.d(logText, "Error: server Error");
            }
            if (error instanceof ParseError) {
                VolleyLog.d(logText, "Error: ParseError Error");
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public static void transactionFailed(String logText, Context context,
                                         String amount,
                                         String type, String status) {
        String tag_json_obj = "json_leadsContactCount_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        params.put("amount", amount);
        params.put("status", status);
        params.put("type", type);

        Log.e(logText, "transactionFailed: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.FAILED_TRANSACTION, params, response -> {
            Log.d(logText, "transactionFailed response:- " + response.toString());
            try {
                response.getBoolean("status");
                response.getJSONObject("msg");
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d(logText, "Error: " + error.getMessage());
            VolleyLog.d(logText, "Error: " + error.getLocalizedMessage());
            if (error instanceof ServerError) {
                VolleyLog.d(logText, "Error: server Error");
            }
            if (error instanceof ParseError) {
                VolleyLog.d(logText, "Error: ParseError Error");
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public static void checkAppVersion(Activity activity) {
        // Make the network call to get version info
        String tag_json_obj = "json_get_version_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_version", "get_version");
        //progressDialog.show();
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                get_version, params, new Response.Listener<JSONObject>() {

            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(JSONObject response) {
                try {
                    JSONObject jsonObject = new JSONObject(String.valueOf(response));
                    // Fetch the version number and app link from the response
                    JSONObject msg = jsonObject.getJSONObject("msg");
                    String versionNumber = msg.optString("version_number");
                    String appLink = msg.optString("app_link");

                    // Get the current version of the app
                    String currentVersion = getAppVersion(activity);

                    // Compare versions
                    if (!versionNumber.equals(currentVersion) && !versionNumber.equals("0")) {
                        // If the versions don't match, redirect to the Play Store
                        Log.e("TAG", "showSecurityDialog: dialog show");
                        final Dialog dialog = new Dialog(activity);
                        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        dialog.setContentView(R.layout.block_dialog);
                        Window window = dialog.getWindow();

                        Objects.requireNonNull(window).setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
                        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                        dialog.setCancelable(false);

                        Button button = dialog.findViewById(R.id.exit_btn);
                        button.setVisibility(View.GONE);
                        Button update = dialog.findViewById(R.id.membership_btn);
                        update.setText("Update");
                        TextView titleView = dialog.findViewById(R.id.title_text);
                        TextView descView = dialog.findViewById(R.id.desc_text);
                        titleView.setText("Need Update");
                        descView.setText("New version is available on play Store");
                        update.setOnClickListener(v -> {
                            redirectToPlayStore(activity, appLink);
                        });
                        dialog.show();
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                VolleyLog.d("TAG", "Error: " + error.getMessage());
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);

    }

    // Method to get the current version of the app
    public static String getAppVersion(Activity activity) {
        try {
            PackageInfo packageInfo = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            return packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return "Unknown";
        }
    }

    // Method to redirect the user to the Play Store or a custom app link
    private static void redirectToPlayStore(Activity activity, String appLink) {
        try {
            // Redirect to the Play Store if the app is hosted there
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(appLink));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            // If Play Store is unavailable, redirect to a custom link (like a website)
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(appLink));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        }
    }


    public static CompressFileData compressImage(File originalFile, int targetSizeKB) {
        CompressFileData data = new CompressFileData();
        try {
            // Decode image with scaling options to avoid OOM for large files
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(originalFile.getAbsolutePath(), options);

            options.inSampleSize = calculateInSampleSize(options); // example target size
            options.inJustDecodeBounds = false;
            Bitmap bitmap = BitmapFactory.decodeFile(originalFile.getAbsolutePath(), options);

            // Check and handle image orientation
            ExifInterface exif = new ExifInterface(originalFile.getAbsolutePath());
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            int rotationAngle = switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90 -> 90;
                case ExifInterface.ORIENTATION_ROTATE_180 -> 180;
                case ExifInterface.ORIENTATION_ROTATE_270 -> 270;
                default -> 0;
            };

            if (rotationAngle != 0) {
                Matrix matrix = new Matrix();
                matrix.postRotate(rotationAngle);
                bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            }

            // Set initial quality and target size in bytes
            int quality = 90;
            int targetSizeBytes = targetSizeKB * 1024; // Convert KB to Bytes

            // Compress in a loop, adjusting quality to reach target size
            File compressedFile = new File(originalFile.getParent(), "compressed_" + originalFile.getName());
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            do {
                byteArrayOutputStream.reset(); // Clear the stream for new compression attempt
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, byteArrayOutputStream);
                quality -= 5; // Decrease quality step-by-step if target size is not met
            } while (byteArrayOutputStream.size() > targetSizeBytes && quality > 0);

            // Save the compressed image to file
            try (FileOutputStream fos = new FileOutputStream(compressedFile)) {
                fos.write(byteArrayOutputStream.toByteArray());
            }

            // Convert compressed image to Base64
            String base64String = Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.DEFAULT);

            // Set data in CompressFileData object
            data.setBitmapFormat(bitmap);
            data.setFileFormat(compressedFile);
            data.setString64BaseFormat(base64String);

            // Recycle bitmap if no longer needed
            if (!bitmap.isRecycled()) {
                bitmap.recycle();
            }
        } catch (Exception e) {
            e.printStackTrace();
            data.setBitmapFormat(null);
            data.setFileFormat(null);
            data.setString64BaseFormat(null);
        }
        return data;
    }

    private static int calculateInSampleSize(BitmapFactory.Options options) {
        int height = options.outHeight;
        int width = options.outWidth;
        int inSampleSize = 1;

        if (height > 1000 || width > 1000) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= 1000 && (halfWidth / inSampleSize) >= 1000) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    public static void handleImagePick(Intent data, boolean isCamera, String cameraPath, Activity activity,
                                 ImageView imageView, ProgressDialog progressDialog, FileCallback callback) {
        if (progressDialog != null){
        // Show progress dialog
        progressDialog = new ProgressDialog(activity);
        progressDialog.setMessage("Loading image...");
        progressDialog.setCancelable(false);
        progressDialog.show();
        }

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        ProgressDialog finalProgressDialog = progressDialog;
        executor.execute(() -> {
            String path;
            if (isCamera) {
                path = cameraPath;
            } else {
                path = getAbsolutePath(activity, data.getData());
            }

            File imageFile = new File(Objects.requireNonNull(path));

            if (imageFile.length() > 800 * 1024) {
                imageFile = BaseUrl.compressImage(imageFile, 800 * 1024).getFileFormat();
            }

            File finalFile = imageFile;
            String finalPath = path;

            handler.post(() -> {
                if (imageView != null) {
                    // Load image with Glide and handle progress dialog dismissal
                    Glide.with(activity)
                            .load(finalFile)
                            .listener(new RequestListener<Drawable>() {
                                @Override
                                public boolean onLoadFailed(@Nullable GlideException e, Object model,
                                                            Target<Drawable> target, boolean isFirstResource) {
                                    if (finalProgressDialog != null && finalProgressDialog.isShowing())
                                        finalProgressDialog.dismiss();
                                    Toast.makeText(activity, "Failed to load image", Toast.LENGTH_SHORT).show();
                                    return false;
                                }

                                @Override
                                public boolean onResourceReady(Drawable resource, Object model,
                                                               Target<Drawable> target,
                                                               DataSource dataSource, boolean isFirstResource) {
                                    if (finalProgressDialog != null && finalProgressDialog.isShowing())
                                        finalProgressDialog.dismiss();
                                    return false;
                                }
                            })
                            .into(imageView);

                }

                if (callback != null) {
                    callback.onFileReady(finalFile, finalPath);
                }
            });
        });
    }

    public interface FileCallback {
        void onFileReady(File readyFile, String readyPath);
    }

    public static File compressImage(File originalFile) {
        try {
            // Decode the image
            BitmapFactory.Options options = new BitmapFactory.Options();
            Bitmap bitmap = BitmapFactory.decodeFile(originalFile.getAbsolutePath(), options);

            // Check the image's orientation
            ExifInterface exif = new ExifInterface(originalFile.getAbsolutePath());
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            int rotationAngle = 0;

            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    rotationAngle = 90;
                    break;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    rotationAngle = 180;
                    break;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    rotationAngle = 270;
                    break;
                default:
                    rotationAngle = 0;
                    break;
            }

            // Rotate the bitmap if needed
            if (rotationAngle != 0) {
                Matrix matrix = new Matrix();
                matrix.postRotate(rotationAngle);
                bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            }

            // Create a compressed image file
            File compressedFile = new File(originalFile.getParent(), "compressed_" + originalFile.getName());
            FileOutputStream fos = new FileOutputStream(compressedFile);

            // Compress the bitmap and save to the new file (adjust quality as needed)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos);
            fos.close();

            // Return the new compressed file
            return compressedFile;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return originalFile;
    }

    public static String getAbsolutePath(Activity activity, Uri uri) {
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

    public static Bitmap decodeFile(String path) {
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


    /*// Method to get app version
    public static String getAppVersion(Context context) {
        String versionName = "";
        int versionCode = -1;

        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            versionName = packageInfo.versionName;
            versionCode = packageInfo.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }

//        return "Version Name: " + versionName + ", Version Code: " + versionCode;
        return versionName;
    }*/

    // Method to get device name
    public static String getDeviceName() {
        String manufacturer = Build.MANUFACTURER;
        String model = Build.MODEL;
        if (model.toLowerCase().startsWith(manufacturer.toLowerCase())) {
            return capitalize(model);
        } else {
            return capitalize(manufacturer) + " " + model;
        }
    }

    // Utility method to capitalize first letter
    private static String capitalize(String str) {
        if (str == null || str.length() == 0) {
            return "";
        }
        char first = str.charAt(0);
        if (Character.isUpperCase(first)) {
            return str;
        } else {
            return Character.toUpperCase(first) + str.substring(1);
        }
    }

    // Method to extract city from any kind of address
    public static String extractCity(String address) {
        String[] KNOWN_STATES = {"Uttarakhand", "Haryana", "Odisha", "Uttar Pradesh", "Delhi", "Maharashtra", "Karnataka", "Tamil Nadu", "Punjab", "Gujarat", "Kerala"};
        // Step 1: Attempt to split by comma and find the second last part as city
        String[] parts = address.split(",");
        if (parts.length >= 3) {
            // Second last part could be the city (if format is consistent)
            String potentialCity = parts[parts.length - 3].trim();
            if (isValidCity(potentialCity)) {
                return potentialCity;
            }
        }

        // Step 2: Use regex to extract city before known state
        for (String state : KNOWN_STATES) {
            String regex = ",\\s*([^,]+),\\s*" + state;
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(address);
            if (matcher.find()) {
                String potentialCity = matcher.group(1).trim();
                if (isValidCity(potentialCity)) {
                    return potentialCity;
                }
            }
        }

        // Step 3: Try to find city before postal code (usually a 5-6 digit number)
        String postalCodeRegex = "\\d{5,6}";
        Pattern postalPattern = Pattern.compile(postalCodeRegex);
        Matcher postalMatcher = postalPattern.matcher(address);
        if (postalMatcher.find()) {
            int postalIndex = postalMatcher.start();
            String[] beforePostal = address.substring(0, postalIndex).split(",");
            if (beforePostal.length >= 2) {
                String potentialCity = beforePostal[beforePostal.length - 2].trim();
                if (isValidCity(potentialCity)) {
                    return potentialCity;
                }
            }
        }

        // Step 4: If all else fails, return the last valid segment before the country (fallback)
        if (parts.length >= 3) {
            String fallbackCity = parts[parts.length - 3].trim();
            return fallbackCity;
        }

        // Default case: City not found
        return "City not found";
    }

    // Helper method to check if the extracted part is likely a valid city name
    private static boolean isValidCity(String city) {
        // Basic check: city shouldn't be a number or null
        return city != null && !city.matches("\\d+");

    }

    public static String formatTimestamp(long timestampInSeconds, String pattern) {
        // Convert timestamp (in seconds) to milliseconds
        Date date = new Date(timestampInSeconds * 1000L);

        // Create formatter with desired pattern
        SimpleDateFormat formatter = new SimpleDateFormat(pattern, Locale.getDefault());
        formatter.setTimeZone(TimeZone.getDefault()); // Adjust to local time zone if needed

        return formatter.format(date);
    }


    public static String convertDateFormat(String date, String outputFormat) {
        String[] knownFormats = {
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd",
                "dd-MM-yyyy",
                "MM/dd/yyyy",
                "dd MMM yyyy",
                "EEE MMM dd HH:mm:ss z yyyy",
                "dd/MM/yyyy HH:mm:ss",
                "dd/MM/yyyy"
        };

        for (String format : knownFormats) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat(format, Locale.getDefault());
                inputFormat.setLenient(false);
                Date parsedDate = inputFormat.parse(date);
                SimpleDateFormat outputFormatter = new SimpleDateFormat(outputFormat, Locale.getDefault());
                return outputFormatter.format(parsedDate);
            } catch (ParseException ignored) {}
        }

        // If no format matched, return original date or throw exception
        return date; // or: throw new IllegalArgumentException("Unknown date format: " + date);
    }


    public static String getDayAndTimeOnly(String time) {
        String inputPattern = "yyyy-MM-dd HH:mm:ss";
        String outputPattern = "dd-MM-yyyy hh:mm aa";
        SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
        SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);

        Date date = null;
        String str = time;

        try {
            date = inputFormat.parse(time);
            str = outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return str;
    }

    public static void hideKeyboard(Context context, View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    public static String convert24FormatTo12Format(String time) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("HH:mm");
            SimpleDateFormat outputFormat = new SimpleDateFormat("hh:mm a");
            Date date = inputFormat.parse(time);
            return outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
            // Handle the exception as needed
            return null;
        }
    }

    public static String convertHtmlToString(String htmlString) {
        if (htmlString == null) {
            return "";
        }
        Spanned spannedText;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            // Use fromHtml(String, int) for newer versions
            spannedText = Html.fromHtml(htmlString, Html.FROM_HTML_MODE_LEGACY);
        } else {
            // Use fromHtml(String) for older versions
            spannedText = Html.fromHtml(htmlString);
        }
        return spannedText.toString();
    }

    public static void openDialPad(Context context, String phoneNumber) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + phoneNumber));
        context.startActivity(intent);
    }

    public static void openWhatsAppChat(Context context, String phoneNumber) {
        try {
            // Check if the phone number starts with a country code (assumes a "+" or country prefix)
            if (!phoneNumber.startsWith("+") && !phoneNumber.matches("^\\d{11,}$")) {
                // Assume it's an Indian number and add +91 prefix
                phoneNumber = "91" + phoneNumber;
            }

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://wa.me/" + phoneNumber));
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, "WhatsApp is not installed!", Toast.LENGTH_SHORT).show();
        }
    }

    public static ProgressDialog createProgressDialog(Context context) {
        ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setTitle("Updating Data");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);

        return progressDialog;
    }

    public static void hideProgressDialog(ProgressDialog progressDialog) {
        if (progressDialog != null && progressDialog.isShowing()) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                } catch (Exception e) {
                    Log.d("BaseUrlData", "hideProgressDialog Error:- " + e.getMessage());
                }
            }, 1000); // 2-second delay
        }
    }

    public static void showProgressDialog(ProgressDialog progressDialog) {
        if (progressDialog != null && !progressDialog.isShowing()) {
            progressDialog.show();
        }
    }

    public static void hideProgress(ProgressBar progressBar) {
        if (progressBar.getVisibility() == View.VISIBLE) {
            progressBar.setVisibility(View.GONE);
        }
    }

    public static void showProgress(ProgressBar progressBar) {
        if (progressBar.getVisibility() != View.VISIBLE) {
            progressBar.setVisibility(View.VISIBLE);
        }
    }

    // Method to validate email
    public static boolean isValidEmail(String email) {
        // Using Patterns class to check email pattern
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static String getDeviceData(Context context) {
        String deviceId = getDeviceId(context); // Unique device identifier
        String deviceName = Build.MANUFACTURER + " " + Build.MODEL; // Brand + Model
        String deviceModel = Build.MODEL; // Model
        String deviceModelNumber = Build.PRODUCT; // Model number (often similar to model)

        return "Device ID: " + deviceId + "\n" +
                "Device Name: " + deviceName + "\n" +
                "Device Model: " + deviceModel + "\n" +
                "Device Model Number: " + deviceModelNumber;
    }

    @SuppressLint("HardwareIds")
    private static String getDeviceId(Context context) {
        try {
            return Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        } catch (Exception e) {
            return "Unavailable";
        }
    }

    public static boolean isStoragePermissionGranted(Activity context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (context.checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED) {
                Log.v("TAG", "Permission is granted");
                return true;
            } else {
                Log.v("TAG", "Permission is revoked");
                ActivityCompat.requestPermissions(context, new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 102);
                return false;
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (context.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                Log.v("TAG", "Permission is granted");
                return true;
            } else {
                Log.v("TAG", "Permission is revoked");
                ActivityCompat.requestPermissions(context, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 102);
                return false;
            }
        } else {
            Log.v("TAG", "Permission is granted");
            return true;
        }
    }

    public static boolean isCameraPermissionGranted(Activity context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (context.checkSelfPermission(Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                Log.v("TAG", "Permission is granted");
                return true;
            } else {
                Log.v("TAG", "Permission is revoked");
                ActivityCompat.requestPermissions(context, new String[]{Manifest.permission.CAMERA}, 102);
                return false;
            }
        } else {
            Log.v("TAG", "Permission is granted");
            return true;
        }
    }

    public interface PictureDialogItemSelectedListener {
        void onCameraItemClicked(boolean isCamera);
    }

    public static void showPictureDialog(Activity activity, int requestCode, PictureDialogItemSelectedListener listener) {
        AlertDialog.Builder pictureDialog = new AlertDialog.Builder(activity);
        pictureDialog.setTitle("Select Action");
        String[] pictureDialogItems = {
                "Select photo from gallery",
                "select photo from camera"};
        pictureDialog.setItems(pictureDialogItems,
                (dialog, which) -> {
                    switch (which) {
                        case 0:
                            chooseVideoFromGallary(activity, requestCode);
                            if (listener != null) {
                                listener.onCameraItemClicked(false);
                            }
                            break;
                        case 1:
                            takeImageFromCamera(activity, requestCode, false);
                            if (listener != null) {
                                listener.onCameraItemClicked(true);
                            }
                            break;
                    }
                });
        pictureDialog.show();
    }

    private static void chooseVideoFromGallary(Activity activity, int requestCode) {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK);
        galleryIntent.setType("image/*");
        activity.startActivityForResult(galleryIntent, requestCode);
    }

    private static void takeImageFromCamera(Activity activity, int requestCode, boolean isFrontCamera) {
        Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
        if (isFrontCamera) {
            cameraIntent.putExtra("android.intent.extras.LENS_FACING_FRONT", 1);
            cameraIntent.putExtra("android.intent.extras.CAMERA_FACING", 1);
            cameraIntent.putExtra("android.intent.extra.USE_FRONT_CAMERA", true);
        }
        activity.startActivityForResult(cameraIntent, requestCode);
    }


    public static String getRealPathFromURI(Activity activity, Uri uri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        Cursor cursor = activity.getContentResolver().query(uri, projection, null, null, null);

        if (cursor != null) {
            int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            String path = cursor.getString(columnIndex);
            cursor.close();
            return path;
        }
        return uri.getPath(); // Fallback
    }

    public static Bitmap getBitmapFromUri(Activity context, Uri uri) throws IOException {
        InputStream input = context.getContentResolver().openInputStream(uri);

        if (input == null) {
            return null;
        }

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeStream(input, null, options);
        input.close();

        int originalWidth = options.outWidth;
        int originalHeight = options.outHeight;

        if (originalWidth <= 0 || originalHeight <= 0) {
            return null;
        }

        // Calculate a suitable inSampleSize
        int reqWidth = 480;  // Example width
        int reqHeight = 800; // Example height
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);

        options.inJustDecodeBounds = false;
        input = context.getContentResolver().openInputStream(uri);
        Bitmap bitmap = BitmapFactory.decodeStream(input, null, options);
        input.close();

        return bitmap;
    }

    // Method to calculate the appropriate sample size
    private static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        int height = options.outHeight;
        int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            int halfHeight = height / 2;
            int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    // Method to convert Bitmap to File
    public static File bitmapToFile(Bitmap bitmap, String fileName, Context context) {
        // Create a temporary file in the cache directory
        File file = new File(context.getCacheDir(), fileName);
        try {
            // Compress the bitmap and save it to the file
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fileOutputStream); // Use PNG if transparency is required
            fileOutputStream.flush();
            fileOutputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return file;
    }

    public static void nextPage(Activity context, Class nextPage) {
        Intent mainPage = new Intent(context, nextPage);
        context.finish();
        context.startActivity(mainPage);
    }


    public static void shareImagesOnly(Context context, ArrayList<String> imageUrls) {
        ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Preparing images to share...");
        progressDialog.setCancelable(false);
        ((Activity) context).runOnUiThread(progressDialog::show);

        new Thread(() -> {
            try {
                ArrayList<Uri> imageUris = new ArrayList<>();
                File imageDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "RydeApp");
                if (!imageDir.exists()) imageDir.mkdirs();

                for (String Url : imageUrls) {
                    String imageUrl = BaseUrl.BASE_URL + Url;
                    String fileName = imageUrl.substring(imageUrl.lastIndexOf('/') + 1);
                    File imageFile = new File(imageDir, fileName);

                    if (!imageFile.exists()) {
                        Log.d("ShareImages", "Downloading: " + fileName);
                        URL url = new URL(imageUrl);
                        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                        connection.connect();

                        InputStream inputStream = connection.getInputStream();
                        FileOutputStream fos = new FileOutputStream(imageFile);
                        byte[] buffer = new byte[4096];
                        int len;

                        while ((len = inputStream.read(buffer)) != -1) {
                            fos.write(buffer, 0, len);
                        }

                        fos.close();
                        inputStream.close();
                    } else {
                        Log.d("ShareImages", "Already exists: " + fileName);
                    }

                    Uri uri = FileProvider.getUriForFile(
                            context,
                            context.getPackageName() + ".fileprovider",
                            imageFile
                    );
                    imageUris.add(uri);
                }

                ((Activity) context).runOnUiThread(() -> {
                    progressDialog.dismiss();
                    try {
                        Intent imageIntent = new Intent(Intent.ACTION_SEND_MULTIPLE);
                        imageIntent.setType("image/*");
                        imageIntent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, imageUris);
                        imageIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        /*
                         for only whats app
                        imageIntent.setPackage("com.whatsapp");
                        context.startActivity(imageIntent);
                        */

                        // for all apps
                        Intent chooser = Intent.createChooser(imageIntent, "Share images via");
                        context.startActivity(chooser);
                    } catch (Exception e) {
                        Log.e("ShareImages", "Error sharing images", e);
                        Toast.makeText(context, "Image share failed 😢", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                Log.e("ShareImages", "Error downloading or preparing images", e);
                ((Activity) context).runOnUiThread(() -> {
                    progressDialog.dismiss();
                    Toast.makeText(context, "Failed to prepare images 🥲", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    // 🔹 3. Shares text message only
    public static void shareTextOnly(Context context, String shareMessage) {
        try {
            Intent textIntent = new Intent(Intent.ACTION_SEND);
            textIntent.setType("text/plain");
            textIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);

            /*
            for only whats app
            textIntent.setPackage("com.whatsapp");
            context.startActivity(textIntent);
            */

            // for all apps
            context.startActivity(Intent.createChooser(textIntent, "Share message via"));
        } catch (Exception e) {
            Log.e("ShareJob", "Error sharing text", e);
            Toast.makeText(context, "Message share failed", Toast.LENGTH_SHORT).show();
        }
    }

    public static void downloadImageIfNotExists(String TAG, Context context, String imageUrl, ImageView imageView, ImageView viewImageCrossIcon) {
        ProgressDialog progressDialog = null;

        if (imageView != null) {
            progressDialog = new ProgressDialog(context);
            progressDialog.setMessage("Loading image...");
            progressDialog.setCancelable(false);
            progressDialog.show();
        }

        ProgressDialog finalProgressDialog = progressDialog;

        new Thread(() -> {
            try {
                String fileName = imageUrl.substring(imageUrl.lastIndexOf('/') + 1);
                String relativePath = Environment.DIRECTORY_PICTURES + "/RydeApp";
                File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "RydeApp");
                File imageFile = new File(directory, fileName);

                // If image exists, load from file
                if (imageFile.exists()) {
                    if (imageView != null) {
                        Bitmap bitmap = decodeBitmapWithFallback(imageFile.getAbsolutePath(), imageView);
                        ((Activity) context).runOnUiThread(() -> {
                            imageView.setImageBitmap(bitmap);
                            imageView.setVisibility(View.VISIBLE);
                            viewImageCrossIcon.setVisibility(View.VISIBLE);
                            if (finalProgressDialog != null) finalProgressDialog.dismiss();
                        });
                    }
                    return;
                }

                // Download from URL
                URL url = new URL(imageUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.connect();

                InputStream inputStream = connection.getInputStream();
                byte[] buffer = new byte[4096];
                int bytesRead;

                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, relativePath);

                Uri imageUri = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

                if (imageUri == null) {
                    Log.e(TAG, "Failed to create image URI in MediaStore");
                    if (finalProgressDialog != null)
                        ((Activity) context).runOnUiThread(finalProgressDialog::dismiss);
                    return;
                }

                OutputStream outputStream = context.getContentResolver().openOutputStream(imageUri);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                    baos.write(buffer, 0, bytesRead);
                }

                outputStream.flush();
                outputStream.close();
                inputStream.close();

                if (imageView != null) {
                    byte[] imageBytes = baos.toByteArray();
                    Bitmap bitmap = decodeBitmapWithFallback(imageBytes, imageView);
                    ((Activity) context).runOnUiThread(() -> {
                        imageView.setImageBitmap(bitmap);
                        imageView.setVisibility(View.VISIBLE);
                        viewImageCrossIcon.setVisibility(View.VISIBLE);
                        if (finalProgressDialog != null) finalProgressDialog.dismiss();
                    });
                }

                Log.d(TAG, "Image saved in RydeApp");

            } catch (Exception e) {
                Log.e(TAG, "Download failed: " + e.getMessage(), e);
                ((Activity) context).runOnUiThread(() -> {
                    if (finalProgressDialog != null) finalProgressDialog.dismiss();
                });
            }
        }).start();
    }

    static Bitmap decodeBitmapWithFallback(String path, ImageView imageView) {
        int reqWidth = imageView.getWidth() > 0 ? imageView.getWidth() : 800;
        int reqHeight = imageView.getHeight() > 0 ? imageView.getHeight() : 800;

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, options);

        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
        options.inJustDecodeBounds = false;
        Bitmap bitmap = BitmapFactory.decodeFile(path, options);

        // Fix orientation
        try {
            ExifInterface exif = new ExifInterface(path);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            bitmap = rotateBitmap(bitmap, orientation);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return bitmap;
    }

    static Bitmap rotateBitmap(Bitmap bitmap, int orientation) {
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
            default:
                return bitmap;
        }

        try {
            Bitmap rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            bitmap.recycle();
            return rotatedBitmap;
        } catch (OutOfMemoryError e) {
            e.printStackTrace();
            return bitmap;
        }
    }

    // Helper for decoding from byte[]
    static Bitmap decodeBitmapWithFallback(byte[] data, ImageView imageView) {
        int reqWidth = imageView.getWidth() > 0 ? imageView.getWidth() : 800;
        int reqHeight = imageView.getHeight() > 0 ? imageView.getHeight() : 800;

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, 0, data.length, options);

        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
        options.inJustDecodeBounds = false;
        return BitmapFactory.decodeByteArray(data, 0, data.length, options);
    }

    @SuppressLint("SetTextI18n")
    public static boolean checkProfileStages(Context context, String page) {
        // true for complete, false for incomplete.
        boolean pageStatus = false;

        int basicDetailsCompleteFieldCount = 0;

        basicDetailsCompleteFieldCount = checkField(context, basicDetailsCompleteFieldCount, Session.PROFILE_IMAGE);
        basicDetailsCompleteFieldCount = checkField(context, basicDetailsCompleteFieldCount, Session.FULL_NAME);
        basicDetailsCompleteFieldCount = checkField(context, basicDetailsCompleteFieldCount, Session.EMAIL);
        basicDetailsCompleteFieldCount = checkField(context, basicDetailsCompleteFieldCount, Session.CONTACT);
        basicDetailsCompleteFieldCount = checkField(context, basicDetailsCompleteFieldCount, Session.PINCODE);
        basicDetailsCompleteFieldCount = checkField(context, basicDetailsCompleteFieldCount, Session.ADDRESS);
        basicDetailsCompleteFieldCount = checkField(context, basicDetailsCompleteFieldCount, Session.CITY);
        basicDetailsCompleteFieldCount = checkField(context, basicDetailsCompleteFieldCount, Session.STATE);


        if (page.equalsIgnoreCase("1")) {
            if (basicDetailsCompleteFieldCount == 8) {
                pageStatus = true;
            }
            return pageStatus;
        }

        // set company details filed complete count
        int companyDetailsCompleteFieldCount = 0;

        companyDetailsCompleteFieldCount = checkField(context, companyDetailsCompleteFieldCount, Session.COMPANY_NAME);
        companyDetailsCompleteFieldCount = checkField(context, companyDetailsCompleteFieldCount, Session.GST_NUMBER);

        if (page.equalsIgnoreCase("2")) {
            if (companyDetailsCompleteFieldCount == 2) {
                pageStatus = true;
            }
            return pageStatus;
        }

        // set bank details filed complete count
        int bankDetailsCompleteFieldCount = 0;

        bankDetailsCompleteFieldCount = checkField(context, bankDetailsCompleteFieldCount, Session.BANK_NAME);
        bankDetailsCompleteFieldCount = checkField(context, bankDetailsCompleteFieldCount, Session.BENIFICIARY_NAME);
        bankDetailsCompleteFieldCount = checkField(context, bankDetailsCompleteFieldCount, Session.ACCOUNT_NUMBER);
        bankDetailsCompleteFieldCount = checkField(context, bankDetailsCompleteFieldCount, Session.IFSC_CODE);
        bankDetailsCompleteFieldCount = checkField(context, bankDetailsCompleteFieldCount, Session.UPIID);


        if (page.equalsIgnoreCase("3")) {
            if (bankDetailsCompleteFieldCount == 5) {
                pageStatus = true;
            }
            return pageStatus;
        }

        // set bank details filed complete count
        int userDetailsCompleteFieldCount = 0;

        userDetailsCompleteFieldCount = checkField(context, userDetailsCompleteFieldCount, Session.Adhaar_front);
        userDetailsCompleteFieldCount = checkField(context, userDetailsCompleteFieldCount, Session.Adhaar_back);


        if (page.equalsIgnoreCase("4")) {
            if (userDetailsCompleteFieldCount == 2) {
                pageStatus = true;
            }
            return pageStatus;
        }

        return pageStatus;
    }

    public static int checkField(Context context, int count, String value) {
        Session session = new Session(context);
        if (session.getUserDetails().get(value) != null &&
                !(Objects.requireNonNull(session.getUserDetails().get(value)).isEmpty() &&
                        !Objects.requireNonNull(session.getUserDetails().get(value)).equalsIgnoreCase("null"))) {
            count++;
        }

        return count;
    }

    public static String getAddressFromLatLng(Context context, double latitude, double longitude) {
        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);

                String city = address.getLocality(); // City
                String state = address.getAdminArea(); // State
                String fullAddress = address.getAddressLine(0); // Full Address

                if (city != null && !city.isEmpty()) {
                    return city;
                } else if (state != null && !state.isEmpty()) {
                    return state;
                } else {
                    return fullAddress != null ? fullAddress : "Address not available";
                }
            } else {
                return "Address not found";
            }
        } catch (IOException e) {
            e.printStackTrace();
            return "Geocoder service not available";
        }
    }

    public static void call(Context context, String contact) {
        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setData(Uri.parse("tel:" + contact));
        if (ContextCompat.checkSelfPermission(context,
                Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions((Activity) context,
                    new String[]{Manifest.permission.CALL_PHONE},
                    23);

            // MY_PERMISSIONS_REQUEST_CALL_PHONE is an
            // app-defined int constant. The callback method gets the
            // result of the request.
        } else {
            //You already have permission
            try {
                context.startActivity(callIntent);
            } catch (SecurityException e) {
                e.printStackTrace();
            }
        }
    }

    public static void checkUserLoginKey(String TAG, Activity context, final String mobile, boolean isCheck) {
        AppSignatureHelper appSignatureHelper = new AppSignatureHelper(context);

        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("send_otp", "anything");
        params.put("contact", mobile);
        params.put("status", "1");
        params.put("signature", appSignatureHelper.getAppSignatures().get(0));
        params.put("login_type", "");
        Log.e(TAG, "getOtpFromServer: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.LOGIN_API, params, response -> {
            Log.d(TAG, response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    boolean has = response.has("message");
                    if (!has) {
                        response.getJSONObject("data");
                        Log.e(TAG, "response: " + response.toString());
                        JSONObject jsonArray = response.getJSONObject("data");

                        String login_key = jsonArray.getString("login_key");
                        Intent anotherLogin = new Intent(context, MainActivity.class);
                        anotherLogin.putExtra("appOpen", true);

                        if ((!login_key.isEmpty() && !login_key.equalsIgnoreCase("null")
                                && !login_key.equalsIgnoreCase(Constant.getString(context, Session.LOGIN_KEY)))) {
                            anotherLogin = new Intent(context, AnotherLogin.class);
                        }

                        if (!isCheck || (!login_key.isEmpty() && !login_key.equalsIgnoreCase("null")
                                && !login_key.equalsIgnoreCase(Constant.getString(context, Session.LOGIN_KEY)))) {
                            context.finish();
                            context.startActivity(anotherLogin);
                        }

                    }
                } else {
                    if (!isCheck) {
                        Intent anotherLogin = new Intent(context, LoginActivity.class);
                        context.finish();
                        context.startActivity(anotherLogin);
                    }
                }
            } catch (JSONException e) {
                if (!isCheck) {
                    Intent anotherLogin = new Intent(context, LoginActivity.class);
                    context.finish();
                    context.startActivity(anotherLogin);
                    e.printStackTrace();
                }
            }
        }, error -> {
            if (!isCheck) {
                Intent anotherLogin = new Intent(context, LoginActivity.class);
                context.finish();
                context.startActivity(anotherLogin);
                Log.d(TAG, "VolleyError: " + error.getMessage());
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public static boolean isValidPAN(String pan) {
        return pan != null && pan.matches("[A-Z]{5}[0-9]{4}[A-Z]");
    }


    public static void showBookingProcessDialog(Context context, long time){
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.block_dialog);
        Window window = dialog.getWindow();

        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);

        MaterialButton button = dialog.findViewById(R.id.exit_btn);
        MaterialButton membership_btn = dialog.findViewById(R.id.membership_btn);
        membership_btn.setText("OK");
        button.setVisibility(View.GONE);
        membership_btn.setVisibility(View.VISIBLE);
        TextView titleView = dialog.findViewById(R.id.title_text);
        TextView descView = dialog.findViewById(R.id.desc_text);
        ImageView closeBtn = dialog.findViewById(R.id.closeBtn);
        closeBtn.setVisibility(View.GONE);

        TextView timerTextView = dialog.findViewById(R.id.timerTextView);

        if (time != 0) {
            timerTextView.setVisibility(View.VISIBLE);
            // Timer logic
            CountDownTimer countDownTimer = new CountDownTimer(time, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    long seconds = millisUntilFinished / 1000;
                    long minutes = seconds / 60;
                    seconds = seconds % 60;
                    String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds) + " left";
                    timerTextView.setText(timeFormatted);
                }

                @Override
                public void onFinish() {
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    /*RazPayment.checkAndSetBookingPaymentProcess(BookingDetail.this, bookingModel, progressDialog, false, false);
                    hideProgressDialog();
                    Toast.makeText(BookingDetail.this, "Payment session expired.", Toast.LENGTH_SHORT).show();*/
                    }
                }
            };
            countDownTimer.start();
        }else {
            timerTextView.setVisibility(View.GONE);
        }

//        titleView.setText("Booking Under Process");
        titleView.setText("कृपया प्रतीक्षा करें!");
        descView.setText("कृपया प्रतीक्षा करें कोई वेंडर पेमेंट कर रहा है!");

        membership_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }

}
