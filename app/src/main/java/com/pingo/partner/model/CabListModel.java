package com.pingo.partner.model;

public class CabListModel {
    private String id;
    private String type;
    private String cab_name;
    private String rc_no;
    private String rc_image,rc_back,carfront,carback;
    private String ins_number;
    private String cab_status, cab_img_status, cab_img_remark, cab_back_img_status, cab_back_img_remark,
            rc_img_status, rc_img_remark, rc_img_back_status, rc_img_back_remark;

    public String getRc_img_back_remark() {
        return rc_img_back_remark;
    }

    public void setRc_img_back_remark(String rc_img_back_remark) {
        this.rc_img_back_remark = rc_img_back_remark;
    }

    public String getRc_img_remark() {
        return rc_img_remark;
    }

    public void setRc_img_remark(String rc_img_remark) {
        this.rc_img_remark = rc_img_remark;
    }

    public String getCab_back_img_remark() {
        return cab_back_img_remark;
    }

    public void setCab_back_img_remark(String cab_back_img_remark) {
        this.cab_back_img_remark = cab_back_img_remark;
    }

    public String getCab_img_remark() {
        return cab_img_remark;
    }

    public void setCab_img_remark(String cab_img_remark) {
        this.cab_img_remark = cab_img_remark;
    }

    public String getCab_img_status() {
        return cab_img_status;
    }

    public void setCab_img_status(String cab_img_status) {
        this.cab_img_status = cab_img_status;
    }

    public String getCab_back_img_status() {
        return cab_back_img_status;
    }

    public void setCab_back_img_status(String cab_back_img_status) {
        this.cab_back_img_status = cab_back_img_status;
    }

    public String getRc_img_status() {
        return rc_img_status;
    }

    public void setRc_img_status(String rc_img_status) {
        this.rc_img_status = rc_img_status;
    }

    public String getRc_img_back_status() {
        return rc_img_back_status;
    }

    public void setRc_img_back_status(String rc_img_back_status) {
        this.rc_img_back_status = rc_img_back_status;
    }

    public String getRc_back() {
        return rc_back;
    }

    public void setRc_back(String rc_back) {
        this.rc_back = rc_back;
    }

    public String getRc_image() {
        return rc_image;
    }

    public void setRc_image(String rc_image) {
        this.rc_image = rc_image;
    }

    public String getCarfront() {
        return carfront;
    }

    public void setCarfront(String carfront) {
        this.carfront = carfront;
    }

    public String getCarback() {
        return carback;
    }

    public void setCarback(String carback) {
        this.carback = carback;
    }

    public String getIns_number() {
        return ins_number;
    }

    public void setIns_number(String ins_number) {
        this.ins_number = ins_number;
    }

    public String getCab_name() {
        return cab_name;
    }

    public void setCab_name(String cab_name) {
        this.cab_name = cab_name;
    }

    public String getRc_no() {
        return rc_no;
    }

    public void setRc_no(String rc_no) {
        this.rc_no = rc_no;
    }

    public CabListModel() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "Cab Id: " + id + "\nModel: " + cab_name + "\nType: " + type + "\nRc Number: " + rc_no + "\nInsurance Number: " + ins_number;
    }

    public String getCab_status() {
        return cab_status;
    }

    public void setCab_status(String cab_status) {
        this.cab_status = cab_status;
    }
}
