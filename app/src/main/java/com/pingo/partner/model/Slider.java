package com.pingo.partner.model;


public class Slider {
    String type, type_id, name, image, contact, banner_url;

    public Slider(String type, String type_id, String name, String image, String banner_url) {
        this.type = type;
        this.type_id = type_id;
        this.name = name;
        this.image = image;
        this.banner_url = banner_url;
    }

    public Slider(String type, String type_id, String name, String image, String contact, String banner_url) {
        this.type = type;
        this.type_id = type_id;
        this.name = name;
        this.image = image;
        this.contact = contact;
        this.banner_url = banner_url;
    }

    public String getContact() {
        return contact;
    }

    public String getImage() {
        return image;
    }

    public String getType() {
        return type;
    }

    public String getUrl() {
        return banner_url;
    }
}
