package com.pingo.partner.model;

public class ChatItemModel {
    String id, booking_id, sender_id, reciver_id, msg, file, view_id, created_at, assign_price;

    public String getAssign_price() {
        return assign_price;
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
