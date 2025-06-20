package com.pingo.partner.adapters;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.google.android.material.button.MaterialButton;
import com.pingo.partner.R;
import com.pingo.partner.activity.InvoiceActivity;
import com.pingo.partner.activity.Membership;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.InvoiceHistoryModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
/*import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;*/

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class InvoiceHistoryAdapter extends RecyclerView.Adapter<InvoiceHistoryAdapter.ViewHolder> {
    String TAG = "InvoiceHistoryAdapterData";
    Activity context;
    ArrayList<InvoiceHistoryModel> list;
    ProgressDialog progressDialog;

    public InvoiceHistoryAdapter(Activity context, ArrayList<InvoiceHistoryModel> list) {
        this.context = context;
        this.list = list;
        progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Loading Data...");
        progressDialog.setCancelable(false);
    }

    @NonNull
    @Override
    public InvoiceHistoryAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new InvoiceHistoryAdapter.ViewHolder(LayoutInflater
                .from(context).inflate(R.layout.invoice_history_item_design, parent
                        , false));
    }

    @Override
    public void onBindViewHolder(@NonNull InvoiceHistoryAdapter.ViewHolder holder, int position) {
        InvoiceHistoryModel itemData = list.get(position);
        holder.name.setText(itemData.getFile_name());
        holder.time.setText(itemData.getCreated_at());

        holder.view.setOnClickListener(view -> {
            checkMemberShipStatus(itemData, "0");
        });

        holder.edit.setOnClickListener(view -> {
            checkMemberShipStatus(itemData, "1");
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, view, time, edit;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.name);
            view = itemView.findViewById(R.id.view);
            time = itemView.findViewById(R.id.time);
            edit = itemView.findViewById(R.id.edit);
        }
    }


    private void openOrDownloadInvoice(String pdfUrl, String invoiceFileName) {
        // Define the documents directory
        File documentsFolder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "Invoices");
        if (!documentsFolder.exists()) {
            documentsFolder.mkdirs(); // Create the directory if it doesn't exist
        }

        // Create a reference to the PDF file
        File invoiceFile = new File(documentsFolder, invoiceFileName);

        // Check if the file exists
        if (invoiceFile.exists()) {
            if (true){
            // If it exists, open the file
            openInvoice(invoiceFile);
            }
            /*else {
                editPdf(invoiceFile);
            }*/
        } else {
            // If it doesn't exist, download the file and save it
            downloadPDFToFile(pdfUrl, invoiceFile, true);
        }
    }

    private void downloadPDFToFile(String pdfUrl, File destinationFile, boolean openFile) {
        new Thread(() -> {
            try {
                // Step 1: Download PDF as an InputStream
                URL url = new URL(pdfUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.connect();

                if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    Log.e("Download Error", "Server returned HTTP " + connection.getResponseCode());
                    return;
                }

                InputStream inputStream = connection.getInputStream();
                FileOutputStream outputStream = new FileOutputStream(destinationFile);

                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                outputStream.close();
                inputStream.close();
                connection.disconnect();

                if (openFile) {
                    // Use Handler to open the PDF on the main thread
                    new Handler(Looper.getMainLooper()).post(() -> openInvoice(destinationFile));
                }
              /* else {
                    // Use Handler to open the PDF on the main thread
                    new Handler(Looper.getMainLooper()).post(() -> editPdf(destinationFile));
                }*/

            } catch (Exception e) {
                e.printStackTrace();
                Log.e("Download Error", "Error downloading PDF: " + e.getMessage());
            }
        }).start();
    }

    // Open PDF in any available viewer
    private void openInvoice(File invoiceFile) {
        Intent intent = new Intent(Intent.ACTION_VIEW);

        // Get the URI using FileProvider
//        Uri fileUri = FileProvider.getUriForFile(this, getApplicationContext().getPackageName() + ".provider", invoiceFile);
        Uri fileUri = Uri.fromFile(invoiceFile);
        intent.setDataAndType(fileUri, "application/pdf");
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        // Check if there's an app that can handle PDF files
        if (intent.resolveActivity(context.getPackageManager()) != null) {
            context.startActivity(Intent.createChooser(intent, "Open Invoice"));
        } else {
            Toast.makeText(context, "No PDF viewer installed.", Toast.LENGTH_SHORT).show();
        }
    }

    /*public void editPdf(File file){
        try (PDDocument document = PDDocument.load(file)) {
            // Extract text from the PDF
            PDFTextStripper pdfStripper = new PDFTextStripper();
            String text = pdfStripper.getText(document);

            // Now parse the text to extract specific values
            String tripType = extractField(text, "Trip Type");
            Log.d("Trip Type: " , tripType);

            // Extract other fields as needed
            // For example, drop location, distance, GST, etc.

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Helper method to extract a specific field's value
    public static String extractField(String text, String fieldName) {
        int start = text.indexOf(fieldName);
        if (start == -1) return null; // Field not found
        int end = text.indexOf("\n", start); // Assumes value ends at newline
        return text.substring(start + fieldName.length(), end).trim();
    }*/


    private void hideProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    private void showProgressDialog() {
        if (progressDialog != null && !progressDialog.isShowing()) {
            progressDialog.show();
        }
    }

    private void checkMemberShipStatus(InvoiceHistoryModel itemData, String dataType) {
        // 0 for edit, 1 for view
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_items_membership", "get_items_membership");
//        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        Log.e(TAG, "checkMemberShipStatus params: " + params);

        @SuppressLint("NotifyDataSetChanged")
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.ITEM_MEMBERSHIP, params,
                response -> {
                    Log.e(TAG, "checkMemberShipStatus response: " + response);
                    try {
                        boolean status = response.getBoolean("status");
                        boolean ismMemberShipAvailable = false;
                        if (status) {
                            JSONArray jsonArray = response.getJSONArray("0");
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject = jsonArray.getJSONObject(i);
                                if (jsonObject.getString("name").equalsIgnoreCase("Invoice") && jsonObject.getString("status").equalsIgnoreCase("1")) {
                                    ismMemberShipAvailable = true;
                                    break;
                                }
                            }
                        }

                        if (ismMemberShipAvailable) {
                            checkActiveMemberShipStatus(itemData, dataType);
                        } else {
                            if (dataType.equalsIgnoreCase("0")){
                                openOrDownloadInvoice(BaseUrl.BASE_URL+itemData.getFile(), itemData.getFile_name());
                            }else {Intent intent = new Intent(context, InvoiceActivity.class);
                                intent.putExtra("invoiceData", itemData);
                                context.finish();
                                context.startActivity(intent);
                            }
                        }
                    } catch (JSONException e) {
                        Toast.makeText(context, "Service is not available", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "checkMemberShipStatus error" + e);
                        hideProgressDialog();
                        e.printStackTrace();
                    }
                }, error -> {
            Toast.makeText(context, "Service is not available", Toast.LENGTH_SHORT).show();
            hideProgressDialog();
            Log.e(TAG, "Volley error: " + error);
            hideProgressDialog();
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void checkActiveMemberShipStatus(InvoiceHistoryModel itemData, String dataType) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_active", "fetch");
        params.put("vendor_id", Constant.getString(context, Session.VENDOR_ID));
        Log.e(TAG, "acceptBtn membership check: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.MEMBERSHIP, params, response -> {
            Log.d(TAG, response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    Log.d(TAG, response.optString("invoice"));
                    if (dataType.equalsIgnoreCase("0")){
                        openOrDownloadInvoice(BaseUrl.BASE_URL+itemData.getFile(), itemData.getFile_name());
                    }else {Intent intent = new Intent(context, InvoiceActivity.class);
                        intent.putExtra("invoiceData", itemData);
                        context.finish();
                        context.startActivity(intent);
                    }
                } else {
                    hideProgressDialog();
                    showSecurityDialog();
                }
            } catch (JSONException e) {
                hideProgressDialog();
                Toast.makeText(context, "Server not responding", Toast.LENGTH_SHORT).show();
                hideProgressDialog();
                e.printStackTrace();
            }
        }, error -> {
            hideProgressDialog();
            error.printStackTrace();
            Log.d(TAG, "Volley Error: " + error.getMessage());
            Toast.makeText(context, "Server not responding", Toast.LENGTH_SHORT).show();
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(context, context.getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void showSecurityDialog() {
        hideProgressDialog();
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.block_dialog);
        Window window = dialog.getWindow();

        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);

        MaterialButton button = dialog.findViewById(R.id.exit_btn);
        MaterialButton membership_btn = dialog.findViewById(R.id.membership_btn);
        button.setVisibility(View.GONE);
        membership_btn.setVisibility(View.VISIBLE);
        TextView titleView = dialog.findViewById(R.id.title_text);
        TextView descView = dialog.findViewById(R.id.desc_text);

        titleView.setText("Buy a Membership Plan");
        descView.setText("Add membership to view or edit Invoice.");

        membership_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Constant.goToNextActivity(context, Membership.class);
                dialog.dismiss();
            }
        });

        ImageView closeBtn = dialog.findViewById(R.id.closeBtn);
        closeBtn.setOnClickListener(view1 -> dialog.dismiss());


        dialog.show();
    }
}
