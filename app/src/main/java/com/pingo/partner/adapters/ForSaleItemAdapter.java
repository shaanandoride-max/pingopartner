package com.pingo.partner.adapters;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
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
import androidx.viewpager2.widget.ViewPager2;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.flexbox.JustifyContent;
import com.pingo.partner.R;
import com.pingo.partner.activity.AddSaleItem;
import com.pingo.partner.activity.Membership;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.SaleItemModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.squareup.picasso.Picasso;

import org.json.JSONException;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ForSaleItemAdapter extends RecyclerView.Adapter<ForSaleItemAdapter.SaleViewItemHolder> {

    String TAG = "ForSaleItemAdapterData";
    Activity context;
    ArrayList<SaleItemModel> list;
    ImageViewPagerAdapter imageViewPagerAdapter;
    boolean sliderStart = false;
    private int[] dots;
    private Map<Integer, Handler> handlers = new HashMap<>(); // Track handlers per position
    private Map<Integer, Runnable> runnables = new HashMap<>();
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

        if (saleItem.getStatus().equalsIgnoreCase("1")){
            holder.editLayout.setVisibility(View.GONE);
            holder.contactLayout.setVisibility(View.GONE);
            holder.stemp.setVisibility(View.VISIBLE);
            Picasso.get().load(BaseUrl.BASE_URL + saleItem.getStamp()).into(holder.stemp);
            Log.d(TAG,"Url:- "+BaseUrl.BASE_URL + saleItem.getStamp());
        }
        else {
            holder.stemp.setVisibility(View.GONE);
        }

        List<String> imageUrls = saleItem.getImageFilesUrl();
        // Keep only the first 4 items if there are more than 4
        if (imageUrls.size() > 4) {
            imageUrls = imageUrls.subList(0, 4);
        }
        if (imageUrls.size() <= 1){
            holder.dotsLayout.setVisibility(View.GONE);
        }
        else {
            holder.dotsLayout.setVisibility(View.VISIBLE);
        }

        imageViewPagerAdapter = new ImageViewPagerAdapter(context, imageUrls, "", true);
        holder.saleItemViewPager.setAdapter(imageViewPagerAdapter);

        // Disable user interaction on the ViewPager2
//        ImageViewPagerAdapter.disableUserScrolling(holder.saleItemViewPager);

        // Initialize dots
        setupDots(imageViewPagerAdapter.getItemCount(), holder.dotsLayout);
        updateDots(0, holder.dotsLayout);

        if (position < 2 && !sliderStart && imageViewPagerAdapter.getItemCount() > 1){
            startAutoScroll(holder, position);
            sliderStart = true;
        }

        holder.productName.setText(saleItem.getProduct_name());
        holder.productDescription.setText(saleItem.getDescription());
        holder.createAt.setText(saleItem.getCreated_at());
        holder.productPrice.setText(saleItem.getPrice());

        holder.call.setOnClickListener(view -> {
            BaseUrl.contactCount(TAG, context, saleItem.getId(), "0", "1", "For Sale");
            BaseUrl.openDialPad(context, saleItem.getContact());
        });
        holder.whatsApp.setOnClickListener(view -> {
            BaseUrl.contactCount(TAG, context, saleItem.getId(), "1", "0", "For Sale");
            BaseUrl.openWhatsAppChat(context, saleItem.getContact());
        });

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

    public void startAutoScroll(SaleViewItemHolder holder, int position) {
        Handler autoScrollHandler = handlers.get(position);
        if (autoScrollHandler == null) {
            autoScrollHandler = new Handler(Looper.getMainLooper());
            handlers.put(position, autoScrollHandler);
        }

        Runnable autoScrollRunnable = runnables.get(position);
        if (autoScrollRunnable == null) {
            Handler finalAutoScrollHandler = autoScrollHandler;
            autoScrollRunnable = new Runnable() {
                @Override
                public void run() {
                    if (holder.saleItemViewPager.getAdapter() != null) {
                        int itemCount = holder.saleItemViewPager.getAdapter().getItemCount();
                        if (itemCount > 1) {
                            int nextItem = (holder.saleItemViewPager.getCurrentItem() + 1) % itemCount;
                            if (nextItem == 0) {
                                // Instantly switch to the first image without animation
                                holder.saleItemViewPager.setCurrentItem(0, false);
                            } else {
                                // Normal transition to the next image
                                holder.saleItemViewPager.setCurrentItem(nextItem, true);
                            }
                            holder.saleItemViewPager.setCurrentItem(nextItem, true);
                            // Initialize dots
                            setupDots(holder.saleItemViewPager.getAdapter().getItemCount(), holder.dotsLayout);
                            updateDots(nextItem, holder.dotsLayout);
                        }
                        finalAutoScrollHandler.postDelayed(this, 2000); // Scroll every 3 seconds
                    }
                }
            };
            runnables.put(position, autoScrollRunnable);
        }

        autoScrollHandler.postDelayed(autoScrollRunnable, 2000);
    }

    public void cleanup() {
        for (Handler handler : handlers.values()) {
            handler.removeCallbacksAndMessages(null); // Stop all callbacks
        }
        handlers.clear(); // Clear handler map
        runnables.clear(); // Clear runnable map
    }

    public void stopAutoScroll(int position) {
        Handler autoScrollHandler = handlers.get(position);
        Runnable autoScrollRunnable = runnables.get(position);
        if (autoScrollHandler != null && autoScrollRunnable != null) {
            autoScrollHandler.removeCallbacks(autoScrollRunnable);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class SaleViewItemHolder extends RecyclerView.ViewHolder {
        LinearLayout editLayout, contactLayout, dotsLayout;
        ImageView
//                image1, image2, image3, image4,
                share_btn, delete, edit, stemp;
        LinearLayout whatsApp, call;
        TextView productName, createAt, productDescription, productPrice;
        ViewPager2 saleItemViewPager;
        public SaleViewItemHolder(@NonNull View itemView) {
            super(itemView);
            call = itemView.findViewById(R.id.call);
            whatsApp = itemView.findViewById(R.id.whatsApp);
            share_btn = itemView.findViewById(R.id.share_btn);
            delete = itemView.findViewById(R.id.delete);
            edit = itemView.findViewById(R.id.edit);

            stemp = itemView.findViewById(R.id.stemp);

            productName = itemView.findViewById(R.id.productName);
            createAt = itemView.findViewById(R.id.createAt);
            productDescription = itemView.findViewById(R.id.productDescription);
            editLayout = itemView.findViewById(R.id.editLayout);
            contactLayout = itemView.findViewById(R.id.contactLayout);
            productPrice = itemView.findViewById(R.id.productPrice);
            dotsLayout = itemView.findViewById(R.id.dotsLayout);
            saleItemViewPager = itemView.findViewById(R.id.viewPager);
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

    private void setupDots(int count, LinearLayout dotsLayout) {
        dots = new int[count];
        dotsLayout.removeAllViews();

        for (int i = 0; i < count; i++) {
            dots[i] = i;
            ImageView dot = new ImageView(context);
            dot.setImageResource(R.drawable.dot_unselected);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(8, 0, 8, 0);
            dotsLayout.addView(dot, params);
        }
    }

    private void updateDots(int position, LinearLayout dotsLayout) {
        for (int i = 0; i < dots.length; i++) {
            ImageView dot = (ImageView) dotsLayout.getChildAt(i);
            if (i == position) {
                dot.setImageResource(R.drawable.dot_selected);
            } else {
                dot.setImageResource(R.drawable.dot_unselected);
            }
        }
    }
}
