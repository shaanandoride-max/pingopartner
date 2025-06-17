package com.pingo.partner.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pingo.partner.R;
import com.pingo.partner.databinding.ActivityAnotherLoginBinding;

public class AnotherLogin extends AppCompatActivity {

    ActivityAnotherLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAnotherLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.loginBtn.setOnClickListener(view -> {
            Intent loginPage = new Intent(AnotherLogin.this, LoginActivity.class);
            startActivity(loginPage);
            finish();
        });
    }
}