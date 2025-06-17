package com.pingo.partner.model;

public class DriverList {
    private String id;
    private String vendor_id;
    private String driver_name;
    private String contact;
    private String alternate_contact;
    private String d_l_no;
    private String status;
    private String adharf, adharb, selfie, dlimage, picture_status, picture_remark,
            aadhar_front_status, aadhar_front_remark, aadhar_back_status, aadhar_back_remark, dl_img_status, dl_img_remark;

    public String getDl_img_remark() {
        return dl_img_remark;
    }

    public void setDl_img_remark(String dl_img_remark) {
        this.dl_img_remark = dl_img_remark;
    }

    public String getAadhar_back_remark() {
        return aadhar_back_remark;
    }

    public void setAadhar_back_remark(String aadhar_back_remark) {
        this.aadhar_back_remark = aadhar_back_remark;
    }

    public String getAadhar_front_remark() {
        return aadhar_front_remark;
    }

    public void setAadhar_front_remark(String aadhar_front_remark) {
        this.aadhar_front_remark = aadhar_front_remark;
    }

    public String getPicture_remark() {
        return picture_remark;
    }

    public void setPicture_remark(String picture_remark) {
        this.picture_remark = picture_remark;
    }

    public String getPicture_status() {
        return picture_status;
    }

    public void setPicture_status(String picture_status) {
        this.picture_status = picture_status;
    }

    public String getAadhar_front_status() {
        return aadhar_front_status;
    }

    public void setAadhar_front_status(String aadhar_front_status) {
        this.aadhar_front_status = aadhar_front_status;
    }

    public String getAadhar_back_status() {
        return aadhar_back_status;
    }

    public void setAadhar_back_status(String aadhar_back_status) {
        this.aadhar_back_status = aadhar_back_status;
    }

    public String getDl_img_status() {
        return dl_img_status;
    }

    public void setDl_img_status(String dl_img_status) {
        this.dl_img_status = dl_img_status;
    }

    public String getAdharf() {
        return adharf;
    }

    public void setAdharf(String adharf) {
        this.adharf = adharf;
    }

    public String getAdharb() {
        return adharb;
    }

    public void setAdharb(String adharb) {
        this.adharb = adharb;
    }

    public String getSelfie() {
        return selfie;
    }

    public void setSelfie(String selfie) {
        this.selfie = selfie;
    }

    public String getDlimage() {
        return dlimage;
    }

    public void setDlimage(String dlimage) {
        this.dlimage = dlimage;
    }

    public DriverList() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getVendor_id() {
        return vendor_id;
    }

    public void setVendor_id(String vendor_id) {
        this.vendor_id = vendor_id;
    }

    public String getDriver_name() {
        return driver_name;
    }

    public void setDriver_name(String driver_name) {
        this.driver_name = driver_name;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getAlternate_contact() {
        return alternate_contact;
    }

    public void setAlternate_contact(String alternate_contact) {
        this.alternate_contact = alternate_contact;
    }

    public String getD_l_no() {
        return d_l_no;
    }

    public void setD_l_no(String d_l_no) {
        this.d_l_no = d_l_no;
    }

    @Override
    public String toString() {
        return "Driver Id: " + id + "\nDriver Name: " + driver_name + "\nContact Number: " + contact + "\nAlternate Number: " + alternate_contact + "\nDl Number: " + d_l_no;
    }
}
