package com.pingo.partner.adapters;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.flexbox.JustifyContent;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.pingo.partner.R;
import com.pingo.partner.activity.AddSaleItem;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.SaleItemModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ForSaleItemAdapter extends RecyclerView.Adapter<ForSaleItemAdapter.SaleViewItemHolder> {

    String TAG = "ForSaleItemAdapterData";
    Activity context;
    ArrayList<SaleItemModel> list;

    public ForSaleItemAdapter(Activity context, ArrayList<SaleItemModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ForSaleItemAdapter.SaleViewItemHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = null;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout.sale_item_design, parent, false);
        return new ForSaleItemAdapter.SaleViewItemHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ForSaleItemAdapter.SaleViewItemHolder holder, int position) {
        SaleItemModel saleItem = list.get(position);

        if (saleItem.getVendor_id().equalsIgnoreCase(Constant.getString(context, Session.VENDOR_ID))){
            holder.editLayout.setVisibility(View.VISIBLE);
            holder.contactLayout.setVisibility(View.GONE);
        }else {
            holder.editLayout.setVisibility(View.GONE);
            holder.contactLayout.setVisibility(View.VISIBLE);
        }

        SaleImageAdapter saleImageAdapter = new SaleImageAdapter(context, saleItem.getImageFilesUrl());
        holder.selectedImagesRecyclerView.setAdapter(saleImageAdapter);

        // Use FlexboxLayoutManager for a flexible layout
        FlexboxLayoutManager layoutManager = new FlexboxLayoutManager(context);
        layoutManager.setFlexWrap(FlexWrap.WRAP);
        layoutManager.setJustifyContent(JustifyContent.FLEX_START);
        holder.selectedImagesRecyclerView.setLayoutManager(layoutManager);


        /*Picasso.get().load(BaseUrl.BASE_URL + saleItem.getImg1()).placeholder(R.drawable.app_logo).into(holder.image1);
        Picasso.get().load(BaseUrl.BASE_URL + saleItem.getImg2()).placeholder(R.drawable.app_logo).into(holder.image2);
        Picasso.get().load(BaseUrl.BASE_URL + saleItem.getImg3()).placeholder(R.drawable.app_logo).into(holder.image3);
        Picasso.get().load(BaseUrl.BASE_URL + saleItem.getImg4()).placeholder(R.drawable.app_logo).into(holder.image4);*/

        holder.productName.setText(saleItem.getProduct_name());
        holder.productDescription.setText(saleItem.getDescription());
        holder.createAt.setText(saleItem.getCreated_at());

        holder.call.setOnClickListener(view -> BaseUrl.openDialPad(context, saleItem.getContact()));
        holder.whatsApp.setOnClickListener(view -> BaseUrl.openWhatsAppChat(context, saleItem.getContact()));

        holder.edit.setOnClickListener(view -> {
            Intent editPage = new Intent(context, AddSaleItem.class);
            editPage.putExtra("forSaleItem", saleItem);
            editPage.putExtra("isUpdate", true);
            context.finish();
            context.startActivity(editPage);
        });

        holder.delete.setOnClickListener(view -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Confirmation")
                    .setMessage("Are you sure to delete it?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        // Perform delete action
                        deleteSaleItems(saleItem.getId(), position);
                    })
                    .setNegativeButton("No", (dialog, which) -> dialog.dismiss()) // Dismiss dialog on No
                    .create()
                    .show();
        });

        ArrayList<String> imageList = new ArrayList<>();
        imageList.add(BaseUrl.BASE_URL + saleItem.getImg1());
        imageList.add(BaseUrl.BASE_URL + saleItem.getImg2());
        imageList.add(BaseUrl.BASE_URL + saleItem.getImg3());
        imageList.add(BaseUrl.BASE_URL + saleItem.getImg4());
        holder.share_btn.setOnClickListener(view -> sendImagesToWhatsApp(context, imageList, "Product Name:- "+ saleItem.getProduct_name() + "\nProduct Description:- "+saleItem.getDescription()));

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class SaleViewItemHolder extends RecyclerView.ViewHolder {
        LinearLayout editLayout, contactLayout;
        ImageView
//                image1, image2, image3, image4,
                call, whatsApp, share_btn, delete, edit;
        TextView productName, createAt, productDescription;
        RecyclerView selectedImagesRecyclerView;
        public SaleViewItemHolder(@NonNull View itemView) {
            super(itemView);

           /* image1 = itemView.findViewById(R.id.image1);
            image2 = itemView.findViewById(R.id.image2);
            image3 = itemView.findViewById(R.id.image3);
            image4 = itemView.findViewById(R.id.image4);*/
            selectedImagesRecyclerView = itemView.findViewById(R.id.selectedImagesRecyclerView);
            call = itemView.findViewById(R.id.call);
            whatsApp = itemView.findViewById(R.id.whatsApp);
            share_btn = itemView.findViewById(R.id.share_btn);
            delete = itemView.findViewById(R.id.delete);
            edit = itemView.findViewById(R.id.edit);

            productName = itemView.findViewById(R.id.productName);
            createAt = itemView.findViewById(R.id.createAt);
            productDescription = itemView.findViewById(R.id.productDescription);
            editLayout = itemView.findViewById(R.id.editLayout);
            contactLayout = itemView.findViewById(R.id.contactLayout);
        }
    }

    private void deleteSaleItems(String id, int itemPosition) {
        final ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Loading...");
        progressDialog.show();
        String tag_json_obj = "json_deleteSaleItems_req";
        Map<String, String> params = new HashMap<>();
        params.put("delete_for_sale", "anything");
        params.put("id", id);
        Log.d(TAG, "deleteSaleItems: params : " + params);

        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.FOR_SALE, params,
                response -> {
                    Log.d(TAG, "deleteSaleItems getActive: " + response);
                    try {
                        boolean status = response.getBoolean("status");
                        if (status) {
                            Toast.makeText(context, "Deleted successfully!", Toast.LENGTH_SHORT).show();
                            list.remove(itemPosition);
                            notifyDataSetChanged();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    progressDialog.dismiss();
                }, error -> {
            Log.e("Volley", "" + error);
            progressDialog.dismiss();
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    /*private void sendImagesToWhatsApp(Activity context, ArrayList<String> imageUrls, String textMessage) {
        new Thread(() -> {
            try {
                ArrayList<Uri> imageUris = new ArrayList<>();

                for (String imageUrl : imageUrls) {
                    // Download each image from URL
                    URL url = new URL(imageUrl);
                    InputStream inputStream = url.openStream();
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                    // Create a temporary file to store the image in JPEG format
                    File imageFile = new File(context.getExternalCacheDir(), "imageToSend_" + System.currentTimeMillis() + ".jpg");

                    // Save the image in JPEG format
                    FileOutputStream outputStream = new FileOutputStream(imageFile);
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream);
                    outputStream.flush();
                    outputStream.close();

                    // Use FileProvider to get a content URI
                    Uri imageUri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", imageFile);

                    // Add the image URI to the list
                    imageUris.add(imageUri);
                }

                // Create an intent to share images on WhatsApp
                Intent intent = new Intent(Intent.ACTION_SEND_MULTIPLE);
                intent.setType("image/*");
                intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, imageUris);
                intent.putExtra(Intent.EXTRA_TEXT, textMessage); // Single message
                intent.setPackage("com.whatsapp"); // Ensure only WhatsApp opens

                // Grant read permissions for WhatsApp
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                context.startActivity(intent);

            } catch (Exception e) {
                e.printStackTrace();
                context.runOnUiThread(() -> Toast.makeText(context, "Failed to send images. Format might not be supported.", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }*/


    private void sendImagesToWhatsApp(Activity context, ArrayList<String> imageUrls, String textMessage) {
        new Thread(() -> {
            try {
                // Download and combine the images into one bitmap
                ArrayList<Bitmap> bitmaps = new ArrayList<>();
                for (String imageUrl : imageUrls) {
                    // Download each image from URL
                    URL url = new URL(imageUrl);
                    InputStream inputStream = url.openStream();
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                    bitmaps.add(bitmap);
                }

                // Combine images into one
                Bitmap combinedBitmap = combineImages(bitmaps);

                // Save the combined image to a temporary file
                File imageFile = new File(context.getExternalCacheDir(), "combined_image_" + System.currentTimeMillis() + ".jpg");
                FileOutputStream outputStream = new FileOutputStream(imageFile);
                combinedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream);
                outputStream.flush();
                outputStream.close();

                // Use FileProvider to generate a content URI for the combined image
                Uri imageUri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", imageFile);

                // Share the combined image via WhatsApp
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("image/*");
                intent.putExtra(Intent.EXTRA_STREAM, imageUri);
                intent.putExtra(Intent.EXTRA_TEXT, textMessage); // Add the message text
                intent.setPackage("com.whatsapp"); // Ensure it opens WhatsApp

                // Grant permissions to WhatsApp to access the image
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                context.startActivity(intent);

            } catch (Exception e) {
                e.printStackTrace();
                context.runOnUiThread(() -> Toast.makeText(context, "Failed to send images. Format might not be supported.", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    // Helper method to combine images into one bitmap
    private Bitmap combineImages(ArrayList<Bitmap> bitmaps) {
        int totalWidth = 0;
        int maxHeight = 0;

        // Calculate total width and max height of the combined image
        for (Bitmap bitmap : bitmaps) {
            totalWidth += bitmap.getWidth();
            maxHeight = Math.max(maxHeight, bitmap.getHeight());
        }

        // Create a new bitmap with the calculated width and height
        Bitmap combinedBitmap = Bitmap.createBitmap(totalWidth, maxHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(combinedBitmap);

        // Draw each image onto the combined bitmap
        int currentX = 0;
        for (Bitmap bitmap : bitmaps) {
            canvas.drawBitmap(bitmap, currentX, 0, null);
            currentX += bitmap.getWidth();
        }

        return combinedBitmap;
    }
}
