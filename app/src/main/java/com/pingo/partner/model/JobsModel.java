package com.pingo.partner.model;

public class JobsModel {

    private String id;
    private String vendor_id;
    private String city;
    private String job_type;
    private String status;
    private String remark;
    private String created_by;
    private String time_stamp;
    private String alternate_contact;

    public JobsModel() {
    }

    public String getVendor_id() {
        return vendor_id;
    }

    public String getCity() {
        return city;
    }

    public String getJob_type() {
        return job_type;
    }

    public String getRemark() {
        return remark;
    }

    public String getTime_stamp() {
        return time_stamp;
    }

    public String getAlternate_contact() {
        return alternate_contact;
    }

}
