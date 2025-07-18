package com.pingo.partner.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Application;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.Task;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.play.core.review.ReviewInfo;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.pingo.partner.MultiLanguageApp;
import com.pingo.partner.R;
import com.pingo.partner.activity.postbookings.PostNewRide;
import com.pingo.partner.ads.AdsHelper;
import com.pingo.partner.ads.OpenAds;
import com.pingo.partner.fragments.AcceptedFragment;
import com.pingo.partner.fragments.ChatFragment;
import com.pingo.partner.fragments.CompleteFragment;
import com.pingo.partner.fragments.HomeFragment;
import com.pingo.partner.fragments.NewFragment;
import com.pingo.partner.fragments.RejectFragment;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.onesignal.OneSignal;
import com.pingo.partner.model.InAppNotificationItemModel;
import com.pingo.partner.util.AppSignatureHelper;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.InternetConnection;
import com.pingo.partner.util.LocaleManager;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.reflect.Type;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import de.hdodenhof.circleimageview.CircleImageView;

public class MainActivity extends AppCompatActivity {

    public FragmentManager fm = null;
    public Fragment active;
    public Fragment homeFragment, accecptFragment, rejectFragment, completeFragment, newFragment, chatFragment;
    public boolean homeClicked = false, accecptClicked = false, newClicked = false, rejectClicked = false, completeClicked = false, chatClicked = false;


    Session session;
    BottomNavigationView bottomNavigationView;
    private final Handler timerHandler = new Handler();
    private MainActivity activity;
    private DrawerLayout drawer;
    private ExtendedFloatingActionButton speed_dial_main_activity;
    private int Last_Unseen = 0;
    private int Last_Noti_Unseen = 0;
    private TextView tvLocation;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private LocationCallback locationCallback;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    String notificationNewBookingId = "";
    ArrayList<String> blockVendorsForRating;
    String TAG = "MainActivityData";

    ImageView callList;
    CircleImageView profilePage;

    boolean appOpen, notificationStatus = true;

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            BaseUrl.checkUserLoginKey(TAG, MainActivity.this, Constant.getString(activity, Session.CONTACT), true);
            setNewNotifBadge();
            timerHandler.postDelayed(this, 5000);
        }
    };

    private ReviewManager manager;
    private ReviewInfo reviewInfo;

    private final BottomNavigationView.OnNavigationItemSelectedListener navListner = new BottomNavigationView.OnNavigationItemSelectedListener() {
        @Override
        public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
            speed_dial_main_activity.setVisibility(View.GONE);
//            profilePage.setVisibility(View.GONE);
            switch (menuItem.getItemId()) {
                case R.id.home_menu:
//                    profilePage.setVisibility(View.VISIBLE);
                    speed_dial_main_activity.setVisibility(View.VISIBLE);
                    if (!homeClicked) {
                        fm.beginTransaction().add(R.id.content_frame, homeFragment).show(homeFragment).hide(active).commit();
                        homeClicked = true;
                    } else {
                        if (active != homeFragment) {
                            fm.beginTransaction().show(homeFragment).hide(active).commit();
                        }
                    }
                    active = homeFragment;
                    loadFragment("");
                    return true;

                case R.id.new_menu:
                    loadFragment(activity.getResources().getString(R.string.pending1));
                    if (!newClicked) {
                        fm.beginTransaction().add(R.id.content_frame, newFragment).show(newFragment).hide(active).commit();
                        newClicked = true;
                        session.setInt(Session.LAST_BOOKING_SEEN, Last_Unseen);
                        Log.e("MAIN", "Latest Seen: " + session.getInt(Session.LAST_BOOKING_SEEN));
                        bottomNavigationView.removeBadge(R.id.new_menu);
                    } else {
                        if (active != newFragment) {
                            fm.beginTransaction().show(newFragment).hide(active).commit();
                            session.setInt(Session.LAST_BOOKING_SEEN, Last_Unseen);
                            Log.e("MAIN", "Latest Seen: " + session.getInt(Session.LAST_BOOKING_SEEN));
                            bottomNavigationView.removeBadge(R.id.new_menu);
                        }
                    }
                    active = newFragment;
                    return true;

                case R.id.chat:
//                    menuItem.setChecked(true);
                    loadFragment("Chat");
                    if (!chatClicked) {
                        fm.beginTransaction().add(R.id.content_frame, chatFragment).show(chatFragment).hide(active).commit();
                        chatClicked = true;
                    } else {
                        if (active != chatFragment) {
                            fm.beginTransaction().show(chatFragment).hide(active).commit();
                        }
                    }
                    active = chatFragment;
                    return true;


                case R.id.reel_menu:
                    Toast.makeText(activity, "Under development", Toast.LENGTH_SHORT).show();
                    return true;

                /*case R.id.accept_menu:
                 *//* Intent intent = new Intent(MainActivity.this, AllBookingActivity.class);
                    startActivity(intent);
                    finish();*//*
                    loadFragment(getString(R.string.accept));
                    if (!accecptClicked) {
                        fm.beginTransaction().add(R.id.content_frame, accecptFragment).show(accecptFragment).hide(active).commit();
                        accecptClicked = true;
                    } else {
                        if (active != accecptFragment) {
                            fm.beginTransaction().show(accecptFragment).hide(active).commit();
                        }
                    }
                    active = accecptFragment;
                    return true;*/

                case R.id.nav_profile:
                    Intent intent = new Intent(MainActivity.this, AllBookingActivity.class);
                    startActivity(intent);
                    finish();
                    /*if (drawer.isDrawerOpen(GravityCompat.START)) {
                        drawer.closeDrawer(GravityCompat.START);
                    } else {
                        drawer.openDrawer(GravityCompat.START);
                    }
                    bottomNavigationView.getMenu().findItem(R.id.nav_profile).setChecked(false);*/
                    return true;

            }
            return false;
        }
    };

   /* @Override
    protected void onResume() {
        super.onResume();
        UserStatusChecker.getInstance(this).startChecking(this, Constant.getString(this, Session.CONTACT), "");
    }

    @Override
    protected void onPause() {
        super.onPause();
        UserStatusChecker.getInstance(this).stopChecking();
    }*/

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        activity = this;
        session = new Session(activity);

        try {
            appOpen = getIntent().getBooleanExtra("appOpen", false);
        } catch (Exception e) {
            appOpen = false;
//            throw new RuntimeException(e);
        }

        notificationStatus = Constant.getBoolean(MainActivity.this, Session.NOTIFICATION_STATUS);
        Log.d(TAG, "notificationStatus: " + notificationStatus);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
        checkProfile();

        getDetails(Constant.getString(activity, Session.CONTACT));

        getGoogleApiKey();

        check();
        setVendorActiveState();
        getActive();
        setVendorAppVersion();
        BaseUrl.checkAppVersion(MainActivity.this);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        try {
           /* getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);*/
            getSupportActionBar().setTitle(getResources().getString(R.string.app_name));
        } catch (Exception e) {
            e.printStackTrace();
        }


        tvLocation = findViewById(R.id.textViewLocation);
        callList = findViewById(R.id.callList);

        callList.setOnClickListener(view1 -> {
            Intent forSaleList = new Intent(MainActivity.this, CallListPage.class);
            startActivity(forSaleList);
        });

        setCallListButton();

        speed_dial_main_activity = findViewById(R.id.speed_dial_main_activity);


        // to set navigation button or hamburger icon
        /*ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();*/

        drawer = findViewById(R.id.drawer_layout);
        //In your Activity.java
//        NavigationView mNav = findViewById(R.id.nav_view);
//        mNav.setItemIconTintList(null);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnNavigationItemSelectedListener(navListner);

        fm = getSupportFragmentManager();
        homeFragment = new HomeFragment(speed_dial_main_activity);


        // manage city option in action bar
        ImageView manageCity = findViewById(R.id.manageCity);
//        manageCity.setVisibility(View.VISIBLE);
        manageCity.setOnClickListener(view -> {
            Intent refundIntent = new Intent(MainActivity.this, CityActivity.class);
            startActivity(refundIntent);
            onPause();
        });

        String uLet = Constant.getString(MainActivity.this, Session.USER_LOCATION_LATITUDE);
        String uLng = Constant.getString(MainActivity.this, Session.USER_LOCATION_LONGITUDE);
        String userLocationString = "";
        if (uLet != null && !uLet.isEmpty() && !uLet.equalsIgnoreCase("null") &&
                uLng != null && !uLng.isEmpty() && !uLng.equalsIgnoreCase("null")) {
            userLocationString = BaseUrl.getAddressFromLatLng(MainActivity.this,
                    Double.parseDouble(uLet),
                    Double.parseDouble(uLng));
        }

        if (!userLocationString.isEmpty()) {
            tvLocation.setText(userLocationString);
        }

        tvLocation.setOnClickListener(view -> {
            Dialog dialog = new Dialog(this); // or use getContext() if in Fragment
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_user_location);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.setCancelable(true);

// Find views inside the dialog
            EditText search_address = dialog.findViewById(R.id.search_address);
            AppCompatButton currentBtn = dialog.findViewById(R.id.updateUserCurrentLocation);

            search_address.setFocusable(false);
            search_address.setOnClickListener(v ->

            {
//                sType = "source";
                List<Place.Field> fields = Arrays.asList(Place.Field.ADDRESS, Place.Field.LAT_LNG);
                Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fields)
                        .setCountries(List.of("IN"))
                        .build(MainActivity.this);
                startActivityForResult(intent, 100);

                dialog.dismiss();
            });

// Update location using entered latitude and longitude
            /*updateBtn.setOnClickListener(v -> {
                String lat = latitudeText.getText().toString().trim();
                String lng = longitudeText.getText().toString().trim();
                if (!lat.isEmpty() && !lng.isEmpty()) {
                    String userLocationString = BaseUrl.getAddressFromLatLng(MainActivity.this,
                            Double.parseDouble(lat), Double.parseDouble(lng));
                    tvLocation.setText(userLocationString);

                    Constant.setString(MainActivity.this, Session.USER_LOCATION, userLocationString);
                    Constant.setString(MainActivity.this, Session.USER_LOCATION_LATITUDE, lat);
                    Constant.setString(MainActivity.this, Session.USER_LOCATION_LONGITUDE, lng);

                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Please enter both values", Toast.LENGTH_SHORT).show();
                }
            });*/

// Set location using current location
            currentBtn.setOnClickListener(view1 -> {
                requestLocationUpdates();
                dialog.dismiss();
            });

// Show dialog and set proper dimensions
            dialog.show();
            Window window = dialog.getWindow();
            if (window != null) {
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            }

        });

        // open profile option in action bar
        profilePage = findViewById(R.id.myProfilePage);
        String url = BaseUrl.BASE_URL + session.getUserDetails().get(Session.PROFILE_IMAGE);
        Glide.with(MainActivity.this)
                .load(url)
                .placeholder(R.drawable.user_icon)
                .error(R.drawable.user_icon)
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model,
                                                Target<Drawable> target, boolean isFirstResource) {
                        int padding = (int) TypedValue.applyDimension(
                                TypedValue.COMPLEX_UNIT_DIP, 12, profilePage.getResources().getDisplayMetrics());
                        profilePage.setPadding(padding, padding, padding, padding);

                        // Set black-tinted user_icon
                        Drawable tintedDrawable = AppCompatResources.getDrawable(MainActivity.this, R.drawable.user_icon);
                        if (tintedDrawable != null) {
                            Drawable wrapped = DrawableCompat.wrap(tintedDrawable);
                            DrawableCompat.setTint(wrapped, ContextCompat.getColor(MainActivity.this, android.R.color.black));
                            profilePage.setImageDrawable(wrapped);
                        }
                        return true; // skip Glide's default error drawable
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model,
                                                   Target<Drawable> target, DataSource dataSource,
                                                   boolean isFirstResource) {
                        profilePage.setPadding(0, 0, 0, 0);
//                        profilePage.setBorderColor(ContextCompat.getColor(MainActivity.this, R.color.white));
                        return false;
                    }
                })
                .into(profilePage);


        profilePage.setVisibility(View.VISIBLE);
        profilePage.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, MyProfilePage.class);
            startActivity(intent);
            finish();
        });

        // notification sound
        LinearLayout soundButton = findViewById(R.id.soundLayout);
        FrameLayout button_off_layout = findViewById(R.id.button_off_layout);
        FrameLayout button_on_Layout = findViewById(R.id.button_on_Layout);
        TextView button_on = findViewById(R.id.button_on);
        TextView button_off = findViewById(R.id.button_off);
        ImageView onIcon = findViewById(R.id.onIcon);
        ImageView offIcon = findViewById(R.id.offIcon);

        soundButton.setVisibility(View.VISIBLE);

        if (notificationStatus) {
            button_off_layout.setBackgroundResource(R.drawable.btn_null2);
            button_on_Layout.setBackgroundResource(R.drawable.btn_on);
            button_off.setVisibility(View.GONE);
            offIcon.setVisibility(View.VISIBLE);

            onIcon.setVisibility(View.GONE);
            button_on.setVisibility(View.VISIBLE);
        } else {
            button_off_layout.setBackgroundResource(R.drawable.btn_off);
            button_on_Layout.setBackgroundResource(R.drawable.btn_null1);
            onIcon.setVisibility(View.VISIBLE);
            button_on.setVisibility(View.GONE);

            button_off.setVisibility(View.VISIBLE);
            offIcon.setVisibility(View.GONE);
        }

        soundButton.setOnClickListener(view -> {
            Intent refundIntent = new Intent(MainActivity.this, CityActivity.class);
            startActivity(refundIntent);
            finish();
        });


        /*// Handle the intent when the activity is first created
        if (getIntent() != null && getIntent().hasExtra("open_notification")) {
            openNotification();
        }*/

        /*// Set up OneSignal notification click handler (you can move this setup to Application class if needed)
        OneSignal.setNotificationOpenedHandler(new OneSignal.OSNotificationOpenedHandler() {
            @Override
            public void notificationOpened(OSNotificationOpenedResult result) {
                Log.d("MainActivityNotification", "Notification opened, navigating to notification screen.");
                openNotification();
            }
        });*/

        // Check if the activity was opened via a notification
        /*if (intent != null && intent.hasExtra("open_notification")) {
            openNewBookingsFragment();
        }*/



        /*// Handle the intent when the activity is first created
        if (getIntent() != null && getIntent().hasExtra("open_notification")) {
            String redirectTo = getIntent().getStringExtra("redirect_to");
            if (redirectTo != null) {
                handleRedirect(redirectTo);  // Handle redirection based on notification type
            } else {
                openMessagesPage();  // Open default notification page
            }
        }

        // Set up OneSignal notification click handler (this can be moved to Application class if needed)
        OneSignal.setNotificationOpenedHandler(new OneSignal.OSNotificationOpenedHandler() {
            @Override
            public void notificationOpened(OSNotificationOpenedResult result) {
                Log.d("MainActivityNotification", "Notification opened, navigating to appropriate screen.");

                // Extract notification title or other data to decide redirection
                String notificationTitle = result.getNotification().getTitle();
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

                if (notificationTitle != null) {
                    if (notificationTitle.toLowerCase().contains("new booking")) {
                        intent.putExtra("redirect_to", "new_booking");
                    } else if (notificationTitle.toLowerCase().contains("accept booking")) {
                        intent.putExtra("redirect_to", "accepted_booking");
                    } else if (notificationTitle.toLowerCase().contains("message")) {
                        intent.putExtra("redirect_to", "messages");
                    } else {
                        intent.putExtra("redirect_to", "default");
                    }
                }

                startActivity(intent);  // Start MainActivity with the appropriate redirection
            }
        });*/

        accecptFragment = new AcceptedFragment();
        rejectFragment = new RejectFragment();
        completeFragment = new CompleteFragment();
        newFragment = new NewFragment();
        chatFragment = new ChatFragment();
        active = homeFragment;
        homeClicked = true;
        fm.beginTransaction().add(R.id.content_frame, homeFragment).commit();
        fm.beginTransaction().show(homeFragment).commit();
        bottomNavigationView.setSelectedItemId(R.id.home_menu);
        loadFragment("");
        speed_dial_main_activity.setOnClickListener(v -> {
            try {
                overridePendingTransition(R.anim.enter, R.anim.exit);
                Constant.goToNextActivity(activity, PostNewRide.class);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        checkReview();
        getServicesLinks();
        setNewBookingBadge();
        checkIntent();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            Place place = Autocomplete.getPlaceFromIntent(data);

            try {
                LatLng latLng = place.getLatLng();
                if (latLng == null) throw new Exception("Location not found");

                double lat = latLng.latitude;
                double lng = latLng.longitude;

                String userLocationString = BaseUrl.getAddressFromLatLng(MainActivity.this, lat, lng);
                tvLocation.setText(userLocationString);

                Constant.setString(MainActivity.this, Session.USER_LOCATION, userLocationString);
                Constant.setString(MainActivity.this, Session.USER_LOCATION_LATITUDE, String.valueOf(lat));
                Constant.setString(MainActivity.this, Session.USER_LOCATION_LONGITUDE, String.valueOf(lng));

                // 🔄 Instead of removing & re-adding fragment, call update method
                if (homeFragment instanceof HomeFragment) {
                    ((HomeFragment) homeFragment).refreshWithNewLocation();
                }

            } catch (Exception e) {
                e.printStackTrace();
                Log.e(TAG, "Place selection error: " + e.getMessage());
                Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == AutocompleteActivity.RESULT_ERROR) {
            Status status = Autocomplete.getStatusFromIntent(data);
            Toast.makeText(MainActivity.this, status.getStatusMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void checkIntent() {
        Intent intent = getIntent();
        try {
            if (intent != null && intent.getStringExtra("open_notification") != null) {
                Log.d(TAG, "open_notification: " + intent.getStringExtra("open_notification"));
                if (Objects.requireNonNull(intent.getStringExtra("open_notification")).equalsIgnoreCase("bookings")) {
//                    Toast.makeText(activity, "New Booking", Toast.LENGTH_SHORT).show();
                    try {
                        intent.setClass(MainActivity.this, BookingDetail.class);
                        notificationNewBookingId = intent.getStringExtra("bookingId");
                        Log.d(TAG, "bookingId: " + notificationNewBookingId);
                        intent.putExtra("booking_id", notificationNewBookingId);
                        intent.putExtra("booking_type", "");
                        startActivity(intent);
                    } catch (Exception e) {
//                        throw new RuntimeException(e);
//                        openNotification();
                    }
                    Log.d(TAG, "LeadsNewBookingId Received data: " + notificationNewBookingId);
//                    openNewBookingsFragment();
                }else if (Objects.requireNonNull(intent.getStringExtra("open_notification")).equalsIgnoreCase("leads")) {
//                    Toast.makeText(activity, "New Booking", Toast.LENGTH_SHORT).show();
                    try {
                        notificationNewBookingId = intent.getStringExtra("bookingId");
                        Intent serviceIntent = new Intent(MainActivity.this, LeadsBookingDetail.class);
                        intent.putExtra("bookingId", notificationNewBookingId);
                        activity.startActivity(serviceIntent);
                    } catch (Exception e) {
//                        throw new RuntimeException(e);
//                        openNotification();
                    }
                    Log.d(TAG, "LeadsNewBookingId Received data: " + notificationNewBookingId);
//                    openNewBookingsFragment();
                } else if (Objects.requireNonNull(intent.getStringExtra("open_notification")).equalsIgnoreCase("chat")) {
//                    Toast.makeText(activity, "New Booking", Toast.LENGTH_SHORT).show();
                    try {
                        Intent chatDetailPage = new Intent(MainActivity.this, ChatDetailsPage.class);
                        chatDetailPage.putExtra("receiverId", Objects.requireNonNull(intent.getStringExtra("receiverId")));
                        chatDetailPage.putExtra("bookingId", Objects.requireNonNull(intent.getStringExtra("bookingId")));
                        chatDetailPage.putExtra("userName", Objects.requireNonNull(intent.getStringExtra("userName")));
                        startActivity(chatDetailPage);
                    } catch (Exception e) {
//                        throw new RuntimeException(e);
//                        openNotification();
                    }
//                    openNewBookingsFragment();
                } else if (Objects.requireNonNull(intent.getStringExtra("open_notification")).equalsIgnoreCase("Notification")) {
                    Log.d(TAG, "OneSignalNotification near_by: " + Objects.requireNonNull(intent.getStringExtra("near_by")));
                    Log.d(TAG, "OneSignalNotification serviceType: " + Objects.requireNonNull(intent.getStringExtra("serviceType")));
                    Log.d(TAG, "OneSignalNotification serviceTitle: " + Objects.requireNonNull(intent.getStringExtra("serviceTitle")));
                    Log.d(TAG, "OneSignalNotification slug: " + Objects.requireNonNull(intent.getStringExtra("slug")));

                    if (!Objects.requireNonNull(intent.getStringExtra("near_by")).trim().equalsIgnoreCase("True") &&
                            Objects.requireNonNull(intent.getStringExtra("serviceType")).trim().isEmpty()) {
                        openNotification();
                    } else {
                        String serviceType = Objects.requireNonNull(intent.getStringExtra("serviceType"));
                        Class nextPage = NearPlaces.class;
                        if (!Objects.requireNonNull(intent.getStringExtra("near_by")).trim().equalsIgnoreCase("True")) {
                            if (serviceType.toLowerCase().contains("loan")) {
                                nextPage = LoanFormPage.class;
                            } else if (serviceType.toLowerCase().contains("billing")) {
                                nextPage = InvoiceActivity.class;
                            } else if (serviceType.equalsIgnoreCase("Visiting card")) {
                                nextPage = WebViewActivity.class;
                            }

                            /*if (serviceType.equalsIgnoreCase("Loan")){
                                nextPage = LoanFormPage.class;
                            }else if (serviceType.equalsIgnoreCase("Billing")){
                                nextPage = InvoiceActivity.class;
                            }*/

                            else if (serviceType.equalsIgnoreCase("GST")) {
                                nextPage = GSTApplyPage.class;
                            }else if (serviceType.equalsIgnoreCase("MSME")) {
                                nextPage = MSMEApplyPage.class;
                            } else if (serviceType.equalsIgnoreCase("Vehicle Insurance")) {
                                nextPage = InsuranceFormPage.class;
                            } else if (serviceType.equalsIgnoreCase("Job")) {
                                nextPage = DriverJobActivity.class;
                            } else if (serviceType.equalsIgnoreCase("Buy and Sell")) {
                                nextPage = ForSalePage.class;
                            } else if (serviceType.equalsIgnoreCase("Near By")) {
                                nextPage = NearPlaces.class;
                            }
                                    /*else if (serviceType.equalsIgnoreCase("Itinerary")){
                            List<TravelTemplateGenerator.ScheduleItem> scheduleList1 = Arrays.asList(
                                    new TravelTemplateGenerator.ScheduleItem("06:00 - 09:00", "Visit Borobudur Temple"),
                                    new TravelTemplateGenerator.ScheduleItem("15:00 - 17:00", "Explore local markets")
                            );

                            List<TravelTemplateGenerator.ScheduleItem> ScheduleItemList2 = Arrays.asList(
                                    new TravelTemplateGenerator.ScheduleItem("06:00 - 09:00", "Relax at beach"),
                                    new TravelTemplateGenerator.ScheduleItem("15:00 - 17:00", "Enjoy sunset dinner")
                            );

                            List<TravelTemplateGenerator.ScheduleItem> ScheduleItemList3 = Arrays.asList(
                                    new TravelTemplateGenerator.ScheduleItem("06:00 - 09:00", "Hiking at Mount Merapi"),
                                    new TravelTemplateGenerator.ScheduleItem("15:00 - 17:00", "Local museum tour")
                            );

                            Bitmap tempImage = BitmapFactory.decodeResource(context.getResources(), R.drawable.app_logo);

                            List<TravelTemplateGenerator.DayContent> contentItems = Arrays.asList(
                                    new TravelTemplateGenerator.DayContent( tempImage,"Day 1 - Yogyakarta", scheduleList1),
                                    new TravelTemplateGenerator.DayContent( tempImage,"Day 2 - Bali", ScheduleItemList2),
                                    new TravelTemplateGenerator.DayContent( tempImage, "Day 3 - Lombok", ScheduleItemList3)
                            );

                            TravelTemplateGenerator.TemplateData dataSet = new TravelTemplateGenerator.TemplateData("Bali Adventure",            // Destination
                                    "3 Days",                    // Duration
                                    "2025-07-01",                // Date
                                    "2025-07-04",                // Departure
                                    contentItems);

                            TravelTemplateGenerator generator = new TravelTemplateGenerator(context);

                            Bitmap baseImage = BitmapFactory.decodeResource(context.getResources(), R.drawable.base_image);

                            try {
                                File pdfFile = generator.generateTemplates(context, dataSet, baseImage).pdfFile;
                                TravelTemplateGenerator.sharePdf(context, pdfFile);

                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                            return;
                        }*/
                            else {
//                                Toast.makeText(MainActivity.this, "This feature is not available", Toast.LENGTH_SHORT).show();
                                return;
                            }
                        }

                        Intent servicePage = new Intent(MainActivity.this, nextPage);
                        if (Objects.requireNonNull(intent.getStringExtra("near_by")).equalsIgnoreCase("True")) {
                            servicePage.putExtra("service_type_title", Objects.requireNonNull(intent.getStringExtra("serviceType")));
                            servicePage.putExtra("service_tittle", Objects.requireNonNull(intent.getStringExtra("serviceTitle")));
                            servicePage.putExtra("service_type", Objects.requireNonNull(intent.getStringExtra("slug")));
                        } else {
                            if (serviceType.equalsIgnoreCase("Visiting card")) {
                                servicePage.putExtra("type", "Free Digital VCard");
                            }
                        }
                        startActivity(servicePage);
                    }
                }
            } else if (intent != null && intent.getStringExtra("fragmentName") != null) {
                speed_dial_main_activity.setVisibility(View.GONE);
                String fragmentName = intent.getStringExtra("fragmentName");
                Log.d(TAG, "fragmentName: " + fragmentName);
                if (fragmentName != null) {
                    if (fragmentName.equalsIgnoreCase("new")) {
                        loadFragment("New Bookings");
                        if (!newClicked) {
                            fm.beginTransaction().add(R.id.content_frame, newFragment).show(newFragment).hide(active).commit();
                            newClicked = true;
                            bottomNavigationView.removeBadge(R.id.new_menu);
                            session.setInt(Session.LAST_BOOKING_SEEN, Last_Unseen);
                        } else {
                            if (active != newFragment) {
                                fm.beginTransaction().show(newFragment).hide(active).commit();
                                bottomNavigationView.removeBadge(R.id.new_menu);
                                session.setInt(Session.LAST_BOOKING_SEEN, Last_Unseen);
                            }
                        }
                        active = newFragment;
                        bottomNavigationView.getMenu().findItem(R.id.new_menu).setChecked(true);
                    } else if (fragmentName.equalsIgnoreCase("chat")) {
//                    menuItem.setChecked(true);
                        loadFragment("Chat");
                        if (!chatClicked) {
                            fm.beginTransaction().add(R.id.content_frame, chatFragment).show(chatFragment).hide(active).commit();
                            chatClicked = true;
                        } else {
                            if (active != chatFragment) {
                                fm.beginTransaction().show(chatFragment).hide(active).commit();
                            }
                        }
                        active = chatFragment;
                        bottomNavigationView.getMenu().findItem(R.id.chat).setChecked(true);
                    } else if (fragmentName.equalsIgnoreCase("accept")) {
                        loadFragment("Accept Bookings");
                        if (!accecptClicked) {
                            fm.beginTransaction().add(R.id.content_frame, accecptFragment).show(accecptFragment).hide(active).commit();
                            accecptClicked = true;
                        } else {
                            if (active != accecptFragment) {
                                fm.beginTransaction().show(accecptFragment).hide(active).commit();
                            }
                        }
                        active = accecptFragment;
//                        bottomNavigationView.getMenu().findItem(R.id.accept_menu).setChecked(true);
                    } else if (fragmentName.equalsIgnoreCase("complete")) {
                        loadFragment("Complete Bookings");
                        if (!completeClicked) {
                            fm.beginTransaction().add(R.id.content_frame, completeFragment).show(completeFragment).hide(active).commit();
                            completeClicked = true;
                        } else {
                            if (active != completeFragment) {
                                fm.beginTransaction().show(completeFragment).hide(active).commit();
                            }
                        }
                        active = completeFragment;
                    } else if (fragmentName.equalsIgnoreCase("reject")) {
                        loadFragment("Reject Bookings");
                        if (!rejectClicked) {
                            fm.beginTransaction().add(R.id.content_frame, rejectFragment).show(rejectFragment).hide(active).commit();
                            rejectClicked = true;
                        } else {
                            if (active != rejectFragment) {
                                fm.beginTransaction().show(rejectFragment).hide(active).commit();
                            }
                        }
                        active = rejectFragment;
                    } else {
                        speed_dial_main_activity.setVisibility(View.VISIBLE);
                        fm.beginTransaction().hide(active).show(homeFragment).commit();
                        active = homeFragment;
                        loadFragment(getResources().getString(R.string.pending1));
                    }
                } else {
                    speed_dial_main_activity.setVisibility(View.VISIBLE);
                    fm.beginTransaction().hide(active).show(homeFragment).commit();
                    active = homeFragment;
                    loadFragment(getResources().getString(R.string.pending1));
                }
            }
        } catch (Exception e) {
//            throw new RuntimeException(e);
        }
    }

    public void setCallListButton() {
        callList.setVisibility(View.GONE);
        String tag_json_obj = "json_CallList_req";
        Map<String, String> params = new HashMap<String, String>();

        params.put("vendor_call_permission", "vendor_call_permission");

        Log.d(TAG, "setCallListButton: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.CALL_LIST, params, response -> {
            Log.d(TAG, "setCallListButton response:- " + response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("data");
                    for (int loop = 0; loop < jsonArray.length(); loop++) {
                        if (jsonArray.getJSONObject(loop).getString("vendor_id").
                                equalsIgnoreCase(Constant.getString(MainActivity.this, Session.VENDOR_ID))) {
                            callList.setVisibility(View.VISIBLE);
                            return;
                        }
                    }
                }

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            Log.d(TAG, " changeStatus Volley Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }


    // to set custom designed button in action bar as a menu item
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.language_with_notif, menu);
        MenuItem itemswitch = menu.findItem(R.id.check_toggle);
        itemswitch.setActionView(R.layout.check_toggle_view);
        View view = new View(getApplicationContext());
        view.setPadding(0, 0, 10, 0); //left , top ,right , bottom
        @SuppressLint("UseSwitchCompatOrMaterialCode") final SwitchMaterial sw = menu.findItem(R.id.check_toggle).getActionView().findViewById(R.id.switch2);

        sw.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (sw.isChecked()) {
                    sw.getTrackDrawable().setColorFilter(ContextCompat.getColor(MainActivity.this, R.color.quantum_googgreen200), PorterDuff.Mode.SRC_IN);
                    Constant.setBoolean(MainActivity.this, Session.NOTIFICATION_SOUND, true);
                    Toast.makeText(MainActivity.this, "Notifications Sound Enabled", Toast.LENGTH_LONG).show();
                } else {
                    sw.getTrackDrawable().setColorFilter(ContextCompat.getColor(MainActivity.this, R.color.quantum_googred200), PorterDuff.Mode.SRC_IN);
                    Constant.setBoolean(MainActivity.this, Session.NOTIFICATION_SOUND, false);
                    Toast.makeText(MainActivity.this, "Notifications Sound Disable", Toast.LENGTH_LONG).show();
                }
            }
        });
        sw.setChecked(Constant.getBoolean(getApplicationContext(), Session.NOTIFICATION_SOUND));
        return true;
    }

    private boolean checkLocationPermission() {
        return ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
    }

    @SuppressLint("MissingPermission")
    private void requestLocationUpdates() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null || locationResult.getLocations().isEmpty()) return;

                // Stop further updates
                fusedLocationProviderClient.removeLocationUpdates(locationCallback);
                Log.d(TAG, "requestLocationUpdates - one-time update");

                Location location = locationResult.getLastLocation();
                String cityName = getCityNameFromLocation(MainActivity.this, location.getLatitude(), location.getLongitude());

                tvLocation.setText(cityName);

                Constant.setString(MainActivity.this, Session.USER_LOCATION, cityName);
                Constant.setString(MainActivity.this, Session.USER_LOCATION_LATITUDE, String.valueOf(location.getLatitude()));
                Constant.setString(MainActivity.this, Session.USER_LOCATION_LONGITUDE, String.valueOf(location.getLongitude()));

                if (homeFragment instanceof HomeFragment) {
                    ((HomeFragment) homeFragment).refreshWithNewLocation();
                }
            }
        };

        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(10000); // This value is irrelevant now as we only need 1 update

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Handle permission request
            return;
        }

        fusedLocationProviderClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
    }


    private String getCityNameFromLocation(Context context, double latitude, double longitude) {
        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && addresses.size() > 0) {
                return addresses.get(0).getLocality();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "Unknown";
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            requestLocationUpdates();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
//        updatenavigationHeader();

        UserStatusChecker.getInstance(this).startChecking(this, Constant.getString(this, Session.CONTACT), "");
    }

    @Override
    protected void onPause() {
        super.onPause();
        timerHandler.removeCallbacksAndMessages(timerRunnable);
        UserStatusChecker.getInstance(this).stopChecking();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        timerHandler.removeCallbacksAndMessages(timerRunnable);
        /*if (fusedLocationProviderClient != null && locationCallback != null) {
            fusedLocationProviderClient.removeLocationUpdates(locationCallback);
        }*/
    }

    @Override
    protected void onStart() {
        super.onStart();
//        updatenavigationHeader();
    }

    @Override
    public void onBackPressed() {
        if (active != homeFragment) {
            bottomNavigationView.setSelectedItemId(R.id.home_menu);
        } else if (reviewInfo != null) {
            Task<Void> flow = manager.launchReviewFlow(MainActivity.this, reviewInfo);
            flow.addOnCompleteListener(task1 -> super.onBackPressed());
        } else {
            super.onBackPressed();
        }
    }


    private void checkReview() {
        manager = ReviewManagerFactory.create(this);
        Task<ReviewInfo> request = manager.requestReviewFlow();
        request.addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                reviewInfo = task.getResult();
            }
        });
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        switch (id) {
            case R.id.local_english:
                setNewLocale(this, LocaleManager.ENGLISH);
                return true;
            case R.id.local_hindi:
                setNewLocale(this, LocaleManager.HINDI);
                return true;
            default:
                Log.d("Default", "default");
        }
        return super.onOptionsItemSelected(item);
    }

    private void setNewLocale(AppCompatActivity mContext, @LocaleManager.LocaleDef String language) {
        LocaleManager.setNewLocale(this, language);
        Intent intent = mContext.getIntent();
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    private void setNewBookingBadge() {
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnNavigationItemSelectedListener(navListner);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_booking", "fetch");
        params.put("updated_api_booking", "anything");
        params.put("vendor_id", session.getString(Session.VENDOR_ID));
        Log.e(TAG, "setNewBookingBadge: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.BOOKING_API, params, response -> {
            try {
                int Count = 0;
                int LAST_BOOKING_SEEN_Id = session.getInt(Session.LAST_BOOKING_SEEN);
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    JSONObject firstObj = jsonArray.getJSONObject(jsonArray.length() - 1);
                    Last_Unseen = Integer.parseInt(firstObj.getString("id"));
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        if (jsonObject.getString("status").equalsIgnoreCase("vendor_pass") && Integer.parseInt(jsonObject.getString("id")) > LAST_BOOKING_SEEN_Id) {
                            Count++;
                        }
                    }
                    Log.e("MAIN", "LATEST BOOKING UNSEEN: " + Last_Unseen);
                    Log.e("MAIN", "LATEST BOOKING SEEN: " + LAST_BOOKING_SEEN_Id);
                    if (LAST_BOOKING_SEEN_Id != Last_Unseen)
                        bottomNavigationView.getOrCreateBadge(R.id.new_menu).setNumber(Count);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            /*if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
            }*/
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(1000 * 20, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void setNewNotifBadge() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_notification", "get_notification");
        Log.d(TAG, "setNewNotifBadge params : " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.GET_NOTIFICATION, params, response -> {
            try {
                Log.d(TAG, "setNewNotifBadge response : " + response);
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    int Count = 0;
                    int LAST_NOTI_SEEN = session.getInt(Session.LAST_NOTI_SEEN);
                    JSONObject firstObj = jsonArray.getJSONObject(0);
                    Last_Noti_Unseen = Integer.parseInt(firstObj.getString("id"));

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        if (LAST_NOTI_SEEN != 0) {
                            if (Integer.parseInt(jsonObject.getString("id")) > LAST_NOTI_SEEN) {
                                Count++;
                            }
                        } else {
                            Count++;
                            session.setInt(Session.LAST_NOTI_SEEN, Integer.parseInt(jsonObject.getString("id")));
                        }
                    }
                    Log.e(TAG, "NOTI SEEN: " + LAST_NOTI_SEEN);
                    Log.e(TAG, "NOTI UnSEEN: " + Last_Noti_Unseen);
                    /*if (LAST_NOTI_SEEN != Last_Noti_Unseen)
                        bottomNavigationView.getOrCreateBadge(R.id.inbox_menu).setNumber(Count);*/
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            Log.d(TAG, "Volley Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(1000 * 20, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }


    private void loadFragment(String title) {
        if (title != null) {
            if (title.isEmpty()) {
                tvLocation.setVisibility(View.VISIBLE);
            } else {
                tvLocation.setVisibility(View.GONE);
            }
            getSupportActionBar().setTitle(title);
        }
    }

    private void checkProfile() {
        boolean isLogin = false;
        boolean login = Constant.isLogin(activity, Constant.IS_LOGIN);
        if (login) {
            isLogin = true;
        }

        if (!isLogin) {
            Constant.showToast(activity, "Login First...", 0);
            overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, LoginActivity.class);
            finish();
            return;
        }

        String profile_status = Constant.getString(activity, Session.PROFILE_STATUS);
        Log.e(TAG, "checkProfile: " + profile_status);


        if (!checkLocationPermission()) {
            OneSignal.promptForPushNotifications();
            requestLocationPermission();
            return;
        }

        if (Objects.requireNonNull(session.getUserDetails().get(Session.FULL_NAME)).equalsIgnoreCase("") ||
                Objects.requireNonNull(session.getUserDetails().get(Session.CONTACT)).equalsIgnoreCase("") ||
                Objects.requireNonNull(session.getUserDetails().get(Session.EMAIL)).equalsIgnoreCase("") ||
                Objects.requireNonNull(session.getUserDetails().get(Session.PINCODE)).equalsIgnoreCase("") ||
                Objects.requireNonNull(session.getUserDetails().get(Session.ADDRESS)).equalsIgnoreCase("")) {
            showUpdateDialog();
        } /*else if (profile_staus.equalsIgnoreCase("0")) {
            showBlockDialog(true);
        } else if (profile_staus.equalsIgnoreCase("-1")) {
            showBlockDialog(false);
        }*/ else {
            checkAndSaveRating(true, Constant.getString(MainActivity.this, Session.VENDOR_ID));
        }
    }

    private void checkUserProfileStatus(final String mobile, String login_type) {
        ((TextView) findViewById(R.id.mobilenumber)).setText("+91" + mobile);
        AppSignatureHelper appSignatureHelper = new AppSignatureHelper(MainActivity.this);

        String oneSignalPlayerID = Objects.requireNonNull(OneSignal.getDeviceState()).getUserId();
        if (oneSignalPlayerID == null || oneSignalPlayerID.isEmpty()) {
            oneSignalPlayerID = "";
        }

        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("send_otp", "anything");
        params.put("contact", mobile);
        params.put("status", "1");
        params.put("onesignalid", oneSignalPlayerID);
        params.put("signature", appSignatureHelper.getAppSignatures().get(0));
        params.put("login_type", login_type);
        Log.e(TAG, "getOtpFromServer: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.LOGIN_API, params, response -> {
            Log.d(TAG, response.toString());
            try {
                boolean status = response.getBoolean("status");
                Constant.setString(activity, Session.CONTACT, mobile);
                if (status) {
                    boolean has = response.has("message");
                    if (has) {
                        Constant.setString(activity, Session.CONTACT, mobile);
                    } else {
                        if (response.getJSONObject("data") != null) {
                            Log.e("response123", response.toString());
                            JSONObject jsonArray = response.getJSONObject("data");

                            String profile_status = jsonArray.getString("profile_status");

                            if (profile_status.equalsIgnoreCase("0")) {
                                showBlockDialog(true);
                            } else if (profile_status.equalsIgnoreCase("-1")) {
                                showBlockDialog(false);
                            }


                        } else {
                            Log.e("TAG", "onResponse: errooooooooorrrr");
                        }
                    }
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            VolleyLog.d("TAG", "Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void showBlockDialog(boolean fromBlocked) {
        Log.e(TAG, "showBlockDialog: dialog show");
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.block_dialog);
        Window window = dialog.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);

        MaterialButton button = dialog.findViewById(R.id.exit_btn);
        MaterialButton membership_btn = dialog.findViewById(R.id.membership_btn);
        TextView titleView = dialog.findViewById(R.id.title_text);
        TextView descView = dialog.findViewById(R.id.desc_text);

        if (fromBlocked) {
            titleView.setText("You are blocked");
            descView.setText("you are blocked by admin from this app.");
        } else {
            membership_btn.setVisibility(View.GONE);
            titleView.setText("Your profile is reviewing.");
            descView.setText("Your account is under verification, please wait for some time we will contact with in 24 hours.");
        }

        button.setOnClickListener(v -> {
            dialog.cancel();
            dialog.dismiss();
            finishAffinity();
        });

        ImageView closeBtn = dialog.findViewById(R.id.closeBtn);
        closeBtn.setOnClickListener(view1 -> dialog.dismiss());

        dialog.show();
    }

    public void showUpdateDialog() {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.show_update_dialog);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);

        AppCompatButton add_btn = dialog.findViewById(R.id.add_btn);
        add_btn.setOnClickListener(v -> {
            dialog.dismiss();
            Constant.goToNextActivity(activity, ProfileActivity.class);
            overridePendingTransition(R.anim.enter, R.anim.exit);
        });
        dialog.show();
    }

    /*@SuppressLint("ResourceType")
    public void updatenavigationHeader() {
//        View header = mNav.getHeaderView(0);
        TextView username = findViewById(R.id.user_name);
        TextView user_id = findViewById(R.id.user_id);
        TextView company_name = findViewById(R.id.company_name);
        TextView wallet = findViewById(R.id.wallet_balance);
        TextView days_left_tv = findViewById(R.id.days_left_tv);
        TextView leftDaysString = findViewById(R.id.leftDaysString);
        ConstraintLayout leftDaysLayout = findViewById(R.id.leftDaysLayout);
        ImageView memberShipBackground = findViewById(R.id.memberShipBackground);
        View line = findViewById(R.id.line);

        findViewById(R.id.headerLayout);

        findViewById(R.id.membership_ribbon);
        CircleImageView profileImage = findViewById(R.id.ivProfilePic);

        username.setText(session.getUserDetails().get(Session.FULL_NAME));
        user_id.setText("Vendor ID : " + session.getUserDetails().get(Session.VENDOR_ID));
        company_name.setText("Company Name : " + session.getUserDetails().get(Session.COMPANY_NAME));
        wallet.setText(getString(R.string.wallet_balance) + session.getUserDetails().get(Session.WALLET_AMOUNT));

        if (session.getString(Session.MEMBERSHIP).equalsIgnoreCase("0")) {
            username.setTextColor(Color.parseColor(getString(R.color.black)));
            user_id.setTextColor(Color.parseColor(getString(R.color.black)));
            company_name.setTextColor(Color.parseColor(getString(R.color.black)));
            wallet.setTextColor(Color.parseColor(getString(R.color.black)));
            days_left_tv.setTextColor(Color.parseColor(getString(R.color.black)));
            leftDaysString.setTextColor(Color.parseColor(getString(R.color.black)));

//            membership_ribbon.setVisibility(View.GONE);
            line.setVisibility(View.GONE);
            leftDaysLayout.setVisibility(View.GONE);
            memberShipBackground.setVisibility(View.GONE);

//            headerLayout.setBackgroundColor(Color.parseColor(getString(R.color.white)));
        } else {
            username.setTextColor(Color.parseColor(getString(R.color.white)));
            user_id.setTextColor(Color.parseColor(getString(R.color.white)));
            company_name.setTextColor(Color.parseColor(getString(R.color.white)));
            wallet.setTextColor(Color.parseColor(getString(R.color.white)));
           *//* days_left_tv.setTextColor(Color.parseColor(getString(R.color.white)));
            leftDaysString.setTextColor(Color.parseColor(getString(R.color.white)));*//*

     *//*Drawable backgroundDrawable = ContextCompat.getDrawable(this, R.drawable.navigation_header_background);
            headerLayout.setBackground(backgroundDrawable);*//*

            days_left_tv.setText(session.getString(Session.MEMBERSHIP_DAYS_LEFT));

            System.out.println("URL " + BaseUrl.BASE_URL + session.getUserDetails().get(Session.PROFILE_IMAGE));
            String ulr = BaseUrl.BASE_URL + session.getUserDetails().get(Session.PROFILE_IMAGE);
            Glide.with(MainActivity.this).load(ulr).placeholder(R.drawable.app_logo).into(profileImage);
        }

    }*/

    private void getServicesLinks() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put(getString(R.string.anything), getString(R.string.anything));
        params.put("vendor_id", session.getString(Session.VENDOR_ID));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.VENDOR_SERVICE, params, response -> {
            try {
                if (response.getJSONObject("msg").getJSONObject("0")
                        != null) {
                    session.setString(Session.DIGITAL_CARD, response.getJSONObject("msg").getJSONObject("0").getString("digital_vcard"));
                    session.setString(Session.TAXI_BILLING, response.getJSONObject("msg").getJSONObject("0").getString("taxi_billing_software"));
                    session.setString(Session.TAXI_FLEET, response.getJSONObject("msg").getJSONObject("0").getString("taxi_fleet_manager"));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            VolleyLog.d("TAG", "Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new
                DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void openNotification() {
        Log.d("MainActivityNotification", "Navigating to inboxActivity");

        overridePendingTransition(R.anim.enter, R.anim.exit);
        session.setInt(Session.LAST_NOTI_SEEN, Last_Noti_Unseen);
//        bottomNavigationView.removeBadge(R.id.inbox_menu);

        // Navigating to inboxActivity (Check if this activity is correct)
        Constant.goToNextActivity(this, inboxActivity.class);

        onPause();
    }
  /* private void handleRedirect(String redirectTo) {
       if ("new_booking".equals(redirectTo)) {
           openNewBookingPage();
       } else if ("accepted_booking".equals(redirectTo)) {
           openAcceptedBookingPage();
       } else if ("messages".equals(redirectTo)) {
           openMessagesPage();
       } else {
           openMessagesPage();  // Default notification page
       }
   }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);

        Log.d("MainActivityNotification", "onNewIntent called with intent: " + intent);

        // Check the "redirect_to" extra to decide which page to open
        if (intent.hasExtra("redirect_to")) {
            String redirectTo = intent.getStringExtra("redirect_to");
            if ("new_booking".equals(redirectTo)) {
                openNewBookingPage();
            } else if ("accepted_booking".equals(redirectTo)) {
                openAcceptedBookingPage();
            } else if ("messages".equals(redirectTo)) {
                openMessagesPage();
            } else {
                openMessagesPage();  // Default notification page
            }
        }
    }*/

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);

        Log.d("MainActivityNotification", "onNewIntent called with intent: " + intent);

        // Check if the app was opened via a notification and open the notification fragment
        /*if (intent.hasExtra("open_notification")) {
            openNotification();
        }*/
        openNotification();
    }


    /*private void openNewBookingPage() {
        Log.d("MainActivityNotification", "Navigating to New Booking Page");
        // Navigate to the new booking page
        Constant.goToNextActivity(this, inboxActivity.class);
    }

    private void openAcceptedBookingPage() {
        Log.d("MainActivityNotification", "Navigating to Accepted Booking Page");
        // Navigate to the accepted booking page
        Constant.goToNextActivity(this, inboxActivity.class);
    }

    private void openMessagesPage() {
        Log.d("MainActivityNotification", "Navigating to Messages Page");
        // Navigate to the messages page
        Constant.goToNextActivity(this, inboxActivity.class);
    }*/

    private void check() {
        if (Constant.getString(MainActivity.this, Session.APP_START_STATUS).equalsIgnoreCase("1")) {
            if (InternetConnection.checkConnection(this)) {
                Snackbar.make(drawer, "No internet connection available", Snackbar.LENGTH_INDEFINITE).setAction("Retry", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        check();
                    }
                }).show();
            } else {
//            initSetting();
                timer();
//            addSettingData();
            }
        }
    }


    private void timer() {
        try {
            if (AdsHelper.getIsAds(MainActivity.this) && AdsHelper.getOpenId(MainActivity.this).length() > 5) {
                new Handler(Looper.getMainLooper()).postDelayed(() -> runOnUiThread(() -> {
                    Application application = getApplication();
                    ((OpenAds) application).showAdIfAvailable(MainActivity.this, () -> {
                       /* //on show
                        startActivity(new Intent(MainActivity.this, MainActivity.class));
                        finish();*/
                    });
                }), 3500);
            } else {
//                visibleStart();
            }
        } catch (Exception e) {
//            visibleStart();
        }
    }

    private void setVendorActiveState() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("vendor_activity", "anything");
        params.put("vendor_id", Constant.getString(MainActivity.this, Session.VENDOR_ID));
        Log.e(TAG, "setVendorActiveState params : " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.VENDOR_ACTIVITY, params,
                response -> {
                    Log.e(TAG, "setVendorActiveState response: " + response);
                    /*try {
                        boolean status = response.getBoolean("status");
                        if (status) {
                            JSONArray jsonArray2 = response.getJSONArray("0");
                            JSONObject jsonObject = jsonArray2.getJSONObject(0);
                            Constant.setString(MainActivity.this, Session.MEMBERSHIP_DAYS_LEFT, MessageFormat.format("{0}", Constant.getTimeDiff(jsonObject.getString("end"))));
//                            updatenavigationHeader();
                        } *//*else {
                            active_lyt.setVisibility(View.GONE);
                        }*//*
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }*/

                }, error -> {
            Log.e("Volley", "" + error);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void getActive() {
        final ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.show();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_active", "anything");
        params.put("vendor_id", Constant.getString(MainActivity.this, Session.VENDOR_ID));
        Log.e(TAG, "getActive: params : " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.MEMBERSHIP, params,
                response -> {
                    Log.e("TAG", "MEMBERSHIP getActive: " + response);
                    try {
                        boolean status = response.getBoolean("status");
                        if (status) {
                            JSONArray jsonArray2 = response.getJSONArray("0");
                            JSONObject jsonObject = jsonArray2.getJSONObject(0);
                            Constant.setString(MainActivity.this, Session.MEMBERSHIP_DAYS_LEFT, MessageFormat.format("{0}", Constant.getTimeDiff(jsonObject.getString("end"))));
//                            updatenavigationHeader();
                        } /*else {
                            active_lyt.setVisibility(View.GONE);
                        }*/
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    progressDialog.dismiss();
                }, error -> {
            Log.e("Volley", "" + error);
            progressDialog.dismiss();
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void setVendorAppVersion() {
        String tag_json_obj = "json_setVendorAppVersion_req";
        Map<String, String> params = new HashMap<>();
        params.put("app_version", BaseUrl.getAppVersion(MainActivity.this));
        params.put("device_name", BaseUrl.getDeviceName());
        params.put("vendor_id", Constant.getString(MainActivity.this, Session.VENDOR_ID));
        Log.e(TAG, "getActive: params : " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.Vendor_app_version, params,
                response -> {
                    Log.e(TAG, "setVendorAppVersion: " + response);
                }, error -> {
            Log.e("Volley", "" + error);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }


    private void showRatingDialog() {
        String tag_json_obj = "json_showRatingDialog_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_app_rating", "anything");
        Log.e(TAG, "showRatingDialog : params : " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.App_rating, params,
                response -> {
                    Log.e(TAG, "showRatingDialog: " + response);

                    try {
                        boolean status = response.getBoolean("status");
                        JSONObject data = response.getJSONObject("msg");

                        if (status) {
                            if (data.optString("rating_status").equalsIgnoreCase("1")) {
                                blockVendorsForRating = new ArrayList<>(Arrays.asList(data.getString("vendor_ids").split(",")));
                                if (!blockVendorsForRating.isEmpty() && !blockVendorsForRating.contains(Constant.getString(MainActivity.this, Session.VENDOR_ID))) {
                                    Log.d(TAG, "vendor Not Blocked");

                                    // Inflate the custom dialog layout
                                    View dialogView = LayoutInflater.from(this).inflate(R.layout.rating_dialog, null);

                                    // Create an AlertDialog Builder
                                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                                    builder.setView(dialogView);

                                    // Initialize the UI components
                                    @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView title = dialogView.findViewById(R.id.ratingTitle);
                                    title.setText(data.optString("rating_title"));
                                    @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView description = dialogView.findViewById(R.id.ratingDescription);
                                    description.setText(data.optString("rating_description"));
                                    RatingBar ratingBar = dialogView.findViewById(R.id.ratingBar);
                                    ratingBar.setRating(5);
                                    EditText commentBox = dialogView.findViewById(R.id.commentBox);
                                    commentBox.setVisibility(View.GONE);
                                    Button cancelButton = dialogView.findViewById(R.id.cancelButton);
                                    Button submitButton = dialogView.findViewById(R.id.submitButton);

                                    // Create the AlertDialog
                                    AlertDialog alertDialog = builder.create();

                                    // Set the Cancel button behavior
                                    cancelButton.setOnClickListener(v -> alertDialog.dismiss());

                                    // Set the Submit button behavior
                                    submitButton.setOnClickListener(v -> {
                                        ratingBar.getRating();
                                        commentBox.getText().toString();
                                        openAppInPlayStore(data.optString("app_url"));
                                        // Dismiss the dialog
                                        alertDialog.dismiss();
                                    });

                                    // Show the dialog
                                    alertDialog.setCancelable(false);
                                    alertDialog.show();
                                } else {
                                    CheckPageRedirection();
                                }
                            } else {
                                CheckPageRedirection();
                            }

                        } else {
                            CheckPageRedirection();
                        }
                    } catch (JSONException e) {
                        CheckPageRedirection();
                        e.printStackTrace();
                    }

                }, error -> {
            Log.e(TAG, "showRatingDialog error:- " + error);
            CheckPageRedirection();
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);


    }

    private void CheckPageRedirection() {
        Log.d(TAG, "CheckPageRedirection appOpen:- " + appOpen);
        if (appOpen) {
            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            final String[] notificationId = {prefs.getString("notificationId", "")};

            // Get today's date
            String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            // If the user has already clicked contentImage today, don't show the dialog
            Log.d(TAG, "CheckPageRedirection condition:- " + "todayDate " + todayDate + " notificationId " + notificationId[0]);
        /*if (todayDate.equals(lastClickedDate)) {
            return;  // Exit function, no need to show dialog
        }*/

            String url = BaseUrl.GET_NOTIFICATION;
            StringRequest jsonObjReq = new StringRequest(Request.Method.POST, url, response -> {
                try {
                    Log.d(TAG, "CheckPageRedirection onResponse: " + response);
                    JSONObject json = new JSONObject(response);
                    boolean status = json.getBoolean("status");
                    if (status) {
                        JSONArray jsonArray = json.getJSONArray("data");
                        // Convert JSON Array to List using Gson
                        Gson gson = new Gson();
                        Type listType = new TypeToken<ArrayList<InAppNotificationItemModel>>() {
                        }.getType();
                        ArrayList<InAppNotificationItemModel> notificationList = gson.fromJson(jsonArray.toString(), listType);

                        for (InAppNotificationItemModel model : notificationList) {
                            Log.d(TAG, "CheckPageRedirection dialog Condetions : " + "Current_date " + model.getCurrent_date() + " Publish_date " +
                                    model.getPublish_date() + " notificationId " + notificationId[0] + " NId " + " id" + model.getId());

                            if (model.getCurrent_date().equals(model.getPublish_date()) && !notificationId[0].contains("id" + model.getId())) {
                                Log.d(TAG, "CheckPageRedirection dialog Condetions Run");
                                // Inflate the custom dialog layout
                                View dialogView = LayoutInflater.from(this).inflate(R.layout.page_redirection_dialog_design, null);

                                // Create an AlertDialog Builder
                                AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.FullScreenDialog); // Make it fullscreen
                                builder.setView(dialogView);

                                // Initialize the UI components
                                ImageView closeImage = dialogView.findViewById(R.id.closeImage);
                                ImageView contentImage = dialogView.findViewById(R.id.contentImage);

                                Glide.with(this).load(BaseUrl.BASE_URL + model.getImage())
                                        .skipMemoryCache(true)
                                        .centerCrop()
                                        .into(contentImage);

                                // Create the AlertDialog
                                AlertDialog alertDialog = builder.create();

                                // Make the dialog full-screen
                                alertDialog.setOnShowListener(dialog -> {
                                    Window window = alertDialog.getWindow();
                                    if (window != null) {
                                        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                                        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT)); // Remove background color
                                    }
                                });

                                // When contentImage is clicked, dismiss and save today's date
                                contentImage.setOnClickListener(v -> {
                                    alertDialog.dismiss();

                                    // Save the current date as the last clicked date
                                    SharedPreferences.Editor editor = prefs.edit();
                                    if (notificationId[0].isEmpty()) {
                                        notificationId[0] += model.getPublish_date() + "id" + model.getId();
                                    } else {
                                        notificationId[0] += " ," + model.getPublish_date() + "id" + model.getId();
                                    }
                                    editor.putString("notificationId", notificationId[0]);
                                    editor.apply();

                                    Intent redirectionPage = new Intent(this, getRedirectionClass(model.getType()));
                                    startActivity(redirectionPage);
                                });

                                // If the close button is clicked, just dismiss (without saving date)
                                closeImage.setOnClickListener(v -> alertDialog.dismiss());

                                // Show the dialog
                                alertDialog.setCancelable(false);
                                alertDialog.show();
                                break;
                            }
                        }
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                    Log.d(TAG, "CheckPageRedirection Error: " + e.getMessage());
                }
            }, error -> {
                Log.e(TAG, "Check Your Internet Connection!" + error.getMessage());
            }) {
                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put("get_app_notification", "anything");
                    Log.d(TAG, "CheckPageRedirection params: " + params);
                    return params;
                }
            };

            MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq);
            jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                    10000,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

            Log.e("GetSlider", "GetSlider END");
        }
    }


    private void openAppInPlayStore(String uri) {
        checkAndSaveRating(false, Constant.getString(MainActivity.this, Session.VENDOR_ID));
        Constant.setBoolean(MainActivity.this, Session.APP_RATING, true);
        String packageName = getPackageName(); // Get the package name of the current app
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uri)));
        } catch (android.content.ActivityNotFoundException ex) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + packageName)));
        }
    }

    // if you want to check vendor rating status then make isCheck true else false
    private void checkAndSaveRating(boolean isCheck, String vendorId) {
        String tag_json_obj = "json_checkAndSaveRating_req";
        Map<String, String> params = new HashMap<>();
        if (isCheck) {
            params.put("check_rating_status", "anything");
        } else {
            params.put("save_rating_status", "anything");
        }
        params.put("vendor_id", vendorId);

        Log.e(TAG, "getActive: params : " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.App_rating, params,
                response -> {
                    Log.e(TAG, "setVendorAppVersion: " + response);

                    try {
                        boolean status = response.getBoolean("status");

                        if (isCheck && !status) {
                            showRatingDialog();
                        } else {
                            CheckPageRedirection();
                        }
                    } catch (JSONException e) {
                        CheckPageRedirection();
                        e.printStackTrace();
                        Log.e(TAG, "setVendorAppVersion Error: " + e.getMessage());
                    }

                }, error -> {
            Log.e(TAG, "checkAndSaveRating Error:- " + error);
            CheckPageRedirection();
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }


    public Class getRedirectionClass(String type) {
        Class aClass = null;
        if (type.equalsIgnoreCase("1")) {
            aClass = InvoiceActivity.class;
        } else if (type.equalsIgnoreCase("2")) {
            aClass = PostNewRide.class;
        } else if (type.equalsIgnoreCase("3")) {
            aClass = Membership.class;
        } else if (type.equalsIgnoreCase("4")) {
            aClass = CityActivity.class;
        } else if (type.equalsIgnoreCase("5")) {
            aClass = DonationPage.class;
        }
        return aClass;
    }

    private void getGoogleApiKey() {
        Volley.newRequestQueue(this).add(new StringRequest(Request.Method.POST,
                BaseUrl.GOOGLE_API_KEY, response -> {
            try {
                JSONObject jsonObject = new JSONObject(response);
                String GoogleAPIKEY = jsonObject.optString("msg");
                Log.d(TAG, "Google API Key:- " + GoogleAPIKEY);
                //intialize places
                Places.initialize(getApplicationContext(), GoogleAPIKEY);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("POST_BOOKING_PASS_TAG", "Error: " + error.getMessage());
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("get_google_api_key", "0");  // Add your param here
                return params;
            }
        }).setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
    }

    private void getDetails(final String mobile) {
        String oneSignalPlayerID = "";

        try {
            oneSignalPlayerID = Objects.requireNonNull(OneSignal.getDeviceState()).getUserId();
        } catch (Exception e) {
//            throw new RuntimeException(e);
        }

        if (oneSignalPlayerID == null || oneSignalPlayerID.isEmpty()) {
            oneSignalPlayerID = "";
        }
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("send_otp", "anything");
        params.put("contact", mobile);
        params.put("onesignalid", oneSignalPlayerID);
        params.put("status", "1");

        Log.e(TAG, "getDetails params: " + params);
        //progressDialog.show();
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.LOGIN_API, params, response -> {
            Log.d(TAG, "getDetails response: " + response.toString());

            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    boolean has = response.has("message");
                    if (has) {
                        Constant.setString(activity, Session.CONTACT, mobile);
                    } else {
                        String wallet_min_value = response.getString("wallet_amount_minimum");
                        Constant.setString(activity, Constant.MINIMUM_VALUE_WALLET, wallet_min_value);
                        if (response.getJSONObject("data") != null) {

                            JSONObject jsonArray = response.getJSONObject("data");
                            String id = jsonArray.getString("id");
                            String contact = jsonArray.getString("contact");
                            String email = jsonArray.getString("email");
                            String timestamp = jsonArray.getString("timestamp");

                            String status1 = jsonArray.getString("status");
                            String vendor_id = jsonArray.getString("vendor_id");
                            String full_name = jsonArray.getString("full_name");
                            String company_name = jsonArray.getString("company_name");

                            String alternate_contact = jsonArray.getString("alternate_contact");
                            String address = jsonArray.getString("address");
                            String city = jsonArray.getString("city");
                            String state = jsonArray.getString("state");
                            String pincode = jsonArray.getString("pincode");

                            String account_no = jsonArray.getString("account_no");
                            String benificiary_name = jsonArray.getString("benificiary_name");
                            String bank_name = jsonArray.getString("bank_name");
                            String bank_branch = jsonArray.getString("bank_branch");
                            String ifsc_code = jsonArray.getString("ifsc_code");
                            String upi_id = jsonArray.getString("upi_id");
                            String adhaar_back = jsonArray.getString("adhaar_back");
                            String adhaar_front = jsonArray.getString("adhaar_front");
                            String acc_type = jsonArray.getString("acc_type");
                            String pan_no = jsonArray.getString("pan_no");
                            String pan_on_name = jsonArray.getString("pan_on_name");
                            String dob = jsonArray.getString("dob");
                            String profile_status = jsonArray.getString("profile_status");
                            String w_amount = jsonArray.getString("w_amount");
                            String security = jsonArray.getString("security");
                            String gstNumber = "";
                            String membership = "";
                            if (jsonArray.has("gst_no")) {
                                gstNumber = jsonArray.getString("gst_no");
                            }
                            if (jsonArray.has("membership")) {
                                membership = jsonArray.getString("membership");
                            }

                            Session session = new Session(activity);
                            session.createLoginSession(id, email
                                    , full_name, contact, timestamp, w_amount, security, membership, company_name, pincode, alternate_contact,
                                    address, city, status1, state, account_no, benificiary_name, bank_name, bank_branch, ifsc_code, upi_id, adhaar_front, adhaar_back,
                                    acc_type, pan_no, pan_on_name, dob, profile_status, vendor_id, gstNumber, jsonArray);
                        } else {
                            Log.e(TAG, "onResponse: errooooooooorrrr");
                        }
                    }
                } else {
                    Constant.goToNextActivity(activity, LoginActivity.class);
                    finish();
                }
            } catch (JSONException e) {

                e.printStackTrace();
            }
        }, error -> {
            Log.d(TAG, "Volley Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

}