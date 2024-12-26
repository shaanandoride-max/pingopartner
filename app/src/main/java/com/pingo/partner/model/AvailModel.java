package com.pingo.partner.model;

import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;

public class AvailModel {
    private boolean hidecancelclose;
    private String id;
    private String vehicle_id;
    private String vendor_id;
    private String post_by_id;
    private String driver_name;
    private String contact;
    private String alternate_contact;
    private String customer_contact;

    private String cab_no;
    private String cab_img;

    private String d_l_no;
    private String booking_from;
    private String booking_to;
    private String pickup_date;
    private String drop_date;
    private String pickup_time;

    private String accept_time;

    private String cab_type;
    private String trip_type;
    private String time_stamp;
    private String driver_id;
    ////////////////////////
    private String booking_days;
    private String no_of_people;
    private String booking_hrs;

    private String luggage;
    ////////////////////////
    private String cab_id;
    private String price;
    private String admin_commission;
    private String pickup_address;

    private String status;
    private String tax;
    private String distance;

    private String night_charge;
    private String toll_tax;
    private String parking;
    private String extra_price;
    private String remark;

    public boolean isHidecancelclose() {
        return hidecancelclose;
    }

    public void setHidecancelclose(boolean hidecancelclose) {
        this.hidecancelclose = hidecancelclose;
    }

    public String getVehicle_id() {
        return vehicle_id;
    }

    public void setVehicle_id(String vehicle_id) {
        this.vehicle_id = vehicle_id;
    }

    public AvailModel() {
    }

    public String getDriver_name() { return driver_name; }

    public String getCab_no() { return cab_no; }


    public void setNo_of_days(String booking_days) {
        this.booking_days = booking_days;
    }

    public void setNo_of_people(String no_of_people) {
        this.no_of_people = no_of_people;
    }


    public void setBooking_hrs(String booking_hrs) {
        this.booking_hrs = booking_hrs;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setCab_img(String cab_img) {
        this.cab_img = cab_img;
    }


    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getBooking_from() {
        return booking_from;
    }

    public void setBooking_from(String booking_from) {
        this.booking_from = booking_from;
    }

    public String getBooking_to() {
        return booking_to;
    }

    public void setBooking_to(String booking_to) {
        this.booking_to = booking_to;
    }

    public String getPickup_date() {
        return pickup_date;
    }

    public void setPickup_date(String pickup_date) {
        this.pickup_date = pickup_date;
    }

    public void setAccept_Time(String accept_time) {
        this.accept_time = accept_time;
    }


    public String getPickup_time() {
        String pickup_time_ = pickup_time;
        try {
            SimpleDateFormat _24HourSDF = new SimpleDateFormat("HH:mm:ss");
            SimpleDateFormat _12HourSDF = new SimpleDateFormat("hh:mm:ss a");
            Date _24HourDt = _24HourSDF.parse(pickup_time);
            pickup_time_ = (_12HourSDF.format(_24HourDt));
        } catch (Exception e) {
            e.printStackTrace();
        }
        Log.e("TAG", "getpickup_time Before :" + pickup_time + " After : " + pickup_time_);
        return pickup_time_;
    }

    public void setPickup_time(String pickup_time) {
        this.pickup_time = pickup_time;
    }

    public String getCab_type() {
        return cab_type;
    }

    public void setCab_type(String cab_type) {
        this.cab_type = cab_type;
    }

    public String getTrip_type() {
        return trip_type;
    }

    public String getPrice() {
        return price;
    }

    public String getAdmin_commission() {
        return admin_commission;
    }

    public String getPickup_address() {
        return pickup_address;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setLuggage(String luggage) {
        this.luggage = luggage;
    }

    public String getTax() {
        return tax;
    }

    public void setTax(String tax) {
        this.tax = tax;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public void setNight_charge(String night_charge) {
        this.night_charge = night_charge;
    }

    public String getToll_tax() {
        return toll_tax;
    }

    public void setParking(String parking) {
        this.parking = parking;
    }


    public void setExtra_price(String extra_price) {
        this.extra_price = extra_price;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public void setPost_by_id(String post_by_id) {
        this.post_by_id = post_by_id;
    }


}
