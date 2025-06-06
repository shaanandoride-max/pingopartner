package com.pingo.partner.activity;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class ReferAndEarn extends BaseActivity {

    TextView txtrefercoin;
    TextView txtcode;
    TextView txtcopy;
    LinearLayout txtinvite,shareBtn, fb, ig, wa;
    Toolbar toolbar;
    String preText = "";
    String referal = "";
    String no_referal = "";

    @Override
    protected void onResume() {
        super.onResume();
        try {
            UserStatusChecker.getInstance(this).startChecking(this, Constant.getString(this, Session.CONTACT), "");
        } catch (Exception e) {
//            throw new RuntimeException(e);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        UserStatusChecker.getInstance(this).stopChecking();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_refer_and_earn);
        toolbar = findViewById(R.id.toolbar_refer);
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Refer And Earn");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }
        new getRefer().execute();
        txtrefercoin = findViewById(R.id.txtrefercoin);
        preText = "₹200";
        txtrefercoin.setText("Refer a friend and earn upto " + preText + " when your friend completes a booking successfully.");
        txtcode = findViewById(R.id.txtcode);
        txtcopy = findViewById(R.id.txtcopy);
        txtinvite = findViewById(R.id.txtinvite);
        shareBtn = findViewById(R.id.shareBtn);
        fb = findViewById(R.id.fb);
        wa = findViewById(R.id.wa);
        ig = findViewById(R.id.ig);

        txtcopy.setOnClickListener(v -> {

            ClipboardManager clipboard = (ClipboardManager) ReferAndEarn.this.getSystemService(CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("label", txtcode.getText());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(ReferAndEarn.this, R.string.refer_code_copied, Toast.LENGTH_SHORT).show();
        });

        ig.setOnClickListener(v -> {
            shareToInstagram();
        });
        wa.setOnClickListener(v -> {
            String urlToShare = "\"Hi friends, I am using .\" + \" http://play.google.com/store/apps/details?id=\" + ReferAndEarn.this.getPackageName() + \" APP My Refer Code  = \" + user_own_refer_code";
            sendMessage(urlToShare);
        });

        fb.setOnClickListener(v -> {
            String urlToShare = "\"Hi friends, I am using .\" + \" http://play.google.com/store/apps/details?id=\" + ReferAndEarn.this.getPackageName() + \" APP My Refer Code  = \" + user_own_refer_code";
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, urlToShare);
            boolean facebookAppFound = false;
            List<ResolveInfo> matches = getPackageManager().queryIntentActivities(intent, 0);
            for (ResolveInfo info : matches) {
                if (info.activityInfo.packageName.toLowerCase().startsWith("com.facebook.katana")) {
                    intent.setPackage(info.activityInfo.packageName);
                    facebookAppFound = true;
                    break;
                }
            }
            if (!facebookAppFound) {
                String sharerUrl = "https://www.facebook.com/sharer/sharer.php?u=" + urlToShare;
                intent = new Intent(Intent.ACTION_VIEW, Uri.parse(sharerUrl));
            }
            startActivity(intent);
        });

        txtinvite.setOnClickListener(v -> {
            String user_own_refer_code = txtcode.getText().toString();
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, "Hi friends, I am using ." + " http://play.google.com/store/apps/details?id=" + ReferAndEarn.this.getPackageName() + " APP My Refer Code  = " + user_own_refer_code);
            sendIntent.setType("text/plain");
            startActivity(sendIntent);
        });

        shareBtn.setOnClickListener(v -> {
            String user_own_refer_code = txtcode.getText().toString();
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, "Hi friends, I am using ." + " http://play.google.com/store/apps/details?id=" + ReferAndEarn.this.getPackageName() + " APP My Refer Code  = " + user_own_refer_code);
            sendIntent.setType("text/plain");
            startActivity(sendIntent);
        });
        showCustomUI();
    }

    private void sendMessage(String message) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.setPackage("com.whatsapp");
        intent.putExtra(Intent.EXTRA_TEXT, message);
        if (intent.resolveActivity(getPackageManager()) == null) {
            Toast.makeText(this, "Please install whatsapp first.", Toast.LENGTH_SHORT).show();
            return;
        }
        startActivity(intent);
    }


    private void shareToInstagram() {
        String path = txtcode.getText().toString();
        Intent intent = getPackageManager().getLaunchIntentForPackage("com.instagram.android");
        if (intent != null) {
            Intent shareIntent = new Intent();
            shareIntent.setAction(Intent.ACTION_SEND);
            shareIntent.setPackage("com.instagram.android");
            shareIntent.putExtra(Intent.EXTRA_TEXT, path);
            shareIntent.setType("text/plain");
            startActivity(shareIntent);
        } else {
            intent = new Intent(Intent.ACTION_VIEW);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.setData(Uri.parse("market://details?id=" + "com.instagram.android"));
            startActivity(intent);
        }
    }

    private void showCustomUI() {
        View decorView = getWindow().getDecorView();
        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    public class getRefer extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            String url = BaseUrl.GET_REFER;
            StringRequest jsonObjReq = new StringRequest(Request.Method.POST,
                    url,
                    response -> {
                        Log.e("TAG", "doInBackground: Referal Response :" + response);
                        try {
                            JSONObject json = new JSONObject(response);
                            JSONObject msg = json.getJSONObject("msg");
                            String etat = msg.getString("etat");
                            if (etat.equals("1")) {
                                referal = msg.getString("referal");
                                no_referal = msg.getString("no_referal");
                                txtcode.setText(referal);

                            } else {
                                txtcode.setText("There Was An Error");
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }, error -> {
            }) {

                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<String, String>();
                    params.put("vendor_id", Constant.getString(ReferAndEarn.this, Session.VENDOR_ID));
                    Log.e("TAG", "doInBackground: Referal params :" + params);
                    return params;
                }
            };
            Volley.newRequestQueue(ReferAndEarn.this).add(jsonObjReq);
            jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                    10000,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

            return null;
        }

        @Override
        protected void onPostExecute(String result) {
            //to add spacing between cards
            if (this != null) {

            }

        }

        @Override
        protected void onPreExecute() {

        }
    }

}