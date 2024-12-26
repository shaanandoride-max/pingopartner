package com.pingo.partner.model;

public class modelNotification
{

    String message;
    String title;
    String date;
    String img;
    String id;
    public modelNotification(String img, String title, String message, String date, String id) {
        this.img = img;
        this.title = title;
        this.message = message;
        this.date= date;
        this.id = id;
    }

    public modelNotification() {
    }
//////////////////////////////////////////////////////////
    public String getImg() { return img; }

    public String getTitle() { return title; }

    public String getMessage() { return message; }

    public String getDate() {
        return date;
    }

    //////////////////////////////////////////////////////////

}
