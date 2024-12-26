package com.pingo.partner.activity;

import android.os.Bundle;

import androidx.appcompat.widget.Toolbar;

import com.pingo.partner.R;
import com.pingo.partner.util.BaseActivity;

public class PenaltyChart extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_penalty_chart);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Penalties Chart");
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }
}