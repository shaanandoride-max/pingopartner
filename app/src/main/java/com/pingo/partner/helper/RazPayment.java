package com.pingo.partner.helper;

import android.app.Activity;
import android.app.ProgressDialog;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.pingo.partner.MultiLanguageApp;
import com.pingo.partner.R;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.razorpay.Checkout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public interface RazPayment {

    String TAG = "RazPaymentData";
    public static long differenceTime = 120000;



    public static void startPayment(Activity activity, BookingModel bookingModel, ProgressDialog progressDialog) {
        checkAndSetBookingPaymentProcess(activity, bookingModel, null,true, false);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("anything", "1");
        params.put("amount", bookingModel.getAdmin_commission());
        params.put("type", "0");

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.razorpayOrder, params, response -> {
            Log.d(TAG, "response" + response.toString());
            try {
                // Parse the response string into a JSONObject
                JSONObject responseObject = new JSONObject(String.valueOf(response));
                boolean status = response.getBoolean("status");
                if (status) {

                    // Get the "orders" JSONObject from the response
                    JSONObject ordersObject = responseObject.getJSONObject("orders");

                    // Extract the "id" field from the "orders" object
                    String orderId = ordersObject.getString("id");
                    String amount = ordersObject.getString("amount");
                    GetApiKey(activity, amount, bookingModel, orderId, progressDialog, "1");
                } else {
                    BaseUrl.transactionFailed(TAG, activity, bookingModel.getAdmin_commission(), "Cab Payment",  "orderId not Found");
                    Constant.showToast(activity, "Something went wrong... Please Try Again Later!", 1);
                }
            } catch (JSONException e) {
                hideDialog(progressDialog);
                e.printStackTrace();
                BaseUrl.transactionFailed(TAG, activity, bookingModel.getAdmin_commission(), "Cab Payment",  "orderId not Found");
//                throw new RuntimeException(e);
            }
        }, error -> {
            Log.d(TAG, "Error Volley: " + error.getMessage());
            BaseUrl.transactionFailed(TAG, activity, bookingModel.getAdmin_commission(), "Cab Payment",  "orderId not Found");
//            throw new RuntimeException(error);
        });
        jsonObjReq.setRetryPolicy(new
                DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public static void hideDialog(ProgressDialog progressDialog){
        if (progressDialog != null && progressDialog.isShowing()){
            progressDialog.dismiss();
        }
    }


    public static void checkBookingPaymentProcessTime(Activity activity, BookingModel bookingModel, ProgressDialog progressDialog, String processTime) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("anything", "anything");

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.GET,
                BaseUrl.GET_CURRENT_TIME, params, response -> {
            Log.d(TAG, "checkBookingPaymentProcessTime response" + response.toString());
            try {

                if (response.has("time")) {
                    if (isTimeDifferenceEqual(response.getString("time"), processTime, differenceTime)) {
                        startPayment(activity, bookingModel, progressDialog);
                    } else {
                        if (progressDialog != null && progressDialog.isShowing() && progressDialog.isShowing()){
                            progressDialog.dismiss();
                        }
                        BaseUrl.showBookingProcessDialog(activity, TimeDifferenceEqual(response.getString("time"), processTime, differenceTime));
//                        Toast.makeText(activity, "You can't Accept this booking, another vendor is under process", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    if (isTimeDifferenceEqual("", processTime, differenceTime)) {
                        startPayment(activity, bookingModel, progressDialog);
                    } else {
                        hideDialog(progressDialog);
                        BaseUrl.showBookingProcessDialog(activity, 0);
//                        Toast.makeText(activity, "You can't Accept this booking, another vendor is under process", Toast.LENGTH_SHORT).show();
                    }
                }

            } catch (JSONException e) {
                e.printStackTrace();
                if (isTimeDifferenceEqual("", processTime, differenceTime)) {
                    startPayment(activity, bookingModel, progressDialog);
                } else {
                    hideDialog(progressDialog);
                    BaseUrl.showBookingProcessDialog(activity, 0);
//                    Toast.makeText(activity, "You can't Accept this booking, another vendor is under process", Toast.LENGTH_SHORT).show();
                }
//                throw new RuntimeException(e);
            }
        }, error -> {
            if (isTimeDifferenceEqual("", processTime, differenceTime)) {
                startPayment(activity, bookingModel, progressDialog);
            } else {
                hideDialog(progressDialog);
                BaseUrl.showBookingProcessDialog(activity, 0);
//                Toast.makeText(activity, "You can't Accept this booking, another vendor is under process", Toast.LENGTH_SHORT).show();
            }
            Log.d(TAG, "checkBookingPaymentProcessTime Volley Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(activity, activity.getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new
                DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public static boolean isTimeDifferenceEqual(String time1, String time2, long expectedDifferenceMillis) {
        Log.d(TAG, "time1: " + time1 + " time2: " + time2 + " expectedDifferenceMillis: " + expectedDifferenceMillis);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

        try {
            Date date1 = (time1 == null || time1.trim().isEmpty()) ? new Date() : sdf.parse(time1);
            Date date2 = sdf.parse(time2);

            if (date1 == null || date2 == null) return false;

            long actualDiff = Math.abs(date1.getTime() - date2.getTime());
            Log.d(TAG, "Actual difference: " + actualDiff + " ms");

            return actualDiff >= expectedDifferenceMillis;

        } catch (ParseException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static long TimeDifferenceEqual(String time1, String time2, long expectedDifferenceMillis) {
        long actualDiff = 0;
        Log.d(TAG, "time1: " + time1 + " time2: " + time2 + " expectedDifferenceMillis: " + expectedDifferenceMillis);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

        try {
            Date date1 = (time1 == null || time1.trim().isEmpty()) ? new Date() : sdf.parse(time1);
            Date date2 = sdf.parse(time2);

            if (date1 == null || date2 == null) return actualDiff;

            actualDiff = Math.abs(date1.getTime() - date2.getTime());

            if (actualDiff < expectedDifferenceMillis){
                actualDiff = expectedDifferenceMillis - actualDiff;
            }

            Log.d(TAG, "Actual difference: " + actualDiff + " ms");

            return actualDiff;

        } catch (ParseException e) {
            e.printStackTrace();
            return actualDiff;
        }
    }


    public static void GetApiKey(Activity activity, final String Amount, BookingModel bookingModel,
                                 String orderId, ProgressDialog progressDialog, String type) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("anything", "anything");
        params.put("type", type);

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.PAYMENT_METHOD, params, response -> {
            Log.d(TAG, "GetApiKey response" + response.toString());
            try {

                String rzr_pay_key = "";
                if (response.has("0")) {
                    JSONArray apiArray = response.getJSONArray("0");
                    for (int i = 0; i < apiArray.length(); i++) {
                        JSONObject item = apiArray.getJSONObject(i);
                        if (item.getString("type").equals(type)) {
                            rzr_pay_key = item.getString("api_key");
                            Log.d(TAG, "GetApiKey rzr_pay_key: " + rzr_pay_key);
                        }
                    }
                } else if (response.has("msg")){
                    rzr_pay_key = response.getString("msg");
                    Log.d(TAG, "GetApiKey rzr_pay_key: " + rzr_pay_key);
                }else {
                    Toast.makeText(activity, "Key not found", Toast.LENGTH_SHORT).show();
                }

                if (rzr_pay_key.length() > 7) {
                    getPaymentMethod(activity, bookingModel, Constant.getString(activity, Session.FULL_NAME),
                            Amount,
                            Constant.getString(activity, Session.EMAIL),
                            Constant.getString(activity, Session.CONTACT),
                            rzr_pay_key,
                            "Payment to accept the booking Booking Id (" + bookingModel.getId() + ")", orderId, progressDialog);
                } else{
                    hideDialog(progressDialog);
                    Constant.showToast(activity, "Something went wrong...", 1);
                    BaseUrl.transactionFailed(TAG, activity, Amount, "Cab Payment",  "razorpay key not working");
                }

            } catch (JSONException e) {
                BaseUrl.transactionFailed(TAG, activity, Amount, "Cab Payment",  "razorpay key not working");
                Log.d(TAG, "GetApiKey JSONException" + e);
                hideDialog(progressDialog);
                e.printStackTrace();
//                throw new RuntimeException(e);
            }
        }, error -> {
            hideDialog(progressDialog);
            BaseUrl.transactionFailed(TAG, activity, Amount, "Cab Payment",  "razorpay key not working");
            Log.d(TAG, "Volley Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new
                DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public static void getPaymentMethod(Activity activity, BookingModel bookingModel, String name,
                                        String amount, String email, String phone, String key,
                                        String description, String orderId, ProgressDialog progressDialog) {
        hideDialog(progressDialog);
        final Checkout co = new Checkout();
        co.setKeyID(key);
        try {
            JSONObject options = new JSONObject();

            options.put("name", name);
            options.put("description", description);
            //You can omit the image option to fetch the image from dashboard
            options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.png");
            options.put("currency", "INR");

            options.put("amount", amount);
            options.put("order_id", orderId);

            JSONObject preFill = new JSONObject();

            preFill.put("email", email);

            preFill.put("contact", phone);

            options.put("prefill", preFill);

            co.open(activity, options);

            // Start 1-minute timer
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (MultiLanguageApp.razorpayActivity != null) {
                    MultiLanguageApp.razorpayActivity.finish(); // Close Razorpay screen
                    Toast.makeText(activity, "Payment session expired", Toast.LENGTH_SHORT).show();
                }
            }, 120000); // 1 minute = 60,000 milliseconds

        } catch (Exception e) {
            hideDialog(progressDialog);
            Log.d(TAG, "Error in payment: " + e.getMessage());
//            Constant.showToast(activity, "Error in payment: " + e.getMessage(), 1);
            e.printStackTrace();
//            throw new RuntimeException(e);
        }
    }

    public static void checkAndSetBookingPaymentProcess(Activity activity, BookingModel bookingModel, ProgressDialog progressDialog,
                                                        boolean processStatus, boolean checkSetStatus) {
        // checkSetStatus - true for check, false for set
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("check_assign_booking", "anything");
        params.put("vendor_id", Constant.getString(activity, Session.VENDOR_ID));
        params.put("booking_id", bookingModel.getId());
        if (!checkSetStatus) {
            if (processStatus) {
                params.put("status", "payment_process");
            } else {
                params.put("status", "payment_cancel");
            }
        }

        Log.d(TAG, "checkAndSetBookingPaymentProcess params: " + params);

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.CHECK_ASSIGN_BOOKING, params, response -> {
            Log.d(TAG, "checkAndSetBookingPaymentProcess response" + response.toString());
            try {

                if (checkSetStatus) {
                    if (response.has("processing_status") && response.getString("processing_status").equalsIgnoreCase("1")) {
                        if (response.has("processing_time")) {
                            checkBookingPaymentProcessTime(activity, bookingModel, progressDialog, response.getString("processing_time"));
                        } else {
                            checkBookingPaymentProcessTime(activity, bookingModel, progressDialog, "");
                        }
                    } else {
                        startPayment(activity, bookingModel, progressDialog);
                    }
                }

            } catch (JSONException e) {
                Log.d(TAG, "checkAndSetBookingPaymentProcess JSONException Error: " + e.getMessage());
                hideDialog(progressDialog);
                BaseUrl.showBookingProcessDialog(activity, 0);
//                Toast.makeText(activity, "You can't Accept this booking, another vendor is under process", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
//                throw new RuntimeException(e);
            }
        }, error -> {
            hideDialog(progressDialog);
            BaseUrl.showBookingProcessDialog(activity, 0);
//            Toast.makeText(activity, "You can't Accept this booking, another vendor is under process", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "checkAndSetBookingPaymentProcess Volley Error: " + error.getMessage());
            /*if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(activity, activity.getResources().getString(R.string.connection_time_out), 1);
            }*/
        });
        jsonObjReq.setRetryPolicy(new
                DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

}


