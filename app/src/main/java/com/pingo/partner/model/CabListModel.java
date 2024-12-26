package com.pingo.partner.model;

public class CabListModel {
    private String id;
    private String type;
    private String cab_name;
    private String rc_no;
    private String rc_image,rc_back,carfront,carback;
    private String ins_number;
    private String cab_status;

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
