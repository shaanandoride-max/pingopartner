package com.pingo.partner.adapters;

import static android.content.Context.CLIPBOARD_SERVICE;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.google.android.material.button.MaterialButton;
import com.pingo.partner.R;
import com.pingo.partner.activity.AccountActivity;
import com.pingo.partner.activity.BookingActivity;
import com.pingo.partner.activity.Membership;
import com.pingo.partner.activity.availablecars.AllAvailCars;
import com.pingo.partner.fragments.AcceptedFragment;
import com.pingo.partner.fragments.HomeFragment;
import com.pingo.partner.fragments.NewFragment;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.AvailModel;
import com.pingo.partner.model.CabListModel;
import com.pingo.partner.model.DriverList;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.MultiLanguageApp;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AvailAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    String TAG = "AvailAdapterData";
    private final static int MY_PERMISSIONS_REQUEST_CALL_PHONE = 23;
    String driverId, cabId, cabType, bookingId;
    private final List<AvailModel> bookingModels;
    private final Context context;
    private final HomeFragment fragment;
    private final List<CabListModel> cab_type_list = new ArrayList<>();
    private final List<DriverList> driverLists = new ArrayList<>();
    private final AcceptedFragment acceptedFragment;
    private final boolean show_status;
    private final boolean my_vehicle;

    public AvailAdapter(List<AvailModel> bookingModels, Context context, HomeFragment fragment, NewFragment newfragment, AcceptedFragment acceptedFragment, boolean my_vehicle, boolean show_status) {
        this.bookingModels = bookingModels;
        this.context = context;
        this.fragment = fragment;
        this.acceptedFragment = acceptedFragment;
        this.my_vehicle = my_vehicle;
        this.show_status = show_status;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder viewHolder = null;
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        viewHolder = new ImageHolder(inflater.inflate(R.layout.avail_item, parent, false));
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        final ImageHolder holder1 = (ImageHolder) holder;
        final AvailModel bookingModel = bookingModels.get(position);

        if (bookingModel.getId() != null) {
            holder1.bookingId.setText("Vehicle id: " + bookingModel.getVehicle_id());
        } else {
            holder1.bookingId.setText("No Vehicle Id");
        }
        if (bookingModel.getStatus() != null) {
            if (bookingModel.getStatus().equalsIgnoreCase("new")) {
                holder1.booking_track_status.setText("New");
                holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.quantum_orange));
            } else if (bookingModel.getStatus().equalsIgnoreCase("close")) {
                holder1.booking_track_status.setText("Closed");
                holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.green));
            } else if (bookingModel.getStatus().equalsIgnoreCase("cancel")) {
                holder1.booking_track_status.setText("Cancelled");
                holder1.booking_track_status.setTextColor(context.getResources().getColor(R.color.red));
            }
        }

        if (bookingModel.getPickup_date() != null) {
            holder1.date_text.setText(BaseUrl.convertDateFormat(bookingModel.getPickup_date(),  "dd-MM-yyyy"));
        }

        if (bookingModel.getCab_type() != null) {
            holder1.booking_cab_type.setText(bookingModel.getCab_type());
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
        if (bookingModel.getPrice() != null) {
            holder1.booking_price.setText(context.getResources().getString(R.string.currency) + bookingModel.getPrice());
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

        if (my_vehicle) {
            if (!bookingModel.isHidecancelclose()) {
                holder1.closeBtn.setVisibility(View.VISIBLE);
                holder1.cancelBtn.setVisibility(View.VISIBLE);
            } else {
                holder1.closeBtn.setVisibility(View.GONE);
                holder1.cancelBtn.setVisibility(View.GONE);
            }
            holder1.whatsappBtn.setVisibility(View.GONE);
        } else {
            holder1.cancelBtn.setVisibility(View.GONE);
            holder1.closeBtn.setVisibility(View.GONE);
            holder1.whatsappBtn.setVisibility(View.VISIBLE);
        }


        holder1.closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                cancel(bookingModel.getVehicle_id(), "close");
            }
        });
        holder1.cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                cancel(bookingModel.getVehicle_id(), "cancel");
            }
        });
        holder1.shareBtn.setOnClickListener(v -> {
            if (checkSecurity()) {
                String message = "Vehicle Available ~~ Pingo Partner Service " +
                        "\nFrom :" + bookingModel.getPickup_address() +
                        "\nTo : " + bookingModel.getBooking_to() +
                        "\nDate :  " + BaseUrl.convertDateFormat(bookingModel.getPickup_date(),  "dd-MM-yyyy") +
                        "\nTime :  " + bookingModel.getPickup_time() +
                        "\nCar Type :  " + bookingModel.getCab_type() +
                        "\nYou can also book your taxi from Pingo Partner App and register your vehicle from the below link" +
                        "\nhttps://play.google.com/store/apps/"
//                    + "details?id=com.ayan.taxi"
                        ;
                // Creating new intent
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.setPackage("com.whatsapp");

                intent.putExtra(Intent.EXTRA_TEXT, message);
                if (intent.resolveActivity(context.getPackageManager()) == null) {
                    Toast.makeText(context, "Please install whatsapp first.", Toast.LENGTH_SHORT).show();
                    return;
                }
                // Starting Whatsapp
                context.startActivity(intent);
            } else {
                showSecurityDialog();
            }
        });
        holder1.copyBtn.setOnClickListener(v -> {
            if (checkSecurity()) {
                String message = "Vehicle Available ~~ Pingo Partner Service " +
                        "\nFrom :" + bookingModel.getPickup_address() +
                        "\nTo : " + bookingModel.getBooking_to() +
                        "\nDate :  " + BaseUrl.convertDateFormat(bookingModel.getPickup_date(),  "dd-MM-yyyy") +
                        "\nTime :  " + bookingModel.getPickup_time() +
                        "\nCar Type :  " + bookingModel.getCab_type() +
                        "\nYou can also book your taxi from Pingo Partner App and register your vehicle from the below link" +
                        "\nhttps://play.google.com/store/apps/";
                ClipboardManager clipboard = null;
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    clipboard = (ClipboardManager) context.getSystemService(CLIPBOARD_SERVICE);
                }
                ClipData clip = ClipData.newPlainText("label", message);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(context, "Details Copied", Toast.LENGTH_SHORT).show();
            } else {
                showSecurityDialog();
            }
        });
        holder1.whatsappBtn.setOnClickListener(v -> {
            if (checkSecurity()) {
                BaseUrl.contactCount(TAG, context, bookingModel.getVehicle_id(), "1", "0", "Free Vehicle");
                try {
                    String text = "Cab ID : " + bookingModel.getId() +
                            "\nCar Type :  " + bookingModel.getCab_type();
                    String toNumber = "91" + bookingModel.getContact();
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse("http://api.whatsapp.com/send?phone=" + toNumber + "&text=" + text));
                    context.startActivity(intent);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                showSecurityDialog();
            }
        });

        holder1.call_customer.setOnClickListener(view -> {
            if (checkSecurity()) {
                BaseUrl.contactCount(TAG, context, bookingModel.getVehicle_id(), "0", "1", "Free Vehicle");
                Intent callIntent = new Intent(Intent.ACTION_CALL);
                callIntent.setData(Uri.parse("tel:" + bookingModel.getContact()));
                if (ContextCompat.checkSelfPermission(context,
                        Manifest.permission.CALL_PHONE)
                        != PackageManager.PERMISSION_GRANTED) {

                    ActivityCompat.requestPermissions((Activity) context,
                            new String[]{Manifest.permission.CALL_PHONE},
                            MY_PERMISSIONS_REQUEST_CALL_PHONE);
                } else {
                    try {
                        context.startActivity(callIntent);
                    } catch (SecurityException e) {
                        e.printStackTrace();
                    }
                }
            } else {
                showSecurityDialog();
            }
        });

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

//        holder1.main_lyt.setOnClickListener(view -> {
//                Intent serviceIntent = new Intent(context, PostBookingDetail.class);
//                serviceIntent.putExtra("booking_id", bookingModel.getId());
//                serviceIntent.putExtra("booking_type", bookingModel.getStatus());
//                context.startActivity(serviceIntent);
//        });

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


    private boolean checkSecurity() {
        String membership_status = Constant.getString(context, Session.MEMBERSHIP);
        return !membership_status.equalsIgnoreCase("0");
    }

    private void showSecurityDialog() {

        Log.e("TAG", "showSecurityDialog: dialog show");
        final Dialog dialog = new Dialog(context);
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
        titleView.setText("Membership Required!");
        descView.setText("Please Buy a Membership plan to use this feature.");

        button.setOnClickListener(v -> {
            dialog.cancel();
            dialog.dismiss();
            dialog.cancel();
        });
        membership_btn.setOnClickListener(v -> {
            dialog.cancel();
            dialog.dismiss();
            dialog.cancel();
            Constant.goToNextActivity(context, Membership.class);
        });

        ImageView closeBtn = dialog.findViewById(R.id.closeBtn);
        closeBtn.setOnClickListener(view1 -> dialog.dismiss());

        dialog.show();
    }

    private void assingToDriverDialog() {
        if (driverLists.isEmpty() || cab_type_list.isEmpty()) {
            getCabData();
        } else {
            showAssignDialog();
        }
    }


    @Override
    public int getItemCount() {
        return bookingModels.size();
    }


    private void cancel(String cab_id, String status) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("status", status);
        params.put("change_status", "1");
        params.put("cab_id", cab_id);
        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.AVAIL_API, params, new Response.Listener<JSONObject>() {

            @Override
            public void onResponse(JSONObject response) {
//                Log.d("TAG3489", response.toString());
//                Toast.makeText(context, response + "", Toast.LENGTH_SHORT).show();
                if (context instanceof AllAvailCars) {
                    ((AllAvailCars) context).getCarList("get_avail_cars", Constant.getString(context, Session.VENDOR_ID), true, true);
                }
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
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

    private void getCabData() {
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
                        Constant.showToast(context, "You Have No Cab Add At least 1 Cab", 1);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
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
                    showAssignDialog();
                    // driverAdapter.notifyDataSetChanged();
                } else {
                    Constant.showToast(context, "You Have No Driver Add At least 1 Driver", 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(context, context.getResources().getString(R.string.connection_time_out), 1);
            }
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
                e.printStackTrace();
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                VolleyLog.d("TAG", "Error: " + error.getMessage());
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

    public static class ImageHolder extends RecyclerView.ViewHolder {
        private final TextView booking_track_status;
        private final TextView booking_cab_type;
        private final TextView date_text;
        private final TextView time_text;
        private final TextView booking_from;
        private final TextView booking_price;
        private final TextView booking_trip_type;
        private final TextView booking_admin_commision, booking_remark, booking_driver_id, booking_cab_id, booking_tax, booking_toll_tax, booking_view_more, booking_to, bookingId, pick_up_address_text;
        private final TextView customer_number;
        //////////////////////

        private final MaterialButton assign_ride;
        private final MaterialButton cancel_ride;
        private final LinearLayout admin_lyt;
        private final LinearLayout tax_lyt;
        private final LinearLayout toll_lyt;
        private final LinearLayout remark_lyt;
        private final LinearLayout shareBtn;
        private final LinearLayout copyBtn;
        private final LinearLayout whatsappBtn;
        private final LinearLayout call_customer;
        private final LinearLayout cancelBtn;
        private final LinearLayout closeBtn;

        public ImageHolder(View itemView) {
            super(itemView);
            //////////////////////
            ImageView car_img = itemView.findViewById(R.id.car_img);
            this.booking_track_status = itemView.findViewById(R.id.booking_track_status);
            this.booking_cab_type = itemView.findViewById(R.id.booking_cab_type);
            this.date_text = itemView.findViewById(R.id.date_text);
            TextView drop_date = itemView.findViewById(R.id.drop_date);
            this.bookingId = itemView.findViewById(R.id.booking_id);
            this.time_text = itemView.findViewById(R.id.time_text);
            this.booking_from = itemView.findViewById(R.id.booking_from);
            this.booking_to = itemView.findViewById(R.id.booking_to);
            LinearLayout accept_lyt = itemView.findViewById(R.id.accept_lyt);
            MaterialButton acceptBtn = itemView.findViewById(R.id.accept_btn);
            this.shareBtn = itemView.findViewById(R.id.shareBtn);
            this.copyBtn = itemView.findViewById(R.id.copyBtn);
            this.whatsappBtn = itemView.findViewById(R.id.whatsappBtn);
            this.call_customer = itemView.findViewById(R.id.call_customer);
            this.cancelBtn = itemView.findViewById(R.id.cancelBtn);
            this.closeBtn = itemView.findViewById(R.id.closeBtn);

            this.booking_remark = itemView.findViewById(R.id.booking_remark);
            this.remark_lyt = itemView.findViewById(R.id.remark_lyt);

            this.pick_up_address_text = itemView.findViewById(R.id.booking_pick_up_address);
            this.booking_cab_id = itemView.findViewById(R.id.booking_cab_id);

            this.cancel_ride = itemView.findViewById(R.id.cancel_ride_btn);
            this.assign_ride = itemView.findViewById(R.id.assign_drive_btn);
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
        }
    }
}
