package com.pingo.partner.adapters;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.pingo.partner.R;
import com.pingo.partner.databinding.ItemNearbyPlaceDesignBinding;
import com.pingo.partner.model.NearByPlacesDataItem;

import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Response;


public class NearByPlacesAdapter extends RecyclerView.Adapter<NearByPlacesAdapter.NBPViewHolder> {
    String TAG = "NearByPlacesAdapterData";
    Context context;
    ArrayList<NearByPlacesDataItem> list;
    String googleAPIKEY;

    public NearByPlacesAdapter(Context context, ArrayList<NearByPlacesDataItem> list, String googleAPIKEY) {
        this.context = context;
        this.list = list;
        this.googleAPIKEY = googleAPIKEY;
    }

    @NonNull
    @Override
    public NearByPlacesAdapter.NBPViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNearbyPlaceDesignBinding binding = ItemNearbyPlaceDesignBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new NBPViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NearByPlacesAdapter.NBPViewHolder holder, @SuppressLint("RecyclerView") int position) {
        NearByPlacesDataItem item = list.get(position);
        ItemNearbyPlaceDesignBinding binding = holder.binding;

        binding.txtName.setText(item.getName());
        binding.txtVicinity.setText(item.getVicinity());

        // Rating
        String rating = item.getRating() != null && !item.getRating().isEmpty() ? "★ " + item.getRating() : "★ N/A";
        if (rating.equalsIgnoreCase("★ N/A")){binding.txtRating.setVisibility(View.GONE);}
        else {binding.txtRating.setText(rating);}

        // Open status
        if (item.getOpen_now() != null && item.getOpen_now().equalsIgnoreCase("true")) {
            binding.contact.setVisibility(View.VISIBLE);
            binding.txtOpenNow.setText("Currently: Open");
            binding.txtOpenNow.setTextColor(ContextCompat.getColor(context, R.color.green));
        } else {
            binding.txtOpenNow.setText("Currently: Closed");
            binding.txtOpenNow.setTextColor(ContextCompat.getColor(context, R.color.red));
        }

        // Types
        if (item.getTypes() != null && !item.getTypes().isEmpty()) {
            binding.txtTypes.setText("Category: " + TextUtils.join(", ", item.getTypes()));
        }

        // Total reviews
        String totalReviews = item.getUser_ratings_total() != null ? item.getUser_ratings_total() : "0";
        binding.txtReviews.setText(totalReviews + " reviews");

        // Coordinates
        if (item.getDistance() != null  && !item.getDistance().isEmpty() && !item.getDistance().equalsIgnoreCase("null")) {
            binding.txtDistance.setText(item.getDistance());
        }else {binding.txtDistance.setVisibility(View.GONE);}

        // Icon
        if (item.getIcon() != null && !item.getIcon().isEmpty()) {
            Glide.with(context)
                    .load(item.getIcon())
                    .placeholder(R.drawable.location) // Add your placeholder drawable
                    .into(binding.imgIcon);
        }

        /*holder.binding.contact.setOnClickListener(v -> {
            String placeId = list.get(position).getPlace_id();
            String url = "https://maps.googleapis.com/maps/api/place/details/json" +
                    "?place_id=" + placeId +
                    "&fields=formatted_phone_number" +
                    "&key=" + googleAPIKEY;

            OkHttpClient client = new OkHttpClient();
            okhttp3.Request request = new okhttp3.Request.Builder().url(url).build();

            client.newCall(request).enqueue(new okhttp3.Callback() {
                @Override
                public void onFailure(@NotNull Call call, @NotNull IOException e) {
                    e.printStackTrace();
                    new Handler(Looper.getMainLooper()).post(() ->
                            Toast.makeText(context, "Failed to fetch phone number", Toast.LENGTH_SHORT).show()
                    );
                }

                @Override
                public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        try {
                            JSONObject jsonObject = new JSONObject(responseData);
                            JSONObject result = jsonObject.optJSONObject("result");
                            if (result != null) {
                                String phoneNumber = result.optString("formatted_phone_number");
                                if (!phoneNumber.isEmpty()) {
                                    Intent intent = new Intent(Intent.ACTION_DIAL);
                                    intent.setData(Uri.parse("tel:" + phoneNumber));
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    context.startActivity(intent);
                                } else {
                                    showToast("Phone number not available");
                                }
                            } else {
                                showToast("No contact info found");
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            showToast("Error parsing response");
                        }
                    }
                }

                private void showToast(String msg) {
                    new Handler(Looper.getMainLooper()).post(() ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    );
                }
            });
        });*/

        String placeId = list.get(position).getPlace_id();
        String url = "https://maps.googleapis.com/maps/api/place/details/json" +
                "?place_id=" + placeId +
                "&fields=formatted_phone_number" +
                "&key=" + googleAPIKEY;

        OkHttpClient client = new OkHttpClient();
        okhttp3.Request request = new okhttp3.Request.Builder().url(url).build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(@NotNull Call call, @NotNull IOException e) {
                e.printStackTrace();
                new Handler(Looper.getMainLooper()).post(() -> {
                    Log.d(TAG, "Failed to fetch phone number of placeId: " + placeId + " Place: " + item.getName());
                    binding.contact.setVisibility(View.GONE);
                });
            }

            @Override
            public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    try {
                        JSONObject jsonObject = new JSONObject(responseData);
                        JSONObject result = jsonObject.optJSONObject("result");
                        String phoneNumber = (result != null) ? result.optString("formatted_phone_number") : "";

                        new Handler(Looper.getMainLooper()).post(() -> {
                            if (!phoneNumber.isEmpty()) {
                                binding.contact.setVisibility(View.VISIBLE);
                                list.get(position).setContactNumber(phoneNumber);
                            } else {
                                Log.d(TAG, "Phone number not available");
                                binding.contact.setVisibility(View.GONE);
                            }
                        });
                    } catch (JSONException e) {
                        e.printStackTrace();
                        new Handler(Looper.getMainLooper()).post(() -> {
                            Log.d(TAG, "Error parsing response to get number");
                            binding.contact.setVisibility(View.GONE);
                        });
                    }
                } else {
                    new Handler(Looper.getMainLooper()).post(() -> binding.contact.setVisibility(View.GONE));
                }
            }
        });


        holder.binding.contact.setOnClickListener(v -> {
            if (item.getContactNumber() != null &&  !item.getContactNumber().trim().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + item.getContactNumber()));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            } else {
                Toast.makeText(context, "Phone number not available", Toast.LENGTH_SHORT).show();
            }
        });


        holder.binding.getRoot().setOnClickListener(v -> {
            String lat = item.getLat();
            String lng = item.getLng();
            if (lat != null && lng != null) {
                String uri = "geo:" + lat + "," + lng + "?q=" + lat + "," + lng + "(" + Uri.encode(item.getName()) + ")";
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                mapIntent.setPackage("com.google.android.apps.maps");
                try {
                    context.startActivity(mapIntent);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(context, "Google Maps not installed", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(context, "Location not available", Toast.LENGTH_SHORT).show();
            }
        });

    }


    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class NBPViewHolder extends RecyclerView.ViewHolder {
        ItemNearbyPlaceDesignBinding binding;
        public NBPViewHolder(ItemNearbyPlaceDesignBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
