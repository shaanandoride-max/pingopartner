package com.pingo.partner.fragments;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewpager.widget.ViewPager;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.gson.Gson;
import com.pingo.partner.util.App;
import com.pingo.partner.R;
import com.pingo.partner.activity.ContentListPage;
import com.pingo.partner.activity.DriverJobActivity;
import com.pingo.partner.activity.ForSalePage;
import com.pingo.partner.activity.InvoiceActivity;
import com.pingo.partner.activity.Membership;
import com.pingo.partner.activity.MyDriversAndCabs;
import com.pingo.partner.activity.ProfileActivity;
import com.pingo.partner.activity.UserDocumentPage;
import com.pingo.partner.activity.availablecars.AllAvailCars;
import com.pingo.partner.activity.postbookings.AllPostBookings;
import com.pingo.partner.adapters.BookingAdapter;
import com.pingo.partner.adapters.SliderAdapter;
import com.pingo.partner.classes.DepthPageTransformer;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.model.Slider;
import com.pingo.partner.service.AddMoneyToWallet;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.MultiLanguageApp;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

public class HomeFragment extends Fragment {

    private final List<BookingModel> bookingModels = new ArrayList<>();
    private final List<BookingModel> leadsBookedBookingModels = new ArrayList<>();
    private BookingAdapter bookingAdapter;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout refreshLayout;
    private Context activity;
    private ProgressDialog progressDialog;
    private HomeFragment fragment;
    private TextView pendingText, profileSteps, CDSteps;

    private ViewPager mPager;
    private ArrayList<Slider> sliderArrayList;
    private LinearLayout mMarkersLayout;
    private int size;
    private Handler handler;
    private Runnable Update;
    private int currentPage = 0, currentBookingSet = 1, totalBookingSet = 1;
    private Timer swipeTimer;

    String notificationBookingId = "";

    int listCount = 0;

    String TAG = "HomeFragmentData";

    RadioGroup radio;

    RadioButton all, leads, Bookings;
    int selectedTab = 0;

    ImageView postBookingButtonImage, freeVehicleButtonImage, memberShipButtonImage, temp,
            driverJobButtonImage, cabDriverButtonImage, InvoiceButtonImage, forSaleButtonImage;

    ExtendedFloatingActionButton extendedFloatingActionButton;
    Session session;
    CardView profileProgressStagesCard, CDProgressStagesCard;
    ImageView closeProfileStagesBtn, closeCDStagesBtn;

    LinearLayout listLayout, profileProgressStages, CDProgressStages;
    FrameLayout profileProgress, CDProgress;

    private ProgressBar progressBar;
    LinearLayoutManager manager;
    private boolean isLoading = false;
    private boolean dataFetchingInProgress = false;

    private boolean loading = false;

//    NestedScrollView nestedScrollView;

    String runningDataSet = "0"; // 0 for leads, 1 for booking


    public HomeFragment() {
        // Required empty public constructor
    }

    public HomeFragment(ExtendedFloatingActionButton extendedFloatingActionButton) {
        // Required empty public constructor
        this.extendedFloatingActionButton = extendedFloatingActionButton;
    }

    private void loadMoreItems() {
        isLoading = true;
//        bookingAdapter.addLoadingFooter();  // show loading at bottom

        if (!dataFetchingInProgress) {
            new Handler().postDelayed(this::callNextSet, 1500);  // small delay to simulate network
        }
    }

    public void callNextSet() {
        Log.d(TAG, "callNextSet run ");

        if (isLoading) {
//            bookingAdapter.removeLoadingFooter();
            isLoading = false;
        }

        /*bookingAdapter.removeLoadingFooter();
        bookingAdapter.addLoadingFooter();  // show loader for next batch*/

        if (selectedTab == 0) {
            if (runningDataSet.equalsIgnoreCase("1")) {
                getBookingList(Constant.getString(activity, Session.VENDOR_ID), false);
            } else {
                getLeadsBookingList(true);
            }
        } else if (selectedTab == 1) {
            getLeadsBookingList(false);
        } else {
            getBookingList(Constant.getString(activity, Session.VENDOR_ID), false);
        }

        Log.d(TAG, "Requesting page: " + currentBookingSet + " of " + totalBookingSet);
    }


    private void resetDataValues() {
//        listLayout.setVisibility(View.GONE);
//        bookingModels.clear();
//        leadsBookedBookingModels.clear();
        bookingAdapter.setLastPage(false);
        listCount = 0;
        bookingAdapter.notifyDataSetChanged();
        currentBookingSet = 1;
        totalBookingSet = 1;
    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        activity = getActivity();

        session = new Session(requireActivity());

        if (getArguments() != null) {
            try {
                notificationBookingId = getArguments().getString("bookingId");
                Log.d("LeadsNewBookingId", "Received data: " + notificationBookingId);
            } catch (Exception e) {
//                throw new RuntimeException(e);
            }
            Log.d("LeadsNewBookingId", "Received data: " + notificationBookingId);
        }

        if (activity != null) {
            progressDialog = new ProgressDialog(getContext());
            progressDialog.setTitle("Updating Data");
            progressDialog.setMessage("Please Wait...");
            progressDialog.setCancelable(false);
            progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        }

        postBookingButtonImage = view.findViewById(R.id.postBookingButtonImage);
        freeVehicleButtonImage = view.findViewById(R.id.freeVehicleButtonImage);
        memberShipButtonImage = view.findViewById(R.id.memberShipButtonImage);
        progressBar = view.findViewById(R.id.progressBar);
        temp = view.findViewById(R.id.temp);
        driverJobButtonImage = view.findViewById(R.id.driverJobButtonImage);
        cabDriverButtonImage = view.findViewById(R.id.cabDriverButtonImage);
        InvoiceButtonImage = view.findViewById(R.id.InvoiceButtonImage);
        forSaleButtonImage = view.findViewById(R.id.forSaleButtonImage);
        all = view.findViewById(R.id.all);
        leads = view.findViewById(R.id.leads);
        Bookings = view.findViewById(R.id.bookings);
        profileProgressStagesCard = view.findViewById(R.id.profileProgressStagesCard);
        CDProgressStagesCard = view.findViewById(R.id.CDProgressStagesCard);
        closeProfileStagesBtn = view.findViewById(R.id.closeProfileStagesBtn);

        closeCDStagesBtn = view.findViewById(R.id.closeCDStagesBtn);
//        nestedScrollView = view.findViewById(R.id.nested_scrollview);


        fragment = this;
        bookingAdapter = new BookingAdapter(bookingModels, activity, fragment, null, null, false, false, true);
        manager = new LinearLayoutManager(getActivity());
        recyclerView = view.findViewById(R.id.recyclerviewhome);
        recyclerView.setLayoutManager(manager);
        recyclerView.setAdapter(bookingAdapter);

        /*recyclerView.setHasFixedSize(true);
        recyclerView.setNestedScrollingEnabled(false);
        recyclerView.setItemViewCacheSize(20);
        recyclerView.setDrawingCacheEnabled(true);
        recyclerView.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_HIGH);*/

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                // ✅ FAB animation
                if (extendedFloatingActionButton != null) {
                    if (dy > 12 && extendedFloatingActionButton.isExtended()) {
                        extendedFloatingActionButton.shrink();
                    }

                    if (dy < -12 && !extendedFloatingActionButton.isExtended()) {
                        extendedFloatingActionButton.extend();
                    }

                    if (!recyclerView.canScrollVertically(-1)) { // Top reached
                        extendedFloatingActionButton.extend();
                    }
                }

                // ✅ Pagination logic (converted from scrollY logic)
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();

                Log.e(TAG, "isLoading: " + isLoading + " currentBookingSet: " + currentBookingSet
                        + " totalBookingSet: " + totalBookingSet + " LastPage: " + bookingAdapter.isLastPage());

                if (!isLoading && currentBookingSet <= totalBookingSet && !bookingAdapter.isLastPage()) {
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                            && firstVisibleItemPosition >= 0) {
                        Log.d(TAG, "RecyclerView: Triggering loadMoreItems()");
                        loadMoreItems();
                    }
                } else if (currentBookingSet > totalBookingSet
                        && !bookingAdapter.isLastPage()
                        && runningDataSet.equalsIgnoreCase("0")) {
                    resetDataValues();
                    runningDataSet = "1";
                    loadMoreItems();
                }
            }
        });


        pendingText = view.findViewById(R.id.pending_text);
        refreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        listLayout = view.findViewById(R.id.listLayout);
        profileProgressStages = view.findViewById(R.id.profileProgressStages);
        CDProgressStages = view.findViewById(R.id.CDProgressStages);
        profileProgress = view.findViewById(R.id.profileProgress);
        CDProgress = view.findViewById(R.id.CDProgress);
        profileSteps = view.findViewById(R.id.profileSteps);
        CDSteps = view.findViewById(R.id.CDSteps);
        radio = view.findViewById(R.id.radio);

        radio.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int checkedId) {

                changeDataSet(checkedId);

                /*if (progressBar.getVisibility() != View.VISIBLE) {
                    progressBar.setVisibility(View.VISIBLE);
                }
                if (checkedId == R.id.allBooking) {
                    listLayout.setVisibility(View.GONE);
                    allBooking.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_path_selected));
                    allBooking.setTextColor(getResources().getColor(R.color.white));
                    leadsBooking.setBackground(null);
                    leadsBooking.setTextColor(getResources().getColor(R.color.black));
                    selectedTab = 0;
                    getOtherAppsUrlLiat(false);
                } else {
                    listLayout.setVisibility(View.GONE);
                    leadsBooking.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_urgent_selected));
                    leadsBooking.setTextColor(getResources().getColor(R.color.white));
                    allBooking.setBackground(null);
                    allBooking.setTextColor(getResources().getColor(R.color.black));
                    selectedTab = 1;
                    getLeadsBookingList(notificationBookingId);
                }*/
            }
        });

        /*recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                if (extendedFloatingActionButton != null) {
                    // Shrink on scroll down
                    if (dy > 12 && extendedFloatingActionButton.isExtended()) {
                        extendedFloatingActionButton.shrink();
                    }

                    // Extend on scroll up
                    if (dy < -12 && !extendedFloatingActionButton.isExtended()) {
                        extendedFloatingActionButton.extend();
                    }

                    // Extend when completely at the top
                    if (!recyclerView.canScrollVertically(-1)) {
                        extendedFloatingActionButton.extend();
                    }
                }
            }
        });*/


        /*nestedScrollView.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener)
                (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {

                    // FAB animation handling
                    if (extendedFloatingActionButton != null) {
                        if (scrollY - oldScrollY > 12 && extendedFloatingActionButton.isExtended()) {
                            extendedFloatingActionButton.shrink();
                        }

                        if (oldScrollY - scrollY > 12 && !extendedFloatingActionButton.isExtended()) {
                            extendedFloatingActionButton.extend();
                        }

                        if (scrollY == 0) {
                            extendedFloatingActionButton.extend();
                        }
                    }

                    // 📌 PAGINATION logic (instead of RecyclerView's onScrollListener)
                    View lastChild = nestedScrollView.getChildAt(nestedScrollView.getChildCount() - 1);
                    Log.e(TAG, "lastChildCount: " + nestedScrollView.getChildCount() +" lastChildCount: " + (nestedScrollView.getChildCount()-1));
                    if (lastChild != null) {
                        int diff = lastChild.getBottom() - (nestedScrollView.getHeight() + scrollY);

                        Log.e(TAG, "isLoading: " + isLoading + " currentBookingSet: "+currentBookingSet + " totalBookingSet: "+
                                totalBookingSet + " LastPage: "+bookingAdapter.isLastPage());
                        if (diff < 300 && !isLoading) {
                            Log.d(TAG, "NestedScrollView: Triggering loadMoreItems()");
                            loadMoreItems(); // ← your pagination method

                            if (currentBookingSet < totalBookingSet && !bookingAdapter.isLastPage()) {
                                loadMoreItems();
                            }
                            else if (currentBookingSet >= totalBookingSet && bookingAdapter.isLastPage() && runningDataSet.equalsIgnoreCase("0")) {
                                resetDataValues();
                                runningDataSet = "1";
                                loadMoreItems();
                            }
                        }
                    }
                });*/



        View topLayout = view.findViewById(R.id.topLayout);
        TextView viewMore = view.findViewById(R.id.viewMore);

        viewMore.setOnClickListener(view1 -> {
            if (topLayout.getVisibility() == View.VISIBLE) {
                topLayout.setVisibility(View.GONE);
                viewMore.setText("View More");
            } else {
                topLayout.setVisibility(View.VISIBLE);
                viewMore.setText("View Less");
            }
        });




        /*recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            boolean isVisible = true;

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy > 10 && isVisible) {
                    hideTopContainer();
                    isVisible = false;
                } else if (dy < -10 && !isVisible && !recyclerView.canScrollVertically(-1)) {
                    showTopContainer();
                    isVisible = true;
                }
            }



            private void hideTopContainer() {
                topLayout.animate()
                        .translationY(-topLayout.getHeight())
                        .alpha(0f)
                        .setDuration(300)
                        .withEndAction(() -> topLayout.setVisibility(View.GONE))
                        .start();
            }

            private void showTopContainer() {
                topLayout.setVisibility(View.VISIBLE);
                topLayout.setTranslationY(-topLayout.getHeight());
                topLayout.setAlpha(0f);
                topLayout.animate()
                        .translationY(0)
                        .alpha(1f)
                        .setDuration(300)
                        .start();
            }

        });*/


        LinearLayout lvl_itemclick = view.findViewById(R.id.lvl_itemclick);
        lvl_itemclick.setOnClickListener(view1 -> {
            getActivity().overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, AllPostBookings.class);
        });

        LinearLayout lvl_itemclick2 = view.findViewById(R.id.lvl_itemclick2);
        lvl_itemclick2.setOnClickListener(view1 -> {
            getActivity().overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, AllAvailCars.class);
        });

        LinearLayout lvl_itemclick3 = view.findViewById(R.id.lvl_itemclick3);
        lvl_itemclick3.setOnClickListener(view1 -> {
            getActivity().overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, Membership.class);
        });

        LinearLayout lvl_itemclick4 = view.findViewById(R.id.lvl_itemclick4);
        lvl_itemclick4.setOnClickListener(view1 -> {
            getActivity().overridePendingTransition(R.anim.enter, R.anim.exit);
            Constant.goToNextActivity(activity, DriverJobActivity.class);
        });

        LinearLayout lvl_forSaleItemclick = view.findViewById(R.id.forSale);
        lvl_forSaleItemclick.setOnClickListener(view1 -> {
            Intent forSaleList = new Intent(getActivity(), ForSalePage.class);
            startActivity(forSaleList);
        });

        LinearLayout lvl_itemclick6 = view.findViewById(R.id.lvl_itemclick6);
        lvl_itemclick6.setOnClickListener(view1 -> {
            Intent cabsList = new Intent(getActivity(), MyDriversAndCabs.class);
            startActivity(cabsList);
        });

        LinearLayout invoiceLayout = view.findViewById(R.id.invoiceLayout);
        invoiceLayout.setOnClickListener(view1 -> {
            Intent invoiceClass = new Intent(getActivity(), InvoiceActivity.class);
//            requireActivity().finish();
            startActivity(invoiceClass);
        });

        LinearLayout contentList = view.findViewById(R.id.contentList);
        contentList.setOnClickListener(view1 -> {
            Intent contentDataPage = new Intent(getActivity(), ContentListPage.class);
            startActivity(contentDataPage);
            requireActivity().finish();
        });





//        refreshLayout.setRefreshing(true);
        refreshLayout.setOnRefreshListener(() -> {
            resetDataValues();
            bookingModels.clear();
            Log.d(TAG, "selectedTab: " + selectedTab);
//            setHomeIcons();
            HomeFragment.this.GetSlider(view);
            if (selectedTab == 0) {
                getLeadsBookingList(true);
            }
            if (selectedTab == 1) {
                getLeadsBookingList(false);
            } else {
                getBookingList(Constant.getString(activity, Session.VENDOR_ID), false);
            }
        });

        if (progressBar.getVisibility() != View.VISIBLE) {
            progressBar.setVisibility(View.VISIBLE);
        }
        setHomeIcons();
        GetSlider(view);

//        getLeadsBookingList(true);
        getLeadsBookingList(false);

        setProfileStages();
        return view;
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void changeDataSet(int checkedId) {
        resetDataValues();
        bookingModels.clear();
        bookingAdapter.notifyDataSetChanged();
        recyclerView.setVisibility(View.GONE);
        pendingText.setVisibility(View.GONE);
        if (progressBar.getVisibility() != View.VISIBLE) {
            progressBar.setVisibility(View.VISIBLE);
        }
//                BaseUrl.hideKeyboard(requireContext(), view);

        if (checkedId == R.id.all) {
            all.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_path_selected));
            all.setTextColor(getResources().getColor(R.color.white));
            leads.setBackground(requireActivity().getDrawable(R.drawable.rb_leads_bg_path_unselected));
            leads.setTextColor(getResources().getColor(R.color.black));
            Bookings.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_urgent_unselected));
            Bookings.setTextColor(getResources().getColor(R.color.black));
            selectedTab = 0;
            getLeadsBookingList(true);
        } else if (checkedId == R.id.leads) {
            all.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_path_unselected));
            all.setTextColor(getResources().getColor(R.color.black));
            leads.setBackground(requireActivity().getDrawable(R.drawable.rb_leads_bg_path_selected));
            leads.setTextColor(getResources().getColor(R.color.white));
            Bookings.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_urgent_unselected));
            Bookings.setTextColor(getResources().getColor(R.color.black));
            selectedTab = 1;
            getLeadsBookingList(false);
        } else {
            all.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_path_unselected));
            all.setTextColor(getResources().getColor(R.color.black));
            leads.setBackground(requireActivity().getDrawable(R.drawable.rb_leads_bg_path_unselected));
            leads.setTextColor(getResources().getColor(R.color.black));
            Bookings.setBackground(requireActivity().getDrawable(R.drawable.rb_bg_urgent_selected));
            Bookings.setTextColor(getResources().getColor(R.color.white));
            selectedTab = 2;
            getBookingList(Constant.getString(activity, Session.VENDOR_ID), false);
        }
    }

    public void refreshWithNewLocation() {
        bookingModels.clear();
        // Optionally, reload nearby bookings or refresh lists
        resetDataValues();
        if (selectedTab == 0) {
            getLeadsBookingList(true);
        }
        if (selectedTab == 1) {
            getLeadsBookingList(false);
        } else {
            getBookingList(Constant.getString(activity, Session.VENDOR_ID), false);
        }
    }


    @SuppressLint("SetTextI18n")
    private void setProfileStages() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_profile_complete_status", "get_profile_complete_status");
        Log.d(TAG, "setProfileStages params: " + params);
        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.APP_SETTINGS, params, response -> {
            Log.d(TAG, "setProfileStages response: " + response.toString());
            try {
                if (response.getBoolean("status") && response.getJSONObject("msg").getBoolean("vendor_profile_complete_status")) {

                    int profileCompleteFieldCount = 0;
                    // set basic details filed complete count
                    String profileFieldCount = "/2";

                    if (BaseUrl.checkProfileStages(getContext(), "1")) {
                        profileCompleteFieldCount++;
                    }

                    /*if (BaseUrl.checkProfileStages(getContext(), "2")){
                        profileCompleteFieldCount ++;
                    }

                    if (BaseUrl.checkProfileStages(getContext(), "3")){
                        profileCompleteFieldCount ++;
                    }*/

                    if (BaseUrl.checkProfileStages(getContext(), "4")) {
                        profileCompleteFieldCount++;
                    }


                    if (profileCompleteFieldCount != 2) {
                        // Get current layout params and cast to LinearLayout.LayoutParams
                        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) profileProgress.getLayoutParams();

// Set the new weight (e.g., 2 out of 4 total weightSum)
                        layoutParams.weight = profileCompleteFieldCount;  // Set this to whatever proportion you want

// Re-apply the updated layout params
                        profileProgress.setLayoutParams(layoutParams);

                        profileSteps.setText(profileCompleteFieldCount + profileFieldCount);
                        profileProgressStagesCard.setVisibility(View.VISIBLE);
                    } else {
                        checkCabList(Constant.getString(activity, Session.VENDOR_ID));
                        profileProgressStagesCard.setVisibility(View.GONE);
                    }

                    closeProfileStagesBtn.setOnClickListener(view -> {
                        profileProgressStagesCard.setVisibility(View.GONE);
                    });

                    profileProgressStagesCard.setOnClickListener(view -> {
                        if (!BaseUrl.checkProfileStages(getContext(), "1")) {
                            BaseUrl.nextPage(getActivity(), ProfileActivity.class);
                        }/*else if (!BaseUrl.checkProfileStages(getContext(), "2")){
                            BaseUrl.nextPage(getActivity(), CompanyDetails.class);
                        }else if (!BaseUrl.checkProfileStages(getContext(), "3")){
                            BaseUrl.nextPage(getActivity(), BankDetailsPage.class);
                        }*/ else if (!BaseUrl.checkProfileStages(getContext(), "4")) {
                            BaseUrl.nextPage(getActivity(), UserDocumentPage.class);
                        }
                    });
                } else {
                    Log.e(TAG, "Failed to set Profile Stages");
                }
            } catch (JSONException e) {
                Log.e(TAG, "Failed to set Profile Stages");
//                throw new RuntimeException(e);
            }
        }, error -> {
            error.printStackTrace();
            Log.d(TAG, "Volley Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    @SuppressLint("SetTextI18n")
    private void setCabDriverCard(int CDCompleteCount) {
        if (CDCompleteCount != 2) {
            // Get current layout params and cast to LinearLayout.LayoutParams
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CDProgress.getLayoutParams();

// Set the new weight (e.g., 2 out of 4 total weightSum)
            layoutParams.weight = CDCompleteCount;  // Set this to whatever proportion you want

// Re-apply the updated layout params
            CDProgress.setLayoutParams(layoutParams);

            CDSteps.setText(CDCompleteCount + "/2");
            CDProgressStagesCard.setVisibility(View.VISIBLE);
        } else CDProgressStagesCard.setVisibility(View.GONE);

        closeCDStagesBtn.setOnClickListener(view -> {
            CDProgressStagesCard.setVisibility(View.GONE);
        });

        CDProgressStagesCard.setOnClickListener(view -> {
            Intent mainPage = new Intent(getActivity(), MyDriversAndCabs.class);
            startActivity(mainPage);
        });


    }

    private void checkCabList(String vendorID) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_vendor_cab", "anything");
        params.put("vendor_id", vendorID);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.CAB_LIST, params, response -> {
            Log.d("TAGert", response.toString());

            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");

                    if (jsonArray.length() > 0) {
                        checkDriverData(Constant.getString(activity, Session.VENDOR_ID));
                    } else {
                        setCabDriverCard(0);
                    }

                } else {
                    setCabDriverCard(0);
                }
            } catch (JSONException e) {
                setCabDriverCard(0);
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void checkDriverData(String vendorID) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_vendor_driver", "anything");
        params.put("vendor_id", vendorID);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.DRIVER_LIST_API, params, response -> {
            Log.d("TAG", response.toString());

            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    if (jsonArray.length() > 0) {
                        setCabDriverCard(2);
                    } else {
                        setCabDriverCard(1);
                    }
                } else {
                    setCabDriverCard(1);
                }
            } catch (JSONException e) {
                setCabDriverCard(1);
                e.printStackTrace();
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                VolleyLog.d("TAG", "Error: " + error.getMessage());
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void GetSlider(View view) {
        // Step 1: Reset all previous data/views
        if (swipeTimer != null) {
            swipeTimer.cancel();
            swipeTimer.purge();
            swipeTimer = null;
        }

        if (handler != null && Update != null) {
            handler.removeCallbacks(Update);
        }

        sliderArrayList = new ArrayList<>();

        if (mMarkersLayout != null) {
            mMarkersLayout.removeAllViews(); // clear markers
        }

        if (mPager != null && mPager.getAdapter() != null) {
            mPager.setAdapter(null); // reset pager
        }

        String url = BaseUrl.BASE_URL + "get_slider.php";
        StringRequest jsonObjReq = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONObject msg = json.getJSONObject("msg");
                        String etat = msg.getString("etat");

                        if (etat.equals("1")) {
                            for (int i = 0; i < msg.length() - 1; i++) {
                                JSONObject jsonObject = msg.getJSONObject(String.valueOf(i));
                                sliderArrayList.add(new Slider(
                                        jsonObject.getString("id"),
                                        jsonObject.getString("type"),
                                        jsonObject.getString("type_id"),
                                        jsonObject.getString("type"),
                                        jsonObject.getString("img"),
                                        jsonObject.getString("contact"),
                                        jsonObject.getString("banner_url")
                                ));
                            }

                            mMarkersLayout = view.findViewById(R.id.layout_markers);
                            mPager = view.findViewById(R.id.pager);

                            SliderAdapter sliderAdapter = new SliderAdapter(sliderArrayList, getActivity(), R.layout.lyt_slider, "home");
                            mPager.setAdapter(sliderAdapter);

                            App.addMarkers(0, sliderArrayList, mMarkersLayout, getActivity());

                            mPager.setPageTransformer(true, new DepthPageTransformer());

                            // Auto-scroll setup
                            handler = new Handler();
                            currentPage = 0;
                            size = sliderArrayList.size();

                            Update = () -> {
                                if (currentPage == size) currentPage = 0;
                                mPager.setCurrentItem(currentPage++, true);
                            };

                            swipeTimer = new Timer();
                            swipeTimer.schedule(new TimerTask() {
                                @Override
                                public void run() {
                                    handler.post(Update);
                                }
                            }, 3000, 3000);

                            mPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
                                @Override
                                public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                                }

                                @Override
                                public void onPageSelected(int position) {
                                    currentPage = position;
                                    handler.removeCallbacks(Update);
                                    handler.postDelayed(Update, 3000);
                                }

                                @Override
                                public void onPageScrollStateChanged(int state) {
                                }
                            });
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> {
            Log.e("GetSlider error:", "Check Your Internet Connection!" + error.getMessage());
        }) {
            @Override
            protected Map<String, String> getParams() {
                return new HashMap<>();
            }
        };

        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq);
    }


    @SuppressLint("NotifyDataSetChanged")
    private void getBookingList(String string, boolean changeToLead) {
        runningDataSet = "1";
//        BaseUrl.showProgressDialog(progressDialog);

        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_booking", "fetch");
        params.put("vendor_id", string);
        params.put("updated_api_booking", "anything");
        params.put("screen", "home");
        params.put("page", String.valueOf(currentBookingSet));
        Log.e(TAG, "getBookingList: " + params);

        @SuppressLint({"NotifyDataSetChanged", "UseCompatLoadingForDrawables"})
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d(TAG, " getBookingList:- " + response.toString());
            try {

                totalBookingSet = response.getInt("total_pages");
                currentBookingSet = response.getInt("current_page");

                List<BookingModel> temp = new ArrayList<>();

                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        BookingModel model = new Gson().fromJson(jsonObject.toString(), BookingModel.class);
                        if ((model.getStatus().equalsIgnoreCase("confirmed") ||
                                model.getStatus().equalsIgnoreCase("vendor_pass"))) {
                            if (!model.getPost_by_id().equalsIgnoreCase(Constant.getString(getContext(), Session.VENDOR_ID))) {
                                model.setBookingOwnerType("Pingo");
                                temp.add(model);
                            }
                        }
                    }

                    Log.d(TAG, "changeToLead : " + changeToLead + " temp size: " + temp.isEmpty());

                    if (changeToLead && temp.isEmpty()) {
                        changeDataSet(R.id.leads);
                        return;
                    }


                    new Handler(Looper.getMainLooper()).post(() -> {
                        bookingAdapter.removeLoadingFooter(); // ✅ 1. Remove footer

                        int oldSize = bookingModels.size();   // ✅ 2. Take size AFTER removing footer
                        bookingModels.addAll(temp);   // ✅ 3. Add new data
                        bookingAdapter.notifyItemRangeInserted(oldSize, temp.size()); // ✅ 4. Notify range

                        if (currentBookingSet == 1 && !bookingModels.isEmpty()) {
                            setListAdapter(); // Only on first page load
                        }

//                        bookingAdapter.removeLoadingFooter();


                        // ✅ Handle pagination footer ONLY here
                        if (currentBookingSet < totalBookingSet || (currentBookingSet == totalBookingSet && selectedTab == 0)) {
                            currentBookingSet++;
                            bookingAdapter.addLoadingFooter(); // Add after data is inserted
                        } else {
                            bookingAdapter.setLastPage(true);
                        }

                        isLoading = false;

                        if (currentBookingSet == totalBookingSet){
                            getOtherAppsUrlLiat(false, false);
                        }
                    });


                } else {
                    bookingAdapter.removeLoadingFooter();
                    if (changeToLead) {
                        changeDataSet(R.id.leads);
                        return;
                    }
                    getOtherAppsUrlLiat(false, false);
                }

            } catch (JSONException e) {
                getOtherAppsUrlLiat(false, false);
                if (changeToLead) {
                    changeDataSet(R.id.leads);
                    return;
                } else {
                    setListAdapter();
                }
                e.printStackTrace();
                Log.d(TAG, "getBookingList error: " + e);
            }
        }, error -> {
            if (changeToLead) {
                changeDataSet(R.id.leads);
                return;
            } else {
                setListAdapter();
            }
            error.printStackTrace();
            if (refreshLayout != null) {
                refreshLayout.setRefreshing(false);
            }
            Log.d(TAG, "Volley Error: " + error.getMessage());
        });

        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }


    private void hideProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (progressDialog != null && progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            }, 2000); // 2-second delay
        }
    }

    private void showProgressDialog() {
        if (progressDialog != null && !progressDialog.isShowing()) {
            progressDialog.show();
        }
    }

    public void AcceptRejectBooking(final String id, final boolean isAccept, final String adminCommision) {
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("updated_api_booking", "anything");
        params.put("update_booking", "upd");
        params.put("booking_id", id);
        params.put("vendor_id", Constant.getString(activity, Session.VENDOR_ID));
        if (isAccept) {
            params.put("status", "confirmed");
        } else {
            params.put("status", "cancelled");
        }
        Log.e("TAG", "AcceptRejectBooking: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                Log.d("TAG", response.toString());
                try {
                    BaseUrl.hideProgressDialog(progressDialog);
                    boolean status = response.getBoolean("status");
                    if (status) {
                        if (isAccept) {
                            Constant.showToast(activity, "Accept Successfully...", 1);
                            int UserAmount = Integer.parseInt(Constant.getString(activity, Session.WALLET_AMOUNT));
                            Log.e("TAG", "onClick: balanceLeft" + UserAmount);
                            int balanceLeft = UserAmount - Integer.parseInt(adminCommision);
                            Log.e("TAG", "onClick: balanceLeft" + balanceLeft);
                            Constant.setString(activity, Session.WALLET_AMOUNT, String.valueOf(balanceLeft));
                            Intent serviceIntent = new Intent(activity, AddMoneyToWallet.class);
                            serviceIntent.putExtra("points", Constant.getString(activity, Session.WALLET_AMOUNT));
                            serviceIntent.putExtra("action", "Admin Commission Amount for booking id: " + id);
                            serviceIntent.putExtra("txn_type", "debit");
                            serviceIntent.putExtra("txn_amount", adminCommision);
                            activity.startService(serviceIntent);
//                            ((MainActivity) activity).updatenavigationHeader();
                        } else {
                            Constant.showToast(activity, "Reject Successfully...", 1);
                        }
                        getBookingList(Constant.getString(activity, Session.VENDOR_ID), false);
                    } else {
                        if (response.getString("message").equalsIgnoreCase("This Booking is Already Assign to Another Vendor")) {
                            Constant.showToast(activity, response.getString("message"), 1);
                            getBookingList(Constant.getString(activity, Session.VENDOR_ID), false);
                            return;
                        }
                        Constant.showToast(activity, "Not Updated Try Again...", 1);
                    }
                } catch (JSONException e) {
                    BaseUrl.hideProgressDialog(progressDialog);
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                Log.d(TAG, "Volley Error: " + error.getMessage());
                BaseUrl.hideProgressDialog(progressDialog);
               /* if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
                }*/
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    @SuppressLint("NotifyDataSetChanged")
    private void getOtherAppsUrlLiat(boolean changeToLeads, boolean isAll) {
        runningDataSet = "1";
        recyclerView.setVisibility(View.GONE);
        if (!isAll) {
            listCount = 0;
            bookingAdapter.notifyDataSetChanged();
        }

        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_url", "fetch");
        Log.e(TAG, "getCabZ4youBookingLiat: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.OTHER_API, params, response -> {
            Log.d(TAG, " RESPONSE:- " + response.toString());

            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    // Parse the 'output' array
                    JSONArray outputArray = response.getJSONArray("output");
                    for (int i = 0; i < outputArray.length(); i++) {
                        JSONObject outputObject = outputArray.getJSONObject(i);
                        if (outputObject.getString("company_name").equalsIgnoreCase("Cabz4you")) {
                            if (outputObject.has("booking")) {
                                // Save booking data in a string
                                String bookingUrl = outputObject.getString("booking");
                                String baseUrl = outputObject.getString("api_url");
                                Log.d(TAG, "Image URL: " + baseUrl);
                                getOthersAppBookings(baseUrl, bookingUrl, changeToLeads);
                            }
                        }
                    }
                }else {
                    setListAdapter();
                }
            } catch (JSONException e) {
                e.printStackTrace();
                setListAdapter();
            }
        }, error -> {
            error.printStackTrace();
            setListAdapter();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            /*if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(getActivity(), getResources().getString(R.string.connection_time_out), 1);
            }*/
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);

    }

    public void getOthersAppBookings(String baseUrl, String bookingUrl, boolean changeToLeads) {
        bookingAdapter.setLastPage(true);
        String tag_json_obj1 = "json_other_api_req";
        Map<String, String> params1 = new HashMap<String, String>();
        params1.put("get_booking", "fetch");
        params1.put("vendor_type", "0");
        params1.put("vendor_id", Constant.getString(getContext(), Session.VENDOR_ID));
        params1.put("screen", "home");
        Log.e(TAG, "other_api: " + params1);

        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq1 = new CustomVolleyJsonRequest(Request.Method.POST,
                bookingUrl, params1, response1 -> {

            Log.d(TAG, "other_api response:-" + response1.toString());

            try {
                boolean otherApiStatus = response1.getBoolean("status");
                if (otherApiStatus) {
                    JSONArray jsonArray = response1.getJSONArray("0");

                    List<BookingModel> temp = new ArrayList<>();

                    for (int bookingItmes = 0; bookingItmes < jsonArray.length(); bookingItmes++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(bookingItmes);
                        if (jsonObject.getString("status").equalsIgnoreCase("vendor_pass") ||
                                jsonObject.getString("status").equalsIgnoreCase("confirmed")) {
                            BookingModel model = new Gson().fromJson(jsonObject.toString().replaceAll("\\n", ""), BookingModel.class);
                            model.setBookingOwnerType("CabZ");
                            model.setImage(baseUrl + model.getImage());
                            temp.add(model);
                        }
                    }

                    /*// Now sort based on user location proximity
                    try {
                        double userLat = Double.parseDouble(Constant.getString(getContext(), Session.USER_LOCATION_LATITUDE));
                        double userLng = Double.parseDouble(Constant.getString(getContext(), Session.USER_LOCATION_LONGITUDE));

                        Collections.sort(temp, (b1, b2) -> {
                            double lat1 = Double.parseDouble(b1.getLatitude_from());
                            double lng1 = Double.parseDouble(b1.getLongitude_from());
                            double lat2 = Double.parseDouble(b2.getLatitude_from());
                            double lng2 = Double.parseDouble(b2.getLongitude_from());

                            float[] dist1 = new float[1];
                            float[] dist2 = new float[1];

                            Location.distanceBetween(userLat, userLng, lat1, lng1, dist1);
                            Location.distanceBetween(userLat, userLng, lat2, lng2, dist2);

                            boolean b1Exact = (lat1 == userLat && lng1 == userLng);
                            boolean b2Exact = (lat2 == userLat && lng2 == userLng);

                            if (b1Exact && !b2Exact) return -1;
                            if (!b1Exact && b2Exact) return 1;

                            return Float.compare(dist1[0], dist2[0]);
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }*/

                    int oldSize = bookingModels.size();   // ✅ 2. Take size AFTER removing footer
                    bookingModels.addAll(temp);   // ✅ 3. Add new data
                    bookingAdapter.notifyItemRangeInserted(oldSize, temp.size());
                    isLoading = false;
                }
                setListAdapter();
            } catch (JSONException e) {
                e.printStackTrace();
                setListAdapter();
            }
        }, error -> {
            error.printStackTrace();
            setListAdapter();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            /*if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(getActivity(), getResources().getString(R.string.connection_time_out), 1);
            }*/
        });
        jsonObjReq1.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq1, tag_json_obj1);
    }

    @SuppressLint("NotifyDataSetChanged")
    private void getLeadsBookingList(boolean isAll) {
        runningDataSet = "0";
        if (currentBookingSet == 1) {
            recyclerView.setVisibility(View.GONE);
            bookingModels.clear();
            leadsBookedBookingModels.clear();
            listCount = 0;
        }
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_lead", "fetch");
        params.put("page", String.valueOf(currentBookingSet));
        Log.e(TAG, "getLeadsBookingList: " + params);

        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.Leads, params, response -> {
            Log.d(TAG, "getLeadsBookingList: " + response.toString());

            try {

                totalBookingSet = response.getInt("total_pages");
                currentBookingSet = response.getInt("current_page");

                // Check if the status is true
                if (response.getBoolean("status")) {
                    // Get the msg array from the response
                    JSONArray msgArray = response.getJSONArray("msg");
                    ArrayList<BookingModel> tempDataList = new ArrayList<>();
                    // Loop through the msg array and populate the ArrayList
                    for (int i = 0; i < msgArray.length(); i++) {
                        JSONObject leadJson = msgArray.getJSONObject(i);
                        BookingModel model = new BookingModel();
                        model.setLeadsBooking(true);
                        model.setId(leadJson.getString("id"));
                        model.setBooking_from(leadJson.getString("pickup_address"));
                        model.setBooking_to(leadJson.getString("drop_address"));
                        model.setPickup_address(leadJson.getString("pickup_address"));
                        model.setCab_type(leadJson.getString("vehicle"));
                        model.setContact(leadJson.getString("phone"));
                        model.setStatus(leadJson.getString("status"));
                        model.setMessage(leadJson.getString("message"));
                        model.setCreated_at(leadJson.getString("created_at"));
                        model.setLatitude_from(leadJson.getString("lat_from"));
                        model.setLongitude_from(leadJson.getString("long_from"));
                        model.setLatitude_to(leadJson.getString("lat_to"));
                        model.setLongitude_to(leadJson.getString("long_to"));


                        /*if (!notificationBookingId.isEmpty() && notificationBookingId.equalsIgnoreCase(leadJson.getString("id"))) {
                            Log.d(TAG, "LeadsNewBookingId: " + "id:- " + leadJson.getString("id") + " notificationBookingId:- " + notificationBookingId);
                            Log.d(TAG, "LeadsNewBookingId: " + "Received data: " + " id:- " + model.getId() + " pickup_address:- " +
                                    model.getBooking_from() + " drop_address:- " + model.getBooking_to() + " message:- " + model.getMessage());
                            Intent serviceIntent = new Intent(getContext(), LeadsBookingDetail.class);
                            serviceIntent.putExtra("bookingData", model);
                            activity.startActivity(serviceIntent);
                            notificationBookingId = "";
                            return;
                        }*/


                        model.setBookingOwnerType("Leads");

                        tempDataList.add(model);

                        /*if (model.getStatus().equalsIgnoreCase("1")) {
                            leadsBookedBookingModels.add(model);
                        } else {
                            bookingModels.add(model);
                        }*/

                    }

                    new Handler(Looper.getMainLooper()).post(() -> {
                        bookingAdapter.removeLoadingFooter(); // ✅ 1. Remove footer

                        int oldSize = bookingModels.size();   // ✅ 2. Take size AFTER removing footer
                        bookingModels.addAll(tempDataList);   // ✅ 3. Add new data
                        bookingAdapter.notifyItemRangeInserted(oldSize, tempDataList.size()); // ✅ 4. Notify range

                        if (currentBookingSet == 1 && !bookingModels.isEmpty()) {
                            setListAdapter(); // Only on first page load
                        }

//                        bookingAdapter.removeLoadingFooter();


                        // ✅ Handle pagination footer ONLY here

                        if (currentBookingSet == totalBookingSet){
                            sortBookingModels();
                        }

                        if ((currentBookingSet < totalBookingSet) || (currentBookingSet == totalBookingSet && selectedTab == 0)) {
                            currentBookingSet++;
                            bookingAdapter.addLoadingFooter(); // Add after data is inserted
                        } else {
                            bookingAdapter.setLastPage(true);
                        }



                        isLoading = false;
                    });



                } else {
                    setListAdapter();
                    Log.e(TAG, "Status is false: " + response.getString("msg"));
                }

            } catch (JSONException e) {
                setListAdapter();
                e.printStackTrace();
                Log.e(TAG, "JSON Parsing error: " + e.getMessage());
            }
        }, error -> {
            setListAdapter();
            error.printStackTrace();
            /*if (isAll) {
                getOtherAppsUrlLiat(false, isAll);
            }*/
            Log.d(TAG, "Volley Error: " + error.getMessage());
           /* if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(getContext(), getResources().getString(R.string.connection_time_out), 1);
            }*/
        });

        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void sortBookingModels() {
        // Now sort based on user location proximity
        try {
            double userLat = Double.parseDouble(Constant.getString(getContext(), Session.USER_LOCATION_LATITUDE));
            double userLng = Double.parseDouble(Constant.getString(getContext(), Session.USER_LOCATION_LONGITUDE));

            Collections.sort(bookingModels, (b1, b2) -> {
                String latStr1 = b1.getLatitude_from();
                String lngStr1 = b1.getLongitude_from();
                String latStr2 = b2.getLatitude_from();
                String lngStr2 = b2.getLongitude_from();

                boolean isB1Invalid = TextUtils.isEmpty(latStr1) || TextUtils.isEmpty(lngStr1);
                boolean isB2Invalid = TextUtils.isEmpty(latStr2) || TextUtils.isEmpty(lngStr2);

                if (isB1Invalid && !isB2Invalid) return 1;  // b1 should go after
                if (!isB1Invalid && isB2Invalid) return -1; // b2 should go after
                if (isB1Invalid && isB2Invalid)
                    return 0;   // both invalid, keep as-is

                double lat1 = Double.parseDouble(latStr1);
                double lng1 = Double.parseDouble(lngStr1);
                double lat2 = Double.parseDouble(latStr2);
                double lng2 = Double.parseDouble(lngStr2);

                float[] dist1 = new float[1];
                float[] dist2 = new float[1];

                Location.distanceBetween(userLat, userLng, lat1, lng1, dist1);
                Location.distanceBetween(userLat, userLng, lat2, lng2, dist2);

                boolean b1Exact = (lat1 == userLat && lng1 == userLng);
                boolean b2Exact = (lat2 == userLat && lng2 == userLng);

                if (b1Exact && !b2Exact) return -1;
                if (!b1Exact && b2Exact) return 1;

                return Float.compare(dist1[0], dist2[0]);
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setListAdapter() {
        if (refreshLayout != null) {
            refreshLayout.setRefreshing(false);
        }

        if (progressBar.getVisibility() == View.VISIBLE) {
            progressBar.setVisibility(View.GONE);
        }

        listCount = bookingModels.size();

        if (bookingModels.isEmpty()) {
            pendingText.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            pendingText.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
        BaseUrl.hideProgressDialog(progressDialog);
    }

    public void setHomeIcons() {
//        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("getIcons", "anything");
        Log.e("TAG", "setHomeIcons: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.HOME_ICONS, params, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                Log.d("TAG", "setHomeIcons :- " + response.toString());
                try {
                    boolean status = response.getBoolean("status");
                    if (status) {
                        JSONArray iconsObjectList = response.getJSONArray("msg");

                        for (int i = 0; i < iconsObjectList.length(); i++) {
                            JSONObject iconObject = iconsObjectList.getJSONObject(i);
                            if (iconObject.getString("title").equalsIgnoreCase("0")) {
                                Glide.with(requireContext())
                                        .load(BaseUrl.BASE_URL + iconObject.getString("icon")) // Load first icon
                                        .placeholder(R.drawable.arm_up) // Placeholder image
                                        .into(postBookingButtonImage);
                            } else if (iconObject.getString("title").equalsIgnoreCase("1")) {
                                Glide.with(requireContext())
                                        .load(BaseUrl.BASE_URL + iconObject.getString("icon")) // Load first icon
                                        .placeholder(R.drawable.car) // Placeholder image
                                        .into(freeVehicleButtonImage);
                            } else if (iconObject.getString("title").equalsIgnoreCase("2")) {
                                Glide.with(requireContext())
                                        .load(BaseUrl.BASE_URL + iconObject.getString("icon")) // Load first icon
                                        .placeholder(R.drawable.membership_icon) // Placeholder image
                                        .into(memberShipButtonImage);
                            } else if (iconObject.getString("title").equalsIgnoreCase("3")) {
                                Glide.with(requireContext())
                                        .load(BaseUrl.BASE_URL + iconObject.getString("icon")) // Load first icon
                                        .placeholder(R.drawable.membership_icon) // Placeholder image
                                        .into(temp);
                            } else if (iconObject.getString("title").equalsIgnoreCase("4")) {
                                Glide.with(requireContext())
                                        .load(BaseUrl.BASE_URL + iconObject.getString("icon")) // Load first icon
                                        .placeholder(R.drawable.driver) // Placeholder image
                                        .into(driverJobButtonImage);
                            } else if (iconObject.getString("title").equalsIgnoreCase("5")) {
                                Glide.with(requireContext())
                                        .load(BaseUrl.BASE_URL + iconObject.getString("icon")) // Load first icon
                                        .placeholder(R.drawable.group) // Placeholder image
                                        .into(cabDriverButtonImage);
                            } else if (iconObject.getString("title").equalsIgnoreCase("6")) {
                                Glide.with(requireContext())
                                        .load(BaseUrl.BASE_URL + iconObject.getString("icon")) // Load first icon
                                        .placeholder(R.drawable.invoice_icon) // Placeholder image
                                        .into(InvoiceButtonImage);
                            } else if (iconObject.getString("title").equalsIgnoreCase("7")) {
                                Glide.with(requireContext())
                                        .load(BaseUrl.BASE_URL + iconObject.getString("icon")) // Load first icon
                                        .placeholder(R.drawable.car) // Placeholder image
                                        .into(forSaleButtonImage);
                            }
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                getBookingList(Constant.getString(activity, Session.VENDOR_ID), false);
                error.printStackTrace();
                VolleyLog.d("TAG", "Error: " + error.getMessage());
               /* if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
                }*/
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }



}