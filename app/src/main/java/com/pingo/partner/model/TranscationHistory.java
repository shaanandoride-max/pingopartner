package com.pingo.partner.model;

import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;

public class TranscationHistory {
    private String amount;
    private String txn_type;
    private String action;
    private String time;

    public TranscationHistory() {
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getTxn_type() {
        return txn_type;
    }

    public void setTxn_type(String txn_type) {
        this.txn_type = txn_type;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getTime() {
        String pickup_time_ = time;
        try {
            SimpleDateFormat _24HourSDF = new SimpleDateFormat("yyyy-mm-dd HH:mm:ss");
            SimpleDateFormat _12HourSDF = new SimpleDateFormat("yyyy-mm-dd hh:mm:ss-a");
            Date _24HourDt = _24HourSDF.parse(time);
            pickup_time_ = (_12HourSDF.format(_24HourDt));
        } catch (Exception e) {
            e.printStackTrace();
        }
        Log.e("TAG", "getpickup_time Before :" + time + " After : " + pickup_time_);
        return pickup_time_;
    }

    public void setTime(String time) {
        this.time = time;
    }
}
