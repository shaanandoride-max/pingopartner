package com.pingo.partner.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import com.google.android.gms.auth.api.phone.SmsRetriever;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.common.api.Status;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MySMSBroadcastReceiver extends BroadcastReceiver {

    private static final String TAG = "SmsBroadcastReceiver";
    OtpReceivedInterface otpReceiveInterface = null;

    public void setOnOtpListeners(OtpReceivedInterface otpReceiveInterface) {
        this.otpReceiveInterface = otpReceiveInterface;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.e("TAG", "onReceive: WORKED"  );
        if (SmsRetriever.SMS_RETRIEVED_ACTION.equals(intent.getAction())) {
            Bundle extras = intent.getExtras();
            Status mStatus = (Status) extras.get(SmsRetriever.EXTRA_STATUS);
            Log.e("TAG", "onReceive: " + mStatus );
            switch (mStatus.getStatusCode()) {
                case CommonStatusCodes.SUCCESS:
                    // Get SMS message contents'
                    String message = (String) extras.get(SmsRetriever.EXTRA_SMS_MESSAGE);
                    Log.e(TAG, "onReceive: failure " + message);
                    if (otpReceiveInterface != null) {
                        if (message != null) {
                            Pattern mPattern = Pattern.compile("(|^)\\d{6}");
                            Matcher mMatcher = mPattern.matcher(message);
                            if (mMatcher.find()) {
                                String otp = mMatcher.group(0);
                                Log.e(TAG, "Final OTP: " + otp);
                                Log.e(TAG, "onReceive: " + otp);
                                otpReceiveInterface.onOtpReceived(otp);
                            } else {
                                //something went wrong
                                Log.e(TAG, "Failed to extract the OTP!! ");
                            }
                        }
                    }
                    break;
                case CommonStatusCodes.TIMEOUT:
                    // Waiting for SMS timed out (5 minutes)
                    Log.e(TAG, "onReceive: failure");
                    if (otpReceiveInterface != null) {
                        otpReceiveInterface.onOtpTimeout();
                    }
                    break;
            }
        }
    }

    public interface OtpReceivedInterface {
        void onOtpReceived(String otp);
        void onOtpTimeout();
    }
}
