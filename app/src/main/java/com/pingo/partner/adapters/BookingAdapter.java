package com.pingo.partner.adapters;

import static com.pingo.partner.util.AppUtils.convertDateFormat;
import static com.pingo.partner.util.AppUtils.convertToTodayOrTomorrow;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.bumptech.glide.Glide;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.pingo.partner.R;
import com.pingo.partner.activity.AccountActivity;
import com.pingo.partner.activity.BookingActivity;
import com.pingo.partner.activity.BookingDetail;
import com.pingo.partner.activity.CabZBookingDetails;
import com.pingo.partner.activity.ChatDetailsPage;
import com.pingo.partner.activity.LeadsBookingDetail;
import com.pingo.partner.activity.Membership;
import com.pingo.partner.activity.postbookings.PostBookingDetail;
import com.pingo.partner.ads.Admob;
import com.pingo.partner.ads.AdsHelper;
import com.pingo.partner.ads.NativeCallBack;
import com.pingo.partner.ads.OpenAds;
import com.pingo.partner.fragments.AcceptedFragment;
import com.pingo.partner.fragments.HomeFragment;
import com.pingo.partner.fragments.NewFragment;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.model.CabListModel;
import com.pingo.partner.model.DriverList;
import com.pingo.partner.util.AppUtils;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.InternetConnection;
import com.pingo.partner.MultiLanguageApp;
import com.pingo.partner.util.ReportDialog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BookingAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    String TAG = "BookingAdapterData";

    private final List<BookingModel> bookingModels;
    private final Context context;
    private final HomeFragment fragment;
    private final List<CabListModel> cab_type_list = new ArrayList<>();
    private final List<DriverList> driverLists = new ArrayList<>();
    private final AcceptedFragment acceptedFragment;
    private ProgressDialog progressDialog;
    private final boolean show_status;
    private final boolean post_booking;
    String driverId, cabId, cabType, bookingId;
    private final static int MY_PERMISSIONS_REQUEST_CALL_PHONE = 23;

    // Values to identify and change the bookings design.
    private static final int ITEM_TYPE_AD = 0;
    private static final int PINGO_PARTNER = 1;
    private static final int LEADS = 2;
    private static final int CABZ4YOU = 3;
    private static final int LOADING_VIEW_TYPE = 4;


    View view;
    Intent callIntent;
    String chatContact;

    boolean isCallClicked = true;

    boolean setReportButton = false, showStatus = false;

    private int adsAfter = 2, AdPositionsGap = 2;

    private Set<Integer> invalidAdPositions = new HashSet<>();

    private SparseArray<NativeAd> adCache = new SparseArray<>();

    private boolean isLastPage = false;
    private boolean isLoadingAdded = false;

    private static final String FOOTER_TAG = "FOOTER";

    public void setLastPage(boolean lastPage) {
        this.isLastPage = lastPage;
    }

    public boolean isLastPage() {
        return isLastPage;
    }

    public void addLoadingFooter() {
        if (!isLastPage && !isLoadingAdded) {
            isLoadingAdded = true;

            // ✅ Add dummy footer model with tag
            BookingModel footer = new BookingModel();
            footer.setBookingOwnerType(FOOTER_TAG); // ← Important to prevent crash
            bookingModels.add(footer);
            notifyItemInserted(bookingModels.size() - 1);
        }
    }


    public void removeLoadingFooter() {
        if (isLoadingAdded && bookingModels.size() > 0) {
            int position = bookingModels.size() - 1;
            BookingModel item = bookingModels.get(position);

            // ✅ Only remove if it's actually the footer
            if (item.getBookingOwnerType() != null &&
                    item.getBookingOwnerType().equalsIgnoreCase(FOOTER_TAG)) {
                bookingModels.remove(position);
                notifyItemRemoved(position);
            }

            isLoadingAdded = false;
        }
    }



    public BookingAdapter(List<BookingModel> bookingModels, Context context, HomeFragment fragment,
                          NewFragment newfragment, AcceptedFragment acceptedFragment,
                          boolean post_booking, boolean show_status) {
        this.bookingModels = bookingModels;
        this.context = context;
        this.fragment = fragment;
        this.acceptedFragment = acceptedFragment;
        this.post_booking = post_booking;
        this.show_status = show_status;

        Log.d("NewFragmentData", " ListSize:- " + String.valueOf(bookingModels.size()));
    }

    public void showStatus(boolean showStatus){
        this.showStatus = showStatus;
    }

    /*public void showStatus(boolean showStatus){
        this.showStatus = showStatus;
    }*/

    public BookingAdapter(List<BookingModel> bookingModels, Context context,
                          HomeFragment fragment, NewFragment newfragment, AcceptedFragment acceptedFragment,
                          boolean post_booking, boolean show_status, boolean setReportButton) {
        this.bookingModels = bookingModels;
        this.context = context;
        this.fragment = fragment;
        this.acceptedFragment = acceptedFragment;
        this.post_booking = post_booking;
        this.show_status = show_status;
        this.setReportButton = setReportButton;

        Log.d("NewFragmentData", " ListSize:- " + String.valueOf(bookingModels.size()));
    }

    @Override
    public int getItemViewType(int position) {
        if (position >= bookingModels.size()) {
            return PINGO_PARTNER;
        }

        BookingModel model = bookingModels.get(position);
        String type = model.getBookingOwnerType();

        if (type == null) {
            return PINGO_PARTNER; // Fallback
        }

        if (type.equalsIgnoreCase(FOOTER_TAG)) {
            return LOADING_VIEW_TYPE;
        } else if (type.equalsIgnoreCase("CabZ")) {
            return CABZ4YOU;
        } else if (type.equalsIgnoreCase("Leads")) {
            return LEADS;
        } else {
            return PINGO_PARTNER;
        }
    }




    /*private int getRealPosition(int position) {
        if (!AdsConstants.SHOW_ADMOB.equalsIgnoreCase("1")) return position;
        int numberOfAdsBefore = (position + 1) / (adsAfter + 1);
        return position - numberOfAdsBefore;
    }*/

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == LOADING_VIEW_TYPE) {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_loading, parent, false);
        }else if (viewType == LEADS) {
            // leads booking design
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.leads_booking_design, parent, false);
        } else {
            // other booking design
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.booking_item, parent, false);
        }
        return new ImageHolder(view);
    }


    @SuppressLint({"ResourceType", "SetTextI18n"})
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, @SuppressLint("RecyclerView") int position) {

        if (getItemViewType(position) == LOADING_VIEW_TYPE) {
            // Don't bind anything for loading footer
            return;
        }

        final ImageHolder holder1 = (ImageHolder) holder;
        /*
        Leads - For Leads Booking
        Pingo - For Pingo Partner Booking
        CabZ - For CabZ4You Booking
         */

        /*if (holder instanceof AdViewHolder) {
            if (context instanceof Activity) {
                Admob.loadNativeAd(
                        ((AdViewHolder) holder).adContainer,
                        ((AdViewHolder) holder).placeholder,
                        (Activity) context,
                        this, // adapter instance
                        position,
                        invalidAdPositions
                );
            }
            return;
        }*/

        if (bookingModels.get(position) != null &&context instanceof Activity &&
                (bookingModels.get(position).getBookingOwnerType().equalsIgnoreCase("Leads") && Constant.getString(context, Session.LEAD_NATIVE_ADS_STATUS).equalsIgnoreCase("1") ||
                        !bookingModels.get(position).getBookingOwnerType().equalsIgnoreCase("Leads") && Constant.getString(context, Session.BOOKING_ADS_STATUS).equalsIgnoreCase("1"))) {

            int itemPosition = position + 1;
            if (AdPositionsGap <= itemPosition && itemPosition%AdPositionsGap == 0) {
                Admob.loadNativeAd(
                        holder1.adContainer,
                        holder1.placeholder,
                        null,
                        (Activity) context,
                        false, new NativeCallBack() {
                            @Override
                            public void onLoaded() {
                                holder1.adContainer.setVisibility(View.VISIBLE);
                                holder1.placeholder.setVisibility(View.GONE);
                            }

                            @Override
                            public void onFailed() {
                                holder1.adContainer.setVisibility(View.GONE);
                                holder1.placeholder.setVisibility(View.GONE);
                            }
                        });
            }
            else {
                holder1.adContainer.setVisibility(View.GONE);
                holder1.placeholder.setVisibility(View.GONE);
            }
        }


        /*if (position >= bookingModels.size()) {
            bookingModels.remove(bookingModels.size() - 1); // remove last data item
            notifyItemRemoved(position); // notify adapter of removal
            return;
        }*/

        if (position < bookingModels.size()) {
            final BookingModel bookingModel = bookingModels.get(position);
            try {
                if (showStatus){
                    holder1.booking_track_status.setVisibility(View.VISIBLE);
                }else {
                    holder1.booking_track_status.setVisibility(View.GONE);
                }
            } catch (Exception e) {
//            throw new RuntimeException(e);
            }


        /*if (bookingModel.getBookingOwnerType().equalsIgnoreCase("CabZ")) {

//            holder1.postByLayout.setVisibility(View.VISIBLE);
            if (bookingModel.getId() != null) {
                holder1.bookingId.setText(bookingModel.getId());
            } else {
                holder1.bookingId.setText("No Booking Id");
            }
            if (bookingModel.getBooking_type().equalsIgnoreCase("Website")){
                if (!bookingModel.getPet().isEmpty() && !bookingModel.getPet().equals("0") || !bookingModel.getLuggage().isEmpty() && !bookingModel.getLuggage().equals("0")){
                    holder1.spatialBooking.setVisibility(View.VISIBLE);
                    changeTextColor(holder1.spatialBooking, Color.BLUE);
                }
            }
            holder1.accept_lyt.setVisibility(View.VISIBLE);
            if (bookingModel.getStatus() != null) {
                if (bookingModel.getStatus().equalsIgnoreCase("completed")) {
                    holder1.booking_track_status.setText("Completed");
                    holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.colorPrimary));
//                holder1.booking_box.setBackgroundColor(context.getResources().getColor(R.color.black));

                    holder1.tvTaxIncludeExclude.setVisibility(View.GONE);
                    holder1.accept_lyt.setVisibility(View.GONE);
                } else if (bookingModel.getStatus().equalsIgnoreCase("vendor_pass")) {
                    holder1.booking_track_status.setText("New Booking");
                    holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.yellow));
                    holder1.accept_lyt.setVisibility(View.VISIBLE);
//                holder1.booking_box.setBackgroundColor(context.getResources().getColor(R.color.black));
                } else if (bookingModel.getStatus().equalsIgnoreCase("confirmed")) {
                    if (bookingModel.getDriver_id().equalsIgnoreCase("0")) {
                        holder1.booking_track_status.setText("Accepted");
                        holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.green));
//                    holder1.booking_driver_lyt.setVisibility(View.GONE);
                    } else {
                        holder1.booking_track_status.setText("Accepted & Assigned");
                        holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.green));
//                    holder1.booking_driver_lyt.setVisibility(View.VISIBLE);
                        holder1.assign_ride.setText("Change Driver/Cab");
                    }
                    holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.green));
//                holder1.booking_box.setBackgroundColor(context.getResources().getColor(R.color.black));

                    holder1.tvTaxIncludeExclude.setVisibility(View.GONE);
                    holder1.accept_lyt.setVisibility(View.GONE);
                } else if (bookingModel.getStatus().equalsIgnoreCase("cancelled")) {
                    holder1.booking_track_status.setText("Reject");
//                // holder1.date_text_to.setVisibility(View.GONE);
//                holder1.booking_box.setBackgroundColor(context.getResources().getColor(R.color.black));
                    holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.red));

                    holder1.tvTaxIncludeExclude.setVisibility(View.GONE);
                    holder1.accept_lyt.setVisibility(View.GONE);
                } else if (bookingModel.getStatus().equalsIgnoreCase("booked")) {
//                holder1.cardView.setVisibility(View.GONE);
                }
                if (bookingModel.getStatus().equalsIgnoreCase("vendor_pass")) {
//                holder1.accept_lyt.setVisibility(View.VISIBLE);
                } else {
//                holder1.accept_lyt.setVisibility(View.GONE);
                }

                if (bookingModel.getStatus().equalsIgnoreCase("confirmed")) {
                    if (!TextUtils.isEmpty(bookingModel.getOn_ride()) && bookingModel.getOn_ride().equalsIgnoreCase("0")) {
//                    holder1.start_ride.setVisibility(View.VISIBLE);
                    } else {
//                    holder1.start_ride.setVisibility(View.GONE);
                    }
                    if (bookingModel.getDriver_id().equalsIgnoreCase("0")) {
//                    holder1.complete_ride.setVisibility(View.GONE);
                    } else {
//                    holder1.complete_ride.setVisibility(View.VISIBLE);
                    }
//                holder1.assign_lyt.setVisibility(View.VISIBLE);
                } else {
//                holder1.assign_lyt.setVisibility(View.GONE);
                }
            }

            if (bookingModel.getPickup_date() != null) {
                holder1.date_text.setText(bookingModel.getPickup_date());
            }

            if (bookingModel.getDrop_date() != null) {
                holder1.booking_status.setText(bookingModel.getDrop_date());
            }

            if (bookingModel.getPickup_address() != null) {
                holder1.pick_up_address_text.setText(bookingModel.getPickup_address());
            }

            if (bookingModel.getDrop_add() != null) {
                holder1.drop_address_text.setText(bookingModel.getDrop_add());
            }

            if (bookingModel.getDriver_name() != null) {
                holder1.booking_driver_id.setText(bookingModel.getDriver_name());
            }
            if (bookingModel.getCab_no() != null) {
                holder1.booking_cab_id.setText(bookingModel.getCab_no());
            }
            if (bookingModel.getPickup_time() != null) {
                holder1.time_text.setText(Constant.getTimeOnly(context, bookingModel.getPickup_date() + " " + bookingModel.getPickup_time()));
            }
            if (bookingModel.getBooking_from() != null) {
                if (bookingModel.getTrip_type().equalsIgnoreCase("LOCAL")) {
                    holder1.booking_from.setText(bookingModel.getBooking_from() + "\n" + bookingModel.getBooking_to());
                } else {
                    holder1.booking_from.setText(bookingModel.getBooking_from());
                }
            }


            if (bookingModel.getBooking_to() != null) {
                System.out.println("TRIP : " + bookingModel.getPid());
                if (bookingModel.getTrip_type().equalsIgnoreCase("Local")) {
                    holder1.booking_to.setText(bookingModel.getPid());
                    holder1.to_icon.setVisibility(View.INVISIBLE);
                    holder1.ivDotedLine.setVisibility(View.INVISIBLE);
                } else {
                    holder1.booking_to.setText(bookingModel.getBooking_to());
                    holder1.to_icon.setVisibility(View.VISIBLE);
                    holder1.ivDotedLine.setVisibility(View.VISIBLE);
                }
            }


            if (bookingModel.getBooking_stops().contains("\n")){
                bookingModel.getBooking_stops().replace("\\n","");
                System.out.println("B_STOPS: "+bookingModel.getBooking_stops());
            }
            if ((bookingModel.getBooking_stops() != null) && (!bookingModel.getBooking_stops().isEmpty()) && (!bookingModel.getBooking_stops().equals("\n"))){
                holder1.booking_stops.setVisibility(View.VISIBLE);
                holder1.stopView.setVisibility(View.VISIBLE);

                holder1.booking_stops.setText(Html.fromHtml(bookingModel.getBooking_stops().replace("\\n","")));
            }else{
                holder1.booking_stops.setVisibility(View.GONE);
                holder1.stopView.setVisibility(View.GONE);
            }


            if (bookingModel.getPrice() != null) {
                SpannableString content = new SpannableString(context.getResources().getString(R.string.currency) + bookingModel.getPrice());
//            content.setSpan(new UnderlineSpan(), 0, content.length(), 0);

                holder1.booking_price.setText(content);
                holder1.vendor_price.setText(context.getResources().getString(R.string.currency) + (Integer.parseInt(bookingModel.getPrice()) - Integer.parseInt(bookingModel.getAdmin_commission())));
            }

            if (bookingModel.getDistance() != null && !bookingModel.getDistance().trim().isEmpty()
                    && bookingModel.getExtra_price() != null && !bookingModel.getExtra_price().trim().isEmpty()) {
                holder1.booking_extra_km_charges.setVisibility(View.VISIBLE);
                holder1.booking_extra_km_charges.setText("Package km: " + bookingModel.getDistance() + "\nExtra km rate: " + context.getResources().getString(R.string.currency) + bookingModel.getExtra_price());
            } else {
                holder1.booking_extra_km_charges.setVisibility(View.GONE);
            }

            if (bookingModel.getTrip_type() != null) {
                holder1.vendor_trip_type.setText(bookingModel.getTrip_type());
            }

            if (bookingModel.getKm_limit() != null) {
                SpannableString content = new SpannableString(bookingModel.getKm_limit() + " Kms");
                content.setSpan(new UnderlineSpan(), 0, content.length(), 0);
                holder1.km_limit.setText(content);
            }

            if (bookingModel.getExtra_km_charge() != null) {
                SpannableString content = new SpannableString(context.getResources().getString(R.string.currency) + bookingModel.getExtra_km_charge());
                content.setSpan(new UnderlineSpan(), 0, content.length(), 0);
                holder1.extra_km_charge.setText(content);
            }

            if (bookingModel.getAdmin_commission() != null) {
                SpannableString content = new SpannableString(" ₹" + (Double.parseDouble(bookingModel.getPrice()) - Double.parseDouble(bookingModel.getAdmin_commission())));
                content.setSpan(new UnderlineSpan(), 0, content.length(), 0);
                holder1.booking_admin_commision.setText(content);
            }

            if (bookingModel.getCab_type() != null) {
                holder1.booking_cab_type.setText(bookingModel.getCab_type());
            }
            if (bookingModel.getRemark() != null) {
                holder1.booking_remark.setText(bookingModel.getRemark());
            }
            if (bookingModel.getTrip_type() != null) {
                holder1.booking_trip_type.setText(bookingModel.getTrip_type());
            }
            if (bookingModel.getBooking_type() != null && !bookingModel.getBooking_type().trim().isEmpty()) {
                holder1.booking_type.setVisibility(View.VISIBLE);
                if (bookingModel.getCompany_booking_type() == null || bookingModel.getCompany_booking_type().isEmpty()){
                    if (bookingModel.getBooking_type().equalsIgnoreCase("Admin") || bookingModel.getBooking_type().equalsIgnoreCase("Website")) {
                        holder1.booking_type.setText("Cabz4You");
                    } else if (bookingModel.getBooking_type().equalsIgnoreCase("Vendor App")) {
                        holder1.booking_type.setText("Vendor");
                    } else {
                        holder1.booking_type.setText(bookingModel.getBooking_type());
                    }
                }else{
                    holder1.booking_type.setText(bookingModel.getCompany_booking_type());
                }

            } else {
                holder1.booking_type.setVisibility(View.GONE);
            }

            if (bookingModel.getCab_image() != null && !bookingModel.getCab_image().trim().isEmpty()) {
                Glide.with(context).load(BaseUrl.CABZ_ADMIN_URL + bookingModel.getCab_image()).into(holder1.img_car);
            }

            if (bookingModel.getImage() != null && !bookingModel.getImage().trim().isEmpty()) {
                holder1.imgStatus.setVisibility(View.VISIBLE);
                System.out.println("STATUS: "+bookingModel.getStatus());
                //  System.out.println("CUSTOMER DETAIL: "+bookingModel.getCustomer_name()+" "+bookingModel.getCustomer_contact());
                if (acceptedFragment != null) {
                    holder1.llContact.setVisibility(View.VISIBLE);
                    holder1.name.setText("CUSTOMER NAME\n"+bookingModel.getCust_name());
                    holder1.number.setText("CUSTOMER NUMBER\n"+bookingModel.getCust_mob());
                }else{
                    holder1.llContact.setVisibility(View.GONE);
                }
                holder1.number.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(Intent.ACTION_DIAL);
                        intent.setData(Uri.parse("tel:"+bookingModel.getContact()));
                        context.startActivity(intent);
                    }
                });

                Glide.with(context).load("https://cabz4you.com/cabzvendor_api/" + bookingModel.getImage()).into(holder1.imgStatus);

                System.out.println("IMAGE: "+"https://cabz4you.com/cabzvendor_api/"+bookingModel.getImage());
            } else {
                holder1.imgStatus.setVisibility(View.GONE);
                holder1.llContact.setVisibility(View.GONE);
            }

            if (bookingModel.getTax() != null) {
                holder1.booking_tax.setText(bookingModel.getTax());
            }

//        if (bookingModel.getToll_tax() != null) {
//            if (bookingModel.getToll_tax().equalsIgnoreCase("0")) {
//                holder1.booking_toll_tax.setText("Including");
//            } else {
//                holder1.booking_toll_tax.setText("Excluding");
//            }
//        }
            if (bookingModel.getToll_tax() != null) {
                if (bookingModel.getToll_tax().equalsIgnoreCase("0")) {
                    holder1.tvTaxIncludeExclude.setText("Toll taxes included");
                } else {
                    holder1.tvTaxIncludeExclude.setText("Toll taxes excluded");
                }
                changeTextColor(holder1.tvTaxIncludeExclude, Color.BLUE);
            }
            if (bookingModel.getNight_charge() != null) {
                if (bookingModel.getNight_charge().equalsIgnoreCase("0")) {
                    holder1.night_charge.setText("Including");
                } else {
                    holder1.night_charge.setText("Excluding ₹" + bookingModel.getNight_charge());
                }
            }
            if (bookingModel.getParking() != null) {
                if (bookingModel.getParking().equalsIgnoreCase("0")) {
                    holder1.parking.setText("Including");
                } else {
                    holder1.parking.setText("Excluding");
                }

            }

            *//*holder1.cardView.setOnClickListener(v -> {
                Intent serviceIntent = new Intent(context, BookingDetail.class);
                //To pass:
                serviceIntent.putExtra("booking_id", bookingModel.getId());
                serviceIntent.putExtra("booking_type", bookingModel.getStatus());
                context.startActivity(serviceIntent);
            });*//*


             *//*holder1.start_ride.setOnClickListener(v -> {
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("Confirm Booking !");
                builder.setMessage("Are you sure to accept this booking? ");
                builder.setCancelable(true);
                builder.setPositiveButton(
                        "Yes",
                        (dialog, id) -> BookingAdapter.this.startRide(bookingModel.getId())).setNegativeButton(
                        "No",
                        (dialog, which) -> dialog.dismiss()
                );
                AlertDialog alert = builder.create();
                alert.show();

            });*//*

             *//*holder1.complete_ride.setOnClickListener(v -> {
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("Confirm Booking !");
                builder.setMessage("Are you sure to accept this booking? ");
                builder.setCancelable(true);
                builder.setPositiveButton(
                        "Yes",
                        (dialog, id) -> {
                            BookingAdapter.this.completeRide(bookingModel.getId());
                        }).setNegativeButton(
                        "No",
                        (dialog, which) -> dialog.dismiss()
                );
                AlertDialog alert = builder.create();
                alert.show();
            });*//*

             *//* holder1.cancel_ride.setOnClickListener(v -> {
                final AlertDialog.Builder builder1 = new AlertDialog.Builder(context);
                builder1.setTitle("Are You Sure?");
                long time_diff = bookingModel.getCancellationTime();
                builder1.setMessage("Please Confirm if you want to cancel this booking.");
                if (time_diff >= 120) {
                    builder1.setMessage("Cancellation Charge Rs.200 will be deducted from your wallet. Please Confirm..");
                }
                builder1.setCancelable(true);
                builder1.setPositiveButton(
                        "Ok",
                        (dialog, id) -> {
                            int perchantAmount = 0;
                            if (time_diff >= 120) {
                                perchantAmount = 200;
                            }
                            Log.e("TAG", "onClick: perchantAmount" + perchantAmount);
                            int UserAmount = Integer.parseInt(Constant.getString(context, Session.WALLET_AMOUNT));
                            Log.e("TAG", "onClick: UserAmount" + UserAmount);
                            int lessAmount = perchantAmount - UserAmount;
                            int balanceLeft = UserAmount - perchantAmount;
                            Log.e("TAG", "onClick: balanceLeft" + balanceLeft);
                            dialog.dismiss();
                            if (perchantAmount <= UserAmount) {
                                if (context instanceof BookingActivity) {
                                    ((BookingActivity) context).CancelAssignBooking(bookingModel.getId(), false, String.valueOf(balanceLeft), bookingModel.getAdmin_commission(), String.valueOf(perchantAmount));
                                } else {
                                    if (acceptedFragment != null) {
                                        Log.e("TAG", "onClick: Accept Booking");
                                        acceptedFragment.CancelAssignBooking(bookingModel.getId(), false, String.valueOf(balanceLeft), bookingModel.getAdmin_commission(), String.valueOf(perchantAmount));
                                    }
                                }
                            } else {
                                Constant.showToast(context, "Add " + String.valueOf(lessAmount) + " to wallet to Cancel this Booking", 1);
                                Constant.goToNextActivity(context, AddWalletAmountActivity.class);
                            }
                        });
                builder1.setNegativeButton(
                        "Cancel",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                dialog.cancel();
                            }
                        });
                AlertDialog alert11 = builder1.create();
                alert11.show();

            });*//*

            holder1.assign_ride.setOnClickListener(v -> {
                bookingId = bookingModel.getId();
                assingToDriverDialog();
            });

            *//*holder1.acceptBtn.setOnClickListener(v -> {

                Intent serviceIntent = new Intent(context, CabZBookingDetails.class);
                //To pass:
//                serviceIntent.putExtra("BookingOwnerType", "CabZ");
                serviceIntent.putExtra("BookingData", bookingModel);
                context.startActivity(serviceIntent);

            });*//*
            holder1.itemView.setOnClickListener(v -> {

                Intent serviceIntent = new Intent(context, CabZBookingDetails.class);
                //To pass:
//                serviceIntent.putExtra("BookingOwnerType", "CabZ");
                serviceIntent.putExtra("BookingData", bookingModel);
                context.startActivity(serviceIntent);

            });

            holder1.rejectBtn.setOnClickListener(v -> {
                if (context instanceof BookingActivity) {
                    ((BookingActivity) context).AcceptRejectBooking(bookingModel.getId(), false, bookingModel.getAdmin_commission());
                } else {
                    if (fragment != null) {
                        fragment.AcceptRejectBooking(bookingModel.getId(), false, bookingModel.getAdmin_commission());
                    }
                }
            });

        }*/

//______________________________________ condition to handel the leads bookings _________________________________________________________
            if (bookingModel.getBookingOwnerType().equalsIgnoreCase("Leads")) {
                holder1.carType.setText(bookingModel.getCab_type());
                holder1.createdAt.setText(bookingModel.getCreated_at());
                holder1.from.setText(bookingModel.getBooking_from());
                holder1.to.setText(bookingModel.getBooking_to());
                holder1.message.setText(bookingModel.getMessage());
                if (bookingModel.getStatus().equalsIgnoreCase("0")) {
                    holder1.contactLayout.setVisibility(View.VISIBLE);
                    holder1.status.setVisibility(View.GONE);
                    if (setReportButton) {
                        checkReportOnBooking(holder1.reportButton, Constant.getString(context, Session.VENDOR_ID), bookingModel.getId(), "1");
                    }
                } else if (bookingModel.getStatus().equalsIgnoreCase("1")) {
                    holder1.contactLayout.setVisibility(View.GONE);
                    holder1.status.setText("Booked");
                    holder1.status.setBackgroundColor(Color.parseColor(context.getString(R.color.green)));
                    holder1.reportButton.setVisibility(View.GONE);
                } else if (bookingModel.getStatus().equalsIgnoreCase("2")) {
                    holder1.contactLayout.setVisibility(View.GONE);
                    holder1.status.setBackgroundColor(Color.parseColor(context.getString(R.color.red)));
                    holder1.status.setText("cancelled");
                }

                holder1.leadsCall.setOnClickListener(view -> {
                    checkMemberShipStatus(bookingModel, "1", false);
                });

                holder1.leadsWhatsapp_us.setOnClickListener(view -> {
                    checkMemberShipStatus(bookingModel, "0", false);
                });


                holder1.main_lyt.setOnClickListener(view -> {
                    Intent serviceIntent = new Intent(context, LeadsBookingDetail.class);
                    serviceIntent.putExtra("bookingId", bookingModel.getId());
                    context.startActivity(serviceIntent);
                });


            }


//  ______________________________________ condition to handel the Pingo Partner bookings__________________________________________________
            else {
                if (bookingModel.getStatus() != null) {
                    if (bookingModel.getStatus().equalsIgnoreCase("Expired")) {
                        holder1.booking_track_status.setText("Expired");
                        holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.red));
                    }else if (bookingModel.getStatus().equalsIgnoreCase("completed")) {
                        holder1.booking_track_status.setText("Completed");
//                        holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.green));
                    } else if (bookingModel.getStatus().equalsIgnoreCase("vendor_pass")) {
                        if (setReportButton) {
                            checkReportOnBooking(holder1.reportButton, Constant.getString(context, Session.VENDOR_ID), bookingModel.getId(), "0");
                        }
                        if (!Constant.getString(context, Session.VENDOR_ID).equalsIgnoreCase(bookingModel.getPost_by_id()) &&
                                bookingModel.getBookingOwnerType().equalsIgnoreCase("Pingo")) {
                            holder1.contactLayout.setVisibility(View.VISIBLE);
                        }
                        holder1.booking_track_status.setText(context.getResources().getString(R.string.pending1));
                        holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.yellow));
                    } else if (bookingModel.getStatus().equalsIgnoreCase("booked")) {
                        holder1.booking_track_status.setText("Pending");
                        holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.dark_yellow));
                    }
                    else if (bookingModel.getStatus().equalsIgnoreCase("confirmed")) {
                        holder1.img_status.setVisibility(View.VISIBLE);
                        if (bookingModel.getBookingOwnerType().equalsIgnoreCase("Pingo")) {
                            Glide.with(context).load(BaseUrl.BASE_URL + bookingModel.getImage()).into(holder1.img_status);
                        } else {
                            Glide.with(context).load(bookingModel.getImage()).into(holder1.img_status);
                        }

                        /*if (Constant.getString(context, Session.VENDOR_ID).equalsIgnoreCase(bookingModel.getVendor_id()) &&
                                bookingModel.getBookingOwnerType().equalsIgnoreCase("Pingo")) {
                            holder1.contactLayout.setVisibility(View.VISIBLE);
                        }*/

                        if (bookingModel.getDriver_id().equalsIgnoreCase("0")) {
                            holder1.booking_track_status.setText("Accepted");
                            holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.blue));
                        } else {
                            holder1.booking_track_status.setText("Accepted & Assigned");
                            holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.dark_blue));
                        }
                    } else if (bookingModel.getStatus().equalsIgnoreCase("cancelled")) {
                        holder1.booking_track_status.setText("Cancelled");
                        holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.red));
                    }

                    if (bookingModel.getCab_type() != null) {
                        holder1.booking_cab_type.setText(bookingModel.getCab_type());
                    }
                }

                if (bookingModel.getCall_btn() != null && bookingModel.getCall_btn().equalsIgnoreCase("true")) {
                    holder1.call.setVisibility(View.VISIBLE);
                } else {
                    holder1.call.setVisibility(View.GONE);
                }

                holder1.call.setOnClickListener(view -> {
                    checkMemberShipStatus(bookingModel, "1", true);
                });

                if (bookingModel.getChat_btn() != null && bookingModel.getChat_btn().equalsIgnoreCase("true")) {
                    holder1.whatsapp_us.setVisibility(View.VISIBLE);
                } else {
                    holder1.whatsapp_us.setVisibility(View.GONE);
                }

                holder1.whatsapp_us.setOnClickListener(view -> {
                    checkMemberShipStatus(bookingModel, "0", true);
                });

                try {
                    if (bookingModel.getCab_image() != null) {
                        if (bookingModel.getBookingOwnerType().equalsIgnoreCase("Pingo")) {
                            Glide.with(context).load("https://www.pingotravels.in/admin/" + bookingModel.getCab_image())
                                    .into(holder1.car_img);
                        } else {
                            Glide.with(context).load("https://Cabz4you.com/admin/" + bookingModel.getCab_image())
                                    .into(holder1.car_img);
                        }
                    }

                    if (bookingModel.getImage() == null || bookingModel.getImage().trim().isEmpty()) {
                        holder1.img_status.setVisibility(View.GONE);
                    } else {
                        if (bookingModel.getBookingOwnerType().equalsIgnoreCase("Pingo")) {
                            holder1.img_status.setVisibility(View.VISIBLE);
                            Glide.with(context).load(BaseUrl.BASE_URL + bookingModel.getImage()).into(holder1.img_status);
                        } else {
                            Glide.with(context).load(bookingModel.getImage()).into(holder1.img_status);
                        }

//            Glide.with(context).load("https://pingotravels.in/pingovendor_api/uploads/booking_mark/1709015484pingo%20partner%20accepted_Mesa%20de%20trabajo%201.png").into(holder1.img_status);
                    }

                } catch (Exception e) {
                    Log.d(TAG, "BookingAdapter error: " + e);
//                    throw new RuntimeException(e);
                }



                if (bookingModel.getBooking_type() != null) {
                    if (bookingModel.getBooking_type().equalsIgnoreCase("Vendor App")) {
                        holder1.tv_booking_type.setText("Post By: Vendor");
                    } else if (bookingModel.getBooking_type().equalsIgnoreCase("Admin")) {
                        holder1.tv_booking_type.setText("Post By: Pingo");
                    } else {
                        holder1.tv_booking_type.setText("Post By: " + bookingModel.getBooking_type());
                    }
                }

                if (bookingModel.getBookingOwnerType().equalsIgnoreCase("Pingo")) {
                    holder1.tv_booking_day.setText(convertToTodayOrTomorrow(bookingModel.getPickup_date()));
                } else {
                    holder1.tv_booking_day.setText(convertToTodayOrTomorrow(AppUtils.convertDateFormat(bookingModel.getPickup_date(), "dd-MM-yyyy", "yyyy-MM-dd")));
                }

                if (bookingModel.getBookingOwnerType().equalsIgnoreCase("Pingo")) {
                    if (bookingModel.getPickup_date() != null) {
                        holder1.date_text.setText(convertDateFormat(bookingModel.getPickup_date(), "yyyy-MM-dd", "dd-MM-yyyy"));
                    }
                } else {
                    holder1.date_text.setText(bookingModel.getPickup_date());
                }

                if (bookingModel.getPickup_address() != null) {
                    holder1.pick_up_address_text.setText(bookingModel.getPickup_address());
                }

                if (bookingModel.getDriver_name() != null) {
                    holder1.booking_driver_id.setText(bookingModel.getDriver_name());
                }
                if (bookingModel.getCab_no() != null) {
                    holder1.booking_cab_id.setText(bookingModel.getCab_no());
                }
                if (bookingModel.getPickup_time() != null) {
                    holder1.time_text.setText(bookingModel.getPickup_time());
                }
                if (bookingModel.getBooking_from() != null) {
                    holder1.booking_from.setText(bookingModel.getBooking_from());
                }
                if (bookingModel.getBooking_to() != null) {
                    holder1.booking_to.setText(bookingModel.getBooking_to());
                }

                try {
                    if (!bookingModel.getPrice().equals("0") && bookingModel.getPrice() != null) {
                        holder1.booking_price.setText(context.getResources().getString(R.string.currency) + bookingModel.getPrice());
                    }
                } catch (Exception e) {
//                    throw new RuntimeException(e);
                }

                if (bookingModel.getId() != null) {
                    if (bookingModel.getBookingOwnerType().equalsIgnoreCase("Pingo")) {
                        holder1.bookingId.setText((bookingModel.getPickup_date().replace("-", "")) + bookingModel.getId());
                    } else {
                        holder1.bookingId.setText(bookingModel.getId());
                    }
                } else {
                    holder1.bookingId.setText("No Booking Id");
                }
                if (bookingModel.getRemark() != null) {
                    holder1.booking_remark.setText(bookingModel.getRemark());
                }
                if (bookingModel.getTrip_type() != null) {
                    holder1.booking_trip_type.setText(bookingModel.getTrip_type());
                }

                if (bookingModel.getAdmin_commission() != null) {
                    holder1.booking_admin_commision.setText(bookingModel.getAdmin_commission());
                }
                if (bookingModel.getContact() != null) {
                    holder1.customer_number.setText(bookingModel.getContact());
                }
                if (bookingModel.getTax() != null) {
                    holder1.booking_tax.setText(bookingModel.getTax());
                }

                if (bookingModel.getToll_tax() != null) {
                    if (bookingModel.getToll_tax().equalsIgnoreCase("0")) {
                        holder1.booking_toll_tax.setText("Including");
                    } else {
                        holder1.booking_toll_tax.setText("Excluding");
                    }

                }

                holder1.booking_view_more.setOnClickListener(v -> {
                    if (holder1.booking_view_more.getText().toString().equalsIgnoreCase("View More")) {
                        holder1.booking_toll_tax.setVisibility(View.VISIBLE);
                        holder1.booking_tax.setVisibility(View.VISIBLE);
                        holder1.booking_admin_commision.setVisibility(View.VISIBLE);
                        holder1.admin_lyt.setVisibility(View.VISIBLE);
                        holder1.tax_lyt.setVisibility(View.VISIBLE);
                        holder1.toll_lyt.setVisibility(View.VISIBLE);
                        holder1.remark_lyt.setVisibility(View.VISIBLE);
                        holder1.booking_view_more.setText("Show Less");
                    } else {
                        holder1.booking_toll_tax.setVisibility(View.GONE);
                        holder1.booking_tax.setVisibility(View.GONE);
                        holder1.booking_admin_commision.setVisibility(View.GONE);
                        holder1.admin_lyt.setVisibility(View.GONE);
                        holder1.tax_lyt.setVisibility(View.GONE);
                        holder1.toll_lyt.setVisibility(View.GONE);
                        holder1.remark_lyt.setVisibility(View.GONE);
                        holder1.booking_view_more.setText("View More");
                    }
                });


                holder1.main_lyt.setOnClickListener(view -> {
                    Intent serviceIntent;
                    if (post_booking) {
                        serviceIntent = new Intent(context, PostBookingDetail.class);
                        serviceIntent.putExtra("activityName", "post");
                        //To pass:
                    } else if (bookingModel.getBookingOwnerType().equalsIgnoreCase("CabZ")) {
                        serviceIntent = new Intent(context, CabZBookingDetails.class);
//                //To pass:
////                serviceIntent.putExtra("BookingOwnerType", "CabZ");
                        serviceIntent.putExtra("BookingData", bookingModel);
//                    serviceIntent.putExtra("bookingOwnerType", "CabZ");
                    } else {
                        serviceIntent = new Intent(context, BookingDetail.class);
                        SetBookingClickCount(bookingModel.getId());

                        //To pass:
                    }
                    serviceIntent.putExtra("booking_id", bookingModel.getId());
                    serviceIntent.putExtra("booking_type", bookingModel.getStatus());
                    context.startActivity(serviceIntent);

                });

                holder1.call_customer.setOnClickListener(view -> {
                    Intent callIntent = new Intent(Intent.ACTION_CALL);
                    callIntent.setData(Uri.parse("tel:" + bookingModel.getCust_mob()));
                    if (ContextCompat.checkSelfPermission(context,
                            Manifest.permission.CALL_PHONE)
                            != PackageManager.PERMISSION_GRANTED) {

                        ActivityCompat.requestPermissions((Activity) context,
                                new String[]{Manifest.permission.CALL_PHONE},
                                MY_PERMISSIONS_REQUEST_CALL_PHONE);

                        // MY_PERMISSIONS_REQUEST_CALL_PHONE is an
                        // app-defined int constant. The callback method gets the
                        // result of the request.
                    } else {
                        //You already have permission
                        try {
                            context.startActivity(callIntent);
                        } catch (SecurityException e) {
                            e.printStackTrace();
                        }
                    }
                });

                holder1.cancel_ride.setOnClickListener(v -> {
                    final AlertDialog.Builder builder1 = new AlertDialog.Builder(context);
                    builder1.setTitle("Are You Sure?");
                    builder1.setMessage("Cancellation Charge 10% of the booking amount");
                    builder1.setCancelable(true);
                    builder1.setPositiveButton(
                            "Ok",
                            (dialog, id) -> {
                                int perchantAmount = Integer.parseInt(bookingModel.getPrice()) * 10 / 100;
                                Log.e("TAG", "onClick: perchantAmount" + perchantAmount);
                                int UserAmount = Integer.parseInt(Constant.getString(context, Session.WALLET_AMOUNT));
                                Log.e("TAG", "onClick: UserAmount" + UserAmount);
                                int lessAmount = perchantAmount - UserAmount;
                                int balanceLeft = UserAmount - perchantAmount;
                                Log.e("TAG", "onClick: balanceLeft" + balanceLeft);
                                if (perchantAmount <= UserAmount) {
                                    dialog.dismiss();
                                    if (context instanceof BookingActivity) {
                                        ((BookingActivity) context).CancelAssignBooking(bookingModel.getId(), String.valueOf(balanceLeft), bookingModel.getAdmin_commission(), String.valueOf(perchantAmount));
                                    } else {
                                        if (acceptedFragment != null) {
                                            Log.e("TAG", "onClick: Accept Booking");
                                            acceptedFragment.CancelAssignBooking(bookingModel.getId(), String.valueOf(balanceLeft), bookingModel.getAdmin_commission(), String.valueOf(perchantAmount));
                                        }
                                    }
                                } else {
                                    dialog.dismiss();
                                    Constant.showToast(context, "Add " + lessAmount + " to wallet to Cancel this Booking", 1);
                                    Constant.goToNextActivity(context, AccountActivity.class);
                                }
                            });
                    builder1.setNegativeButton(
                            "Cancel",
                            (dialog, id) -> dialog.cancel());
                    AlertDialog alert11 = builder1.create();
                    alert11.show();

                });
                holder1.assign_ride.setOnClickListener(v -> {
                    bookingId = bookingModel.getId();
                    assingToDriverDialog();
                });
            }
        }
    }

    private void checkReportOnBooking(TextView reportButton, String vendorId, String id, String bookingStatus) {
        String tag_json_obj = "json_checkReportButton_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("check_report_status", "check_report_status");
        params.put("vendor_id", vendorId);
        params.put("booking_id", id);
        Log.e(TAG, "checkReportButton: " + params);
        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_REPORT, params, response -> {
            Log.d(TAG, "checkReportButton:- " + response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    reportButton.setVisibility(View.GONE);
                } else {
                    reportButton.setVisibility(View.VISIBLE);
                    reportButton.setOnClickListener(view1 -> {
                        ReportDialog dialog = new ReportDialog(context,
                                "Please enter your report!",
                                "what's a problem?",
                                -1, new ReportDialog.OnDialogClickListener() {
                            @Override
                            public void onOkClicked(String message) {
                                reportOnBooking(reportButton, vendorId, id, message, bookingStatus);
                            }

                            @Override
                            public void onCancelClicked() {

                            }
                        });
                        dialog.show();
                    });
                }
            } catch (JSONException e) {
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

    private void reportOnBooking(TextView reportButton, String VendorId, String id, String message, String bookingStatus) {
        String tag_json_obj = "json_checkReportButton_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("add_report", "add_report");
        params.put("vendor_id", VendorId);
        params.put("booking_id", id);
        params.put("message", message);
        params.put("type", bookingStatus);
        Log.e(TAG, "checkReportButton: " + params);
        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_REPORT, params, response -> {
            Log.d(TAG, " checkReportButton:- " + response.toString());
            try {

                boolean status = response.getBoolean("status");
                if (status) {
                    reportButton.setVisibility(View.GONE);
                    Toast.makeText(context, "Your Report has been submitted successfully", Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e) {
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

    private void assingToDriverDialog() {
        createProgressDialog();
        if (driverLists.isEmpty() || cab_type_list.isEmpty()) {
            getCabData();
        } else {
            showAssignDialog();
        }
    }

    private void createProgressDialog() {
        if (progressDialog == null) {
            progressDialog = new ProgressDialog(context);
            progressDialog.setTitle("Getting Data");
            progressDialog.setMessage("Please Wait...");
            progressDialog.setCancelable(false);
            progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);

        }
    }

    @Override
    public int getItemCount() {
        /*if (AdsConstants.SHOW_ADMOB.equalsIgnoreCase("1")) {
            if (bookingModels.size() < 2) {
                adsAfter = 1;
            }
            int numberOfAds = bookingModels.size() / adsAfter;
            return bookingModels.size() + numberOfAds;
        } else {
            return bookingModels.size();
        }*/

        return bookingModels.size();

        /*Log.d(TAG, "bookingList size: "+bookingModels.size());
        return bookingModels.size() > 5 && isLoadingAdded ? bookingModels.size() + 1 : bookingModels.size();*/


    }

    public static class ImageHolder extends RecyclerView.ViewHolder {

        FrameLayout adContainer;
        RelativeLayout placeholder;
        private final TextView booking_track_status;
        private final TextView date_text;
        private final TextView time_text;
        private final TextView booking_from;
        private final TextView booking_price;
        private final TextView booking_trip_type;
        private final TextView booking_admin_commision, booking_remark, booking_driver_id, booking_cab_id, booking_tax, booking_toll_tax, booking_view_more, booking_to, bookingId, pick_up_address_text;
        private TextView customer_number, tv_booking_type, tv_booking_day, booking_cab_type;
        //////////////////////

        //////////////////////
        private final ImageView car_img, img_status;
        private final MaterialButton assign_ride;
        private final MaterialButton cancel_ride;
        private final MaterialButton call_customer;
        private final LinearLayout admin_lyt;
        private final LinearLayout tax_lyt;
        private final LinearLayout toll_lyt;
        private final LinearLayout remark_lyt;
        private final LinearLayout main_lyt;

        TextView reportButton;

        // Leads Booking widgets
        TextView carType, createdAt, from, to, message;
        MaterialButton status;
        MaterialButton whatsapp_us, call, leadsWhatsapp_us, leadsCall;
        LinearLayout contactLayout;


        public ImageHolder(View itemView) {
            super(itemView);



            this.adContainer = itemView.findViewById(R.id.adContainer);
            this.placeholder = itemView.findViewById(R.id.placeholder);


            this.car_img = itemView.findViewById(R.id.car_img);
            this.booking_track_status = itemView.findViewById(R.id.booking_track_status);
            this.date_text = itemView.findViewById(R.id.date_text);
            this.bookingId = itemView.findViewById(R.id.booking_id);
            this.time_text = itemView.findViewById(R.id.time_text);
            this.booking_from = itemView.findViewById(R.id.booking_from);
            this.booking_to = itemView.findViewById(R.id.booking_to);
            this.tv_booking_type = itemView.findViewById(R.id.tv_booking_type);
            this.tv_booking_day = itemView.findViewById(R.id.tv_booking_day);
            this.booking_cab_type = itemView.findViewById(R.id.booking_cab_type);

            this.booking_remark = itemView.findViewById(R.id.booking_remark);
            this.remark_lyt = itemView.findViewById(R.id.remark_lyt);

            this.pick_up_address_text = itemView.findViewById(R.id.booking_pick_up_address);

            this.booking_cab_id = itemView.findViewById(R.id.booking_cab_id);
            this.img_status = itemView.findViewById(R.id.img_status);
            this.reportButton = itemView.findViewById(R.id.reportButton);

            this.cancel_ride = itemView.findViewById(R.id.cancel_ride_btn);
            this.assign_ride = itemView.findViewById(R.id.assign_drive_btn);
            this.call_customer = itemView.findViewById(R.id.call_customer);
            this.customer_number = itemView.findViewById(R.id.customer_number);

            this.booking_price = itemView.findViewById(R.id.booking_price);
            this.booking_trip_type = itemView.findViewById(R.id.booking_trip_type);
            this.booking_admin_commision = itemView.findViewById(R.id.booking_admin_commision);
            this.booking_tax = itemView.findViewById(R.id.booking_tax);
            this.booking_toll_tax = itemView.findViewById(R.id.booking_toll_tax);
            this.booking_view_more = itemView.findViewById(R.id.booking_view_more);

            this.admin_lyt = itemView.findViewById(R.id.booking_adminComision_lyt);
            this.tax_lyt = itemView.findViewById(R.id.booking_tax_lyt);
            this.toll_lyt = itemView.findViewById(R.id.booking_toll_lyt);
            this.booking_driver_id = itemView.findViewById(R.id.booking_driver_id);

            this.main_lyt = itemView.findViewById(R.id.main_lyt);

//__________________________________________________________
            carType = itemView.findViewById(R.id.carType);
            createdAt = itemView.findViewById(R.id.createdAt);
            from = itemView.findViewById(R.id.from);
            to = itemView.findViewById(R.id.to);
            message = itemView.findViewById(R.id.message);
            whatsapp_us = itemView.findViewById(R.id.chatBtn);
            call = itemView.findViewById(R.id.callBtn);
            leadsWhatsapp_us = itemView.findViewById(R.id.leadsWhatsapp_us);
            leadsCall = itemView.findViewById(R.id.leadsCall);
            status = itemView.findViewById(R.id.status);
            contactLayout = itemView.findViewById(R.id.contactLayout);


//            +\_____________________________________________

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

    private void getCabData() {
        BaseUrl.showProgressDialog(progressDialog);
        cab_type_list.clear();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_vendor_cab", "anything");
        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.CAB_LIST, params, new Response.Listener<JSONObject>() {

            @Override
            public void onResponse(JSONObject response) {
                Log.d("TAG", response.toString());

                try {
                    // BaseUrl.hideProgressDialog(progressDialog);
                    boolean status = response.getBoolean("status");
                    if (status) {
                        cab_type_list.clear();
                        //cabListAdapter.notifyDataSetChanged();
                        JSONArray jsonArray = response.getJSONArray("0");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            Log.e("TAG", "onSuccess: " + jsonObject);
                            CabListModel model = new CabListModel();
                            model.setId(jsonObject.getString("id"));
                            model.setCab_name(jsonObject.getString("cab_name"));
                            model.setType(jsonObject.getString("type"));
                            model.setRc_no(jsonObject.getString("rc_no"));
                            model.setCab_status(jsonObject.getString("cab_status"));
                            model.setIns_number(jsonObject.getString("in_id"));
                            cab_type_list.add(model);
                        }
                        getDriverData();
                        //cabListAdapter.notifyDataSetChanged();
                    } else {
                        BaseUrl.hideProgressDialog(progressDialog);
                        Constant.showToast(context, "You Have No Cab Add At least 1 Cab", 1);
                    }
                } catch (JSONException e) {
                    BaseUrl.hideProgressDialog(progressDialog);
                    e.printStackTrace();
                }
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void getDriverData() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_vendor_driver", "anything");
        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.DRIVER_LIST_API, params, response -> {
            Log.d("TAG", response.toString());

            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    driverLists.clear();
                    // driverAdapter.notifyDataSetChanged();
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        Log.e("TAG", "onSuccess: " + jsonObject);
                        DriverList model = new DriverList();
                        model.setId(jsonObject.getString("id"));
                        model.setContact(jsonObject.getString("contact"));
                        model.setAlternate_contact(jsonObject.getString("alternate_contact"));
                        model.setD_l_no(jsonObject.getString("d_l_no"));
                        model.setDriver_name(jsonObject.getString("driver_name"));
                        model.setStatus(jsonObject.getString("driver_status"));
                        model.setVendor_id(jsonObject.getString("vendor_id"));
                        driverLists.add(model);
                    }
                    BaseUrl.hideProgressDialog(progressDialog);
                    showAssignDialog();
                    // driverAdapter.notifyDataSetChanged();
                } else {
                    BaseUrl.hideProgressDialog(progressDialog);
                    Constant.showToast(context, "You Have No Driver Add At least 1 Driver", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void showAssignDialog() {
        Log.e("TAG", "showBlockDialog: dialog show");
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.assign_to_driver);
        Window window = dialog.getWindow();

        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);


        MaterialButton button = dialog.findViewById(R.id.assign_btn);
        Spinner driverSpiner = dialog.findViewById(R.id.driver_spinner);
        Spinner cabSpiner = dialog.findViewById(R.id.cab_spinner);
        ImageView cancel = dialog.findViewById(R.id.cancel_dialog);

        driverSpiner.setAdapter(new ArrayAdapter<>(context, R.layout.spinner_item, driverLists));
        driverSpiner.setSelection(0);

        cabSpiner.setAdapter(new ArrayAdapter<>(context, R.layout.spinner_item, cab_type_list));
        cabSpiner.setSelection(0);

        driverSpiner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                driverId = driverLists.get(position).getId();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        cabSpiner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                cabId = cab_type_list.get(position).getId();
                cabType = cab_type_list.get(position).getType();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        button.setOnClickListener(v -> {
//                if (driverPosition == 0) {
//                    Constant.showToast(context, "Select Driver", 0);
//                    return;
//                }
//                if (cabPostion == 0) {
//                    Constant.showToast(context, "Select Cab", 0);
//                    return;
//                }

            assignConfirm();

            dialog.cancel();
            dialog.dismiss();
        });
        cancel.setOnClickListener(v -> {
            dialog.cancel();
            dialog.dismiss();
        });
        dialog.show();
    }

    private void assignConfirm() {
        progressDialog.setTitle("Assigning");
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("assign_driver", "anything");
        params.put("booking_id", bookingId);
        params.put("driver_id", driverId);
        params.put("cab_id", cabId);
        params.put("cab_type", cabType);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.ASSIGN_DRIVER, params, response -> {
            Log.d("TAG", response.toString());

            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    Constant.showToast(context, "Assign Successfully", 1);
                    if (context instanceof BookingActivity) {
                        ((BookingActivity) context).getBookingList(Constant.getString(context, Session.VENDOR_ID), false);
                    } else {
                        if (acceptedFragment != null) {
                            acceptedFragment.getBookingList(Constant.getString(context, Session.VENDOR_ID), true);
                        }
                    }
                } else {
                    Constant.showToast(context, "Something Went Wrong Try Again", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                VolleyLog.d("TAG", "Error: " + error.getMessage());
                BaseUrl.hideProgressDialog(progressDialog);
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(context, context.getResources().getString(R.string.connection_time_out), 1);
                }
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void openWhatsAppChat(String phoneNumber, BookingModel bookingModel) {
        leadsContactCount(bookingModel.getId(), "1", "0");
        try {
            String message = "Dear Sir \uD83D\uDE4F \n\n" +
                    "Mein aapki lead \uD83D\uDE97 mein interested hun, jo aapne Pingo Partner app \uD83D\uDCF1 par dali hai\n";

            if (!bookingModel.getPickup_address().isEmpty()) {
                message += "\n📍 Pickup: " + bookingModel.getBooking_from();
            }
            if (!bookingModel.getBooking_to().isEmpty()) {
                message += "\n📍 Drop: " + bookingModel.getBooking_to();
            }
            if (!bookingModel.getCab_type().isEmpty()) {
                message += "\n🚗 Car Type: " + bookingModel.getCab_type();
            }
            if (!bookingModel.getMessage().isEmpty()) {
                message += "\n🧾 Message: " + bookingModel.getMessage();
            }

            message += "\n\nPingo Partner app download kariye:\n🔗 https://play.google.com/store/apps/details?id=" + context.getPackageName();

            // Clean the phone number (remove +, -, spaces, etc.)
            phoneNumber = phoneNumber.replaceAll("[^\\d]", "");

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://api.whatsapp.com/send?phone=" + phoneNumber + "&text=" + Uri.encode(message)));
            intent.setPackage("com.whatsapp");

            if (intent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(intent);
            } else {
                Toast.makeText(context, "Please install WhatsApp first.", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Failed to open WhatsApp", Toast.LENGTH_SHORT).show();
        }
    }

    private void check(BookingModel bookingModel) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_mob", "anything");
        Log.e(TAG, "fetchSupportData: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.AdsSettings, params, response -> {
            Log.d(TAG, response.toString());

            try {
                boolean status = response.getBoolean("status");
                JSONObject data = response.getJSONObject("msg");
                runLeadsContact(status && data.getString("status").equalsIgnoreCase("1") &&
                        !data.getString("lead_status").equalsIgnoreCase("null") &&
                        data.getString("lead_status").equalsIgnoreCase("1"), bookingModel);
            } catch (JSONException e) {
                e.printStackTrace();
                runLeadsContact(false, bookingModel);
            }
        }, error -> {
            error.printStackTrace();
            runLeadsContact(false, bookingModel);
            Log.d(TAG, "Volley Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void runLeadsContact(boolean showAds, BookingModel bookingModel){
        if (showAds) {
            if (InternetConnection.checkConnection(context)) {
                // Replace `view` with a suitable view in your adapter.
                Snackbar.make(view, "No internet connection available", Snackbar.LENGTH_INDEFINITE)
                        .setAction("Retry", v -> check(bookingModel))
                        .show();
            }else {
                timer(bookingModel);
            }
        }else {
            if (isCallClicked) {
                context.startActivity(callIntent);
            } else {
                openWhatsAppChat(chatContact, bookingModel);
            }
        }
    }

    private void timer(BookingModel bookingModel) {
        try {
            if (AdsHelper.getIsAds(context) && AdsHelper.getOpenId(context).length() > 5) {
                // Step 1: Show the ProgressDialog
                progressDialog = new ProgressDialog(context);
                progressDialog.setMessage("Loading ad...");
                progressDialog.setCancelable(false);
                progressDialog.show();

                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    Application application = (Application) context.getApplicationContext();
                    ((OpenAds) application).showAdIfAvailable((Activity) context, () -> {
                        // Step 2: Dismiss the ProgressDialog once ad is shown
                        if (progressDialog != null && progressDialog.isShowing()) {
                            progressDialog.dismiss();
                        }

                        // Optional: perform actions after the ad is shown
                        if (isCallClicked) {
                            context.startActivity(callIntent);
                        } else {
                            openWhatsAppChat(chatContact, bookingModel);
                        }
                    });
                }, 3500);
            } else {
                if (progressDialog != null && progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }

                // Optional: perform actions after the ad is shown
                if (isCallClicked) {
                    context.startActivity(callIntent);
                } else {
                    openWhatsAppChat(chatContact, bookingModel);
                }
            }
        } catch (Exception e) {
            // Dismiss ProgressDialog if there's an error
            if (progressDialog != null && progressDialog.isShowing()) {
                progressDialog.dismiss();
            }
            // Optional: perform actions after the ad is shown
            if (isCallClicked) {
                context.startActivity(callIntent);
            } else {
                openWhatsAppChat(chatContact, bookingModel);
            }
            // Optionally handle the exception or implement visibleStart() behavior here
        }
    }


    public void bookingContactCount(String bookingId, String ChatClickCountStatus, String callCountStatus) {
        String tag_json_obj = "json_leadsContactCount_req";
        Map<String, String> params = new HashMap<String, String>();

        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        params.put("booking_id", bookingId);
        params.put("chat", ChatClickCountStatus);
        params.put("call", callCountStatus);

        Log.e(TAG, "fetchSupportData: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.Booking_contact_click_count, params, response -> {
            Log.d(TAG, response.toString());

            try {
                response.getBoolean("status");
                response.getJSONObject("msg");
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            VolleyLog.d("TAG", "Error: " + error.getLocalizedMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(context, context.getResources().getString(R.string.connection_time_out), 1);
            }
            if (error instanceof ServerError) {
                VolleyLog.d("TAG", "Error: server Error");
            }
            if (error instanceof ParseError) {
                VolleyLog.d("TAG", "Error: ParseError Error");
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void leadsContactCount(String leadsId, String whatsAppCountStatus, String callCountStatus) {
        String tag_json_obj = "json_leadsContactCount_req";
        Map<String, String> params = new HashMap<String, String>();

        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        params.put("lead_id", leadsId);
        params.put("whatsapp", whatsAppCountStatus);
        params.put("call", callCountStatus);

        Log.e("TAG", "fetchSupportData: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.Leads_contact_count, params, response -> {
            Log.d("TAG", response.toString());

            try {
                response.getBoolean("status");
                response.getJSONObject("msg");
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            VolleyLog.d("TAG", "Error: " + error.getLocalizedMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(context, context.getResources().getString(R.string.connection_time_out), 1);
            }
            if (error instanceof ServerError) {
                VolleyLog.d("TAG", "Error: server Error");
            }
            if (error instanceof ParseError) {
                VolleyLog.d("TAG", "Error: ParseError Error");
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void changeTextColor(TextView tvTaxIncludeExclude, int color) {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                tvTaxIncludeExclude.setTextColor(color);
                if (color == Color.BLUE) {
                    changeTextColor(tvTaxIncludeExclude, Color.RED);
                } else {
                    changeTextColor(tvTaxIncludeExclude, Color.BLUE);
                }
            }
        }, 500);
    }

    private void checkMemberShipStatus(BookingModel bookingModel, String checkType, boolean isPingoBooking) {
        // 0 for chat, 1 for call
        showProgressDialog();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_items_membership", "get_items_membership");
//        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        Log.e(TAG, "checkMemberShipStatus params: " + params);

        @SuppressLint("NotifyDataSetChanged")
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.ITEM_MEMBERSHIP, params,
                response -> {
                    Log.e(TAG, "checkMemberShipStatus response: " + response);
                    try {
                        boolean status = response.getBoolean("status");
                        boolean ismMemberShipAvailable = false;
                        if (status) {
                            JSONArray jsonArray = response.getJSONArray("0");
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject = jsonArray.getJSONObject(i);
                                Log.d(TAG, "checkMemberShipStatus: "+" isPingoBooking: "+isPingoBooking+" type "+jsonObject.getString("name") + " status: " + jsonObject.getString("status"));
                                if (isPingoBooking && jsonObject.getString("name").equalsIgnoreCase("Booking Chat and Call") ||
                                        !isPingoBooking && jsonObject.getString("name").equalsIgnoreCase("Leads booking")) {
                                    if (jsonObject.getString("status").equalsIgnoreCase("1")) {
                                        ismMemberShipAvailable = true;
                                        break;
                                    }
                                }
                            }
                        }

                        if (ismMemberShipAvailable) {
                            checkActiveMemberShipStatus(bookingModel, checkType, isPingoBooking);
                        } else {
                            hideProgressDialog();
                            if (checkType.equalsIgnoreCase("0")){
                                if (isPingoBooking){
                                    bookingContactCount(bookingModel.getId(), "1", "0");
                                    Intent intent = new Intent(context, ChatDetailsPage.class);
                                    intent.putExtra("receiverId", bookingModel.getPost_by_id());
                                    intent.putExtra("bookingId", bookingModel.getId());
                                    intent.putExtra("userName", bookingModel.getPost_by_name());
                                    context.startActivity(intent);
                                }else {
                                    isCallClicked = false;
                                    chatContact = bookingModel.getContact();
                                    leadsContactCount(bookingModel.getId(), "1", "0");

                                    if (Constant.getString(context, Session.LEAD_CALL_CHAT_ADS_STATUS).equalsIgnoreCase("1")) {
                                        check(bookingModel);
                                    } else {
                                        openWhatsAppChat(chatContact, bookingModel);
                                    }
                                }
                            }else if (checkType.equalsIgnoreCase("1")){
                                if (isPingoBooking){
                                    bookingContactCount(bookingModel.getId(), "0", "1");
                                    Log.d(TAG, "Pingo");
                                    Log.d(TAG, bookingModel.getCust_mob());
                                    callIntent = new Intent(Intent.ACTION_CALL);
                                    callIntent.setData(Uri.parse("tel:" + bookingModel.getCust_mob()));
                                    if (ContextCompat.checkSelfPermission(context,
                                            Manifest.permission.CALL_PHONE)
                                            != PackageManager.PERMISSION_GRANTED) {

                                        ActivityCompat.requestPermissions((Activity) context,
                                                new String[]{Manifest.permission.CALL_PHONE},
                                                MY_PERMISSIONS_REQUEST_CALL_PHONE);

                                        // MY_PERMISSIONS_REQUEST_CALL_PHONE is an
                                        // app-defined int constant. The callback method gets the
                                        // result of the request.
                                    } else {
                                        //You already have permission
                                        try {
                                            context.startActivity(callIntent);
                        /*isCallClicked = true;
                        leadsContactCount(bookingModel.getId(), "0","1");
                        check();*/
                                        } catch (SecurityException e) {
                                            e.printStackTrace();
                                        }
                                    }
                                }else {
                                    Log.d(TAG, "Leads");
                                    callIntent = new Intent(Intent.ACTION_CALL);
                                    callIntent.setData(Uri.parse("tel:" + bookingModel.getContact()));
                                    if (ContextCompat.checkSelfPermission(context,
                                            Manifest.permission.CALL_PHONE)
                                            != PackageManager.PERMISSION_GRANTED) {

                                        ActivityCompat.requestPermissions((Activity) context,
                                                new String[]{Manifest.permission.CALL_PHONE},
                                                MY_PERMISSIONS_REQUEST_CALL_PHONE);

                                        // MY_PERMISSIONS_REQUEST_CALL_PHONE is an
                                        // app-defined int constant. The callback method gets the
                                        // result of the request.
                                    } else {
                                        //You already have permission
                                        try {
                                            isCallClicked = true;
                                            leadsContactCount(bookingModel.getId(), "0", "1");

                                            if (Constant.getString(context, Session.LEAD_CALL_CHAT_ADS_STATUS).equalsIgnoreCase("1")) {
                                                check(bookingModel);
                                            } else {
                                                context.startActivity(callIntent);
                                            }

                                        } catch (SecurityException e) {
                                            e.printStackTrace();
                                        }
                                    }
                                }
                            }
                        }
                    } catch (JSONException e) {
                        Toast.makeText(context, "Service is not available", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "checkMemberShipStatus error" + e);
                        hideProgressDialog();
                        e.printStackTrace();
                    }
                }, error -> {
            Toast.makeText(context, "Service is not available", Toast.LENGTH_SHORT).show();
            hideProgressDialog();
            Log.e(TAG, "Volley error: " + error);
            hideProgressDialog();
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void checkActiveMemberShipStatus(BookingModel bookingModel, String checkType, boolean isPingoBooking) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_active", "fetch");
        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        Log.e(TAG, "acceptBtn membership check: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.MEMBERSHIP, params, response -> {
            Log.d(TAG, response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    hideProgressDialog();
                    if (checkType.equalsIgnoreCase("0")){
                        if (isPingoBooking){
                            bookingContactCount(bookingModel.getId(), "1", "0");
                            Intent intent = new Intent(context, ChatDetailsPage.class);
                            intent.putExtra("receiverId", bookingModel.getPost_by_id());
                            intent.putExtra("bookingId", bookingModel.getId());
                            intent.putExtra("userName", bookingModel.getPost_by_name());
                            context.startActivity(intent);
                        }else {
                            isCallClicked = false;
                            chatContact = bookingModel.getContact();
                            leadsContactCount(bookingModel.getId(), "1", "0");

                            if (Constant.getString(context, Session.LEAD_CALL_CHAT_ADS_STATUS).equalsIgnoreCase("1")) {
                                check(bookingModel);
                            } else {
                                openWhatsAppChat(chatContact, bookingModel);
                            }
                        }
                    }else if (checkType.equalsIgnoreCase("1")){
                        if (isPingoBooking){
                            bookingContactCount(bookingModel.getId(), "0", "1");
                            Log.d(TAG, "Pingo");
                            Log.d(TAG, bookingModel.getCust_mob());
                            callIntent = new Intent(Intent.ACTION_CALL);
                            callIntent.setData(Uri.parse("tel:" + bookingModel.getCust_mob()));
                            if (ContextCompat.checkSelfPermission(context,
                                    Manifest.permission.CALL_PHONE)
                                    != PackageManager.PERMISSION_GRANTED) {

                                ActivityCompat.requestPermissions((Activity) context,
                                        new String[]{Manifest.permission.CALL_PHONE},
                                        MY_PERMISSIONS_REQUEST_CALL_PHONE);

                                // MY_PERMISSIONS_REQUEST_CALL_PHONE is an
                                // app-defined int constant. The callback method gets the
                                // result of the request.
                            } else {
                                //You already have permission
                                try {
                                    context.startActivity(callIntent);
                        /*isCallClicked = true;
                        leadsContactCount(bookingModel.getId(), "0","1");
                        check();*/
                                } catch (SecurityException e) {
                                    e.printStackTrace();
                                }
                            }
                        }else {
                            Log.d(TAG, "Leads");
                            callIntent = new Intent(Intent.ACTION_CALL);
                            callIntent.setData(Uri.parse("tel:" + bookingModel.getContact()));
                            if (ContextCompat.checkSelfPermission(context,
                                    Manifest.permission.CALL_PHONE)
                                    != PackageManager.PERMISSION_GRANTED) {

                                ActivityCompat.requestPermissions((Activity) context,
                                        new String[]{Manifest.permission.CALL_PHONE},
                                        MY_PERMISSIONS_REQUEST_CALL_PHONE);

                                // MY_PERMISSIONS_REQUEST_CALL_PHONE is an
                                // app-defined int constant. The callback method gets the
                                // result of the request.`
                            } else {
                                //You already have permission
                                try {
                                    isCallClicked = true;
                                    leadsContactCount(bookingModel.getId(), "0", "1");

                                    if (Constant.getString(context, Session.LEAD_CALL_CHAT_ADS_STATUS).equalsIgnoreCase("1")) {
                                        check(bookingModel);
                                    } else {
                                        context.startActivity(callIntent);
                                    }

                                } catch (SecurityException e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    }
                } else {
                    showSecurityDialog();
                }
            } catch (JSONException e) {
                hideProgressDialog();
                Toast.makeText(context, "Server not responding", Toast.LENGTH_SHORT).show();
                hideProgressDialog();
                e.printStackTrace();
            }
        }, error -> {
            hideProgressDialog();
            error.printStackTrace();
            Log.d(TAG, "Volley Error: " + error.getMessage());
            Toast.makeText(context, "Server not responding", Toast.LENGTH_SHORT).show();
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(context, context.getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void showSecurityDialog() {
        hideProgressDialog();
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.block_dialog);
        Window window = dialog.getWindow();

        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);

        MaterialButton button = dialog.findViewById(R.id.exit_btn);
        MaterialButton membership_btn = dialog.findViewById(R.id.membership_btn);
        button.setVisibility(View.GONE);
        membership_btn.setVisibility(View.VISIBLE);
        TextView titleView = dialog.findViewById(R.id.title_text);
        TextView descView = dialog.findViewById(R.id.desc_text);

        titleView.setText("Buy a Membership Plan");
        descView.setText("By membership to use this service.");

        membership_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Constant.goToNextActivity(context, Membership.class);
                dialog.dismiss();
            }
        });

        ImageView closeBtn = dialog.findViewById(R.id.closeBtn);
        closeBtn.setOnClickListener(view1 -> dialog.dismiss());


        dialog.show();
    }

    @SuppressLint("SetTextI18n")
    private void SetBookingClickCount(String id){
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        params.put("booking_id", id);
        Log.d(TAG, "SetBookingClickCount params: "+params);
        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_CLICK_COUNT, params, response -> {
            Log.d(TAG, "SetBookingClickCount response: " + response.toString());
            /*try {
                if (response.getBoolean("status") && response.getJSONObject("msg").getBoolean("vendor_profile_complete_status")) {

                } else {
                    Log.e(TAG, "Failed to set Profile Stages");
                }
            } catch (JSONException e) {
                Log.e(TAG, "Failed to set Profile Stages");
//                throw new RuntimeException(e);
            }*/
        }, error -> {
            error.printStackTrace();
            Log.d(TAG, "SetBookingClickCount Volley Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }
}
