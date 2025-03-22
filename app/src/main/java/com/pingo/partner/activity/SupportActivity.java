package com.pingo.partner.activity;
import static com.pingo.partner.helper.Constant.showToast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class SupportActivity extends AppCompatActivity  {
    private Toolbar toolbar;
    private LinearLayout whatsapp_us;
    private LinearLayout callus, cardEmail;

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
    TextView fetchemail;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_support);
        toolbar = findViewById(R.id.toolbar);
        whatsapp_us = findViewById(R.id.chat);
        callus = findViewById(R.id.callus);
        cardEmail = findViewById(R.id.cardEmail);
        fetchemail= findViewById(R.id.fetchemail);
        setUpViews();
        getSupportDetails();
    }

    private void getSupportDetails() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("anything", "anything");
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.SUPPORT_DETAILS, params, response -> {
            Log.d("TAG", "response" + response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    JSONObject json = new JSONObject(String.valueOf(response));

// get LL json object
                    JSONObject json_LL = json.getJSONObject("0");

// get value from LL Json Object
                    String phone_number=json_LL.getString("phone_number");
                    String whatsapp_number = json_LL.getString("whatsapp_number");
                    String str_email = json_LL.getString("email");

                    fetchemail.setText(str_email);

                    if (!TextUtils.isEmpty(str_email)) {
                        cardEmail.setOnClickListener(view -> openEmail(str_email));
                    } else {
                        showToast(this, "Something went wrong...", 1);
                    }
                    if (!TextUtils.isEmpty(phone_number) && phone_number.length() > 7) {
                        callus.setOnClickListener(v -> {
                            try {
                                if (isPermissionGranted()) {
                                    call_action(phone_number);
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        });
                    } else
                        showToast(this, "Something went wrong...", 1);

                    if (!TextUtils.isEmpty(whatsapp_number) && whatsapp_number.length() > 7) {
                        whatsapp_us.setOnClickListener(view -> openWhatsApp(whatsapp_number));
                    } else
                        showToast(this, "Something went wrong...", 1);
                } else {
                    showToast(this, "Something went wrong... ", 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                showToast(this, this.getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new
                DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void setUpViews() {
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Support");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean isPermissionGranted() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (checkSelfPermission(android.Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                Log.v("TAG", "Permission is granted");
                return true;
            } else {
                Log.v("TAG", "Permission is revoked");
                ActivityCompat.requestPermissions(SupportActivity.this, new String[]{Manifest.permission.CALL_PHONE}, 1);
                return false;
            }
        } else { //permission is automatically granted on sdk<23 upon installation
            Log.v("TAG", "Permission is granted");
            return true;
        }
    }

    public void call_action(String phone_number) {
        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setData(Uri.parse("tel:" + phone_number));
        startActivity(callIntent);
    }

    public void openWhatsApp(String whatsapp_number) {
        try {
            String text = "Hii";// Replace with your message.
            String toNumber = "91" + whatsapp_number;
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("http://api.whatsapp.com/send?phone=" + toNumber + "&text=" + text));
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openEmail(String emailId) {
        Intent email = new Intent(Intent.ACTION_SENDTO);
        email.setData(Uri.parse("mailto:" + emailId));
        startActivity(email);
    }
}
/*

public class Support_Activity extends AppCompatActivity {
    private static final String TAG =Support_Activity.class.getSimpleName();
    private Toolbar toolbar;
    TextView Whatsapp,phoneNumber;
    String whatsappnum,callnum ;
    SharedPreferences.Editor editor;
    SharedPreferences.Editor calleditor;

    int MY_PERMISSIONS_REQUEST_CALL_PHONE=1;
    FloatingActionButton floatingActionButton,callButton;
    Activity activity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_support);
        activity=this;
        toolbar = findViewById(R.id.toolbar);
        floatingActionButton=findViewById(R.id.fab);
        callButton=findViewById(R.id.call);
        callButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                    Intent intent = new Intent(Intent.ACTION_CALL);
                    intent.setData(Uri.parse("tel:+919953391004" ));
                    if (ContextCompat.checkSelfPermission(getApplicationContext(),
                            Manifest.permission.CALL_PHONE)
                            != PackageManager.PERMISSION_GRANTED) {

                        ActivityCompat.requestPermissions(activity,
                                new String[]{Manifest.permission.CALL_PHONE},
                                MY_PERMISSIONS_REQUEST_CALL_PHONE);

                        try {
                            startActivity(intent);
                        } catch(SecurityException e) {
                            e.printStackTrace();
                        }
                        // MY_PERMISSIONS_REQUEST_CALL_PHONE is an
                        // app-defined int constant. The callback method gets the
                        // result of the request.
                    } else {
                        //You already have permission

                        try {
                            startActivity(intent);
                        } catch(SecurityException e) {
                            e.printStackTrace();
                        }                }

            }
        });
       // make_number();

        floatingActionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    String smsNumber = "919953391004";
                    Intent sendIntent = new Intent("android.intent.action.MAIN");
                    sendIntent.setComponent(new ComponentName("com.whatsapp", "com.whatsapp.Conversation"));
                    sendIntent.putExtra("jid", PhoneNumberUtils.stripSeparators(smsNumber) + "@s.whatsapp.net");//phone number without "+" prefix
                    startActivity(sendIntent);
                }
                catch (Exception e){
                    e.printStackTrace();

//                    Intent intent = new Intent(Intent.ACTION_CALL);
//                  context.startActivity(intent);
                }
            }
        });
       // Whatsapp=findViewById(R.id.whatsapp_txt);
      //  phoneNumber=findViewById(R.id.Contact_number_txt);

//        Whatsapp.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                try{
//                   String smsNumber=whatsappnum;
//                    Intent sendIntent=new Intent("android.intent.action.MAIN");
//                    sendIntent.setComponent(new ComponentName("com.whatsapp","com.whatsapp.Conversation"));
//                    sendIntent.putExtra("jid", PhoneNumberUtils.stripSeparators(smsNumber)+"@s.whatsapp.net");
//                    startActivity(sendIntent);
//
//                }
//                catch (Exception e){
//                    e.printStackTrace();
//
//                }
//            }
//        });

        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Contact Us");
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onBackPressed();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
//    private void make_number() {
//        String tag_json_obj = "json_category_req";
//        Map<String, String> params = new HashMap<String, String>();
//        params.put("parent", "");
//
//        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.GET,
//                BASE_URL.GET_Call, null, new Response.Listener<JSONObject>() {
//
//            @Override
//            public void onResponse(JSONObject response) {
//                Log.d(TAG, response.toString());
//
//                try {
//                    if (response != null && response.length() > 0) {
//
//                        JSONArray jsonArray = response.getJSONArray("numbers");
//
//
//                        JSONObject jsonObject = jsonArray.getJSONObject(0);
//
//
//                        whatsappnum = jsonObject.getString("whatsapp");
//
//                        callnum = jsonObject.getString("calling");
//
//                        calleditor.putString("whatsapp", whatsappnum);
//                        calleditor.putString("call", callnum);
//                        calleditor.commit();
//                    }
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }
//            }
//        }, new Response.ErrorListener() {
//
//            @Override
//            public void onErrorResponse(VolleyError error) {
//                VolleyLog.d(TAG, "Error: " + error.getMessage());
//                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
//                    Toast.makeText(Support_Activity.this, getResources().getString(R.string.connection_time_out), Toast.LENGTH_SHORT).show();
//                }
//            }
//        });
//
//        // Adding request to request queue
//        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
//                1000 * 30,
//                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
//                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
//        AppController.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
//
//    }
}*/
