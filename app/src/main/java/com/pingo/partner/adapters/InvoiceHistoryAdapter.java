package com.pingo.partner.adapters;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pingo.partner.R;
import com.pingo.partner.activity.InvoiceActivity;
import com.pingo.partner.model.InvoiceHistoryModel;
import com.pingo.partner.util.BaseUrl;
/*import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;*/

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class InvoiceHistoryAdapter extends RecyclerView.Adapter<InvoiceHistoryAdapter.ViewHolder> {

    Activity context;
    ArrayList<InvoiceHistoryModel> list;

    public InvoiceHistoryAdapter(Activity context, ArrayList<InvoiceHistoryModel> list) {
        this.context = context;
        this.list = list;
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
            openOrDownloadInvoice(BaseUrl.BASE_URL+itemData.getFile(), itemData.getFile_name());
        });

        holder.edit.setOnClickListener(view -> {
            Intent intent = new Intent(context, InvoiceActivity.class);
            intent.putExtra("invoiceData", itemData);
            context.finish();
            context.startActivity(intent);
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
}
