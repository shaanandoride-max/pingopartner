package com.pingo.partner.util;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Handler;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.pingo.partner.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class AppUtils {

    public static String convertToTodayOrTomorrow(String inputDate) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date inputDateTime = dateFormat.parse(inputDate);
            Date currentDate = new Date();
            long dayDifference = (inputDateTime.getTime() - currentDate.getTime()) / (24 * 60 * 60 * 1000);
            if (dayDifference == 0) {
                return "Today";
            } else if (dayDifference == 1) {
                return "Tomorrow";
            } else {
                return convertDateFormat(inputDate, "yyyy-MM-dd", "dd-MM-yyyy");
            }
        } catch (ParseException e) {
            e.printStackTrace();
            return "Invalid date format";
        }
    }

    public static boolean isInternetConnected(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager != null) {
            NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
            return activeNetworkInfo != null && activeNetworkInfo.isConnected();
        }

        return false;
    }

    public static long convertDateToMillies(String date, String format) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(format);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(sdf.parse(date));
            return calendar.getTimeInMillis();
        } catch (ParseException e) {
            e.printStackTrace();
            // Handle the exception as needed
            return 0;
        }
    }

    public static void showGifDialog(Context context, int gif) {
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.accepted_dialog);
        Window window = dialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();

        wlp.gravity = Gravity.CENTER;
        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setAttributes(wlp);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);

        ImageView imgSuccess = dialog.findViewById(R.id.imageSuccess);
        Glide.with(context)
                .asGif()
                .load(gif).into(imgSuccess);
        dialog.show();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                dialog.dismiss();

            }
        }, 2000);
    }

    public static String convertDateFormat(String date, String inputFormat, String outputFormat) {
        String changedDate = "";
        try {
            SimpleDateFormat dateFormatprev = new SimpleDateFormat(inputFormat);
            Date d = dateFormatprev.parse(date);
            SimpleDateFormat dateFormat = new SimpleDateFormat(outputFormat);
            changedDate = dateFormat.format(d);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        return changedDate;
    }
}
