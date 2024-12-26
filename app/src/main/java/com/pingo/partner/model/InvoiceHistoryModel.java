package com.pingo.partner.model;
import java.io.Serializable;

public class InvoiceHistoryModel implements Serializable {
    String id, invoice_id, vendor_id, file_name,file, trip_type,
            invoice_no, pickup_address, drop_address, pickup_date,
            drop_date, cab_type, price, per_km, distance, toll_tax,
            state_tax, waiting_time, waiting_charge, extra_km_travelled,
            extra_charge_per_km, no_of_night_days, driver_allowance, customer_name,
            customer_number, driver_name, vehicle_number, billing_date, customer_email,
            gst, order_no, invoice_status_value, customer_address, parking_charge, created_at, invoice_type;

    public InvoiceHistoryModel(){}

    public String getInvoice_type() {
        return invoice_type;
    }

    public void setInvoice_type(String invoice_type) {
        this.invoice_type = invoice_type;
    }

    public String getTrip_type() {
        return trip_type;
    }

    public void setTrip_type(String trip_type) {
        this.trip_type = trip_type;
    }

    public String getInvoice_no() {
        return invoice_no;
    }

    public void setInvoice_no(String invoice_no) {
        this.invoice_no = invoice_no;
    }

    public String getPickup_address() {
        return pickup_address;
    }

    public void setPickup_address(String pickup_address) {
        this.pickup_address = pickup_address;
    }

    public String getDrop_address() {
        return drop_address;
    }

    public void setDrop_address(String drop_address) {
        this.drop_address = drop_address;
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

    public String getCab_type() {
        return cab_type;
    }

    public void setCab_type(String cab_type) {
        this.cab_type = cab_type;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getPer_km() {
        return per_km;
    }

    public void setPer_km(String per_km) {
        this.per_km = per_km;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public void setToll_tax(String toll_tax) {
        this.toll_tax = toll_tax;
    }

    public String getState_tax() {
        return state_tax;
    }

    public void setState_tax(String state_tax) {
        this.state_tax = state_tax;
    }

    public String getWaiting_time() {
        return waiting_time;
    }

    public void setWaiting_time(String waiting_time) {
        this.waiting_time = waiting_time;
    }

    public String getExtra_km_travelled() {
        return extra_km_travelled;
    }

    public void setExtra_km_travelled(String extra_km_travelled) {
        this.extra_km_travelled = extra_km_travelled;
    }

    public String getExtra_charge_per_km() {
        return extra_charge_per_km;
    }

    public void setExtra_charge_per_km(String extra_charge_per_km) {
        this.extra_charge_per_km = extra_charge_per_km;
    }

    public String getNo_of_night_days() {
        return no_of_night_days;
    }

    public void setNo_of_night_days(String no_of_night_days) {
        this.no_of_night_days = no_of_night_days;
    }

    public String getDriver_allowance() {
        return driver_allowance;
    }

    public void setDriver_allowance(String driver_allowance) {
        this.driver_allowance = driver_allowance;
    }

    public String getCustomer_name() {
        return customer_name;
    }

    public void setCustomer_name(String customer_name) {
        this.customer_name = customer_name;
    }

    public String getCustomer_number() {
        return customer_number;
    }

    public void setCustomer_number(String customer_number) {
        this.customer_number = customer_number;
    }

    public String getDriver_name() {
        return driver_name;
    }

    public void setDriver_name(String driver_name) {
        this.driver_name = driver_name;
    }

    public String getVehicle_number() {
        return vehicle_number;
    }

    public void setVehicle_number(String vehicle_number) {
        this.vehicle_number = vehicle_number;
    }

    public String getBilling_date() {
        return billing_date;
    }

    public void setBilling_date(String billing_date) {
        this.billing_date = billing_date;
    }

    public String getCustomer_email() {
        return customer_email;
    }

    public void setCustomer_email(String customer_email) {
        this.customer_email = customer_email;
    }

    public String getGst() {
        return gst;
    }

    public void setGst(String gst) {
        this.gst = gst;
    }

    public String getOrder_no() {
        return order_no;
    }

    public void setOrder_no(String order_no) {
        this.order_no = order_no;
    }

    public String getInvoice_status_value() {
        return invoice_status_value;
    }

    public void setInvoice_status_value(String invoice_status_value) {
        this.invoice_status_value = invoice_status_value;
    }

    public void setCustomer_address(String customer_address) {
        this.customer_address = customer_address;
    }

    public String getParking_charge() {
        return parking_charge;
    }

    public void setParking_charge(String parking_charge) {
        this.parking_charge = parking_charge;
    }

    public String getFile_name() {
        return file_name;
    }

    public void setFile_name(String file_name) {
        this.file_name = file_name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setInvoice_id(String invoice_id) {
        this.invoice_id = invoice_id;
    }

    public void setVendor_id(String vendor_id) {
        this.vendor_id = vendor_id;
    }

    public String getFile() {
        return file;
    }

    public void setFile(String file) {
        this.file = file;
    }

    public String getCreated_at() {
        return created_at;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }
}
