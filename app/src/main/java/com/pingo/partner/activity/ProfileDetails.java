package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.pingo.partner.R;
import com.pingo.partner.databinding.ActivityProfileDetailsBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.UserStatusChecker;

import java.util.Objects;

public class ProfileDetails extends AppCompatActivity {

    ActivityProfileDetailsBinding binding;
    Session session;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = findViewById(R.id.toolbar);
        session = new Session(ProfileDetails.this);
        try {
            setSupportActionBar(toolbar);
            Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Update Profile");
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    back();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

        binding.basicDetails.setOnClickListener(view -> {
            nextPage(ProfileActivity.class);
        });

        binding.companyDetails.setOnClickListener(view -> {
            nextPage(CompanyDetails.class);
        });

        binding.bankDetails.setOnClickListener(view -> {
            nextPage(BankDetailsPage.class);
        });

        binding.userDocument.setOnClickListener(view -> {
            nextPage(UserDocumentPage.class);
        });

        if (!session.getUserDetails().get(Session.PROFILE_IMAGE).isEmpty()) {
            String ulr = BaseUrl.BASE_URL+session.getUserDetails().get(Session.PROFILE_IMAGE);
            Glide.with(this).load(ulr).into(binding.ProfilePic);
        }

        setProfileFieldsInfo();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        back();
    }

    public void back(){
        Intent mainPage = new Intent(ProfileDetails.this, MyProfilePage.class);
        startActivity(mainPage);
        finish();
    }

    public void nextPage(Class nextActivityClass){
        Intent nextPage = new Intent(ProfileDetails.this, nextActivityClass);
        finish();
        startActivity(nextPage);
    }

    @SuppressLint("SetTextI18n")
    public void setProfileFieldsInfo(){
        // set basic details filed complete count
        String basicDetailsFieldCount = "/8";
        int basicDetailsCompleteFieldCount = 0;

        basicDetailsCompleteFieldCount = checkField(basicDetailsCompleteFieldCount, Session.PROFILE_IMAGE);
        basicDetailsCompleteFieldCount = checkField(basicDetailsCompleteFieldCount, Session.FULL_NAME);
        basicDetailsCompleteFieldCount = checkField(basicDetailsCompleteFieldCount, Session.EMAIL);
        basicDetailsCompleteFieldCount = checkField(basicDetailsCompleteFieldCount, Session.CONTACT);
        basicDetailsCompleteFieldCount = checkField(basicDetailsCompleteFieldCount, Session.PINCODE);
        basicDetailsCompleteFieldCount = checkField(basicDetailsCompleteFieldCount, Session.ADDRESS);
        basicDetailsCompleteFieldCount = checkField(basicDetailsCompleteFieldCount, Session.CITY);
        basicDetailsCompleteFieldCount = checkField(basicDetailsCompleteFieldCount, Session.STATE);


        if (basicDetailsCompleteFieldCount == 8){
            binding.basicDetailsComplete.setVisibility(View.VISIBLE);
        }else {
            binding.basicDetailsComplete.setVisibility(View.GONE);
            binding.basicDetailsFields.setText(basicDetailsCompleteFieldCount+basicDetailsFieldCount);
        }

        // set company details filed complete count
        String companyDetailsFieldCount = "/2";
        int companyDetailsCompleteFieldCount = 0;

        companyDetailsCompleteFieldCount = checkField(companyDetailsCompleteFieldCount, Session.COMPANY_NAME);
        companyDetailsCompleteFieldCount = checkField(companyDetailsCompleteFieldCount, Session.GST_NUMBER);


        if (companyDetailsCompleteFieldCount == 2){
            binding.companyDetailsComplete.setVisibility(View.VISIBLE);
        }else {
            binding.companyDetailsComplete.setVisibility(View.GONE);
            binding.companyDetailsFields.setText(companyDetailsCompleteFieldCount+companyDetailsFieldCount);
        }

        // set bank details filed complete count
        String bankDetailsFieldCount = "/5";
        int bankDetailsCompleteFieldCount = 0;

        bankDetailsCompleteFieldCount = checkField(bankDetailsCompleteFieldCount, Session.BANK_NAME);
        bankDetailsCompleteFieldCount = checkField(bankDetailsCompleteFieldCount, Session.BENIFICIARY_NAME);
        bankDetailsCompleteFieldCount = checkField(bankDetailsCompleteFieldCount, Session.ACCOUNT_NUMBER);
        bankDetailsCompleteFieldCount = checkField(bankDetailsCompleteFieldCount, Session.IFSC_CODE);
        bankDetailsCompleteFieldCount = checkField(bankDetailsCompleteFieldCount, Session.UPIID);


        if (bankDetailsCompleteFieldCount == 5){
            binding.bankDetailsComplete.setVisibility(View.VISIBLE);
        }else {
            binding.bankDetailsComplete.setVisibility(View.GONE);
            binding.bankDetailsFields.setText(bankDetailsCompleteFieldCount+bankDetailsFieldCount);
        }

        // set bank details filed complete count
        String userDetailsFieldCount = "/2";
        int userDetailsCompleteFieldCount = 0;

        userDetailsCompleteFieldCount = checkField(userDetailsCompleteFieldCount, Session.Adhaar_front);
        userDetailsCompleteFieldCount = checkField(userDetailsCompleteFieldCount, Session.Adhaar_back);


        if (userDetailsCompleteFieldCount == 2){
            binding.userDocumentComplete.setVisibility(View.VISIBLE);
        }else {
            binding.userDocumentComplete.setVisibility(View.GONE);
            binding.userDocumentFields.setText(userDetailsCompleteFieldCount+userDetailsFieldCount);
        }
    }

    public int checkField(int count, String value){
        if (session.getUserDetails().get(value) != null &&
                !(Objects.requireNonNull(session.getUserDetails().get(value)).isEmpty() &&
                                !Objects.requireNonNull(session.getUserDetails().get(value)).equalsIgnoreCase("null"))){
            count++;
        }

        return count;
    }
}