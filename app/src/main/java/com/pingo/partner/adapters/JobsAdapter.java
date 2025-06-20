package com.pingo.partner.adapters;

import static com.pingo.partner.util.AppUtils.convertToTodayOrTomorrow;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.pingo.partner.R;
import com.pingo.partner.activity.Membership;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.JobsModel;
import com.pingo.partner.util.BaseUrl;

import java.util.ArrayList;

public class JobsAdapter extends RecyclerView.Adapter<JobsAdapter.ViewHolder> {

    String TAG = "JobsAdapterData";
    private final static int MY_PERMISSIONS_REQUEST_CALL_PHONE = 23;
    private final Context context;
    private final ArrayList<JobsModel> arrayList;
    private boolean hideIcons = false;

    public JobsAdapter(Context context, ArrayList<JobsModel> arrayList) {
        this.context = context;
        this.arrayList = arrayList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater
                .from(context).inflate(R.layout.item_jobs, parent
                        , false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.tvCity.setText(arrayList.get(position).getCity());
        holder.tvRemarks.setText(arrayList.get(position).getRemark());
        holder.tvJobType.setText(arrayList.get(position).getJob_type());
        holder.tvPosted.setText(convertToTodayOrTomorrow(arrayList.get(position).getTime_stamp().split(" ")[0]));
        if(hideIcons){
            holder.llButtons.setVisibility(View.GONE);
        }else{
            holder.llButtons.setVisibility(View.VISIBLE);
        }
        holder.llWhatsApp.setOnClickListener(v -> {
            if (checkSecurity()) {
                BaseUrl.contactCount(TAG, context, arrayList.get(position).getId(), "1", "0", "Driver Job");
                try {
                    String text = "Job : " + arrayList.get(position).getRemark() +
                            "\nJob Type :  " + arrayList.get(position).getJob_type();
                    String toNumber = "91" + arrayList.get(position).getAlternate_contact();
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
        holder.llCall.setOnClickListener(view -> {
            if (checkSecurity()) {
                BaseUrl.contactCount(TAG, context, arrayList.get(position).getId(), "0", "1", "Driver Job");
                Intent callIntent = new Intent(Intent.ACTION_CALL);
                callIntent.setData(Uri.parse("tel:" + arrayList.get(position).getAlternate_contact()));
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
    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvCity;
        private final TextView tvPosted;
        private final TextView tvJobType;
        private final TextView tvRemarks;
        private final LinearLayout llWhatsApp;
        private final LinearLayout llCall;
        private final LinearLayout llButtons;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvCity = itemView.findViewById(R.id.tvJobCity);
            tvPosted = itemView.findViewById(R.id.tvJobPosted);
            tvJobType = itemView.findViewById(R.id.tvJobType);
            tvRemarks = itemView.findViewById(R.id.tvJobRemarks);
            llWhatsApp = itemView.findViewById(R.id.whatsappBtn);
            llCall = itemView.findViewById(R.id.call_customer);
            llButtons = itemView.findViewById(R.id.llButtons);
        }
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

    public void setIconsVisibility(boolean value){
        hideIcons = value;
    }
}
