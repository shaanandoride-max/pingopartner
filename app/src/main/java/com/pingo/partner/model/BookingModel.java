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
    private String chat_btn, call_btn, picked, accept_vendor_name, accept_vendor_contact,
            post_vendor_name, post_vendor_contact, direct_pay;

    String bookingOwnerType;

    private boolean leadsBooking = false;


    public BookingModel() {
    }

    public String getDirect_pay() {
        return direct_pay;
    }

    public void setDirect_pay(String direct_pay) {
        this.direct_pay = direct_pay;
    }

    public String getPost_vendor_name() {
        return post_vendor_name;
    }

    public void setPost_vendor_name(String post_vendor_name) {
        this.post_vendor_name = post_vendor_name;
    }

    public String getPost_vendor_contact() {
        return post_vendor_contact;
    }

    public void setPost_vendor_contact(String post_vendor_contact) {
        this.post_vendor_contact = post_vendor_contact;
    }

    public String getAccept_vendor_contact() {
        return accept_vendor_contact;
    }

    public void setAccept_vendor_contact(String accept_vendor_contact) {
        this.accept_vendor_contact = accept_vendor_contact;
    }

    public void setVendor_id(String vendor_id) {
        this.vendor_id = vendor_id;
    }

    public String getAlternate_contact() {
        return alternate_contact;
    }

    public void setAlternate_contact(String alternate_contact) {
        this.alternate_contact = alternate_contact;
    }

    public String getCustomer_name() {
        return customer_name;
    }

    public void setCustomer_name(String customer_name) {
        this.customer_name = customer_name;
    }

    public String getCust_name() {
        return cust_name;
    }

    public void setCust_name(String cust_name) {
        this.cust_name = cust_name;
    }

    public void setCust_mob(String cust_mob) {
        this.cust_mob = cust_mob;
    }

    public String getCab_img() {
        return cab_img;
    }

    public String getD_l_no() {
        return d_l_no;
    }

    public void setD_l_no(String d_l_no) {
        this.d_l_no = d_l_no;
    }

    public void setTime_stamp(String time_stamp) {
        this.time_stamp = time_stamp;
    }

    public String getCab_id() {
        return cab_id;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getBooking_no() {
        return booking_no;
    }

    public void setBooking_no(String booking_no) {
        this.booking_no = booking_no;
    }

    public String getDiscount() {
        return discount;
    }

    public void setDiscount(String discount) {
        this.discount = discount;
    }

    public String getDriver_otp() {
        return driver_otp;
    }

    public void setDriver_otp(String driver_otp) {
        this.driver_otp = driver_otp;
    }

    public String getAccepted_vendor() {
        return accepted_vendor;
    }

    public void setAccepted_vendor(String accepted_vendor) {
        this.accepted_vendor = accepted_vendor;
    }

    public void setDrop_add(String drop_add) {
        this.drop_add = drop_add;
    }

    public String getDrop_time() {
        return drop_time;
    }

    public void setDrop_time(String drop_time) {
        this.drop_time = drop_time;
    }

    public void setDriver_allowance(String driver_allowance) {
        this.driver_allowance = driver_allowance;
    }

    public String getNumber_of_passenger() {
        return number_of_passenger;
    }

    public void setNumber_of_passenger(String number_of_passenger) {
        this.number_of_passenger = number_of_passenger;
    }

    public void setLatitude_to(String latitude_to) {
        this.latitude_to = latitude_to;
    }

    public void setLongitude_to(String longitude_to) {
        this.longitude_to = longitude_to;
    }

    public String getBooking_pick_time() {
        return booking_pick_time;
    }

    public void setBooking_pick_time(String booking_pick_time) {
        this.booking_pick_time = booking_pick_time;
    }

    public String getKm_limit() {
        return km_limit;
    }

    public void setKm_limit(String km_limit) {
        this.km_limit = km_limit;
    }

    public String getExtra_km_charge() {
        return extra_km_charge;
    }

    public void setExtra_km_charge(String extra_km_charge) {
        this.extra_km_charge = extra_km_charge;
    }

    public String getOn_ride() {
        return on_ride;
    }

    public void setOn_ride(String on_ride) {
        this.on_ride = on_ride;
    }

    public String getAgent_id() {
        return agent_id;
    }

    public void setAgent_id(String agent_id) {
        this.agent_id = agent_id;
    }

    public String getCompany_name() {
        return company_name;
    }

    public void setCompany_name(String company_name) {
        this.company_name = company_name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getAccount_no() {
        return account_no;
    }

    public void setAccount_no(String account_no) {
        this.account_no = account_no;
    }

    public String getBenificiary_name() {
        return benificiary_name;
    }

    public void setBenificiary_name(String benificiary_name) {
        this.benificiary_name = benificiary_name;
    }

    public String getBank_name() {
        return bank_name;
    }

    public void setBank_name(String bank_name) {
        this.bank_name = bank_name;
    }

    public String getBank_branch() {
        return bank_branch;
    }

    public void setBank_branch(String bank_branch) {
        this.bank_branch = bank_branch;
    }

    public String getIfsc_code() {
        return ifsc_code;
    }

    public void setIfsc_code(String ifsc_code) {
        this.ifsc_code = ifsc_code;
    }

    public String getAcc_type() {
        return acc_type;
    }

    public void setAcc_type(String acc_type) {
        this.acc_type = acc_type;
    }

    public String getPan_no() {
        return pan_no;
    }

    public void setPan_no(String pan_no) {
        this.pan_no = pan_no;
    }

    public String getPan_on_name() {
        return pan_on_name;
    }

    public void setPan_on_name(String pan_on_name) {
        this.pan_on_name = pan_on_name;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getProfile_status() {
        return profile_status;
    }

    public void setProfile_status(String profile_status) {
        this.profile_status = profile_status;
    }

    public String getW_amount() {
        return w_amount;
    }

    public void setW_amount(String w_amount) {
        this.w_amount = w_amount;
    }

    public String getBook_time() {
        return book_time;
    }

    public void setBook_time(String book_time) {
        this.book_time = book_time;
    }

    public String getCompany_booking_type() {
        return company_booking_type;
    }

    public void setCompany_booking_type(String company_booking_type) {
        this.company_booking_type = company_booking_type;
    }

    public boolean isShowAcceptButton() {
        return showAcceptButton;
    }

    public void setShowAcceptButton(boolean showAcceptButton) {
        this.showAcceptButton = showAcceptButton;
    }

    public String getVendor_contact() {
        return vendor_contact;
    }

    public void setVendor_contact(String vendor_contact) {
        this.vendor_contact = vendor_contact;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public void setPost_by_name(String post_by_name) {
        this.post_by_name = post_by_name;
    }

    public String getAccept_vendor_name() {
        return accept_vendor_name;
    }

    public void setAccept_vendor_name(String accept_vendor_name) {
        this.accept_vendor_name = accept_vendor_name;
    }

    public boolean isLeadsBooking() {
        return leadsBooking;
    }

    public String getBid_by() {
        return bid_by;
    }

    public void setBid_by(String bid_by) {
        this.bid_by = bid_by;
    }

    public String getAdmin_bid_price() {
        return admin_bid_price;
    }

    public void setAdmin_bid_price(String admin_bid_price) {
        this.admin_bid_price = admin_bid_price;
    }

    public String getRc_no() {
        return rc_no;
    }

    public void setRc_no(String rc_no) {
        this.rc_no = rc_no;
    }

    public void setBidding_id(String bidding_id) {
        this.bidding_id = bidding_id;
    }

    public String getBidding_price() {
        return bidding_price;
    }

    public void setBidding_price(String bidding_price) {
        this.bidding_price = bidding_price;
    }

    public String getPicked() {
        return picked;
    }

    public void setPicked(String picked) {
        this.picked = picked;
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
