package com.pingo.partner.helper;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.pingo.partner.activity.LoginActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;

public class Session {
    public static final String LAST_BOOKING_SEEN = "LAST_BOOKING_SEEN";
    public static final String LAST_NOTI_SEEN = "LAST_NOTI_SEEN";

    public static final String ONEWAY_STATUS = "oneway_status";
    public static final String ROUND_TRIP_STATUS = "roundTrip_status";
    public static final String NOTIFICATION_STATUS = "notification_status";
    public static final String NOTIFICATION_SOUND = "notification_sound";
    public static final String NOTIFICATION_TYPE = "notification_type";
    public static final String USER_LOCATION = "UserLocation";
    public static final String USER_LOCATION_LATITUDE = "UserLocationLatitude";
    public static final String USER_LOCATION_LONGITUDE = "UserLocationLongitude";
    public static final String IS_FIRST_TIME = "first_time";
    public static final String USER_ID = "id";
    public static final String CONTACT = "contact";
    public static final String EMAIL = "email";
    public static final String TIME_STAMP = "timestamp";
    public static final String STATUS = "status";
    public static final String VENDOR_ID = "vendor_id";
    public static final String FULL_NAME = "full_name";
    public static final String COMPANY_NAME = "company_name";
    public static final String ALTERNATE_CONTACT = "alternate_contact";
    public static final String ADDRESS = "address";
    public static final String UPIID = "upi_id";
    public static final String Adhaar_front = "adhaar_front";
    public static final String Adhaar_back = "adhaar_back";
    public static final String CITY = "city";
    public static final String STATE = "state";
    public static final String PINCODE = "pincode";
    public static final String ACCOUNT_NUMBER = "account_no";
    public static final String BENIFICIARY_NAME = "benificiary_name";
    public static final String BANK_NAME = "bank_name";
    public static final String BANK_BRANCH = "bank_branch";
    public static final String IFSC_CODE = "ifsc_code";
    public static final String ACCOUNT_TYPE = "acc_type";
    public static final String PAN_NUMBER = "pan_no";
    public static final String PAN_ON_NAME = "pan_on_name";
    public static final String DOB = "dob";
    public static final String PROFILE_STATUS = "profile_status";
    public static final String WALLET_AMOUNT = "w_amount";
    public static final String SECURITY = "security";
    public static final String MEMBERSHIP = "membership";
    public static final String MEMBERSHIP_DAYS_LEFT = "membership_days_left";
    // Shared preferences file name
    private static final String PREF_NAME = "Pingo_Partner";
    public static final String DIGITAL_CARD = "digital_vcard";
    public static final String TAXI_BILLING = "taxi_billing_software";
    public static final String TAXI_FLEET = "taxi_fleet_manager";
    public static final String PROFILE_IMAGE = "image";
    public static final String APP_RATING = "app_rating";

    public static final String APP_START_STATUS = "app_start_status";
    public static final String LEAD_CALL_CHAT_ADS_STATUS = "lead_status";
    public static final String LEAD_NATIVE_ADS_STATUS = "lead_native_ads_status";
    public static final String BOOKING_ADS_STATUS = "booking_status";
    public static final String MEMBERSHIP_ADS_STATUS = "membership_status";
    public static final String WALLET_ADS_STATUS = "wallet_status";
    public static final String INVOICE_ADS_STATUS = "invoice_status";

    public static final String SELECTED_TAB_CHAT_FRAGMENT = "selectedTab";
    public static final String GST_NUMBER = "gst_number";
    public static final String LOGIN_KEY = "login_key";


    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public Session(Context context) {
        // shared pref mode
        int PRIVATE_MODE = 0;
        pref = context.getSharedPreferences(PREF_NAME, PRIVATE_MODE);
        editor = pref.edit();
    }

    public void createLoginSession(String id, String email, String name, String mobile, String timestamp,
                                   String wallet_amount, String security, String membership,
                                   String company_name, String pincode, String alternate_number,
                                   String address, String city, String status, String state, String account_number, String benificiary_name,
                                   String bank_name, String bank_branch, String ifsc_code, String upi_id,String adhaar_front,String adhaar_back,String account_type, String pan_number, String pan_on_name,
                                   String dob, String profile_status, String vendor_id, String gstNumber, JSONObject jsonObject) {

        editor.putString(USER_ID, id);
        editor.putString(EMAIL, email);
        editor.putString(TIME_STAMP, timestamp);
        editor.putString(CONTACT, mobile);
        editor.putString(STATUS, status);
        editor.putString(VENDOR_ID, vendor_id);
        editor.putString(FULL_NAME, name);
        editor.putString(COMPANY_NAME, company_name);
        editor.putString(ALTERNATE_CONTACT, alternate_number);
        editor.putString(ADDRESS, address);
        editor.putString(CITY, city);
        editor.putString(STATE, state);
        editor.putString(PINCODE, pincode);
        editor.putString(ACCOUNT_NUMBER, account_number);

        editor.putString(BENIFICIARY_NAME, benificiary_name);
        editor.putString(BANK_NAME, bank_name);
        editor.putString(BANK_BRANCH, bank_branch);
        editor.putString(IFSC_CODE, ifsc_code);
        editor.putString(UPIID, upi_id);
        editor.putString(Adhaar_front, adhaar_front);
        editor.putString(Adhaar_back, adhaar_back);

        editor.putString(ACCOUNT_TYPE, account_type);
        editor.putString(PAN_NUMBER, pan_number);
        editor.putString(PAN_ON_NAME, pan_on_name);
        editor.putString(DOB, dob);

        editor.putString(PROFILE_STATUS, profile_status);
        editor.putString(WALLET_AMOUNT, wallet_amount);
        editor.putString(SECURITY, security);
        editor.putString(MEMBERSHIP, membership);
        editor.putString(GST_NUMBER, gstNumber);
        try {
            if (jsonObject.has(DIGITAL_CARD)) {
                editor.putString(DIGITAL_CARD, jsonObject.getString(DIGITAL_CARD));
            } else {
                editor.putString(DIGITAL_CARD, "");
            }
            if (jsonObject.has(TAXI_BILLING)) {
                editor.putString(TAXI_BILLING, jsonObject.getString(TAXI_BILLING));
            } else {
                editor.putString(TAXI_BILLING, "");
            }
            if (jsonObject.has(TAXI_FLEET)) {
                editor.putString(TAXI_FLEET, jsonObject.getString(TAXI_FLEET));
            } else {
                editor.putString(TAXI_FLEET, "");
            }
            if (jsonObject.has(PROFILE_IMAGE)) {
                editor.putString(PROFILE_IMAGE, jsonObject.getString(PROFILE_IMAGE));
            } else {
                editor.putString(PROFILE_IMAGE, "");
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        editor.commit();
    }

    public void updateCompanyDetails(String company_name, String gstNumber) {

        editor.putString(COMPANY_NAME, company_name);
        editor.putString(GST_NUMBER, gstNumber);

        editor.commit();
    }

    public void updateBankDetails(String account_number, String benificiary_name, String bank_name,
                                  String bank_branch, String ifsc_code, String upi_id) {


        editor.putString(ACCOUNT_NUMBER, account_number);
        editor.putString(BENIFICIARY_NAME, benificiary_name);
        editor.putString(BANK_NAME, bank_name);
        editor.putString(BANK_BRANCH, bank_branch);
        editor.putString(IFSC_CODE, ifsc_code);
        editor.putString(UPIID, upi_id);
        editor.commit();
    }

    public void updateUserDocument(String aadharFront, String aadharBack) {


        editor.putString(Adhaar_front, aadharFront);
        editor.putString(Adhaar_back, aadharBack);
        editor.commit();
    }


    public HashMap<String, String> getUserDetails() {
        HashMap<String, String> user = new HashMap<String, String>();

        user.put(USER_ID, pref.getString(USER_ID, null));
        user.put(VENDOR_ID, pref.getString(VENDOR_ID, null));
        // user email id
        user.put(EMAIL, pref.getString(EMAIL, ""));
        // user name
        user.put(TIME_STAMP, pref.getString(TIME_STAMP, ""));
        user.put(CONTACT, pref.getString(CONTACT, ""));
        user.put(STATUS, pref.getString(STATUS, ""));
        user.put(FULL_NAME, pref.getString(FULL_NAME, ""));
        user.put(COMPANY_NAME, pref.getString(COMPANY_NAME, ""));
        user.put(ALTERNATE_CONTACT, pref.getString(ALTERNATE_CONTACT, ""));
        user.put(ADDRESS, pref.getString(ADDRESS, ""));
        user.put(CITY, pref.getString(CITY, ""));
        user.put(STATE, pref.getString(STATE, ""));
        user.put(PINCODE, pref.getString(PINCODE, ""));
        user.put(ACCOUNT_NUMBER, pref.getString(ACCOUNT_NUMBER, ""));
        user.put(BENIFICIARY_NAME, pref.getString(BENIFICIARY_NAME, ""));
        user.put(BANK_NAME, pref.getString(BANK_NAME, ""));
        user.put(BANK_BRANCH, pref.getString(BANK_BRANCH, ""));
        user.put(GST_NUMBER, pref.getString(GST_NUMBER, ""));

        user.put(IFSC_CODE, pref.getString(IFSC_CODE, ""));
        user.put(UPIID, pref.getString(UPIID, ""));
        user.put(Adhaar_front, pref.getString(Adhaar_front, ""));
        user.put(Adhaar_back, pref.getString(Adhaar_back, ""));
        user.put(ACCOUNT_TYPE, pref.getString(ACCOUNT_TYPE, ""));
        user.put(PAN_NUMBER, pref.getString(PAN_NUMBER, ""));
        user.put(PAN_ON_NAME, pref.getString(PAN_ON_NAME, ""));
        user.put(DOB, pref.getString(DOB, null));
        user.put(PROFILE_STATUS, pref.getString(PROFILE_STATUS, ""));
        user.put(WALLET_AMOUNT, pref.getString(WALLET_AMOUNT, ""));
        user.put(DIGITAL_CARD, pref.getString(DIGITAL_CARD, ""));
        user.put(TAXI_BILLING, pref.getString(TAXI_BILLING, ""));
        user.put(TAXI_FLEET, pref.getString(TAXI_FLEET, ""));

        user.put(PROFILE_IMAGE,pref.getString(PROFILE_IMAGE,""));
        // return user
        return user;
    }

    public void setBoolean(String PREF_NAME, Boolean val) {
        editor.putBoolean(PREF_NAME, val);
        editor.commit();
    }

    public void logout(Activity context) {
        editor.clear();
        editor.commit();

        Intent logout = new Intent(context, LoginActivity.class);
        // Closing all the Activities
        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        // Add new Flag to start new Activity
        logout.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.finish();
        context.startActivity(logout);
    }

    public void setLogin(String PREF_NAME, Boolean isLogin) {
        editor.putBoolean(PREF_NAME, isLogin);
        editor.commit();
    }

    public boolean isLogin(String PREF_NAME) {
        return pref.getBoolean(PREF_NAME, false);
    }

    public boolean getBoolean(String PREF_NAME) {
        boolean returnCondition = PREF_NAME.equalsIgnoreCase(NOTIFICATION_SOUND);

        return pref.getBoolean(PREF_NAME, returnCondition);
    }

    public void setString(String PREF_NAME, String VAL) {
        editor.putString(PREF_NAME, VAL);
        editor.commit();
    }

    public String getString(String PREF_NAME) {
        if (pref.contains(PREF_NAME)) {
            return pref.getString(PREF_NAME, null);
        }
        return "";
    }


    public void setInt(String PREF_NAME, int VAL) {
        editor.putInt(PREF_NAME, VAL);
        editor.commit();
    }

    public int getInt(String key) {
        if (pref.contains(key)) {
            return pref.getInt(key, 0);
        }
        return 0;
    }


}
