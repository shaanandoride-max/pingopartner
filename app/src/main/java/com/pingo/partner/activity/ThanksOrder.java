package com.pingo.partner.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;

import com.pingo.partner.R;
import com.pingo.partner.util.BaseActivity;


public class ThanksOrder extends BaseActivity {
    RelativeLayout Go_Home, Track_Order;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tahnks_order);
        Go_Home = findViewById(R.id.go_home);
        Track_Order = findViewById(R.id.tack_order);
        // tv_info.setText(Html.fromHtml(data));
        Go_Home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ThanksOrder.this, MainActivity.class);
                intent.putExtra("fragment_name", "");
                startActivity(intent);
                finish();
            }
        });
        Track_Order.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ThanksOrder.this, MainActivity.class);
                intent.putExtra("fragment_name", "");
                startActivity(intent);
                finish();
            }
        });

    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(ThanksOrder.this, MainActivity.class);
        intent.putExtra("fragment_name", "");
        startActivity(intent);
        finish();
    }
}
