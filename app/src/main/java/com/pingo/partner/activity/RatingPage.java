package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.pingo.partner.R;
import com.pingo.partner.activity.postbookings.PostBookingDetail;
import com.pingo.partner.databinding.ActivityRatingPageBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;

import org.json.JSONException;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class RatingPage extends AppCompatActivity {
    String TAG = "RatingPageData";
    ActivityRatingPageBinding binding;
    String activityName;
    private ProgressDialog progressDialog;

    BookingModel bookingModel;

    String selectedOptions = "";
    private Toolbar toolbar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRatingPageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        toolbar = findViewById(R.id.toolbar);

        try {
            setSupportActionBar(toolbar);
            Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.setNavigationIcon(R.drawable.arrow_back_icon);
            getSupportActionBar().setTitle("Rating");
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    back();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

        activityName = getIntent().getStringExtra("activityName");
        bookingModel = (BookingModel) Objects.requireNonNull(getIntent().getSerializableExtra("bookingData"));

        createProgressDialog();

        setOptionSelection(binding.option1);
        setOptionSelection(binding.option2);
        setOptionSelection(binding.option3);
        setOptionSelection(binding.option4);

        binding.ratingBar.setRating(5);

        // Set the Submit button behavior
        binding.submitButton.setOnClickListener(v -> {

            if (selectedOptions.isEmpty()) {
                Toast.makeText(this, "Please select at least one option", Toast.LENGTH_SHORT).show();
                return;
            }

            float rating = binding.ratingBar.getRating();
            String comment = binding.commentBox.getText().toString();
            // Save the rating and comment as needed (e.g., send to server or save locally)
            saveRatingAndComment(rating, comment);

        });

    }

    private void setOptionSelection(TextView textView) {
        textView.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View v) {
                if (selectedOptions.contains(textView.getText().toString().trim())) {
                    selectedOptions = selectedOptions.replace(textView.getText().toString().trim(), "");
                    textView.setBackground(getResources().getDrawable(R.drawable.rating_box_unselect));
                    textView.setTextColor(getColor(R.color.black));
                } else {
                    selectedOptions = selectedOptions + " " + textView.getText().toString().trim();
                    textView.setBackground(getResources().getDrawable(R.drawable.rating_box_select));
                    textView.setTextColor(getColor(R.color.white));
                }
            }
        });
    }

    private void saveRatingAndComment(float rating, String comment) {
        showProgressDialog();
        // Implement your method to save or send the rating and comment
        Log.d(TAG, "Rating: " + rating + ", Comment: " + comment);

        String tag_json_obj = "json_showRatingDialog_req";
        Map<String, String> params = new HashMap<>();
        params.put("save_rating_status", "anything");
        params.put("review_by_vendor", Constant.getString(getApplicationContext(), Session.VENDOR_ID));
        params.put("vendor_id", bookingModel.getPost_by_id());
        params.put("rating", String.valueOf(rating));
        params.put("user_experience", selectedOptions);
        params.put("msg", comment);
        Log.e(TAG, "getActive: params : " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.VENDOR_RATING, params,
                response -> {
                    Log.e(TAG, "setVendorAppVersion: " + response);

                    completeride();

                    /*try {
                        ratingStatus = response.getBoolean("status");
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }*/

                }, error -> {
            Log.e("Volley", "" + error);
            Toast.makeText(this, "Unable to complete booking", Toast.LENGTH_SHORT).show();
            hideProgressDialog();
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void createProgressDialog() {
        if (progressDialog == null) {
            progressDialog = new ProgressDialog(RatingPage.this);
            progressDialog.setTitle("Getting Data");
            progressDialog.setMessage("Please Wait...");
            progressDialog.setCancelable(false);
            progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        }
    }

    private void hideProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    private void showProgressDialog() {
        if (progressDialog != null && !progressDialog.isShowing()) {
            progressDialog.show();
        }
    }

    private void completeride() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();

        params.put("status", "completed");
        params.put("booking_id", bookingModel.getId());
        Log.d(TAG, "params" + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.COMPLETE_RIDE, params, response -> {
            Log.d(TAG, response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    Constant.showToast(RatingPage.this, "Completed Successfully!", 1);
                    Constant.showToast(RatingPage.this, "Completed Successfully!", 1);
                    Intent myIntent = new Intent(RatingPage.this, MainActivity.class);
                    startActivity(myIntent);
                    finish();
                } else {
                    Constant.showToast(RatingPage.this, "Something Went Wrong Try Again", 1);
                }
                hideProgressDialog();
            } catch (JSONException e) {
                Constant.showToast(RatingPage.this, "Something Went Wrong Try Again", 1);
                //
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            Log.d(TAG, "Volley Error: " + error.getMessage());
            hideProgressDialog();
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(RatingPage.this, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        back();
    }

    public void back() {
        Intent detailsPage = new Intent(RatingPage.this, BookingDetail.class);
        if (activityName.equalsIgnoreCase("post")) {
            detailsPage = new Intent(RatingPage.this, PostBookingDetail.class);
            detailsPage.putExtra("booking_id", getIntent().getStringExtra("booking_id"));
            detailsPage.putExtra("booking_type", getIntent().getStringExtra("booking_type"));
        } else {
            detailsPage.putExtra("activityName", activityName);
            detailsPage.putExtra("bookingData", bookingModel);
        }
        finish();
        startActivity(detailsPage);
    }
}