package com.pingo.partner.helper;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Constant {
    public static final String LAST_TIME_ADD_TO_SERVER = "true";
    public static final String MINIMUM_VALUE_WALLET = "minimum_value";
    public static String IS_LOGIN = "is_login";
    private static Session session;
    public static final long OKK_HTTP_TIMEOUT = 200;


    public static void goToNextActivity(Context context, Class go) {
        if (context != null && go != null) {
            context.startActivity(new Intent(context, go));
        }
    }


    public static void showToast(Context context, String msg, int lenght) {
        if (context != null && msg != null) {
            if (lenght == 0) {
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            } else if (lenght == 1) {
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
            }
        }
    }

    public static void setString(Context context, String preKey, String setString) {
        if (session == null) {
            session = new Session(context);
        }
        session.setString(preKey, setString);
    }

    public static String getString(Context context, String prefKey) {
        if (session == null) {
            session = new Session(context);
        }
        return session.getString(prefKey);
    }

    public static void setBoolean(Context context, String preKey, boolean setString) {
        if (session == null) {
            session = new Session(context);
        }
        session.setBoolean(preKey, setString);
    }

    public static boolean getBoolean(Context context, String prefKey) {
        if (session == null) {
            session = new Session(context);
        }
        return session.getBoolean(prefKey);
    }

    public static void setLogin(Context context, String preKey, boolean setString) {
        if (session == null) {
            session = new Session(context);
        }
        session.setLogin(preKey, setString);
    }

    public static boolean isLogin(Context context, String prefKey) {
        if (session == null) {
            session = new Session(context);
        }
        return session.isLogin(prefKey);
    }

    public static String getTimeFormat(String time) {
        String inputPattern = "HH:mm:ss";
        String outputPattern = "hh:mm aa";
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
    public static String getDateFormat(String date) {
        String inputPattern = "yyyy-MM-dd";
        String outputPattern = "dd MMM, yy";
        SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
        SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);

        Date date_ = null;
        String str = date;
        try {
            date_ = inputFormat.parse(date);
            str = outputFormat.format(date_);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return str;
    }
    public static String getDateTime(String time) {
        String inputPattern = "yyyy-MM-dd HH:mm:ss";
        String outputPattern = "dd MMMM yyyy";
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

    public static String getTimeOnly(Context context, String time) {
        String inputPattern = "yyyy-MM-dd HH:mm:ss";
        String outputPattern = " hh:mm aa";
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

    public static int getTimeDiff(String time_to) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            Date date_from = new Date();
            Date date_to = sdf.parse(time_to);
            int days = Math.toIntExact((date_to.getTime() - date_from.getTime()) / (1000 * 60 * 60 * 24));
            return days;
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return 0;
    }


}
