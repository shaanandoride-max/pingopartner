package com.pingo.partner.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.common.api.Status;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;
import com.google.android.material.button.MaterialButton;
import com.pingo.partner.R;
import com.pingo.partner.ads.AdsHelper;
import com.pingo.partner.ads.OpenAds;
import com.pingo.partner.databinding.ActivityInvoiceBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Pref;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.model.CabTypeModel;
import com.pingo.partner.model.InvoiceHistoryModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class InvoiceActivity extends AppCompatActivity {

    String TAG = "InvoiceActivityData";

    ActivityInvoiceBinding binding;
    String sType;
    private int flag = 0;
    private String GoogleAPIKEY;
    DatePickerDialog datePickerDialog;
    Session session;
    String created_at;
    boolean isUpdate = false;
    InvoiceHistoryModel editInvoiceData = new InvoiceHistoryModel();

    private String tripTypeValue = "One Way";
    private String invoiceStatusValue = "ONLINE";
    private String driverName = "";
    private String vehicleNumber = "";
    String invoiceGstStatus = "0";



    // OPTIONAL
    /*perKm = "", Distance = "", TollTax ="", StateTax = "", parkingCharges = "", waitingTime = ""
        , waitingCharge = "",extraKmTravelled= "",*/

    // optional
    private String billingDate = "";
    private String customerEmail = "";
    private String GST = "";

    String selectedCabType = "";

    ProgressDialog progressDialog;

    private final List<CabTypeModel> cab_type_list = new ArrayList<>();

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

    @SuppressLint("WrongThread")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInvoiceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.invoiceTaxStatusGroup.check(R.id.withoutGst);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading Data...");
        progressDialog.setCancelable(false);

        try {
            editInvoiceData = (InvoiceHistoryModel) getIntent().getSerializableExtra("invoiceData");
            Log.d(TAG, "driverName:- "+ editInvoiceData.getDriver_name() + " vehivcleN:- "+ editInvoiceData.getVehicle_number());
            if (editInvoiceData != null && editInvoiceData.getId() != null) {
                isUpdate = true;
                setInvoiceData(editInvoiceData);
                findViewById(R.id.history).setVisibility(View.GONE);

                selectedCabType = editInvoiceData.getCab_type();
                Log.d(TAG, "first: "+ selectedCabType);
            } else {
                findViewById(R.id.history).setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            findViewById(R.id.history).setVisibility(View.VISIBLE);
//            throw new RuntimeException(e);
        }

        getGoogleApiKey();
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        try {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Create Invoice");
            toolbar.setNavigationOnClickListener(v -> back());

            // Programmatically set the insets to reduce spacing
            toolbar.setContentInsetsAbsolute(0, 0);
            toolbar.setContentInsetStartWithNavigation(0);
        } catch (Exception e) {
            e.printStackTrace();
        }
        session = new Session(InvoiceActivity.this);
        setTripTypeButton(binding.oneWay);
        setTripTypeButton(binding.roundTrip);
        setTripTypeButton(binding.rentalTrip);
        setTripTypeButton(binding.tourTrip);
        binding.tripTypeGroup.check(R.id.oneWay);
        binding.invoiceStatusGroup.check(R.id.online);


        getCabTypeSpinnerItems(selectedCabType);

//        adsSettingData();

        findViewById(R.id.history).setOnClickListener(view -> {
            Intent historyPage = new Intent(this, InvoiceHistory.class);
            finish();
            startActivity(historyPage);
        });

        binding.pickDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.pickDate.setError(null);
                // calender class's instance and get current date , month and year from calender
                final Calendar c = Calendar.getInstance();
                int mYear = c.get(Calendar.YEAR); // current year
                int mMonth = c.get(Calendar.MONTH); // current month
                int mDay = c.get(Calendar.DAY_OF_MONTH); // current day
                datePickerDialog = new DatePickerDialog(InvoiceActivity.this, (view, year, monthOfYear, dayOfMonth) -> {

                    binding.pickDate.setText(dayOfMonth + "/"
                            + (monthOfYear + 1) + "/" + year);
                }, mYear, mMonth, mDay);
//                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
                datePickerDialog.show();
            }
        });

        binding.dropDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.dropDate.setError(null);
                // calender class's instance and get current date , month and year from calender
                final Calendar c = Calendar.getInstance();
                int mYear = c.get(Calendar.YEAR); // current year
                int mMonth = c.get(Calendar.MONTH); // current month
                int mDay = c.get(Calendar.DAY_OF_MONTH); // current day
                datePickerDialog = new DatePickerDialog(InvoiceActivity.this, (view, year, monthOfYear, dayOfMonth) -> {

                    binding.dropDate.setText(dayOfMonth + "/"
                            + (monthOfYear + 1) + "/" + year);
                }, mYear, mMonth, mDay);
//                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
                datePickerDialog.show();
            }
        });

        binding.billingDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // calender class's instance and get current date , month and year from calender
                final Calendar c = Calendar.getInstance();
                int mYear = c.get(Calendar.YEAR); // current year
                int mMonth = c.get(Calendar.MONTH); // current month
                int mDay = c.get(Calendar.DAY_OF_MONTH); // current day
                datePickerDialog = new DatePickerDialog(InvoiceActivity.this, (view, year, monthOfYear, dayOfMonth) -> {

//                    date = year + "-" + (monthOfYear + 1) + "-" + dayOfMonth;
                    binding.billingDate.setText(dayOfMonth + "/"
                            + (monthOfYear + 1) + "/" + year);
                }, mYear, mMonth, mDay);
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
                datePickerDialog.show();
            }
        });

        binding.tripTypeGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                binding.dropDate.setVisibility(View.GONE);
                binding.RTTypeFiled.setVisibility(View.GONE);
                binding.dropDate.setText("");
                if (binding.tripTypeGroup.getCheckedRadioButtonId() == R.id.oneWay) {
                    tripTypeValue = binding.oneWay.getText().toString();
                } else if (binding.tripTypeGroup.getCheckedRadioButtonId() == R.id.roundTrip) {
                    tripTypeValue = binding.roundTrip.getText().toString();
                    binding.dropDate.setVisibility(View.VISIBLE);
                } else if (binding.tripTypeGroup.getCheckedRadioButtonId() == R.id.rentalTrip) {
                    tripTypeValue = binding.rentalTrip.getText().toString();
                    binding.RTTypeFiled.setVisibility(View.VISIBLE);
                    binding.RTTypeFiled.setHint("Rental Type");
                    binding.RTTypeFiled.setError(null);
                } else if (binding.tripTypeGroup.getCheckedRadioButtonId() == R.id.tourTrip) {
                    tripTypeValue = binding.tourTrip.getText().toString();
                    binding.RTTypeFiled.setVisibility(View.VISIBLE);
                    binding.RTTypeFiled.setHint("Tour Type");
                    binding.RTTypeFiled.setError(null);
                }
            }
        });

        binding.invoiceStatusGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                if (binding.invoiceStatusGroup.getCheckedRadioButtonId() == R.id.online) {
                    invoiceStatusValue = binding.online.getText().toString();
                } else if (binding.invoiceStatusGroup.getCheckedRadioButtonId() == R.id.unpaid) {
                    invoiceStatusValue = binding.unpaid.getText().toString();
                } else if (binding.invoiceStatusGroup.getCheckedRadioButtonId() == R.id.offline) {
                    invoiceStatusValue = binding.offline.getText().toString();
                }
            }
        });

        binding.invoiceTaxStatusGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int position) {
                if (binding.invoiceTaxStatusGroup.getCheckedRadioButtonId() == R.id.withoutGst) {
                    invoiceGstStatus = "0";
                    binding.GST.setHint("GST (Optional)");
                }else if (binding.invoiceTaxStatusGroup.getCheckedRadioButtonId() == R.id.withGst) {
                    invoiceGstStatus = "1";
                    binding.GST.setHint("GST");
                }
            }
        });


        binding.createInvoice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (binding.RTTypeFiled.getText().toString().isEmpty()) {
                    if (tripTypeValue.equalsIgnoreCase("Rental Trip")) {
                        binding.RTTypeFiled.setError("Please add Rental Type");
                        return;
                    } else if (tripTypeValue.equalsIgnoreCase("Tour Trip")) {
                        binding.RTTypeFiled.setError("Please add Tour Type");
                        return;
                    }
                }
                if (binding.invoiceNumberFiled.getText().toString().isEmpty()) {
                    binding.invoiceNumberFiled.setError("Please add Invoice Number");
                    return;
                }
                if (binding.pickAddress.getText().toString().isEmpty()) {
                    binding.pickAddress.setError("Please add pick Address");
                    return;
                }
                if (binding.dropAddress.getText().toString().isEmpty()) {
                    binding.dropAddress.setError("Please add drop Address");
                    return;
                }
                if (binding.pickDate.getText().toString().isEmpty()) {
                    binding.pickDate.setError("Please add pick Time");
                    return;
                }
                if (binding.dropDate.getText().toString().isEmpty()) {
                    if (tripTypeValue.equalsIgnoreCase("Round Trip")) {
                        binding.dropDate.setError("Please add dropTime");
                        return;
                    }
                }
                if (binding.spinnerAddCab.getSelectedItem().toString().equalsIgnoreCase("Select Cab Type")) {
                    Toast.makeText(InvoiceActivity.this, "Please select Cab Type", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (binding.price.getText().toString().isEmpty()) {
                    binding.price.setError("Please add price");
                    return;
                }




                /*if (binding.perKm.getText().toString().isEmpty()){
                    binding.perKm.setError("Please add perKm");
                    return;
                }
                if (binding.Distance.getText().toString().isEmpty()){
                    binding.Distance.setError("Please add Distance");
                    return;
                }
                if (binding.TTax.getText().toString().isEmpty()){
                    binding.TTax.setError("Please add TTax");
                    return;
                }
                if (binding.waitingTime.getText().toString().isEmpty()){
                    binding.waitingTime.setError("Please add waitingTime");
                    return;
                }
                if (binding.waitingCharge.getText().toString().isEmpty()){
                    binding.waitingCharge.setError("Please add wadingCharge");
                    return;
                }
                if (binding.extraKmTravelled.getText().toString().isEmpty()){
                    binding.extraKmTravelled.setError("Please add extraKmTravelled");
                    return;
                }
                if (binding.extraChargePerKM.getText().toString().isEmpty()){
                    binding.extraChargePerKM.setError("Please add extraChargePerKM");
                    return;
                }
                if (binding.numberOfNightDays.getText().toString().isEmpty()){
                    binding.numberOfNightDays.setError("Please add numberOfNightDays");
                    return;
                }
                if (binding.driverAllowance.getText().toString().isEmpty()){
                    binding.driverAllowance.setError("Please add driverAllowance");
                    return;
                }*/


                if (binding.customerName.getText().toString().isEmpty()) {
                    binding.customerName.setError("Please add customerName");
                    return;
                }
                if (binding.customerNumber.getText().toString().isEmpty()) {
                    binding.customerNumber.setError("Please add customerName");
                    return;
                }
                if (!(binding.customerNumber.getText().toString().length() == 10)) {
                    binding.customerNumber.setError("Please add correct Number");
                    return;
                }

                driverName = binding.driverNameFiled.getText().toString().trim();
                if (driverName.isEmpty()) {
                    driverName = "------";
                }
                vehicleNumber = binding.vehicleNumber.getText().toString().trim();
                if (vehicleNumber.isEmpty()) {
                    vehicleNumber = "------";
                }
                billingDate = binding.billingDate.getText().toString().trim();
                if (billingDate.isEmpty()) {
                    billingDate = "------";
                }
                customerEmail = binding.customerEmail.getText().toString().trim();
                if (customerEmail.isEmpty()) {
                    customerEmail = "------";
                }
                GST = binding.GST.getText().toString().trim();
                if (GST.isEmpty()) {
                    GST = "------";
                }

                if (invoiceGstStatus.equalsIgnoreCase("1")){
                    if (binding.GST.getText().toString().isEmpty()) {
                        binding.GST.setError("Please add GST Number");
                        Toast.makeText(InvoiceActivity.this, "Please add GST Number", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }

                if (Constant.getString(InvoiceActivity.this, Session.COMPANY_NAME) == null || Constant.getString(InvoiceActivity.this, Session.COMPANY_NAME).isEmpty()){
                    Toast.makeText(InvoiceActivity.this, "You have to add a company name to create an invoice", Toast.LENGTH_SHORT).show();
                    Intent profile = new Intent(InvoiceActivity.this, ProfileActivity.class);
                    profile.putExtra("emptyFiled", "company name");
                    finish();
                    startActivity(profile);
                    return;
                }
                else if (invoiceGstStatus.equalsIgnoreCase("1") && (Constant.getString(InvoiceActivity.this, Session.GST_NUMBER) == null || Constant.getString(InvoiceActivity.this, Session.GST_NUMBER).isEmpty())){
                    Toast.makeText(InvoiceActivity.this, "You have to add your GST Number to create an tax invoice", Toast.LENGTH_SHORT).show();
                    Intent profile = new Intent(InvoiceActivity.this, ProfileActivity.class);
                    profile.putExtra("emptyFiled", "gst");
                    finish();
                    startActivity(profile);
                    return;
                }


//                Pref.setPref("ca-app-pub-6537688887642449/8736743360", Pref.admob_open, InvoiceActivity.this);

//                Pref.setPref("ca-app-pub-1368442877934651/8826181198", Pref.admob_open, InvoiceActivity.this);
                Log.d("addSettingDataInvoice", "google_open_id " + Pref.getPref(Pref.admob_open, InvoiceActivity.this));
                ShowAds();
            }
        });

        ArrayAdapter hrsMinAdapter = ArrayAdapter.createFromResource(this,
                R.array.HrsMin, R.layout.spinner_item_old);
        hrsMinAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        binding.spinnerHrsMin.setAdapter(hrsMinAdapter);
//        binding.spinnerHrsMin.setSelection(1);


        binding.pickAddress.setFocusable(false);
        binding.pickAddress.setOnClickListener(v ->

        {
            binding.pickAddress.setError(null);
            sType = "source";
            List<Place.Field> fields = Arrays.asList(Place.Field.ADDRESS, Place.Field.LAT_LNG);
            Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fields).build(InvoiceActivity.this);
            startActivityForResult(intent, 100);
        });

        binding.dropAddress.setFocusable(false);
        binding.dropAddress.setOnClickListener(v ->

        {
            binding.pickAddress.setError(null);
            sType = "destination";
            List<Place.Field> fields = Arrays.asList(Place.Field.ADDRESS, Place.Field.LAT_LNG);
            Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fields).build(InvoiceActivity.this);
            startActivityForResult(intent, 100);
        });

        binding.customerAddress.setFocusable(false);
        binding.customerAddress.setOnClickListener(v ->

        {
            binding.customerAddress.setError(null);
            sType = "customer";
            List<Place.Field> fields = Arrays.asList(Place.Field.ADDRESS, Place.Field.LAT_LNG);
            Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fields).build(InvoiceActivity.this);
            startActivityForResult(intent, 100);
        });


    }

    private void setInvoiceData(InvoiceHistoryModel itemData) {

        Log.d(TAG, String.valueOf(itemData));

        tripTypeValue = itemData.getTrip_type();

        driverName = checkNullValue(itemData.getDriver_name());
        vehicleNumber = checkNullValue(itemData.getVehicle_number());
        billingDate = checkNullValue(itemData.getBilling_date());
        customerEmail = checkNullValue(itemData.getCustomer_email());
        GST = checkNullValue(itemData.getGst());

        binding.invoiceNumberFiled.setText(checkNullValue(itemData.getInvoice_no()));
        binding.pickAddress.setText(checkNullValue(itemData.getPickup_address()));
        binding.dropAddress.setText(checkNullValue(itemData.getDrop_address()));
        binding.pickDate.setText(checkNullValue(itemData.getPickup_date()));
        binding.dropDate.setText(checkNullValue(itemData.getDrop_date()));
        binding.driverNameFiled.setText(checkNullValue(itemData.getDriver_name()));
        binding.vehicleNumber.setText(checkNullValue(itemData.getVehicle_number()));
        binding.price.setText(checkNullValue(itemData.getPrice()));
        binding.perKm.setText(checkNullValue(itemData.getPer_km()));
        binding.Distance.setText(checkNullValue(itemData.getDistance()));
        binding.STax.setText(checkNullValue(itemData.getState_tax()));
        binding.parkingCharges.setText(checkNullValue(itemData.getParking_charge()));
        binding.waitingTime.setText(checkNullValue(itemData.getWaiting_time()));
        binding.extraKmTravelled.setText(checkNullValue(itemData.getExtra_km_travelled()));
        binding.extraChargePerKM.setText(checkNullValue(itemData.getExtra_charge_per_km()));
        binding.numberOfNightDays.setText(checkNullValue(itemData.getNo_of_night_days()));
        binding.driverAllowance.setText(checkNullValue(itemData.getDriver_allowance()));

        invoiceStatusValue = itemData.getInvoice_status_value();

        binding.customerName.setText(checkNullValue(itemData.getCustomer_name()));
        binding.customerNumber.setText(checkNullValue(itemData.getCustomer_number()));
        binding.billingDate.setText(checkNullValue(itemData.getBilling_date()));
        binding.customerEmail.setText(checkNullValue(itemData.getCustomer_email()));
        binding.customerAddress.setText(checkNullValue(itemData.getCustomer_email()));
        binding.GST.setText(checkNullValue(itemData.getGst()));
        binding.orderNO.setText(checkNullValue(itemData.getOrder_no()));

        if (itemData.getInvoice_type().equalsIgnoreCase("1")){
            binding.invoiceTaxStatusGroup.check(R.id.withGst);
        }

    }

    public String checkNullValue(String string) {
        if (string == null || string.isEmpty()) {
            string = "";
        }
        return string;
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
                    binding.pickAddress.setText(place.getAddress());
                    String sSource = String.valueOf(place.getLatLng());
                    sSource = sSource.replaceAll("lat/lng: ", "");
                    sSource = sSource.replace("(", "");
                    sSource = sSource.replace(")", "");
                    String[] split = sSource.split(",");
                } else if (sType.equals("destination")) {
                    flag++;
                    binding.dropAddress.setText(place.getAddress());
                    String sDestination = String.valueOf(place.getLatLng());
                    sDestination = sDestination.replaceAll("lat/lng: ", "");
                    sDestination = sDestination.replace("(", "");
                    sDestination = sDestination.replace(")", "");
                    String[] split = sDestination.split(",");
                } else if (sType.equals("customer")) {
                    flag++;
                    binding.customerAddress.setText(place.getAddress());
                    String sDestination = String.valueOf(place.getLatLng());
                    sDestination = sDestination.replaceAll("lat/lng: ", "");
                    sDestination = sDestination.replace("(", "");
                    sDestination = sDestination.replace(")", "");
                    String[] split = sDestination.split(",");
                }

                /*// Check distance
                if (flag >= 2) {
                    distance = Double.parseDouble(getDistance(lat1, long1, lat2, long2)) / 1000;
                }*/
            } catch (Exception e) {
                e.printStackTrace();
                Log.d("PostNewRideError", e.getMessage());
                Toast.makeText(InvoiceActivity.this, "Error handling place data: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }

        } else if (requestCode == AutocompleteActivity.RESULT_ERROR) {
            Status status = Autocomplete.getStatusFromIntent(data);
            Toast.makeText(InvoiceActivity.this, status.getStatusMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    /* @SuppressLint("ResourceType")
    private File generateInvoicePDF() {

        // Define the PDF file name and path
        File pdfFile = new File(Environment.getExternalStorageDirectory() + "/Documents/", "invoice_" + new Date().getTime() + ".pdf");
        try {
            // Create a new PdfDocument
            PdfDocument pdfDocument = new PdfDocument();
            Paint paint = new Paint();
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(300, 600, 1).create();
            PdfDocument.Page page = pdfDocument.startPage(pageInfo);
            Canvas canvas = page.getCanvas();
            int textGape = 80;
            // Add invoice details to the PDF
            paint.setTextSize(18);
            canvas.drawText("Invoice", textGape, 50, paint);
            paint.setTextSize(14);
            canvas.drawText("Trip Type: " + tripTypeValue, 20, 100, paint);
            canvas.drawText("Invoice Number: " + binding.invoiceNumberFiled.getText().toString(), 20, textGape+=40, paint);
            canvas.drawText("Pick Up Location: " + binding.pickAddress.getText().toString(), 20, textGape+=40, paint);
            canvas.drawText("Drop Location: " + binding.dropAddress.getText().toString(), 20, textGape+=40, paint);
            canvas.drawText("Pick Up Time: " + binding.pickTime.getText().toString(), 20, textGape+=40, paint);
            canvas.drawText("Drop Time: " + binding.dropTime.getText().toString(), 20, textGape+=40, paint);
//            canvas.drawText("Price: " + price, 20, 180, paint);

            // Finish the page
            pdfDocument.finishPage(page);

            // Write the document content to the file
            FileOutputStream fos = new FileOutputStream(pdfFile);
            pdfDocument.writeTo(fos);
            pdfDocument.close();
            fos.close();

            return pdfFile; // Return the generated file
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }*/

    private void showSaveOrShareDialog(final File invoiceFile) {
        hideProgressDialog();
//        boolean pdfStatus = saveInvoiceToMobile(invoiceFile);
        // Create an AlertDialog to show the options

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Invoice Generated")
                .setMessage("Would you like to save the invoice or share it via email?")
                .setPositiveButton("view", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Handle saving the file (file is already saved in generateInvoicePDF)
//                        Toast.makeText(InvoiceActivity.this, "Invoice saved to: " + invoiceFile.getAbsolutePath(), Toast.LENGTH_LONG).show();
                        if (invoiceFile != null) {
                            openInvoice(invoiceFile);
                        } else {
                            Toast.makeText(InvoiceActivity.this, "We are facing some issue while creating your invoice", Toast.LENGTH_SHORT).show();
                        }

                    }
                }).setNeutralButton("Share", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        shareInvoice(invoiceFile);
                    }
                }).setNegativeButton("Close", (dialog, which) -> dialog.dismiss())
                /* .setNegativeButton("Share via Email", new DialogInterface.OnClickListener() {
                     @Override
                     public void onClick(DialogInterface dialog, int which) {
                         // Share the invoice via email
                         shareInvoiceViaEmail(invoiceFile);
                     }
                 })*/
                .setCancelable(false) // Allow the dialog to be cancelled
                .show();
    }

    private void getGoogleApiKey() {
        Volley.newRequestQueue(this).add(new StringRequest(Request.Method.POST,
                BaseUrl.GOOGLE_API_KEY, response -> {
            try {
                JSONObject jsonObject = new JSONObject(response);
                GoogleAPIKEY = jsonObject.optString("msg");
                //intialize places
                Places.initialize(getApplicationContext(), GoogleAPIKEY);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("POST_BOOKING_PASS_TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(InvoiceActivity.this, getResources().getString(R.string.connection_time_out), 1);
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

    private void getCabTypeSpinnerItems(String selectedCab) {
        cab_type_list.clear();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("cab_type", "anything");
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.CAB_LIST, params, response -> {
            Log.d("TAG", response.toString());

            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    int selectedCabType = 0;
                    JSONArray jsonArray = response.getJSONArray("0");
                    CabTypeModel cabTypeModel = new CabTypeModel();
                    cabTypeModel.setId("0");
                    cabTypeModel.setType("Select Cab Type");
                    cab_type_list.add(0, cabTypeModel);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        CabTypeModel cabTypeModel1 = new CabTypeModel();
                        cabTypeModel1.setId(jsonObject.getString("id"));
                        cabTypeModel1.setType(jsonObject.getString("type"));
                        if (jsonObject.getString("type").equalsIgnoreCase(selectedCab)) {
                            Log.d(TAG, "second: "+ selectedCab + " "+jsonObject.getString("type"));
                            selectedCabType = i+1;
                        }
                        Log.e("TAG", "onResponse: " + jsonObject.getString("id"));
                        Log.e("TAG", "onResponse: " + jsonObject.getString("type"));
                        cab_type_list.add(cabTypeModel1);
                    }
                    ArrayAdapter<CabTypeModel> adapter = new ArrayAdapter<>(InvoiceActivity.this, R.layout.spinner_item_old, cab_type_list);
                    adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                    binding.spinnerAddCab.setAdapter(adapter);
                    binding.spinnerAddCab.setSelection(selectedCabType);
//                    if (bookingModel != null) setEditData();
                } else {
                    Constant.showToast(InvoiceActivity.this, "Something Went Wrong...", 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(InvoiceActivity.this, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void setTripTypeButton(RadioButton radioButton) {
        radioButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    setTripTypeButtonBackground(radioButton);
                }
            }
        });
    }

    public void setTripTypeButtonBackground(RadioButton radioButton) {
        binding.oneWay.setBackgroundResource(R.drawable.trip_type_unselected);
        binding.roundTrip.setBackgroundResource(R.drawable.trip_type_unselected);
        binding.rentalTrip.setBackgroundResource(R.drawable.trip_type_unselected);
        binding.tourTrip.setBackgroundResource(R.drawable.trip_type_unselected);
        radioButton.setBackgroundResource(R.drawable.trip_type_selected);
    }

    private void ShowAds() {
        if (!Constant.getString(InvoiceActivity.this, Session.INVOICE_ADS_STATUS).equalsIgnoreCase("1")) {
            saveInvoiceToDataBase();
        }else {
            ProgressDialog progressDialog = new ProgressDialog(this);
            progressDialog.setMessage("Loading Ad...");
            progressDialog.setCancelable(false);
            try {
                if (AdsHelper.getIsAds(InvoiceActivity.this) && AdsHelper.getOpenId(InvoiceActivity.this).length() > 5) {
                    progressDialog.show();
                    new Handler(Looper.getMainLooper()).postDelayed(() -> runOnUiThread(() -> {
                        Application application = getApplication();
                        ((OpenAds) application).showAdIfAvailable(InvoiceActivity.this, () -> {
                            progressDialog.dismiss();

//                        generateInvoicePDF();
                            saveInvoiceToDataBase();

                        /*File invoiceFile = generateInvoicePDF();
                        if (invoiceFile != null) {
                            // Show the dialog with options to save or share the generated invoice
                            showSaveOrShareDialog(invoiceFile);
                        } else {
                            Toast.makeText(InvoiceActivity.this, "Failed to generate invoice.", Toast.LENGTH_SHORT).show();
                        }*/
                        });
                    }), 3500);
                } else {
                    saveInvoiceToDataBase();
                /*File invoiceFile = generateInvoicePDF();
                if (invoiceFile != null) {
                    // Show the dialog with options to save or share the generated invoice
                    showSaveOrShareDialog(invoiceFile);
                } else {
                    Toast.makeText(InvoiceActivity.this, "Failed to generate invoice.", Toast.LENGTH_SHORT).show();
                }*/
                }
            } catch (Exception e) {
                saveInvoiceToDataBase();
            /*File invoiceFile = generateInvoicePDF();
            if (invoiceFile != null) {
                // Show the dialog with options to save or share the generated invoice
                showSaveOrShareDialog(invoiceFile);
            } else {
                Toast.makeText(InvoiceActivity.this, "Failed to generate invoice.", Toast.LENGTH_SHORT).show();
            }*/
            }
        }
    }

    private void openInvoice(File invoiceFile) {
        Intent intent = new Intent(Intent.ACTION_VIEW);

        // Get the URI using FileProvider
//        Uri fileUri = FileProvider.getUriForFile(this, getApplicationContext().getPackageName() + ".provider", invoiceFile);
        Uri fileUri = Uri.fromFile(invoiceFile);
        intent.setDataAndType(fileUri, "application/pdf");
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        // Check if there's an app that can handle PDF files
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(Intent.createChooser(intent, "Open Invoice"));
        } else {
            Toast.makeText(InvoiceActivity.this, "No PDF viewer installed.", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareInvoice(File invoiceFile) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("application/pdf");

        // Grant temporary read permission for the file URI
        Uri fileUri = FileProvider.getUriForFile(this, getApplicationContext().getPackageName() + ".provider", invoiceFile);
        shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        // Set a subject for email sharing
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Invoice PDF");
        shareIntent.putExtra(Intent.EXTRA_TEXT, "Please find the attached invoice.");

        // Create a chooser to let the user select their preferred app for sharing
        startActivity(Intent.createChooser(shareIntent, "Share Invoice"));
    }

    public void saveInvoiceToDataBase() {
        showProgressDialog();
        LocalDateTime currentDateTime = LocalDateTime.now();

        // Define a formatter for the date and time
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yy HH-mm-ss");

        // Format the current date and time
        created_at = currentDateTime.format(formatter);

        String tag_json_obj = "json_InvoiceData_req";
        Map<String, String> params = new HashMap<String, String>();
        if (isUpdate) {
            params.put("update_invoice", "anything");
            params.put("id", editInvoiceData.getId());
        } else {
            params.put("add_invoice", "anything");
        }
        params.put("created_at", created_at);
        params.put("vendor_id", session.getUserDetails().get(Session.VENDOR_ID));

        params.put("trip_type", tripTypeValue);
        params.put("invoice_no", binding.invoiceNumberFiled.getText().toString().trim());
        params.put("pickup_address", binding.pickAddress.getText().toString().trim());
        params.put("drop_address", binding.dropAddress.getText().toString().trim());
        params.put("pickup_date", binding.pickDate.getText().toString().trim());
        params.put("drop_date", binding.dropDate.getText().toString().trim());

        params.put("driver_name", binding.driverNameFiled.getText().toString().trim());
        params.put("vehicle_number", binding.vehicleNumber.getText().toString().trim());
        params.put("cab_type", binding.spinnerAddCab.getSelectedItem().toString());

        params.put("price", binding.price.getText().toString().trim());
        params.put("per_km", binding.perKm.getText().toString().trim());
        params.put("distance", binding.Distance.getText().toString().trim());
        params.put("toll_tax", binding.TTax.getText().toString().trim());
        params.put("state_tax", binding.STax.getText().toString().trim());
        params.put("parking_charge", binding.parkingCharges.getText().toString().trim());
        String waitingCharge = binding.waitingTime.getText().toString().trim() + "/" + binding.spinnerHrsMin.getSelectedItem().toString();
        if (binding.waitingTime.getText().toString().isEmpty()){
            waitingCharge = "";
        }
        params.put("waiting_time", waitingCharge);
        params.put("waiting_charge", binding.waitingCharge.getText().toString());
        params.put("extra_km_travelled", binding.extraKmTravelled.getText().toString().trim());
        params.put("extra_charge_per_km", binding.extraChargePerKM.getText().toString().trim());
        params.put("no_of_night_days", binding.numberOfNightDays.getText().toString().trim());
        params.put("driver_allowance", binding.driverAllowance.getText().toString().trim());
        params.put("invoice_status_value", invoiceStatusValue);

        params.put("customer_name", binding.customerName.getText().toString().trim());
        params.put("customer_number", binding.customerNumber.getText().toString().trim());
        params.put("billing_date", binding.billingDate.getText().toString().trim());
        params.put("customer_email", binding.customerEmail.getText().toString().trim());
        params.put("customer_address", binding.customerAddress.getText().toString().trim());
        params.put("gst", binding.GST.getText().toString().trim());
        params.put("order_no", binding.orderNO.getText().toString().trim());
        params.put("invoice_type", invoiceGstStatus);
        params.put("company_name", Constant.getString(InvoiceActivity.this, Session.COMPANY_NAME));

        Log.e(TAG, "fetchSupportData: " + params);



        // to send the bdf file
       /* CustomVolleyMultipartRequest jsonObjReq = new CustomVolleyMultipartRequest(Request.Method.POST,
                BaseUrl.InvoiceData, params, file, response -> {
            Log.d("json_InvoiceData_req", response.toString());

            try {
                boolean status = response.getBoolean("status");
                String data = response.optString("message");
                if (status) {
                    Log.d("json_InvoiceData_req", data);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }*/

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.InvoiceData, params, response -> {
            Log.d(TAG, response.toString());

            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    Log.d(TAG, response.optString("invoice"));
                    checkMemberShipStatus(BaseUrl.BASE_URL + response.optString("invoice"), response.optString("file_name"));
                }else {hideProgressDialog();}
            } catch (JSONException e) {
                hideProgressDialog();
                e.printStackTrace();
            }
        }
        , error -> {
            hideProgressDialog();
            error.printStackTrace();
            VolleyLog.d(TAG, "Error: " + error.getMessage());
            VolleyLog.d(TAG, "Error: " + error.getLocalizedMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(InvoiceActivity.this, getResources().getString(R.string.connection_time_out), 1);
            }
            if (error instanceof ServerError) {
                VolleyLog.d("TAG", "Error: server Error");
            }
            if (error instanceof ParseError) {
                VolleyLog.d("TAG", "Error: ParseError Error");
            }
//            throw new RuntimeException(error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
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

    private void checkMemberShipStatus(String pdfUrl, String invoiceFileName) {
        // 0 for chat, 1 for call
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
                                if (jsonObject.getString("name").equalsIgnoreCase("Invoice") && jsonObject.getString("status").equalsIgnoreCase("1")) {
                                    ismMemberShipAvailable = true;
                                    break;
                                }
                            }
                        }

                        if (ismMemberShipAvailable) {
                            checkActiveMemberShipStatus(pdfUrl, invoiceFileName);
                        } else {
                            openOrDownloadInvoice(pdfUrl, invoiceFileName);
                        }
                    } catch (JSONException e) {
                        Toast.makeText(InvoiceActivity.this, "Service is not available", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "checkMemberShipStatus error" + e);
                        hideProgressDialog();
                        e.printStackTrace();
                    }
                }, error -> {
            Toast.makeText(InvoiceActivity.this, "Service is not available", Toast.LENGTH_SHORT).show();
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

    private void checkActiveMemberShipStatus(String pdfUrl, String invoiceFileName) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_active", "fetch");
        params.put("vendor_id", Constant.getString(InvoiceActivity.this, Session.VENDOR_ID));
        Log.e(TAG, "acceptBtn membership check: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.MEMBERSHIP, params, response -> {
            Log.d(TAG, response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    Log.d(TAG, response.optString("invoice"));
                    openOrDownloadInvoice(pdfUrl, invoiceFileName);
                } else {
                    hideProgressDialog();
                    showSecurityDialog();
                }
            } catch (JSONException e) {
                hideProgressDialog();
                Toast.makeText(InvoiceActivity.this, "Server not responding", Toast.LENGTH_SHORT).show();
                hideProgressDialog();
                e.printStackTrace();
            }
        }, error -> {
            hideProgressDialog();
            error.printStackTrace();
            Log.d(TAG, "Volley Error: " + error.getMessage());
            Toast.makeText(InvoiceActivity.this, "Server not responding", Toast.LENGTH_SHORT).show();
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(InvoiceActivity.this, getResources().getString(R.string.connection_time_out), 1);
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
        final Dialog dialog = new Dialog(InvoiceActivity.this);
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
        descView.setText("Invoice Created, Add membership to view or edit it.");

        membership_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Constant.goToNextActivity(InvoiceActivity.this, Membership.class);
                dialog.dismiss();
            }
        });

        ImageView closeBtn = dialog.findViewById(R.id.closeBtn);
        closeBtn.setOnClickListener(view1 -> dialog.dismiss());

        dialog.show();
    }


    private void openOrDownloadInvoice(String pdfUrl, String invoiceFileName) {
        // Define the documents directory
        File documentsFolder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "Invoices");
        if (!documentsFolder.exists()) {
            documentsFolder.mkdirs(); // Create the directory if it doesn't exist
        }

        // Create a reference to the PDF file
        File invoiceFile = new File(documentsFolder, invoiceFileName);

        downloadPDFToFile(pdfUrl, invoiceFile, true);
    }

    private void downloadPDFToFile(String pdfUrl, File destinationFile, boolean openFile) {
        new Thread(() -> {
            try {
                // Step 1: Download PDF as an InputStream
                URL url = new URL(pdfUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.connect();

                if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    Log.e("Download Error", "Server returned HTTP " + connection.getResponseCode());
                    return;
                }

                InputStream inputStream = connection.getInputStream();
                FileOutputStream outputStream = new FileOutputStream(destinationFile);

                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                outputStream.close();
                inputStream.close();
                connection.disconnect();

                if (openFile) {
                    // Use Handler to open the PDF on the main thread
                    new Handler(Looper.getMainLooper()).post(() -> showSaveOrShareDialog(destinationFile));
                }
              /* else {
                    // Use Handler to open the PDF on the main thread
                    new Handler(Looper.getMainLooper()).post(() -> editPdf(destinationFile));
                }*/

            } catch (Exception e) {
                hideProgressDialog();
                e.printStackTrace();
                Log.e("Download Error", "Error downloading PDF: " + e.getMessage());
            }
        }).start();
    }

    public void back(){

        if (editInvoiceData != null){
            Intent back = new Intent(InvoiceActivity.this, InvoiceHistory.class);
            finish();
            startActivity(back);
        }
        else {
            finish();
        }

    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        back();
    }
}