package com.pingo.partner.util;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.pingo.partner.R;

import java.util.Objects;

public class ReportDialog extends Dialog {

    private String title, message;
    private int imageResId;
    private OnDialogClickListener listener;

    public interface OnDialogClickListener {
        void onOkClicked(String message);
        void onCancelClicked();
    }

    public ReportDialog(@NonNull Context context, String title, String message, int imageResId, OnDialogClickListener listener) {
        super(context);
        this.title = title;
        this.message = message;
        this.imageResId = imageResId;
        this.listener = listener;
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.custom_report_dialog);

        // Set background to transparent
        Objects.requireNonNull(getWindow()).setBackgroundDrawableResource(android.R.color.transparent);

        ImageView dialogImage = findViewById(R.id.dialogImage);
        TextView dialogTitle = findViewById(R.id.dialogTitle);
        EditText dialogMessage = findViewById(R.id.reportInputText);
        Button cancelButton = findViewById(R.id.cancelButton);
        Button okButton = findViewById(R.id.okButton);

        if (imageResId != -1){
        dialogImage.setImageResource(imageResId);
        }
        dialogTitle.setText(title);
        dialogMessage.setHint(message);

        cancelButton.setOnClickListener(v -> {
            if (listener != null) listener.onCancelClicked();
            dismiss();
        });

        okButton.setOnClickListener(v -> {
            if (dialogMessage.getText().toString().isEmpty()){
                Toast.makeText(getContext(), "Please enter you report", Toast.LENGTH_SHORT).show();
                dialogMessage.setError("Please enter you report");
                return;
            }
            if (listener != null) listener.onOkClicked(dialogMessage.getText().toString().trim());
            dismiss();
        });
    }
}
