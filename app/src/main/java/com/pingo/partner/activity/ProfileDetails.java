package com.pingo.partner.activity;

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
                    onBackPressed();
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
    }


    public void nextPage(Class nextActivityClass){
        Intent nextPage = new Intent(ProfileDetails.this, nextActivityClass);
        finish();
        startActivity(nextPage);
    }
}