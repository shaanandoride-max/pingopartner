package com.pingo.partner.activity;

import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.pingo.partner.R;
import com.pingo.partner.adapters.Tab_bar_Adapter;
import com.pingo.partner.fragments.Cabs;
import com.pingo.partner.fragments.Driver;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.util.UserStatusChecker;

import java.util.Objects;

public class MyDriversAndCabs extends AppCompatActivity {

    TabLayout tabLayout;
    ViewPager viewPager;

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
        setContentView(R.layout.activity_my_drivers_and_cabs);

        tabLayout = findViewById(R.id.tab_bar);
        viewPager = findViewById(R.id.view_pager);
        Toolbar toolbar = findViewById(R.id.toolbar);
        tabLayout.setupWithViewPager(viewPager);

        try {
            setSupportActionBar(toolbar);
            Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Drivers & Cabs");
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onBackPressed();
                }
            });

            Drawable navIcon = toolbar.getNavigationIcon();
            if (navIcon != null) {
                navIcon.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP); // Replace Color.WHITE with your desired color
            }
            toolbar.setTitleTextColor(Color.WHITE);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Tab_bar_Adapter adapter = new Tab_bar_Adapter(getSupportFragmentManager(), FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        adapter.addFragment(new Driver(MyDriversAndCabs.this), "Drivers");
        adapter.addFragment(new Cabs(MyDriversAndCabs.this), "Cabs");

        viewPager.setAdapter(adapter);



    }
}