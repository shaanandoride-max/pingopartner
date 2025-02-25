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

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setVendor_id(String vendor_id) {
        this.vendor_id = vendor_id;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setJob_type(String job_type) {
        this.job_type = job_type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getCreated_by() {
        return created_by;
    }

    public void setCreated_by(String created_by) {
        this.created_by = created_by;
    }

    public void setTime_stamp(String time_stamp) {
        this.time_stamp = time_stamp;
    }

    public void setAlternate_contact(String alternate_contact) {
        this.alternate_contact = alternate_contact;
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
