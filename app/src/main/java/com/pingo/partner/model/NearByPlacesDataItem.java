package com.pingo.partner.model;

import java.util.ArrayList;

public class NearByPlacesDataItem {
    String name, vicinity, geometry, lat, lng, place_id, rating, user_ratings_total,
            opening_hours, open_now, business_status, icon, photo_reference, distance, contactNumber;

    float distanceValue;

    ArrayList<String> types;

    public NearByPlacesDataItem() {}

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public float getDistanceValue() {
        return distanceValue;
    }

    public void setDistanceValue(float distanceValue) {
        this.distanceValue = distanceValue;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public String getPhoto_reference() {
        return photo_reference;
    }

    public void setPhoto_reference(String photo_reference) {
        this.photo_reference = photo_reference;
    }

    public ArrayList<String> getTypes() {
        return types;
    }

    public void setTypes(ArrayList<String> types) {
        this.types = types;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVicinity() {
        return vicinity;
    }

    public void setVicinity(String vicinity) {
        this.vicinity = vicinity;
    }

    public String getGeometry() {
        return geometry;
    }

    public void setGeometry(String geometry) {
        this.geometry = geometry;
    }

    public String getLat() {
        return lat;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }

    public String getLng() {
        return lng;
    }

    public void setLng(String lng) {
        this.lng = lng;
    }

    public String getPlace_id() {
        return place_id;
    }

    public void setPlace_id(String place_id) {
        this.place_id = place_id;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public String getUser_ratings_total() {
        return user_ratings_total;
    }

    public void setUser_ratings_total(String user_ratings_total) {
        this.user_ratings_total = user_ratings_total;
    }

    public String getOpening_hours() {
        return opening_hours;
    }

    public void setOpening_hours(String opening_hours) {
        this.opening_hours = opening_hours;
    }

    public String getOpen_now() {
        return open_now;
    }

    public void setOpen_now(String open_now) {
        this.open_now = open_now;
    }

    public String getBusiness_status() {
        return business_status;
    }

    public void setBusiness_status(String business_status) {
        this.business_status = business_status;
    }
}


/*

Common Fields from results[]:
name – The name of the place (e.g. "Shell Petrol Pump").

vicinity – A human-readable address (e.g. "NH 72, Dehradun").

geometry.location.lat & geometry.location.lng – Exact latitude & longitude.

place_id – Unique ID for this place (used for Place Details or deep linking).

icon – URL of the place's icon.

photos[] – Array of photo metadata (used to fetch place images).

rating – Average user rating (float, e.g. 4.3).

user_ratings_total – Total number of user reviews.

types[] – Categories of the place (e.g. ["gas_station", "point_of_interest"]).

opening_hours.open_now – Whether the place is currently open (Boolean).

business_status – Operational status (e.g., "OPERATIONAL", "CLOSED_TEMPORARILY").

JSON response data set
{
        "name": "Indian Oil Petrol Pump",
        "vicinity": "Rajpur Rd, Dehradun",
        "geometry": {
        "location": {
        "lat": 30.3456,
        "lng": 78.0431
        }
        },
        "place_id": "abc123xyz",
        "rating": 4.2,
        "user_ratings_total": 123,
        "opening_hours": {
        "open_now": true
        },
        "business_status": "OPERATIONAL"
        }


 ________________ General & Essential __________
accounting, atm, bank, beauty_salon, bicycle_store, book_store, bus_station,
car_dealer, car_rental, car_repair, car_wash, church, city_hall, clothing_store,
convenience_store, courthouse, dentist, doctor, electrician, electronics_store,
 embassy, fire_station, florist, funeral_home, furniture_store, gas_station, gym,
  hair_care, hardware_store, hindu_temple, home_goods_store, hospital,
  insurance_agency, jewelry_store, laundry, lawyer, library, liquor_store,
  local_government_office, locksmith, mosque, movie_rental, movie_theater,
   moving_company, museum, night_club, painter, park, parking, pet_store,
   pharmacy, physiotherapist, plumber, police, post_office, real_estate_agency,
   restaurant, roofing_contractor, rv_park, school, shoe_store, shopping_mall, spa,
   stadium, storage, store, subway_station, supermarket, synagogue, taxi_stand,
   train_station, transit_station, travel_agency, university, veterinary_care, zoo

           */

