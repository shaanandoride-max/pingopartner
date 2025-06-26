package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.libraries.places.api.Places;
import com.pingo.partner.R;
import com.pingo.partner.adapters.NearByPlacesAdapter;
import com.pingo.partner.databinding.ActivityNearPlacesBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.NearByPlacesDataItem;
import com.pingo.partner.util.BaseUrl;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Response;

public class NearPlaces extends AppCompatActivity {
    String TAG = "NearPlacesData";

    ActivityNearPlacesBinding binding;

    private String googleAPIKEY;

    NearByPlacesAdapter nearByPlacesAdapter;
    ArrayList<NearByPlacesDataItem> nearbyPlacesList = new ArrayList<>();
    String service_type = "", service_type_title = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNearPlacesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = findViewById(R.id.toolbar);
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

            String tittle = "Near Places";
            try {
                tittle = getIntent().getStringExtra("service_tittle");
                service_type = getIntent().getStringExtra("service_type");
                service_type_title = getIntent().getStringExtra("service_type_title");
                binding.tittle.setText(service_type_title + " Near by..");
                Log.d(TAG, "service_tittle: "+tittle+ " service_type_title: "+service_type_title + " service_type: " +service_type);
            } catch (Exception e) {
//                throw new RuntimeException(e);
                Log.d(TAG, "intent values: " + e);
            }

            getSupportActionBar().setTitle(tittle);
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onBackPressed();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            Log.d(TAG, "Exception: " + e);
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        getGoogleApiKey();
    }


    private void hideProgressDialog() {
        if (binding.progressBar.getVisibility() == View.VISIBLE) {
            binding.progressBar.setVisibility(View.GONE);
        }
    }

    private void showProgressDialog() {
        if (binding.progressBar.getVisibility() != View.VISIBLE) {
            binding.progressBar.setVisibility(View.GONE);
        }
    }

    private void getGoogleApiKey() {
        showProgressDialog();
        Volley.newRequestQueue(this).add(new StringRequest(Request.Method.POST,
                BaseUrl.GOOGLE_API_KEY , response -> {
            try {
                JSONObject jsonObject = new JSONObject(response);
                googleAPIKEY = jsonObject.optString("msg");
                Log.d(TAG, "Google API Key:- "+ googleAPIKEY);
                //intialize places
                Places.initialize(getApplicationContext(), googleAPIKEY);

                nearByPlacesAdapter = new NearByPlacesAdapter(NearPlaces.this, nearbyPlacesList, googleAPIKEY);
                binding.nearByDataRecyclerView.setAdapter(nearByPlacesAdapter);

                fetchNearbyPlaces(Double.parseDouble(Constant.getString(NearPlaces.this, Session.USER_LOCATION_LATITUDE)),
                        Double.parseDouble(Constant.getString(NearPlaces.this, Session.USER_LOCATION_LONGITUDE)),
                        service_type, 5, googleAPIKEY);

            } catch (Exception e) {
                updateView();
                hideProgressDialog();
                e.printStackTrace();
                Log.d(TAG, "getGoogleApiKey Exception: " + e);
            }
        }, error -> {
            updateView();
            hideProgressDialog();
            error.printStackTrace();
            Log.d(TAG, "Volley Error: " + error.getMessage());
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("get_google_api_key", "0");  // Add your param here
                Log.d(TAG, "getGoogleApiKey params: " + params);
                return params;
            }
        }).setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
    }

    public void fetchNearbyPlaces(double latitude, double longitude, String placeType, int radiusKm, String apiKey) {
        Log.d(TAG, "fetchNearbyPlaces Run");
        nearbyPlacesList.clear();
        nearByPlacesAdapter.notifyDataSetChanged();
        int radiusMeters = radiusKm * 1000; // Convert km to meters
        String url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json" +
                "?location=" + latitude + "," + longitude +
                "&radius=" + radiusMeters +
                "&type=" + placeType +
                "&key=" + apiKey;

        OkHttpClient client = new OkHttpClient();
        okhttp3.Request request = new okhttp3.Request.Builder().url(url).build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(@NotNull Call call, @NotNull IOException e) {
                Log.d(TAG, "fetchNearbyPlaces onFailure: " + e);
                e.printStackTrace();
                updateView();
            }

            @Override
            public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    Log.d(TAG, "fetchNearbyPlaces response: " + responseData);
                    runOnUiThread(() -> {
                        try {
                            JSONObject jsonObject = new JSONObject(responseData);
                            JSONArray results = jsonObject.getJSONArray("results");

                            Location userLocation = new Location("");
                            userLocation.setLatitude(latitude);
                            userLocation.setLongitude(longitude);

                            for (int i = 0; i < results.length(); i++) {
                                JSONObject place = results.getJSONObject(i);
                                NearByPlacesDataItem item = new NearByPlacesDataItem();

                                item.setName(place.optString("name"));
                                item.setVicinity(place.optString("vicinity"));
                                item.setPlace_id(place.optString("place_id"));
                                item.setRating(place.optString("rating"));
                                item.setUser_ratings_total(place.optString("user_ratings_total"));
                                item.setBusiness_status(place.optString("business_status"));
                                item.setIcon(place.optString("icon"));

                                JSONObject geometry = place.optJSONObject("geometry");
                                if (geometry != null) {
                                    JSONObject location = geometry.optJSONObject("location");
                                    if (location != null) {
                                        String latStr = location.optString("lat");
                                        String lngStr = location.optString("lng");
                                        item.setLat(latStr);
                                        item.setLng(lngStr);

                                        // Compute distance
                                        if (!latStr.isEmpty() && !lngStr.isEmpty()) {
                                            double lat = Double.parseDouble(latStr);
                                            double lng = Double.parseDouble(lngStr);
                                            Location placeLocation = new Location("");
                                            placeLocation.setLatitude(lat);
                                            placeLocation.setLongitude(lng);

                                            float distanceInMeters = userLocation.distanceTo(placeLocation);
                                            float distanceInKm = distanceInMeters / 1000f;
                                            item.setDistanceValue(distanceInKm); // save for sorting
                                            String distanceFormatted = String.format(Locale.getDefault(), "%.2f km", distanceInKm);
                                            item.setDistance(distanceFormatted); // save for display
                                        }
                                    }
                                }

                                // types[]
                                JSONArray typesArray = place.optJSONArray("types");
                                if (typesArray != null) {
                                    ArrayList<String> typesList = new ArrayList<>();
                                    for (int j = 0; j < typesArray.length(); j++) {
                                        typesList.add(typesArray.optString(j));
                                    }
                                    item.setTypes(typesList); // add setter in model
                                }

                                // opening_hours
                                JSONObject openingHours = place.optJSONObject("opening_hours");
                                if (openingHours != null) {
                                    item.setOpening_hours(openingHours.toString());
                                    item.setOpen_now(openingHours.optString("open_now"));
                                }

                                // photos[]
                                JSONArray photos = place.optJSONArray("photos");
                                if (photos != null && photos.length() > 0) {
                                    JSONObject photo = photos.optJSONObject(0);
                                    if (photo != null) {
                                        item.setPhoto_reference(photo.optString("photo_reference")); // add setter
                                    }
                                }

                                nearbyPlacesList.add(item);
                                Log.d(TAG, item.getName() + " - " + item.getVicinity());
                            }

                            nearbyPlacesList.sort(Comparator.comparingDouble(NearByPlacesDataItem::getDistanceValue));

                            // TODO: Pass nearbyPlacesList to adapter

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Log.d(TAG, "fetchNearbyPlaces error: " + e);
                        }

                        updateView();
                    });
                }else {
                    updateView();
                }
            }
        });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void updateView(){
        hideProgressDialog();
        if (nearbyPlacesList.isEmpty()){
            binding.emptyLayout.setVisibility(View.VISIBLE);
            binding.dataLayout.setVisibility(View.GONE);
        }else {
            nearByPlacesAdapter.notifyDataSetChanged();
            binding.emptyLayout.setVisibility(View.GONE);
            binding.dataLayout.setVisibility(View.VISIBLE);
        }
    }
}