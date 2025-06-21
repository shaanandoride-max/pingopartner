package com.pingo.partner.model;

public class MembershipModel {
    String id, plan_id;
    String price;
    String membership_name;
    String duration;
    String status;
    String description;
    String gst_amount;
    String gst_status;

    public MembershipModel() {
    }

    public String getPlan_id() {
        return plan_id;
    }

    public void setPlan_id(String plan_id) {
        this.plan_id = plan_id;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getStatus() {
        return status;
    }

    public String getDuration() {
        return duration;
    }

    public String getGst_amount() {
        return gst_amount;
    }

    public void setGst_amount(String gst_amount) {
        this.gst_amount = gst_amount;
    }

    public String getGst_status() {
        return gst_status;
    }

    public void setGst_status(String gst_status) {
        this.gst_status = gst_status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }


    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getMembership_name() {
        return membership_name;
    }

    public void setMembership_name(String membership_name) {
        this.membership_name = membership_name;
    }

    public String getduration() {
        return duration;
    }

    public void setduration(String duration) {
        this.duration = duration;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String[] getDescription() {
        String[] splited = description.split("/");
        return splited;
    }

    public void setDescription(String description) {
        this.description = description;
    }

}

