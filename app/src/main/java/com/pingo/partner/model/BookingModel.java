package com.pingo.partner.model;

import android.util.Log;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

public class BookingModel implements Serializable {
    private String id;
    private String vendor_id;
    private String post_by_id;
    private String driver_name;
    private String contact;
    private String alternate_contact;
    private String customer_contact;
    private String customer_name;
    private String cust_name;
    private String cust_mob;
    private String cab_no;
    private String cab_img;

    private String d_l_no;
    private String booking_from;
    private String booking_type;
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
    private String user_id;

    private String status;
    private String booking_no;
    private String tax;
    private String discount;
    private String distance;
    private String driver_otp;

    private String accepted_vendor;
    private String night_charge;
    private String toll_tax;
    private String parking;
    private String extra_price;
    private String remark;
    private String cab_image;
    private String image;
    private String booking_stops;
    private String drop_add;
    private String drop_time;
    private String driver_allowance;
    private String number_of_passenger;
    private String latitude_from;
    private String longitude_from;
    private String latitude_to;
    private String longitude_to;
    private String message;
    private String created_at;


    // for cabZ values
    private String booking_pick_time;
    private String km_limit;
    private String extra_km_charge;

    private String on_ride;
    private String agent_id;
    private String full_name;

    private String company_name;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String account_no;

    private String benificiary_name;
    private String bank_name;
    private String bank_branch;
    private String ifsc_code;
    private String acc_type;
    private String pan_no;

    private String pan_on_name;
    private String dob;
    private String profile_status;
    private String w_amount;
    private String book_time;

    private String company_booking_type;
    private boolean showAcceptButton;

    private String vendor_name;

    private String vendor_contact;
    private String carrier;
    private String extra_requirement;
    private String pet;
    private String pid;
    private String post_by_name;
    private String chat_btn, call_btn;


    String bookingOwnerType;

    private boolean leadsBooking = false;


    public BookingModel() {
    }

    public void setLatitude_from(String latitude_from) {
        this.latitude_from = latitude_from;
    }

    public void setLongitude_from(String longitude_from) {
        this.longitude_from = longitude_from;
    }

    public String getFull_name() {
        return full_name;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public String getVendor_name() {
        return vendor_name;
    }

    public void setVendor_name(String vendor_name) {
        this.vendor_name = vendor_name;
    }

    public String getCall_btn() {
        return call_btn;
    }

    public void setCall_btn(String call_btn) {
        this.call_btn = call_btn;
    }

    public String getChat_btn() {
        return chat_btn;
    }

    public void setChat_btn(String chat_btn) {
        this.chat_btn = chat_btn;
    }

    public String getPost_by_name() {
        return post_by_name;
    }

    public String getCust_mob() {
        return cust_mob;
    }

    public String getCarrier() {
        return carrier;
    }

    public void setCarrier(String carrier) {
        this.carrier = carrier;
    }

    public String getExtra_requirement() {
        return extra_requirement;
    }

    public void setExtra_requirement(String extra_requirement) {
        this.extra_requirement = extra_requirement;
    }

    public String getPet() {
        return pet;
    }

    public void setPet(String pet) {
        this.pet = pet;
    }

    public String getPid() {
        return pid;
    }

    public String getBookingOwnerType() {
        return bookingOwnerType;
    }

    public void setBookingOwnerType(String bookingOwnerType) {
        this.bookingOwnerType = bookingOwnerType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCreated_at() {
        return created_at;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }

    public void setLeadsBooking(boolean leadsBooking) {
        this.leadsBooking = leadsBooking;
    }

    public String getDriver_name() {
        return driver_name;
    }

    public void setDriver_name(String driver_name) {
        this.driver_name = driver_name;
    }

    public String getCab_no() {
        return cab_no;
    }

    public void setCab_no(String cab_no) {
        this.cab_no = cab_no;
    }


    public String getNo_of_days() {
        return booking_days;
    }

    public void setNo_of_days(String booking_days) {
        this.booking_days = booking_days;
    }

    public String getNo_of_people() {
        return no_of_people;
    }

    public void setNo_of_people(String no_of_people) {
        this.no_of_people = no_of_people;
    }


    public String getBooking_hrs() {
        return booking_hrs;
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

    public String getVendor_id() {
        return vendor_id;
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

    public String getDrop_date() {
        return drop_date;
    }

    public void setDrop_date(String drop_date) {
        this.drop_date = drop_date;
    }

    public String getAccept_Time() {
        return accept_time;
    }

    public void setAccept_Time(String accept_time) {
        this.accept_time = accept_time;
    }


    public String getPickup_time() {
        String pickup_time_ = pickup_time;
        try {
            SimpleDateFormat _24HourSDF = new SimpleDateFormat("HH:mm:ss");
            SimpleDateFormat _12HourSDF = new SimpleDateFormat("hh:mm a");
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

    public void setTrip_type(String trip_type) {
        this.trip_type = trip_type;
    }

    public String getTime_stamp() {
        return time_stamp;
    }

    public String getDriver_id() {
        return driver_id;
    }

    public void setDriver_id(String driver_id) {
        this.driver_id = driver_id;
    }

    public void setCab_id(String cab_id) {
        this.cab_id = cab_id;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getAdmin_commission() {
        return admin_commission;
    }

    public void setAdmin_commission(String admin_commission) {
        this.admin_commission = admin_commission;
    }

    public String getPickup_address() {
        return pickup_address;
    }

    public void setPickup_address(String pickup_address) {
        this.pickup_address = pickup_address;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLuggage() {
        return luggage;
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

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public String getNight_charge() {
        return night_charge;
    }

    public void setNight_charge(String night_charge) {
        this.night_charge = night_charge;
    }

    public String getToll_tax() {
        return toll_tax;
    }

    public void setToll_tax(String toll_tax) {
        this.toll_tax = toll_tax;
    }

    public String getParking() {
        return parking;
    }

    public void setParking(String parking) {
        this.parking = parking;
    }


    public String getExtra_price() {
        return extra_price;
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

    public String getPost_by_id() {
        return post_by_id;
    }


    public void setCustomer_contact(String customer_contact) {
        this.customer_contact = customer_contact;
    }

    public String getCustomer_contact() {
        return customer_contact;
    }


    String bid_by = "";
    String admin_bid_price = "";
    String rc_no = "";
    String bidding_id = "";
    String bidding_price = "";

    public String getBidding_id() {
        return bidding_id;
    }

    public String getCab_image() {
        return cab_image;
    }

    public void setCab_image(String cab_image) {
        this.cab_image = cab_image;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getBooking_type() {
        return booking_type;
    }

    public void setBooking_type(String booking_type) {
        this.booking_type = booking_type;
    }

    public String getAccept_time() {
        return accept_time;
    }

    public void setAccept_time(String accept_time) {
        this.accept_time = accept_time;
    }

    public String getBooking_days() {
        return booking_days;
    }

    public void setBooking_days(String booking_days) {
        this.booking_days = booking_days;
    }

    public String getBooking_stops() {
        return booking_stops;
    }

    public void setBooking_stops(String booking_stops) {
        this.booking_stops = booking_stops;
    }

    public String getDrop_add() {
        return drop_add;
    }

    public String getDriver_allowance() {
        return driver_allowance;
    }

    public String getLatitude_from() {
        return latitude_from;
    }

    public String getLongitude_from() {
        return longitude_from;
    }

    public String getLatitude_to() {
        return latitude_to;
    }

    public String getLongitude_to() {
        return longitude_to;
    }

}
