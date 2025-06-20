package com.pingo.partner.activity;

import static com.pingo.partner.R.string.menu_home;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ExpandableListView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.bumptech.glide.Glide;
import com.pingo.partner.BuildConfig;
import com.pingo.partner.R;
import com.pingo.partner.activity.postbookings.AllPostBookings;
import com.pingo.partner.activity.postbookings.PostNewRide;
import com.pingo.partner.adapters.ExpandableListAdapter;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.MenuModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.LocaleManager;
import com.pingo.partner.util.MultiLanguageApp;
import com.skydoves.androidribbon.ShimmerRibbonView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class MyProfilePage extends AppCompatActivity {

    String TAG = "MyProfilePageData";
    Session session;

    ExpandableListAdapter expandableListAdapter;
    ExpandableListView expandableListView;
    TextView footer_version, reviewCount;
    boolean isDonationAvailable = false;
    List<MenuModel> headerList = new ArrayList<>();
    HashMap<MenuModel, List<MenuModel>> childList = new HashMap<>();
    private int Last_Noti_Unseen = 0;
    MyProfilePage activity;
    RatingBar ratingBar;
    LinearLayout ratingLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_profile_page);
        session = new Session(MyProfilePage.this);
        activity = this;

        try {
            Toolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Profile");
            toolbar.setNavigationOnClickListener(v -> back());
        } catch (Exception e) {
            e.printStackTrace();
        }

        expandableListView = findViewById(R.id.expandableListView);
        footer_version = findViewById(R.id.footer_version);

        footer_version.setText("Version " + BuildConfig.VERSION_NAME);

        ratingLayout = findViewById(R.id.ratingLayout);
        ratingBar = findViewById(R.id.ratingBar);
        reviewCount = findViewById(R.id.reviewCount);

        setRatingStatus(Constant.getString(MyProfilePage.this, Session.VENDOR_ID), ratingBar, reviewCount);

        updatenavigationHeader();
        getDonationData();
    }

    private void setRatingStatus(String vendorId, RatingBar ratingBar, TextView reviewCount) {
        String tag_json_obj = "json_showRatingDialog_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_average_rating", "anything");
        params.put("vendor_id", vendorId);
        Log.e(TAG, "getActive: params : " + params);

        @SuppressLint("SetTextI18n") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.VENDOR_RATING, params,
                response -> {
                    Log.e(TAG, "setVendorAppVersion: " + response);

                    try {

                        if (response.getBoolean("status")) {
                            if (Float.parseFloat(response.getString("average")) > 0){
                                ratingBar.setVisibility(View.VISIBLE);
                                ratingBar.setRating(Float.parseFloat(response.getString("average")));
                                if (response.has("total_review") && !response.getString("total_review").equalsIgnoreCase("0")) {
                                    int reviewCountN = Integer.parseInt(response.getString("total_review"));
                                    if (reviewCountN > 999){
                                        reviewCount.setText("( 999+ Reviews )");
                                    }
                                    else {
                                        reviewCount.setText("( "+reviewCountN+" Reviews )");
                                    }

                                }
                            }
                            else {
                                ratingBar.setVisibility(View.GONE);
                            }
                        }else {
                            ratingBar.setVisibility(View.GONE);
                        }
                    } catch (JSONException e) {
                        ratingBar.setVisibility(View.GONE);
                        e.printStackTrace();
                    }

                }, error -> {
            ratingBar.setVisibility(View.GONE);
            Log.e("Volley", "" + error);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void getDonationData() {
        String tag_json_obj = "json_setDonationData_req";
        Map<String, String> params = new HashMap<String, String>();

        params.put("get_donation", "fetch");
        Log.d(TAG, "params" + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.DONATION, params, response -> {
            Log.d(TAG, " Donation Api response " + response.toString());
            try {
                if (response.has("msg")) {
                    JSONArray msgArray = response.getJSONArray("msg");
                    if (msgArray.length() > 0) {
                        // Fetch the first object from the array
                        JSONObject msgObject = msgArray.getJSONObject(0);

                        // Extract and log the "status" field
                        String status = msgObject.optString("status", "0"); // Default to "0" if not found
                        Log.d(TAG, "Status from msg: " + status);

                        // Check the status value
                        isDonationAvailable = status.equals("1");

                        // Use the extracted status value
                        prepareMenuData(isDonationAvailable);
                    } else {
                        Log.e(TAG, "msg array is empty.");
                    }
                }
                populateExpandableList();
            } catch (JSONException e) {
                prepareMenuData(isDonationAvailable);
                populateExpandableList();
                e.printStackTrace();
                Log.e("TAG_JSON_ERROR", "Error parsing JSON: " + e.getMessage());
            }
        }, error -> {
            prepareMenuData(isDonationAvailable);
            populateExpandableList();
            error.printStackTrace();
            VolleyLog.d("TAG002", "Error: " + error.getMessage());

            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(MyProfilePage.this, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void prepareMenuData(boolean isDonationAvailable) {

        /* Home */
        MenuModel menuModel = new MenuModel(getResources().getString(menu_home), getResources().getDrawable(R.drawable.home), true, false); //Menu of Android Tutorial. No sub menus
        headerList.add(menuModel);
        if (!menuModel.hasChildren) childList.put(menuModel, null);
        /* Profile */
        MenuModel ProfileModel = new MenuModel(getResources().getString(R.string.profile), getResources().getDrawable(R.drawable.profile_), true, false); //Menu of Android Tutorial. No sub menus
        headerList.add(ProfileModel);
/////////////////////////////////////////////Booking///////////////////////////////////////////////////
        menuModel = new MenuModel(getResources().getString(R.string.booking), getResources().getDrawable(R.drawable.booking), true, true); //Menu of Java Tutorials
        headerList.add(menuModel);

        List<MenuModel> childModelsList = new ArrayList<>();
        MenuModel childModel = new MenuModel(getResources().getString(R.string.pending1), getResources().getDrawable(R.drawable.new_booking), false, false);
        childModelsList.add(childModel);

        childModel = new MenuModel(getResources().getString(R.string.accept), getResources().getDrawable(R.drawable.accepted), false, false);
        childModelsList.add(childModel);

        childModel = new MenuModel(getResources().getString(R.string.completed), getResources().getDrawable(R.drawable.completed), false, false);
        childModelsList.add(childModel);

        childModel = new MenuModel(getResources().getString(R.string.rejected), getResources().getDrawable(R.drawable.rejected), false, false);
        childModelsList.add(childModel);

        if (menuModel.hasChildren) {
            childList.put(menuModel, childModelsList);
        }

/////////////////////////////////////////////Post Booking///////////////////////////////////////////////////
        childModelsList = new ArrayList<>();
        menuModel = new MenuModel(getString(R.string.post_booking), getResources().getDrawable(R.drawable.booking), true, true); //Menu of Python Tutorials
        headerList.add(menuModel);
        childModel = new MenuModel(getString(R.string.post_new_ride), getResources().getDrawable(R.drawable.post_book), false, false);
        childModelsList.add(childModel);
        childModel = new MenuModel(getString(R.string.post_bookings), getResources().getDrawable(R.drawable.post_book_calendar), false, false);
        childModelsList.add(childModel);

        if (menuModel.hasChildren) childList.put(menuModel, childModelsList);
/////////////////////////////////////////////Cabs/Drivers///////////////////////////////////////////////////
        // for single item
        MenuModel carAndDriverMenu = new MenuModel(getString(R.string.cabs_drivers), getResources().getDrawable(R.drawable.carss), true, false); //Menu of Android Tutorial. No sub menus
        headerList.add(carAndDriverMenu);

        // for sub menu
        /*childModelsList = new ArrayList<>();
        menuModel = new MenuModel(getString(R.string.cabs_drivers), getResources().getDrawable(R.drawable.carss), true, true); //Menu of Python Tutorials
        headerList.add(menuModel);
        childModel = new MenuModel(getString(R.string.my_cabs), getResources().getDrawable(R.drawable.car_list), false, false);
        childModelsList.add(childModel);
        childModel = new MenuModel(getString(R.string.my_drivers), getResources().getDrawable(R.drawable.drivers), false, false);
        childModelsList.add(childModel);

        if (menuModel.hasChildren) childList.put(menuModel, childModelsList);*/
/////////////////////////////////////////////Account///////////////////////////////////////////////////
        childModelsList = new ArrayList<>();
        MenuModel membModel = new MenuModel(getString(R.string.membership), getResources().getDrawable(R.drawable.membership_icon), true, false); //Menu of Android Tutorial. No sub menus
        headerList.add(membModel);


        childModelsList = new ArrayList<>();
        menuModel = new MenuModel(getString(R.string.account), getResources().getDrawable(R.drawable.profile), true, true); //Menu of Python Tutorials
        headerList.add(menuModel);

        childModel = new MenuModel(getString(R.string.my_account), getResources().getDrawable(R.drawable.arm_up), false, false);
        childModelsList.add(childModel);

//        childModel = new MenuModel(getString(R.string.membership), getResources().getDrawable(R.drawable.membership_icon), false, false);
//        childModelsList.add(childModel);

        childModel = new MenuModel(getString(R.string.transactions), getResources().getDrawable(R.drawable.transaction), false, false);
        childModelsList.add(childModel);

        if (menuModel.hasChildren) {
            childList.put(menuModel, childModelsList);
        }
/////////////////////////////////////////////Donation///////////////////////////////////////////////////

        if (isDonationAvailable) {
            MenuModel donationPageMenuItem = new MenuModel(getString(R.string.donation), getResources().getDrawable(R.drawable.ic_money), true, false); //Menu of Android Tutorial. No sub menus
            headerList.add(donationPageMenuItem);
        }

/////////////////////////////////////////////Support///////////////////////////////////////////////////
        childModelsList = new ArrayList<>();
        menuModel = new MenuModel(getString(R.string.help_support), getResources().getDrawable(R.drawable.support), true, true); //Menu of Python Tutorials
        headerList.add(menuModel);
        childModel = new MenuModel(getString(R.string.support), getResources().getDrawable(R.drawable.help), false, false);
        childModelsList.add(childModel);

        childModel = new MenuModel(getString(R.string.penalty), getResources().getDrawable(R.drawable.alert), false, false);
        childModelsList.add(childModel);

        childModel = new MenuModel(getString(R.string.privacy_policy), getResources().getDrawable(R.drawable.privacy_24), false, false);
        childModelsList.add(childModel);

        childModel = new MenuModel(getString(R.string.refund_policy), getResources().getDrawable(R.drawable.refund_24), false, false);
        childModelsList.add(childModel);

        /*childModel = new MenuModel(getString(R.string.my_cities), getResources().getDrawable(R.drawable.location), false, false);
        childModelsList.add(childModel);*/

        if (menuModel.hasChildren) {
            childList.put(menuModel, childModelsList);
        }
/////////////////////////////////////////////Refer And Earn///////////////////////////////////////////////////
        MenuModel referModel = new MenuModel(getString(R.string.refer_earn), getResources().getDrawable(R.drawable.refer), true, false); //Menu of Android Tutorial. No sub menus
        headerList.add(referModel);


/////////////////////////////////////////////Refer And Earn///////////////////////////////////////////////////
        childModelsList = new ArrayList<>();
        menuModel = new MenuModel(getString(R.string.language), getResources().getDrawable(R.drawable.translation), true, true); //Menu of Python Tutorials
        headerList.add(menuModel);

        childModel = new MenuModel(getString(R.string.text_english), getResources().getDrawable(R.drawable.us), false, false);
        childModelsList.add(childModel);

        childModel = new MenuModel(getString(R.string.text_hindi), getResources().getDrawable(R.drawable.india), false, false);
        childModelsList.add(childModel);

        if (menuModel.hasChildren) {
            childList.put(menuModel, childModelsList);
        }

/////////////////////////////////////////////Notification///////////////////////////////////////////////////
        MenuModel notificationModel = new MenuModel(getString(R.string.notification), getResources().getDrawable(R.drawable.notification), true, false); //Menu of Android Tutorial. No sub menus
        headerList.add(notificationModel);

/////////////////////////////////////////////Logout///////////////////////////////////////////////////
        /*MenuModel servicesModel = new MenuModel(getString(R.string.services), null, true, false); //Menu of Android Tutorial. No sub menus
        headerList.add(servicesModel);

        MenuModel vCardModel = new MenuModel(getString(R.string.free_v_card), getResources().getDrawable(R.drawable.visit_card), true, false); //Menu of Android Tutorial. No sub menus
        headerList.add(vCardModel);

        MenuModel taxiBillingModel = new MenuModel(getString(R.string.taxi_billing), getResources().getDrawable(R.drawable.taxi_bill), true, false); //Menu of Android Tutorial. No sub menus
        headerList.add(taxiBillingModel);

        MenuModel taxiFleetModel = new MenuModel(getString(R.string.taxi_fleet), getResources().getDrawable(R.drawable.fleet_management), true, false); //Menu of Android Tutorial. No sub menus
        headerList.add(taxiFleetModel);*/

        MenuModel logoutModel = new MenuModel(getString(R.string.logout), getResources().getDrawable(R.drawable.log_out), true, false); //Menu of Android Tutorial. No sub menus
        headerList.add(logoutModel);
    }

    private void populateExpandableList() {

        expandableListAdapter = new ExpandableListAdapter(this, headerList, childList);
        expandableListView.setAdapter(expandableListAdapter);

        expandableListView.setOnGroupClickListener((parent, v, groupPosition, id) -> {
            if (headerList.get(groupPosition).isGroup) {
                if (!headerList.get(groupPosition).hasChildren) {
                    drawerClicked(headerList.get(groupPosition).menuName);
                }
            }
            return false;
        });

        expandableListView.setOnChildClickListener((parent, v, groupPosition, childPosition, id) -> {
            if (childList.get(headerList.get(groupPosition)) != null) {
                MenuModel model = childList.get(headerList.get(groupPosition)).get(childPosition);
                drawerClicked(model.menuName);
            }
            return false;
        });
    }

    private void moveToMainPage(String fragmentName){
        Intent mainPage = new Intent(MyProfilePage.this, MainActivity.class);
        mainPage.putExtra("fragmentName", fragmentName);
        startActivity(mainPage);
        finish();
    }

    private void moveToNextPage(Class className){
        Intent mainPage = new Intent(MyProfilePage.this, className);
        startActivity(mainPage);
//        finish();
    }

    private void drawerClicked(String id) {
        Log.d(TAG, "id: "+id);
        if (getResources().getString(menu_home).equals(id)) {
            moveToMainPage("");
            onPause();
        } else if (getResources().getString(R.string.profile).equals(id)) {
            BaseUrl.nextPage(MyProfilePage.this, ProfileDetails.class);
        } else if (getResources().getString(R.string.pending1).equals(id)) {
            moveToMainPage("new");
            onPause();
        } else if (getResources().getString(R.string.chat).equals(id)) {
            moveToMainPage("chat");
            onPause();

        } else if (getResources().getString(R.string.accept).equals(id)) {
            moveToMainPage("accept");
            onPause();

        } else if (getResources().getString(R.string.completed).equals(id)) {
            moveToMainPage("complete");
            onPause();

        } else if (getResources().getString(R.string.rejected).equals(id)) {
            moveToMainPage("reject");
            onPause();

        } else if (getResources().getString(R.string.post_new_ride).equals(id)) {
            overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, PostNewRide.class);
            onPause();
        } else if (getResources().getString(R.string.post_bookings).equals(id)) {
            overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, AllPostBookings.class);
            onPause();
        } else if (getResources().getString(R.string.my_cabs).equals(id)) {
            overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, CabListActivity.class);
            onPause();
        } else if (getResources().getString(R.string.my_drivers).equals(id)) {
            overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, DriverActivity.class);
            onPause();
        } else if (getResources().getString(R.string.cabs_drivers).equals(id)) {
            overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, MyDriversAndCabs.class);
            onPause();
        } else if (getResources().getString(R.string.donation).equals(id)) {
            overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, DonationPage.class);
            onPause();
        } else if (getResources().getString(R.string.my_account).equals(id)) {
            overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, AccountActivity.class);
            onPause();
        } else if (getResources().getString(R.string.membership).equals(id)) {
            overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, Membership.class);
            onPause();
        } else if (getResources().getString(R.string.transactions).equals(id)) {
            overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, TransHistoryActivity.class);
            onPause();
        } else if (getResources().getString(R.string.support).equals(id)) {
            overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, SupportActivity.class);
            onPause();
        } else if (getResources().getString(R.string.penalty).equals(id)) {
            overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, PenaltyChart.class);
            onPause();
        } else if (getResources().getString(R.string.privacy_policy).equals(id)) {
            Intent privacyIntent = new Intent(MyProfilePage.this, WebViewActivity.class);
            privacyIntent.putExtra("type", "privacy");
            startActivity(privacyIntent);
            onPause();
        } else if (getResources().getString(R.string.refund_policy).equals(id)) {
            Intent refundIntent = new Intent(MyProfilePage.this, WebViewActivity.class);
            refundIntent.putExtra("type", "refund");
            startActivity(refundIntent);
            onPause();
        }/* else if (getResources().getString(R.string.my_cities).equals(id)) {
            Intent refundIntent = new Intent(MyProfilePage.this, CityActivity.class);
            startActivity(refundIntent);
            onPause();
        }*/ else if (getResources().getString(R.string.text_english).equals(id)) {
            setNewLocale(this, LocaleManager.ENGLISH);
        } else if (getResources().getString(R.string.text_hindi).equals(id)) {
            setNewLocale(this, LocaleManager.HINDI);
        } else if (getResources().getString(R.string.refer_earn).equals(id)) {
            overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, ReferAndEarn.class);
            onPause();
        } else if (getResources().getString(R.string.notification).equals(id)) {
            openNotification();
        } else if (getResources().getString(R.string.logout).equals(id)) {
            logoutUser();
        } else if (getResources().getString(R.string.services).equals(id)) {
        } else if (getResources().getString(R.string.free_v_card).equals(id)) {
            Intent privacyIntent = new Intent(MyProfilePage.this, WebViewActivity.class);
            privacyIntent.putExtra("type", id);
            startActivity(privacyIntent);
            onPause();
        } else if (getResources().getString(R.string.taxi_billing).equals(id)) {
            Intent privacyIntent = new Intent(MyProfilePage.this, WebViewActivity.class);
            privacyIntent.putExtra("type", id);
            startActivity(privacyIntent);
            onPause();
        } else if (getResources().getString(R.string.taxi_fleet).equals(id)) {
            Intent privacyIntent = new Intent(MyProfilePage.this, WebViewActivity.class);
            privacyIntent.putExtra("type", id);
            startActivity(privacyIntent);
            onPause();
        } else {
            Toast.makeText(activity, "CLicked But Nothing Happened :(", Toast.LENGTH_SHORT).show();
        }
    }

    private void setNewLocale(AppCompatActivity mContext, @LocaleManager.LocaleDef String language) {
        LocaleManager.setNewLocale(this, language);
        Intent intent = mContext.getIntent();
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    private void openNotification() {
        Log.d("MainActivityNotification", "Navigating to inboxActivity");

        overridePendingTransition(R.anim.enter, R.anim.exit);
        session.setInt(Session.LAST_NOTI_SEEN, session.getInt(Session.LAST_NOTI_SEEN));
//        bottomNavigationView.removeBadge(R.id.inbox_menu);

        // Navigating to inboxActivity (Check if this activity is correct)
        Constant.goToNextActivity(this, inboxActivity.class);

        onPause();
    }

    private void logoutUser() {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Logout");
        progressDialog.setMessage("Please wait...");
        progressDialog.setCancelable(false);
        progressDialog.show();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("vendor_id", session.getString(Session.VENDOR_ID));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.LOGOUT_USER, params, response -> {
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    progressDialog.dismiss();
                    session.logout(MyProfilePage.this);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            progressDialog.dismiss();
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(MyProfilePage.this, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(1000 * 20, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void back(){
        Intent mainPage = new Intent(MyProfilePage.this, MainActivity.class);
        startActivity(mainPage);
        finish();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        back();
    }

    @SuppressLint("ResourceType")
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

        TextView membership_ribbon = findViewById(R.id.membership_ribbon);
        CircleImageView profileImage = findViewById(R.id.ivProfilePic);

        username.setText(session.getUserDetails().get(Session.FULL_NAME));
        user_id.setText("Vendor ID : " + session.getUserDetails().get(Session.VENDOR_ID));
        company_name.setText("Company Name : " + session.getUserDetails().get(Session.COMPANY_NAME));
        wallet.setText(getString(R.string.wallet_balance) + session.getUserDetails().get(Session.WALLET_AMOUNT));

        if (session.getString(Session.MEMBERSHIP).equalsIgnoreCase("0")) {
            profileImage.setBorderColor(ContextCompat.getColor(MyProfilePage.this, android.R.color.transparent));

            username.setTextColor(Color.parseColor(getString(R.color.black)));
            user_id.setTextColor(Color.parseColor(getString(R.color.black)));
            company_name.setTextColor(Color.parseColor(getString(R.color.black)));
            wallet.setTextColor(Color.parseColor(getString(R.color.black)));
            days_left_tv.setTextColor(Color.parseColor(getString(R.color.black)));
            leftDaysString.setTextColor(Color.parseColor(getString(R.color.black)));

            membership_ribbon.setVisibility(View.VISIBLE);
            membership_ribbon.setOnClickListener(view -> {
                overridePendingTransition(R.anim.enter, R.anim.exit);
                Constant.goToNextActivity(activity, Membership.class);
                onPause();
            });
            line.setVisibility(View.GONE);
            leftDaysLayout.setVisibility(View.GONE);
            memberShipBackground.setVisibility(View.GONE);

//            headerLayout.setBackgroundColor(Color.parseColor(getString(R.color.white)));
        } else {
            membership_ribbon.setVisibility(View.GONE);

            profileImage.setBorderColor(ContextCompat.getColor(MyProfilePage.this, R.color.yellow));
            username.setTextColor(Color.parseColor(getString(R.color.white)));
            user_id.setTextColor(Color.parseColor(getString(R.color.white)));
            company_name.setTextColor(Color.parseColor(getString(R.color.white)));
            wallet.setTextColor(Color.parseColor(getString(R.color.white)));
           /* days_left_tv.setTextColor(Color.parseColor(getString(R.color.white)));
            leftDaysString.setTextColor(Color.parseColor(getString(R.color.white)));*/

            /*Drawable backgroundDrawable = ContextCompat.getDrawable(this, R.drawable.navigation_header_background);
            headerLayout.setBackground(backgroundDrawable);*/

            days_left_tv.setText(session.getString(Session.MEMBERSHIP_DAYS_LEFT));

            System.out.println("URL " + BaseUrl.BASE_URL + session.getUserDetails().get(Session.PROFILE_IMAGE));
            String ulr = BaseUrl.BASE_URL + session.getUserDetails().get(Session.PROFILE_IMAGE);
            Glide.with(MyProfilePage.this).load(ulr).placeholder(R.drawable.app_logo).into(profileImage);
        }

    }
}