package com.pingo.partner.model;

public class DonationModel {
    private String dId;
    private String donationId;
    private String image;
    private String description;

    public DonationModel(String dId, String donationId, String image, String description) {
        this.dId = dId;
        this.donationId = donationId;
        this.image = image;
        this.description = description;
    }

    public String getImage() {
        return image;
    }

    public String getDescription() {
        return description;
    }

}
