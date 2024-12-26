package com.pingo.partner.model;

public class VendorListItemModel {

    String id, booking_id, sender_id, reciver_id, msg, file, view_id, post_by_booking,
            created_at, contact, full_name, profile, pickup_date, post_by_id;

    public VendorListItemModel(){}


    public String getPickup_date() {
        return pickup_date;
    }

    public void setPickup_date(String pickup_date) {
        this.pickup_date = pickup_date;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBooking_id() {
        return booking_id;
    }

    public void setBooking_id(String booking_id) {
        this.booking_id = booking_id;
    }

    public String getSender_id() {
        return sender_id;
    }

    public void setSender_id(String sender_id) {
        this.sender_id = sender_id;
    }

    public void setReciver_id(String reciver_id) {
        this.reciver_id = reciver_id;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public void setFile(String file) {
        this.file = file;
    }

    public void setView_id(String view_id) {
        this.view_id = view_id;
    }

    public void setPost_by_booking(String post_by_booking) {
        this.post_by_booking = post_by_booking;
    }

    public String getCreated_at() {
        return created_at;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getFull_name() {
        return full_name;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public String getPost_by_id() {
        return post_by_id;
    }

    public void setPost_by_id(String post_by_id) {
        this.post_by_id = post_by_id;
    }
}
