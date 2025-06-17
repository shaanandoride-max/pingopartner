package com.pingo.partner.adapters;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Parcelable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.viewpager.widget.PagerAdapter;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.pingo.partner.R;
import com.pingo.partner.activity.CityActivity;
import com.pingo.partner.activity.DonationPage;
import com.pingo.partner.activity.GSTApplyPage;
import com.pingo.partner.activity.InsuranceFormPage;
import com.pingo.partner.activity.InvoiceActivity;
import com.pingo.partner.activity.LoanFormPage;
import com.pingo.partner.activity.Membership;
import com.pingo.partner.activity.WebViewActivity;
import com.pingo.partner.activity.postbookings.PostNewRide;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.Slider;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SliderAdapter extends PagerAdapter {

    ArrayList<Slider> dataList;
    Activity activity;
    int layout;
    String from;

    public SliderAdapter(ArrayList<Slider> dataList, Activity activity, int layout, String from) {
        this.dataList = dataList;
        this.activity = activity;
        this.layout = layout;
        this.from = from;
    }

    @Override
    public Object instantiateItem(ViewGroup view, final int position) {
        View imageLayout = LayoutInflater.from(activity).inflate(layout, view, false);

        assert imageLayout != null;
        ImageView imgslider = imageLayout.findViewById(R.id.imgslider);
        LinearLayout lytmain = imageLayout.findViewById(R.id.lytmain);

        final Slider singleItem = dataList.get(position);
        Glide.with(activity).load(BaseUrl.BASE_URL + singleItem.getImage())
                .skipMemoryCache(true)
                .centerCrop()
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        return false;
                    }
                })
                .into(imgslider);
        view.addView(imageLayout, 0);

        lytmain.setOnClickListener(v -> {
            addBannerCount(activity, Constant.getString(activity, Session.VENDOR_ID), dataList.get(position).getId());
            Class nextClass = getSliderClass(dataList.get(position).getType());
            if (dataList.get(position).getType() != null && !dataList.get(position).getType().trim().isEmpty()
            && nextClass != null) {
                Intent invoiceClass = new Intent(activity, nextClass);
                activity.startActivity(invoiceClass);
            }else if (dataList.get(position).getContact() != null && dataList.get(position).getContact().length() == 10){
                call_action(dataList.get(position).getContact());
            }else if (dataList.get(position).getUrl() != null && !dataList.get(position).getUrl().trim().isEmpty()) {
                Intent intent = new Intent(activity, WebViewActivity.class);
                intent.putExtra("type", "Slider");
                intent.putExtra("url", dataList.get(position).getUrl().trim());
                activity.startActivity(intent);
            }
        });

        return imageLayout;
    }

    public static void addBannerCount(Activity activity, String vendor_id, String banner_id) {
        // Make the network call to get version info
        String tag_json_obj = "json_addBannerCount_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("vendor_id", vendor_id);
        params.put("banner_id", banner_id);
        //progressDialog.show();
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.GET_SLIDER, params, new Response.Listener<JSONObject>() {

            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(JSONObject response) {
                try {
                    JSONObject jsonObject = new JSONObject(String.valueOf(response));


                }catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                VolleyLog.d("TAG", "Error: " + error.getMessage());
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(activity, activity.getResources().getString(R.string.connection_time_out), 1);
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

    @Override
    public int getCount() {
        return (null != dataList ? dataList.size() : 0);
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        container.removeView((View) object);
    }

    @Override
    public boolean isViewFromObject(View view, Object object) {
        return view.equals(object);
    }

    @Override
    public void restoreState(Parcelable state, ClassLoader loader) {
    }

    @Override
    public Parcelable saveState() {
        return null;
    }

    public void call_action(String phone_number) {
        /*// Permission already granted, proceed with the call
        try {
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + phone_number));
            activity.startActivity(callIntent);
        } catch (Exception e) {
            Toast.makeText(activity, "This service is not available, Please allow call permission", Toast.LENGTH_SHORT).show();
        }*/

        Intent dialIntent = new Intent(Intent.ACTION_DIAL);
        dialIntent.setData(Uri.parse("tel:" + phone_number));
        activity.startActivity(dialIntent);

    }

    public Class getSliderClass(String type){
        Class aClass = null;
        if (type.equalsIgnoreCase("1")){
            aClass = InvoiceActivity.class;
        }else if (type.equalsIgnoreCase("2")){
            aClass = PostNewRide.class;
        }else if (type.equalsIgnoreCase("3")){
            aClass = Membership.class;
        }else if (type.equalsIgnoreCase("4")){
            aClass = CityActivity.class;
        }else if (type.equalsIgnoreCase("5")){
            aClass = DonationPage.class;
        }else if (type.equalsIgnoreCase("6")){
            aClass = LoanFormPage.class;
        }else if (type.equalsIgnoreCase("7")){
            aClass = InsuranceFormPage.class;
        }else if (type.equalsIgnoreCase("8")){
            aClass = GSTApplyPage.class;
        }else if (type.equalsIgnoreCase("9")){
//            itonary
//            aClass = GSTApplyPage.class;
        }
        return aClass;
    }

}
