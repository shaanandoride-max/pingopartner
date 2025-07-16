package com.pingo.partner.model;

public class ChatItemModel {
    String id, booking_id, sender_id, reciver_id, msg, file, view_id, created_at, assign_price, assign_commission;

    public String getAssign_price() {
        return assign_price;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setBooking_id(String booking_id) {
        this.booking_id = booking_id;
    }

    public void setSender_id(String sender_id) {
        this.sender_id = sender_id;
    }

    public String getReciver_id() {
        return reciver_id;
    }

    public void setReciver_id(String reciver_id) {
        this.reciver_id = reciver_id;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public void setFile(String file) {
        this.file = file;
    }

    public String getView_id() {
        return view_id;
    }

    public void setView_id(String view_id) {
        this.view_id = view_id;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }

    public void setAssign_price(String assign_price) {
        this.assign_price = assign_price;
    }

    public String getAssign_commission() {
        return assign_commission;
    }

    public void setAssign_commission(String assign_commission) {
        this.assign_commission = assign_commission;
    }

    public String getBooking_id() {
        return booking_id;
    }

    public String getSender_id() {
        return sender_id;
    }

    public String getMsg() {
        return msg;
    }

    public String getFile() {
        return file;
    }

    public String getCreated_at() {
        return created_at;
    }

}
