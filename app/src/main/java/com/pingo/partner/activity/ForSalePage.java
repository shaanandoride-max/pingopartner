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

import com.pingo.partner.R;
import com.pingo.partner.adapters.ForSaleItemAdapter;
import com.pingo.partner.databinding.ActivityForSalePageBinding;
import com.pingo.partner.model.SaleItemModel;

import java.util.ArrayList;
import java.util.Objects;

public class ForSalePage extends AppCompatActivity {

    ActivityForSalePageBinding binding;
    ForSaleItemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForSalePageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = findViewById(R.id.toolbar);

        try {
            setSupportActionBar(toolbar);
            Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("For Sale");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }
        ArrayList<SaleItemModel> saleItemList = new ArrayList<>();
        SaleItemModel itemModel = new SaleItemModel("test", "test", "test");
        saleItemList.add(itemModel);
        saleItemList.add(itemModel);
        saleItemList.add(itemModel);

        adapter = new ForSaleItemAdapter(ForSalePage.this, saleItemList);
        binding.forSaleRecyclerView.setAdapter(adapter);

        binding.addSaleItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent addSaleItemPage = new Intent(ForSalePage.this, AddSaleItem.class);
                startActivity(addSaleItemPage);
            }
        });

    }
}