package com.pingo.partner.adapters;

import android.annotation.SuppressLint;
import android.app.backup.SharedPreferencesBackupHelper;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.bumptech.glide.Glide;
import com.pingo.partner.MultiLanguageApp;
import com.pingo.partner.R;
import com.pingo.partner.activity.CallListPage;
import com.pingo.partner.activity.DriverJobActivity;
import com.pingo.partner.activity.ForSalePage;
import com.pingo.partner.activity.GSTApplyPage;
import com.pingo.partner.activity.InsuranceFormPage;
import com.pingo.partner.activity.InvoiceActivity;
import com.pingo.partner.activity.LoanFormPage;
import com.pingo.partner.activity.MSMEApplyPage;
import com.pingo.partner.activity.NearPlaces;
import com.pingo.partner.activity.WebViewActivity;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.ContentItem;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ContentItemAdapter extends RecyclerView.Adapter<ContentItemAdapter.CIViewHolder>{
    String TAG = "ContentItemAdapterData";
    Context context;
    ArrayList<ContentItem> list;
    private int maxHeight = -1;

    public ContentItemAdapter(Context context, ArrayList<ContentItem> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ContentItemAdapter.CIViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = null;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout.content_item_design, parent, false);
        return new ContentItemAdapter.CIViewHolder(view);
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onBindViewHolder(@NonNull ContentItemAdapter.CIViewHolder holder, int position) {

        holder.itemView.post(() -> {
            int height = holder.itemView.getHeight();
            if (height > maxHeight) {
                maxHeight = height;
                notifyDataSetChanged(); // rebind all to apply the height
            } else if (maxHeight > 0 && height != maxHeight) {
                holder.itemView.getLayoutParams().height = maxHeight;
                holder.itemView.requestLayout();
            }
        });

        ContentItem item = list.get(position);

        Glide.with(context)
                .load(BaseUrl.BASE_URL + item.getIcon()) // Load first icon
                .placeholder(R.drawable.arm_up) // Placeholder image
                .into(holder.contentIcon);

        holder.contentTitle.setText(item.getTitle());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addServiceClickCount(item.getId());
                Class nextPage = NearPlaces.class;
                if (!item.isNear_by()) {
                    if (item.getTitle().toLowerCase().contains("loan")) {
                        nextPage = LoanFormPage.class;
                    } else if (item.getTitle().toLowerCase().contains("billing")) {
                        nextPage = InvoiceActivity.class;
                    } else if (item.getTitle().equalsIgnoreCase("Visiting card")) {
                        nextPage = WebViewActivity.class;
                    }

                /*if (item.getTitle().equalsIgnoreCase("Loan")){
                    nextPage = LoanFormPage.class;
                }else if (item.getTitle().equalsIgnoreCase("Billing")){
                    nextPage = InvoiceActivity.class;
                }*/

                    else if (item.getTitle().equalsIgnoreCase("GST")) {
                        nextPage = GSTApplyPage.class;
                    }else if (item.getTitle().equalsIgnoreCase("MSME")) {
                        nextPage = MSMEApplyPage.class;
                    } else if (item.getTitle().equalsIgnoreCase("Vehicle Insurance")) {
                        nextPage = InsuranceFormPage.class;
                    } else if (item.getTitle().equalsIgnoreCase("Job")) {
                        nextPage = DriverJobActivity.class;
                    } else if (item.getTitle().equalsIgnoreCase("Buy and Sell")) {
                        nextPage = ForSalePage.class;
                    } /*else if (item.getTitle().equalsIgnoreCase("Near By")) {
                        nextPage = NearPlaces.class;
                    }*//*else if (item.getTitle().equalsIgnoreCase("Itinerary")){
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
                }*/ else {
                        Toast.makeText(context, "This feature is not available", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }

                Intent servicePage = new Intent(context, nextPage);
                if (!item.isNear_by()) {
                    servicePage.putExtra("banner", item.getBanner());
                    if (item.getTitle().equalsIgnoreCase("Visiting card")) {
                        servicePage.putExtra("type", "Free Digital VCard");
                    }
                }else {
                    servicePage.putExtra("service_type_title", item.getService_type_title());
                    servicePage.putExtra("service_tittle", item.getTitle());
                    servicePage.putExtra("service_type", item.getSlug());
                }
                context.startActivity(servicePage);
            }
        });
    }

    private void addServiceClickCount(String id) {
        String tag_json_obj = "json_leadsContactCount_req";
        Map<String, String> params = new HashMap<String, String>();

        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        params.put("service_id", id);

        Log.e(TAG, "addServiceClickCount params: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.Service_click_count, params, response -> {
            Log.d(TAG, "addServiceClickCount response: " + response.toString());

            try {
                response.getBoolean("status");
                response.getJSONObject("msg");
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            Log.d(TAG, "Volley Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class CIViewHolder extends RecyclerView.ViewHolder {
        ImageView contentIcon;
        TextView contentTitle;
        public CIViewHolder(@NonNull View itemView) {
            super(itemView);
            contentIcon = itemView.findViewById(R.id.contentIcon);
            contentTitle = itemView.findViewById(R.id.contentTitle);
        }
    }
}
