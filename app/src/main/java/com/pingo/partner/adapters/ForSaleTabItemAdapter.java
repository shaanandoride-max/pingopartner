package com.pingo.partner.adapters;

import android.app.Activity;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import com.pingo.partner.fragments.ForSaleAllItems;
import com.pingo.partner.fragments.ForSaleMyItems;

public class ForSaleTabItemAdapter extends FragmentStatePagerAdapter {

    int FNumOfTabs;
    Activity activity;

    public ForSaleTabItemAdapter(Activity activity, @NonNull FragmentManager fm, int FNumOfTabs) {
        super(fm);
        this.FNumOfTabs = FNumOfTabs;
        this.activity = activity;
    }

    @NonNull
    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0:
                ForSaleMyItems tab1 = new ForSaleMyItems();
                return tab1;
            case 1:
                ForSaleAllItems tab2 = new ForSaleAllItems();
                return tab2;
            default:
                return null;
        }
    }

    @Override
    public int getCount() {
        return FNumOfTabs;
    }
}
