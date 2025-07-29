package com.pingo.partner.activity.postbookings;

import static com.pingo.partner.util.AppUtils.convertDateFormat;
import static com.pingo.partner.util.AppUtils.convertDateToMillies;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.common.api.Status;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;
import com.kongzue.dialogx.dialogs.CustomDialog;
import com.kongzue.dialogx.interfaces.OnBindView;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.model.CabTypeModel;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class PostNewRide extends BaseActivity {

    String TAG = "PostNewRideData";

    private final List<CabTypeModel> cab_type_list = new ArrayList<>();
    long Days;
    String sType;
    double lat1 = 0, long1 = 0, lat2 = 0, long2 = 0;
    EditText et_pick_up_address;
    EditText et_reciver_address;
    EditText et_price;
    EditText et_commission;
    EditText remark_et;
    EditText no_of_people;
    EditText et_pickup_date;
    EditText et_pickup_time;
    EditText et_drop_date;
    EditText et_drop_time;
//    private RadioButton rbQuote;
    DatePickerDialog datePickerDialog;
    String response;
    String parsedDistance;
    String meterDistance;
    private PostNewRide activity;
    private String date = "";
    private String date2 = "";
    String time = "";
    private String time2 = "";
    private String editStopAddress = "";
    private int flag = 0;
    private Spinner spinner, triptype_spinner, driver_allowance, et_tax, et_toll_Tax;
    private LinearLayout llPriceSection;
    private String cab_id = "";
    private String triptype = "", tax = "", toll_Tax = "";
    private String driver_allowance_string = "";
    private ProgressDialog progressDialog;
    private Button moreReceivingAddressBtn;
    private LinearLayout multiReceivingAddressLayout;
    private final ArrayList<EditText> multipleReceivingAddressEditText = new ArrayList<>();
    EditText whichEditTextToSetText = null;
    private BookingModel bookingModel;

    private final List<String> tripType = new ArrayList<>();

    private String GoogleAPIKEY;
    LinearLayout llCityLayout, llPackage;
    private String selectedCityId = "", selctedpackageId = "";
    private Spinner CitySpinner, PackageSpinner, amountCondition;
    private ArrayList<String> cityArrayList = new ArrayList();
    private final ArrayList<String> packgeArrayList = new ArrayList();

    RadioGroup contactButtonCheck;
    RadioButton callChatButton, chatButton;

    CheckBox enableDiractPaymentBtn;

    @Override
    protected void onResume() {
        super.onResume();
        UserStatusChecker.getInstance(this).startChecking(this, Constant.getString(this, Session.CONTACT), "");
    }

    @Override
    protected void onPause() {
        super.onPause();
        UserStatusChecker.getInstance(this).stopChecking();
    }

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_ride);
        activity = this;
        if (getIntent().hasExtra("bookingModel")) {
            bookingModel = (BookingModel) getIntent().getSerializableExtra("bookingModel");
        }
        Toolbar toolbar = findViewById(R.id.toolbar);
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            if (bookingModel == null) {
                getSupportActionBar().setTitle("Post Booking");
            } else {
                getSupportActionBar().setTitle("Edit Booking");
            }
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // google api initialize
        getGoogleApiKey();

        contactButtonCheck = findViewById(R.id.contactButtonCheck);
        callChatButton = findViewById(R.id.callChatButton);
        chatButton = findViewById(R.id.chatButton);
        llCityLayout = findViewById(R.id.llCityLayout);
        llPackage = findViewById(R.id.llPackage);
        this.amountCondition = findViewById(R.id.amountCondition);
        this.CitySpinner = findViewById(R.id.citySpinner);
        this.PackageSpinner = findViewById(R.id.packageSpinner);
        this.et_pick_up_address = findViewById(R.id.et_pick_address);
        this.et_reciver_address = findViewById(R.id.et_reciver_address);
        RadioButton rbAmount = findViewById(R.id.rbAmount);
//        this.rbQuote = findViewById(R.id.rbQuote);
        this.llPriceSection = findViewById(R.id.llPriceSection);
        this.moreReceivingAddressBtn = findViewById(R.id.moreReceivingAddressBtn);
        this.multiReceivingAddressLayout = findViewById(R.id.multiReceivingAddressLayout);
        this.et_drop_date = findViewById(R.id.et_drop_date);
        this.et_pickup_date = findViewById(R.id.et_pick_date);
        this.no_of_people = findViewById(R.id.no_of_people);
        this.remark_et = findViewById(R.id.remark_et);
        this.triptype_spinner = findViewById(R.id.triptype_spinner);
        this.driver_allowance = findViewById(R.id.driver_allowance);
        this.et_price = findViewById(R.id.et_price);
        this.et_commission = findViewById(R.id.et_commission);
        this.et_tax = findViewById(R.id.et_tax);
        this.et_toll_Tax = findViewById(R.id.et_toll_Tax);
        this.enableDiractPaymentBtn = findViewById(R.id.enableDirectPaymentBtn);


        setspinners();

        this.spinner = findViewById(R.id.spinner_add_cab);
        Button button = findViewById(R.id.submit_btn);
        this.et_pickup_time = findViewById(R.id.et_pick_time);
        this.et_drop_time = findViewById(R.id.et_drop_time);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                cab_id = cab_type_list.get(position).getType();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        getTripType();
        getCity();
        getSpinnerItems();

        button.setOnClickListener(v -> {
            /*if (TextUtils.isEmpty(et_customer_name.getText().toString())) {
                et_customer_name.setError("Customer Name Required!");
                Constant.showToast(activity, "Missing Field Required!!", 0);
                return;
            }
            if (TextUtils.isEmpty(et_customer_mobile.getText().toString())) {
                et_customer_mobile.setError("Customer Number Required!");
                Constant.showToast(activity, "Missing Field Required!!", 0);
                return;
            }
            if (et_customer_mobile.getText().toString().length() != 10) {
                et_customer_mobile.setError("Correct Number Required!");
                Constant.showToast(activity, "Please Check Customer's Number!!", 0);
                return;
            }*/
            /*if (TextUtils.isEmpty(no_of_people.getText().toString())) {
                no_of_people.setError("Number Of People Required!");
                Constant.showToast(activity, "Missing Field Required!", 0);
                return;
            }*/

            if (TextUtils.isEmpty(et_pick_up_address.getText().toString())) {
                et_pick_up_address.setError("Pickup Address Required!");
                Constant.showToast(activity, "Pick Address Required!", 0);
                return;
            }


            if (TextUtils.isEmpty(et_reciver_address.getText().toString())) {
                if (!triptype_spinner.getSelectedItem().toString().equalsIgnoreCase("Local")) {
                    et_reciver_address.setError("Drop Address Required!");
                    Constant.showToast(activity, "Drop Address Required!", 0);
                    return;
                }
            }
            if (TextUtils.isEmpty(date)) {
                et_pickup_date.setError("Pick Date Required!");
                Constant.showToast(activity, "Pick Date Required", 0);
                return;
            }
            if (TextUtils.isEmpty(time)) {
                et_pickup_time.setError("Pickup Time Required!");
                Constant.showToast(activity, "Pickup Time Required", 0);
                return;
            }
            if (!triptype.equals("One Way") && TextUtils.isEmpty(date2)) {
                if (!triptype_spinner.getSelectedItem().toString().equalsIgnoreCase("Local")) {
                et_drop_date.setError("Drop Date Required!");
                Constant.showToast(activity, "Drop Date Required", 0);
                return;
                }
            }

//            if (TextUtils.isEmpty(time2)) {
//                et_drop_time.setError("Drop Off Time Required!");
//                Constant.showToast(activity, "Drop Off Time Required", 0);
//                return;
//            }
            if (TextUtils.isEmpty(triptype)) {
                triptype_spinner.performClick();
                Constant.showToast(activity, "Trip Type Required", 0);
                return;
            }
            if (TextUtils.isEmpty(cab_id)) {
                spinner.performClick();
                Constant.showToast(activity, "Cab Type Required", 0);
                return;
            }
            if (spinner.getSelectedItem().toString().equalsIgnoreCase("Select Cab")) {
                spinner.performClick();
                Constant.showToast(activity, "Cab Type Required", 0);
                return;
            }

            if (TextUtils.isEmpty(driver_allowance_string) || Objects.equals(driver_allowance_string, "-1")) {
                driver_allowance.performClick();
                Constant.showToast(activity, "Parking Required", 0);
                return;
            }
            /*if (TextUtils.isEmpty(tax) || Objects.equals(tax, "-1")) {
                et_tax.performClick();
                Constant.showToast(activity, "Tax Required", 0);
                return;
            }*/
            if (TextUtils.isEmpty(toll_Tax) || Objects.equals(toll_Tax, "-1")) {
                et_toll_Tax.performClick();
                Constant.showToast(activity, "Toll Tax Required", 0);
                return;
            }

            if (amountCondition.getSelectedItem().toString().equalsIgnoreCase("Amount")) {
                if (TextUtils.isEmpty(et_price.getText().toString())) {
                    et_price.setError("Price Required!");
                    Constant.showToast(activity, "Missing Field Required!!Required", 0);
                    return;
                }
                if (Integer.parseInt(et_price.getText().toString())<500) {
                    et_price.setError("Add Minimum 500");
                    Constant.showToast(activity, "Missing Field Required!!Required", 0);
                    return;
                }
                if (TextUtils.isEmpty(et_commission.getText().toString())) {
                    et_commission.setError("Commision Required!");
                    Constant.showToast(activity, "Missing Field Required!!Required", 0);
                    return;
                }
            }
            /*else {
                if (!callCheckBox.isChecked() && !chatCheckBox.isChecked()){
                    Toast.makeText(activity, "Please check at least one option from chat or call.", Toast.LENGTH_SHORT).show();
                    return;
                }
            }*/

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-DD", Locale.ENGLISH);
            String inputString1 = date;
            String inputString2 = date2;
            try {
                Log.e(TAG, "Dayyyy: " + "\ndate: " + inputString1 + "\ndate2: " + inputString2);
                Date date1 = sdf.parse(inputString1);
                Date date2 = sdf.parse(inputString2);
                long diff = date2.getTime() - date1.getTime();
                Log.e(TAG, "\nDayyyy: " + "\nDays: " + TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS));
                Days = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
                Days = Days + 1;
                Log.e(TAG, "\nDayyyy: " + "\nFinal Days: " + Days);
            } catch (ParseException e) {
                e.printStackTrace();
            }
            progressDialog.show();
            if (bookingModel == null) {
                attemptOrder();
            } else {
                makeUpdateOrder();
            }
        });
        /*//intialize places
        Places.initialize(this, "AIzaSyAsZG3qrY25FooRhY9G41wDfeO1l6gZLgU");*/
        //set edit text non focusable
        et_pick_up_address.setFocusable(false);
        et_pick_up_address.setOnClickListener(v ->

        {
            sType = "source";
            List<Place.Field> fields = Arrays.asList(Place.Field.ADDRESS, Place.Field.LAT_LNG);
            Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fields)
                    .setCountries(List.of("IN"))
                    .build(PostNewRide.this);
            startActivityForResult(intent, 100);
        });
        //set edit text non focusable
        et_reciver_address.setFocusable(false);
        et_reciver_address.setOnClickListener(v ->

        {
            sType = "destination";
            List<Place.Field> fields = Arrays.asList(Place.Field.ADDRESS, Place.Field.LAT_LNG);
            Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fields)
                    .setCountries(List.of("IN"))
                    .build(PostNewRide.this);
            startActivityForResult(intent, 100);
        });

        et_pickup_date.setOnClickListener(v ->

        {
            // calender class's instance and get current date , month and year from calender
            final Calendar c = Calendar.getInstance();
            int mYear = c.get(Calendar.YEAR); // current year
            int mMonth = c.get(Calendar.MONTH); // current month
            int mDay = c.get(Calendar.DAY_OF_MONTH); // current day
            datePickerDialog = new DatePickerDialog(PostNewRide.this, (view, year, monthOfYear, dayOfMonth) -> {

                date = year + "-" + (monthOfYear + 1) + "-" + dayOfMonth;
                et_pickup_date.setText(dayOfMonth + "/"
                        + (monthOfYear + 1) + "/" + year);
            }, mYear, mMonth, mDay);
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
            datePickerDialog.show();
        });
        et_drop_date.setOnClickListener(v ->

        {
            // calender class's instance and get current date , month and year from calender
            final Calendar c = Calendar.getInstance();
            int mYear = c.get(Calendar.YEAR); // current year
            int mMonth = c.get(Calendar.MONTH); // current month
            int mDay = c.get(Calendar.DAY_OF_MONTH); // current day
            // date picker dialog
            datePickerDialog = new DatePickerDialog(PostNewRide.this,
                    (view, year, monthOfYear, dayOfMonth) -> {
                        // set day of month , month and year value in the edit text
                        date2 = year + "-" + (monthOfYear + 1) + "-" + dayOfMonth;
                        et_drop_date.setText(dayOfMonth + "/"
                                + (monthOfYear + 1) + "/" + year);
                    }, mYear, mMonth, mDay);
            datePickerDialog.getDatePicker().setMinDate(convertDateToMillies(et_pickup_date.getText().toString(), "dd/MM/yyyy"));
            datePickerDialog.show();
        });
        Calendar calendar;
        final String[] amPm = new String[1];
        calendar = Calendar.getInstance();
        Calendar now = calendar;
        Date min_time = calendar.getTime();
        Calendar min_time_calender = Calendar.getInstance();
        min_time_calender.setTime(min_time);

        et_pickup_time.setOnClickListener(v ->

        {
            if (date.isEmpty()) {
                Toast.makeText(activity, "Select Pickup Date First!", Toast.LENGTH_SHORT).show();
            } else {
                com.wdullaer.materialdatetimepicker.time.TimePickerDialog tpd = com.wdullaer.materialdatetimepicker.time.TimePickerDialog.newInstance((view1, hour, minute, second) -> {
                            int hourr;
                            if (hour > 12) {
                                amPm[0] = "PM";
                                hourr = (hour - 12);
                            } else if (hour == 12) {
                                amPm[0] = "PM";
                                hourr = hour;
                            } else {
                                amPm[0] = "AM";
                                hourr = hour;
                            }
                            et_pickup_time.setText(String.format("%02d:%02d", hourr, minute) + " " + amPm[0]);
                            time = hour + ":" + minute + ":" + second;
                        },
                        now.get(Calendar.HOUR_OF_DAY),
                        now.get(Calendar.MINUTE),
                        false
                );
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-M-dd", Locale.ENGLISH);
                try {
                    Date strDate = sdf.parse(date);
                    Log.e(TAG, "onCreate: WAS:::> " + date + "  NOW:::> " + strDate + " > " + new Date());
                    if (!strDate.after(new Date())) {
                        tpd.setMinTime(min_time_calender.get(Calendar.HOUR_OF_DAY), min_time_calender.get(Calendar.MINUTE), 0); // MIN: hours, minute, secconds
                    } else {
                        tpd.setMinTime(0, 0, 0);
                    }
                } catch (ParseException e) {
                    tpd.setMinTime(0, 0, 0);
                    e.printStackTrace();
                }
                tpd.show(PostNewRide.this.getFragmentManager(), "TimePickerDialog");
            }
        });

        et_drop_time.setOnClickListener(v -> {
            if (date2.isEmpty()) {
                Toast.makeText(activity, "Select Drop Date First!", Toast.LENGTH_SHORT).show();
            } else {
                com.wdullaer.materialdatetimepicker.time.TimePickerDialog tpd = com.wdullaer.materialdatetimepicker.time.TimePickerDialog.newInstance((view1, hour, minute, second) -> {
                            int hourr;
                            if (hour > 12) {
                                amPm[0] = "PM";
                                hourr = (hour - 12);
                            } else if (hour == 12) {
                                amPm[0] = "PM";
                                hourr = hour;
                            } else {
                                amPm[0] = "AM";
                                hourr = hour;
                            }
                            et_drop_time.setText(String.format("%02d:%02d", hourr, minute) + " " + amPm[0]);
                            time2 = hour + ":" + minute + ":" + second;
                        },
                        now.get(Calendar.HOUR_OF_DAY),
                        now.get(Calendar.MINUTE),
                        false
                );
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-M-dd", Locale.ENGLISH);
                try {
                    Date strDate = sdf.parse(date2);
                    if (!strDate.after(new Date())) {
                        tpd.setMinTime(min_time_calender.get(Calendar.HOUR_OF_DAY), min_time_calender.get(Calendar.MINUTE), 0); // MIN: hours, minute, secconds
                    } else {
                        tpd.setMinTime(0, 0, 0);
                    }
                } catch (ParseException e) {
                    tpd.setMinTime(0, 0, 0);
                    e.printStackTrace();
                }

                tpd.show(PostNewRide.this.getFragmentManager(), "TimePickerDialog");
            }
        });

        ArrayAdapter adapter1 = ArrayAdapter.createFromResource(this, R.array.price_conditions, R.layout.spinner_item_old);
        adapter1.setDropDownViewResource(R.layout.spinner_dropdown_item);
        amountCondition.setAdapter(adapter1);

        amountCondition.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (i == 0) {
                    llPriceSection.setVisibility(View.VISIBLE);
                    enableDiractPaymentBtn.setVisibility(View.VISIBLE);
                } else {
                    llPriceSection.setVisibility(View.GONE);
                    enableDiractPaymentBtn.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

       /* rbQuote.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    llPriceSection.setVisibility(View.GONE);
//                    contactButtonCheck.setVisibility(View.VISIBLE);
                }
            }
        });*/

        rbAmount.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    llPriceSection.setVisibility(View.VISIBLE);
                    contactButtonCheck.setVisibility(View.GONE);
                }
            }
        });

        createProgressDialog();

        setMultipleReceivingAddress();
    }

    private void setEditData() {
       /* if (bookingModel.getCustomer_name() != null)
            et_customer_name.setText(bookingModel.getCustomer_name());*/

        /*if (bookingModel.getCustomer_contact() != null)
            et_customer_mobile.setText(bookingModel.getCustomer_contact());*/

       /* if (bookingModel.getNumber_of_passenger() != null) {
            no_of_people.setText(bookingModel.getNumber_of_passenger());
        }*/

        if (bookingModel.getRemark() != null) {
            remark_et.setText(bookingModel.getRemark());
        }

        if (bookingModel.getTrip_type() != null) {
            triptype = bookingModel.getTrip_type();
            if (triptype.equalsIgnoreCase("One Way")) {
                triptype_spinner.setSelection(1);
            } else {
                triptype_spinner.setSelection(2);
            }
        }

        if (bookingModel.getCab_type() != null) {
            cab_id = bookingModel.getCab_type();
            for (int i = 0; i < cab_type_list.size(); i++) {
                if (cab_type_list.get(i).getType().equals(cab_id)) {
                    spinner.setSelection(i);
                }
            }
        }

        if (bookingModel.getPickup_address() != null) {
            et_pick_up_address.setText(bookingModel.getPickup_address());
            if (bookingModel.getLatitude_from() != null && !bookingModel.getLatitude_from().isEmpty()) {
                lat1 = Double.parseDouble(bookingModel.getLatitude_from());
            }
            if (bookingModel.getLongitude_from() != null && !bookingModel.getLongitude_from().isEmpty()) {
                long1 = Double.parseDouble(bookingModel.getLongitude_from());
            }
        }

        if (bookingModel.getBooking_to() != null) {
            et_reciver_address.setText(bookingModel.getBooking_to());
            if (bookingModel.getLatitude_to() != null && !bookingModel.getLatitude_to().isEmpty()) {
                lat2 = Double.parseDouble(bookingModel.getLatitude_from());
            }
            if (bookingModel.getLongitude_to() != null && !bookingModel.getLongitude_to().isEmpty()) {
                long2 = Double.parseDouble(bookingModel.getLongitude_to());
            }
        }

        if (bookingModel.getBooking_stops() != null) {
            String[] sap = bookingModel.getBooking_stops().split("/");
            if (sap.length > 0) {
                for (int i = 0; i < sap.length; i++) {
                    editStopAddress = sap[i];
                    moreReceivingAddressBtn.performClick();
                }
            }
        }

        if (bookingModel.getPickup_date() != null) {
            et_pickup_date.setText(convertDateFormat(bookingModel.getPickup_date(), "yyyy-MM-dd", "dd-MM-yyyy"));
            date = bookingModel.getPickup_date();
        }

        if (bookingModel.getPickup_time() != null) {
//            et_pickup_time.setText(convertDateFormat(bookingModel.getPickup_time(), "HH:mm:ss", "hh:mm a"));
            et_pickup_time.setText(bookingModel.getPickup_time());
            time = bookingModel.getPickup_time();
        }

        if (bookingModel.getDrop_date() != null) {
            et_drop_date.setText(convertDateFormat(bookingModel.getDrop_date(), "yyyy-MM-dd", "dd-MM-yyyy"));
            date2 = bookingModel.getPickup_date();
        }

         /*// condition in case of edit
        if (bookingModel != null && bookingModel.getAmount_condition().equalsIgnoreCase("Quote Best Price")) {
            amountCondition.setSelection(1);
        } else {
            amountCondition.setSelection(0);
        }*/

        if (bookingModel.getPrice() != null && !bookingModel.getPrice().trim().isEmpty() &&
                !bookingModel.getPrice().equalsIgnoreCase("0")) {
            et_price.setText(bookingModel.getPrice());
            et_commission.setText(bookingModel.getAdmin_commission());
            try {
                amountCondition.setSelection(0);
            } catch (Exception e) {
//                throw new RuntimeException(e);
            }
        } else {
            try {
                amountCondition.setSelection(1);
            } catch (Exception e) {
//                throw new RuntimeException(e);
            }
//            rbQuote.setChecked(true);
            if (bookingModel.getChat_btn() != null && bookingModel.getChat_btn().equalsIgnoreCase("true") &&
                    bookingModel.getCall_btn() != null && bookingModel.getCall_btn().equalsIgnoreCase("true")) {
                callChatButton.setChecked(true);
            } else {
                chatButton.setChecked(true);
            }
        }

        if (bookingModel.getTax() != null) {
            tax = bookingModel.getTax();
            if (tax.equalsIgnoreCase("0")) {
                et_tax.setSelection(1);
            } else {
                et_tax.setSelection(2);
            }
        }

        if (bookingModel.getDirect_pay() != null) {
            enableDiractPaymentBtn.setChecked(bookingModel.getDirect_pay().equalsIgnoreCase("true"));
        }

        if (bookingModel.getToll_tax() != null) {
            toll_Tax = bookingModel.getToll_tax();
            if (toll_Tax.equalsIgnoreCase("0")) {
                et_toll_Tax.setSelection(1);
            } else {
                et_toll_Tax.setSelection(2);
            }
        }

        if (bookingModel.getDriver_allowance() != null) {
            driver_allowance_string = bookingModel.getDriver_allowance();
            if (driver_allowance_string.equalsIgnoreCase("0")) {
                driver_allowance.setSelection(1);
            } else {
                driver_allowance.setSelection(2);
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK) {
            Place place = Autocomplete.getPlaceFromIntent(data);
            try {
                // Handle address and lat/lng
                if (sType.equals("source")) {
                    flag++;
                    et_pick_up_address.setText(place.getAddress());
                    String sSource = String.valueOf(place.getLatLng());
                    sSource = sSource.replaceAll("lat/lng: ", "");
                    sSource = sSource.replace("(", "");
                    sSource = sSource.replace(")", "");
                    String[] split = sSource.split(",");
                    lat1 = Double.parseDouble(split[0]);
                    long1 = Double.parseDouble(split[1]);
                } else if (sType.equals("destination")) {
                    flag++;
                    et_reciver_address.setText(place.getAddress());
                    String sDestination = String.valueOf(place.getLatLng());
                    sDestination = sDestination.replaceAll("lat/lng: ", "");
                    sDestination = sDestination.replace("(", "");
                    sDestination = sDestination.replace(")", "");
                    String[] split = sDestination.split(",");
                    lat2 = Double.parseDouble(split[0]);
                    long2 = Double.parseDouble(split[1]);
                } else if (whichEditTextToSetText != null) {
                    flag++;
                    whichEditTextToSetText.setText(place.getAddress());
                }

                /*// Check distance
                if (flag >= 2) {
                    distance = Double.parseDouble(getDistance(lat1, long1, lat2, long2)) / 1000;
                }*/
            } catch (Exception e) {
                e.printStackTrace();
                Log.d("PostNewRideError", e.getMessage());
                Toast.makeText(PostNewRide.this, "Error handling place data: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }

        } else if (requestCode == AutocompleteActivity.RESULT_ERROR) {
            Status status = Autocomplete.getStatusFromIntent(data);
            Toast.makeText(PostNewRide.this, status.getStatusMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public static int sdpToPixels(Context context, float sdpValue) {
        Resources resources = context.getResources();
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sdpValue, resources.getDisplayMetrics());
    }

    private void setMultipleReceivingAddress() {
        multipleReceivingAddressEditText.clear();
        multiReceivingAddressLayout.removeAllViews();

        moreReceivingAddressBtn.setOnClickListener(v -> {
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            layoutParams.topMargin = sdpToPixels(PostNewRide.this, 8);

            EditText editText = new EditText(this);
            editText.setLayoutParams(layoutParams);
            editText.setBackground(AppCompatResources.getDrawable(PostNewRide.this, R.drawable.spinner_bg));
            editText.setEms(10);
            editText.setPadding(10, 10, 10, 10);
            editText.setHint("Drop Address");
            editText.setInputType(InputType.TYPE_TEXT_FLAG_AUTO_CORRECT);
            editText.setPadding(sdpToPixels(PostNewRide.this, 15)
                    , sdpToPixels(PostNewRide.this, 15)
                    , sdpToPixels(PostNewRide.this, 15)
                    , sdpToPixels(PostNewRide.this, 15));
            editText.setTextColor(Color.parseColor("#000000"));
            editText.setHintTextColor(getResources().getColor(R.color.normal_gray));
            editText.setTextSize(14f);

            Drawable drawable = ContextCompat.getDrawable(PostNewRide.this, R.drawable.rejected);
            editText.setCompoundDrawables(null, null, drawable, null);
            editText.invalidate();

            editText.setFocusable(false);
            editText.setOnClickListener(view -> {
                sType = "";
                whichEditTextToSetText = editText;
                List<Place.Field> fields = Arrays.asList(Place.Field.ADDRESS, Place.Field.LAT_LNG);
                Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fields).build(PostNewRide.this);
                startActivityIfNeeded(intent, 100);
            });

            multipleReceivingAddressEditText.add(editText);
            multiReceivingAddressLayout.addView(multipleReceivingAddressEditText.get(multipleReceivingAddressEditText.size() - 1));
            if (editStopAddress != null && !editStopAddress.isEmpty()) {
                editText.setText(editStopAddress);
            }
            editStopAddress = "";
        });
    }

    private void createProgressDialog() {
        if (progressDialog == null) {
            progressDialog = new ProgressDialog(PostNewRide.this);
            progressDialog.setTitle("Processing");
            progressDialog.setMessage("Please Wait...");
            progressDialog.setCancelable(false);
            progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);

        }
    }

    private void attemptOrder() {
        String url = BaseUrl.POST_BOOKING;
        StringRequest jsonObjReq = new StringRequest(Request.Method.POST,
                url,
                response -> {

                    Log.d(TAG, "onResponse: " + response);
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONObject msg = json.getJSONObject("msg");
                        String etat = msg.getString("etat");
                        String message = msg.getString("message");
                        Log.e(TAG, "onResponse: " + etat + "message : " + message);
                        if (etat.equalsIgnoreCase("1")) {
                            final MediaPlayer mediaPlayer = MediaPlayer.create(PostNewRide.this, R.raw.success);
                            mediaPlayer.start();
                            mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.stop());
                            progressDialog.dismiss();
                            CustomDialog.build()
                                    .setCustomView(new OnBindView<CustomDialog>(R.layout.layout_custom_dialog) {
                                        @Override
                                        public void onBind(final CustomDialog dialog, View v) {
                                            Button btnOk;
                                            btnOk = v.findViewById(R.id.btn_ok);
                                            btnOk.setOnClickListener(v1 -> {
                                                dialog.dismiss();
                                                Intent intent = new Intent(PostNewRide.this, AllPostBookings.class);
                                                finish();
                                                startActivity(intent);
                                            });
                                        }
                                    }).setMaskColor(activity.getResources().getColor(R.color.dim_color))
                                    .show();
                        } else {
                            Toast.makeText(PostNewRide.this, "There was an error creating your Booking", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Log.d(TAG, "attemptOrder error: "+e);
                    }

                }, error -> {
            Log.d(TAG, "attemptOrder vally error: " + error);
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("vendor_id", Constant.getString(PostNewRide.this, Session.VENDOR_ID));
                params.put("lat1", String.valueOf(lat1));
                params.put("lng1", String.valueOf(long1));
                params.put("lat2", String.valueOf(lat2));
                params.put("lng2", String.valueOf(long2));
                params.put("distance", "0");
                params.put("total_amount", et_price.getText().toString());
                params.put("vendor_commission", et_commission.getText().toString());
                params.put("pay_amount", "0");
                params.put("customer_name", Constant.getString(PostNewRide.this, Session.FULL_NAME));
                params.put("customer_number", Constant.getString(PostNewRide.this, Session.CONTACT));
                params.put("no_of_people", no_of_people.getText().toString());
                params.put("remark", remark_et.getText().toString());
                params.put("booking_days", String.valueOf(Days));
                params.put("origin", et_pick_up_address.getText().toString());
                params.put("destination", et_reciver_address.getText().toString());
                params.put("pickup_date", date);
                params.put("drop_date", date2);
                params.put("pickup_time", time);
                params.put("drop_time", time2);
                params.put("trip_type", triptype);
                params.put("driver_allowance", driver_allowance_string);
                params.put("parking", driver_allowance_string);
                params.put("cab_type", cab_id);
                params.put("toll_tax", toll_Tax);
                params.put("tax", tax);
                params.put("city", selectedCityId);
                params.put("package_id", selctedpackageId);
                params.put("used_wallet", "0");
                params.put("wallet_amount", "0");
                String call_button = "";
                String chat_button = "";
                String direct_pay_button = "";
                if (enableDiractPaymentBtn.isChecked()){
                    direct_pay_button = "true";
                }
                if (callChatButton.isChecked()){
                    call_button = "true";
                    chat_button = "true";
                }
                if (chatButton.isChecked()){
                    chat_button = "true";
                }
                params.put("direct_pay", direct_pay_button);
                params.put("chat_btn", chat_button);
                params.put("call_btn", call_button);
                if (!multipleReceivingAddressEditText.isEmpty()) {
                    String bookingStops = "";
                    for (EditText editText : multipleReceivingAddressEditText) {
                        if (!editText.getText().toString().isEmpty()) {
                            if (bookingStops.isEmpty()) {
                                bookingStops = editText.getText().toString();
                            } else {
                                bookingStops = bookingStops + "/" + editText.getText().toString();
                            }
                        }
                    }

                    if (!bookingStops.isEmpty()) {
                        params.put("booking_stops", bookingStops);
                    }
                }
                Log.e(TAG, "getParams: " + params);
                return params;
            }

        };
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq);
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
    }

    private void makeUpdateOrder() {
        String url = BaseUrl.POST_BOOKING_EDIT;
        StringRequest jsonObjReq = new StringRequest(Request.Method.POST, url, response -> {
            Log.e(TAG, "onResponse: " + response);
            try {
                JSONObject json = new JSONObject(response);
                JSONObject msg = json.getJSONObject("msg");
                String etat = msg.getString("etat");
                String message = msg.getString("message");
                Log.e(TAG, "onResponse: " + etat + "message : " + message);
                progressDialog.dismiss();
                if (etat.equalsIgnoreCase("1")) {
                    Toast.makeText(PostNewRide.this, "Booking Successfully updated", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(PostNewRide.this, PostBookingDetail.class);
                    intent.putExtra("booking_id", bookingModel.getId());
                    intent.putExtra("booking_type", bookingModel.getStatus());
                    finish();
                    startActivity(intent);
                } else {
                    Toast.makeText(PostNewRide.this, "There was an error updating your Booking", Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            Toast.makeText(activity, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("booking_id", bookingModel.getId());
                params.put("vendor_id", Constant.getString(PostNewRide.this, Session.VENDOR_ID));
                params.put("lat1", String.valueOf(lat1));
                params.put("lng1", String.valueOf(long1));
                params.put("lat2", String.valueOf(lat2));
                params.put("lng2", String.valueOf(long2));
                params.put("distance", "0");
                params.put("total_amount", et_price.getText().toString());
                params.put("vendor_commission", et_commission.getText().toString());
                params.put("pay_amount", "0");
                params.put("customer_name", Constant.getString(PostNewRide.this, Session.FULL_NAME));
                params.put("customer_number", Constant.getString(PostNewRide.this, Session.CONTACT));
                params.put("no_of_people", no_of_people.getText().toString());
                params.put("remark", remark_et.getText().toString());
                params.put("booking_days", String.valueOf(Days));
                params.put("origin", et_pick_up_address.getText().toString());
                params.put("destination", et_reciver_address.getText().toString());
                params.put("pickup_date", date);
                params.put("drop_date", date2);
                params.put("pickup_time", time);
                params.put("drop_time", time2);
                params.put("trip_type", triptype);
                params.put("driver_allowance", driver_allowance_string);
                params.put("parking", driver_allowance_string);
                params.put("cab_type", cab_id);
                params.put("toll_tax", toll_Tax);
                params.put("tax", tax);
                params.put("city", selectedCityId);
                params.put("package_id", selctedpackageId);
                params.put("used_wallet", "0");
                params.put("wallet_amount", "0");
                String call_button = "";
                String chat_button = "";
                String direct_pay_button = "";
                if (enableDiractPaymentBtn.isChecked()){
                    direct_pay_button = "true";
                }
                if (callChatButton.isChecked()){
                    call_button = "true";
                    chat_button = "true";
                }
                if (chatButton.isChecked()){
                    chat_button = "true";
                }
                params.put("direct_pay", direct_pay_button);
                params.put("chat_btn", chat_button);
                params.put("call_btn", call_button);
                if (!multipleReceivingAddressEditText.isEmpty()) {
                    String bookingStops = "";
                    for (EditText editText : multipleReceivingAddressEditText) {
                        if (!editText.getText().toString().isEmpty()) {
                            if (bookingStops.isEmpty()) {
                                bookingStops = editText.getText().toString();
                            } else {
                                bookingStops = bookingStops + "/" + editText.getText().toString();
                            }
                        }
                    }

                    if (!bookingStops.isEmpty()) {
                        params.put("booking_stops", bookingStops);
                    }
                }
                Log.e(TAG, "getParams: " + params);
                return params;
            }
        };
        Volley.newRequestQueue(PostNewRide.this).add(jsonObjReq);
    }

    private void setspinners() {
        ArrayAdapter adapter2 = ArrayAdapter.createFromResource(this,
                R.array.parking, R.layout.spinner_item_old);
        adapter2.setDropDownViewResource(R.layout.spinner_dropdown_item);
        driver_allowance.setAdapter(adapter2);
        driver_allowance.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                driver_allowance_string = String.valueOf(i-1);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        ArrayAdapter adapter3 = ArrayAdapter.createFromResource(this,
                R.array.incl_tax, R.layout.spinner_item_old);
        adapter3.setDropDownViewResource(R.layout.spinner_dropdown_item);
        et_tax.setAdapter(adapter3);
        et_tax.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                tax = String.valueOf(i-1);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        ArrayAdapter adapter4 = ArrayAdapter.createFromResource(this,
                R.array.incl_toll_tax, R.layout.spinner_item_old);
        adapter4.setDropDownViewResource(R.layout.spinner_dropdown_item);
        et_toll_Tax.setAdapter(adapter4);
        et_toll_Tax.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                toll_Tax =  String.valueOf(i-1);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }


    private void getTripType(){
        Volley.newRequestQueue(PostNewRide.this).add(new StringRequest(Request.Method.GET,
                BaseUrl.TRIP_TYPE + "?get_trip_type=1", response -> {
            try{
                JSONObject jsonObject = new JSONObject(response);
                JSONArray jsonArray = jsonObject.getJSONArray("0");
                ArrayList<String> tripId = new ArrayList<>();
                for (int i = 0; i < jsonArray.length(); i++) {
                    tripType.add(jsonArray.optJSONObject(i).optString("type"));
                    tripId.add(jsonArray.optJSONObject(i).optString("id"));

                }
                /*tripType.add(getString(R.string.select_trip));
                for (int i = 0; i < jsonArray.length(); i++) {
                    tripType.add(jsonArray.optString(i));
                }*/
                ArrayAdapter adapter = new ArrayAdapter<>(activity, R.layout.spinner_item_old, tripType);
                adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                triptype_spinner.setAdapter(adapter);
                setMultipleReceivingAddress();
                triptype_spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                        triptype = adapter.getItem(i).toString();
                        if (triptype.equals("One Way")) {
                            et_drop_date.setVisibility(View.GONE);
                            et_reciver_address.setVisibility(View.VISIBLE);
                            llCityLayout.setVisibility(View.GONE);
                            llPackage.setVisibility(View.GONE);
                        }else if (triptype.equalsIgnoreCase("Local")) {
                            et_drop_date.setVisibility(View.GONE);
                            et_reciver_address.setVisibility(View.GONE);
                            llCityLayout.setVisibility(View.VISIBLE);
                            llPackage.setVisibility(View.VISIBLE);
                            getPackage(tripId.get(i));
                        }
                        else {
                            et_reciver_address.setVisibility(View.VISIBLE);
                            llCityLayout.setVisibility(View.GONE);
                            llPackage.setVisibility(View.GONE);
                            et_drop_date.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {

                    }
                });
            }catch (Exception e){
                e.printStackTrace();
            }




        }, error -> {
            error.printStackTrace();
            VolleyLog.d("POST_BOOKING_PASS_TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(PostNewRide.this, getResources().getString(R.string.connection_time_out), 1);
            }
        })).setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
    }
    private void getSpinnerItems() {
        BaseUrl.showProgressDialog(progressDialog);
        cab_type_list.clear();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("cab_type", "anything");
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.CAB_LIST, params, response -> {
            Log.d("TAG", response.toString());

            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONArray jsonArray = response.getJSONArray("0");
                    CabTypeModel cabTypeModel = new CabTypeModel();
                    cabTypeModel.setId("0");
                    cabTypeModel.setType(getString(R.string.select_cab));
                    cab_type_list.add(0, cabTypeModel);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        CabTypeModel cabTypeModel1 = new CabTypeModel();
                        cabTypeModel1.setId(jsonObject.getString("id"));
                        cabTypeModel1.setType(jsonObject.getString("type"));
                        Log.e("TAG", "onResponse: " + jsonObject.getString("id"));
                        Log.e("TAG", "onResponse: " + jsonObject.getString("type"));
                        cab_type_list.add(cabTypeModel1);
                    }
                    ArrayAdapter<CabTypeModel> adapter = new ArrayAdapter<>(activity, R.layout.spinner_item_old, cab_type_list);
                    adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                    spinner.setAdapter(adapter);
                    spinner.setSelection(0);
                    if (bookingModel != null) setEditData();
                } else {
                    Constant.showToast(activity, "Something Went Wrong...", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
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


    private void getGoogleApiKey() {
        Volley.newRequestQueue(this).add(new StringRequest(Request.Method.POST,
                BaseUrl.GOOGLE_API_KEY , response -> {
            try {
                JSONObject jsonObject = new JSONObject(response);
                GoogleAPIKEY = jsonObject.optString("msg");
                Log.d(TAG, "Google API Key:- "+GoogleAPIKEY);
                //intialize places
                Places.initialize(getApplicationContext(), GoogleAPIKEY);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }, error -> {
            progressDialog.dismiss();
            error.printStackTrace();
            VolleyLog.d("POST_BOOKING_PASS_TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(PostNewRide.this, getResources().getString(R.string.connection_time_out), 1);
            }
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


    private void getCity() {
        Volley.newRequestQueue(this).add(new StringRequest(Request.Method.GET,
                BaseUrl.GET_CITY, response -> {
            Log.d("CITY", response);

            BaseUrl.hideProgressDialog(progressDialog);
            try {
                // Initialize the city ArrayList
                cityArrayList = new ArrayList<>();
                ArrayList<String> cityId = new ArrayList<>();

                // Parse the response
                JSONObject json = new JSONObject(response);

                // Get the JSON array associated with the key "0"
                JSONArray cityArray = json.optJSONArray("0");

                // Check if the array is not null
                if (cityArray != null) {
                    // Loop through the array and extract city names and ids
                    for (int i = 0; i < cityArray.length(); i++) {
                        JSONObject cityObject = cityArray.getJSONObject(i);
                        cityArrayList.add(cityObject.getString("city"));
                        cityId.add(cityObject.getString("id"));
                    }
                } else {
                    // Handle the case where the "0" key doesn't return a valid array
                    Log.e("API_ERROR", "'0' key doesn't contain a valid array");
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<String>(activity, R.layout.spinner_item_old, cityArrayList);
                adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                CitySpinner.setAdapter(adapter);

                CitySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        selectedCityId = cityArrayList.get(position);

                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {

                    }
                });

                int selectedIndex = cityArrayList.indexOf(selectedCityId);
                if (selectedIndex != -1) {
                    CitySpinner.setSelection(selectedIndex);
                } else {
                    Log.e("CitySpinner", "City not found in the list");
                }

            } catch (Exception e) {
//                e.printStackTrace();
                throw new RuntimeException(e);
            }


        }, error -> {
            error.printStackTrace();
            VolleyLog.d("POST_BOOKING_PASS_TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(this, getResources().getString(R.string.connection_time_out), 1);
            }
        })).setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
    }

    private void getPackage(String packageId) {
        BaseUrl.showProgressDialog(progressDialog);
        packgeArrayList.clear();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("trip_id", packageId);
        //progressDialog.show();
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.TRIP_TYPE, params, new Response.Listener<JSONObject>() {

            @Override
            public void onResponse(JSONObject response) {
                Log.d("TAG", response.toString());
                ArrayList<String> packageId = new ArrayList<>();
                try {
                    BaseUrl.hideProgressDialog(progressDialog);
                    JSONObject msg = response.optJSONObject("msg");
                    for (int i = 0; i < (msg.length() - 1); i++) {
                        JSONObject jsonObject = msg.getJSONObject(String.valueOf(i));
                        packgeArrayList.add(jsonObject.getString("type"));
                        packageId.add(jsonObject.getString("id"));
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<String>(activity, R.layout.spinner_item_old, packgeArrayList);
                    adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                    PackageSpinner.setAdapter(adapter);
                    PackageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            selctedpackageId = packgeArrayList.get(position);
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {

                        }
                    });

                } catch (JSONException e) {
                    BaseUrl.hideProgressDialog(progressDialog);
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                VolleyLog.d("TAG", "Error: " + error.getMessage());
                BaseUrl.hideProgressDialog(progressDialog);
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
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

}
