package com.pingo.partner.activity;

import static com.pingo.partner.CommonLogic.compressImage;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.pingo.partner.CommonLogic;
import com.pingo.partner.MultiLanguageApp;
import com.pingo.partner.R;
import com.pingo.partner.adapters.ChatListAdapter;
import com.pingo.partner.databinding.ActivityChatDetailsPageBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.BookingModel;
import com.pingo.partner.model.CabListModel;
import com.pingo.partner.model.ChatItemModel;
import com.pingo.partner.model.DriverList;
import com.pingo.partner.service.AddMoneyToWallet;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.UserStatusChecker;
import com.pingo.partner.util.VolleyMultipartRequest;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ChatDetailsPage extends AppCompatActivity implements ChatListAdapter.OnPayButtonClickListener, PaymentResultListener {

    ActivityChatDetailsPageBinding binding;
    String TAG = "ChatDetailsPageData";
    ArrayList<ChatItemModel> chatList;
    String senderId = "", receiverId = "", bookingId = "",  assignCommission = "", assignBookingAmount = "";
    private final Handler handler = new Handler();
    private Runnable runnable;
    private ProgressDialog progressDialog;
    private List<CabListModel> cab_type_list = new ArrayList<>();
    private List<DriverList> driverLists = new ArrayList<>();
    int driverPosition = 0, cabPostion = 0;

    boolean showDetailsPage = true;
    ChatListAdapter chatListAdapter;

    boolean isPosted;
    ChatItemModel chatItemForPayment;
    BookingModel bookingModel;


    @Override
    protected void onResume() {
        super.onResume();
        // Start the runnable task
        handler.post(runnable);
        UserStatusChecker.getInstance(this).startChecking(this, Constant.getString(this, Session.CONTACT), "");
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Stop the runnable task
        handler.removeCallbacks(runnable);
        UserStatusChecker.getInstance(this).stopChecking();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up the handler to avoid memory leaks
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChatDetailsPageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Toolbar toolbar = findViewById(R.id.toolbar);

        chatList = new ArrayList<>();
        chatListAdapter = new ChatListAdapter(ChatDetailsPage.this, chatList, this, binding.viewImage, binding.viewImageCrossIcon);
        binding.vendorRecyclerView.setAdapter(chatListAdapter);

        binding.viewImageCrossIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.viewImage.setVisibility(View.GONE);
                binding.viewImageCrossIcon.setVisibility(View.GONE);
            }
        });

        try {
            setSupportActionBar(toolbar);
            Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            // Set navigation icon
            @SuppressLint("UseCompatLoadingForDrawables") Drawable navIcon = getResources().getDrawable(R.drawable.arrow_back_icon);
            if (navIcon != null) {
                navIcon.setColorFilter(getResources().getColor(R.color.white), PorterDuff.Mode.SRC_IN);
                toolbar.setNavigationIcon(navIcon);
            }
            getSupportActionBar().setTitle(getIntent().getStringExtra("userName"));
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onBackPressed();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            senderId = Constant.getString(ChatDetailsPage.this, Session.VENDOR_ID);
            receiverId = getIntent().getStringExtra("receiverId");
            bookingId = getIntent().getStringExtra("bookingId");
            isPosted = getIntent().getBooleanExtra("isPosted", false);

            getBookingList(bookingId);

        } catch (Exception e) {
            Log.d(TAG, Objects.requireNonNull(e.getMessage()));
//            throw new RuntimeException(e);
        }

        binding.sendMessageButton.setOnClickListener(view -> {
            String message = binding.sendMessageEditText.getText().toString().trim();
            if (message.isEmpty()) {
                Toast.makeText(this, "Please enter you message", Toast.LENGTH_SHORT).show();
//                binding.sendMessageEditText.setError("Message cant be empty");
                return;
            }
            binding.sendMessageEditText.setText("");
            addMessage(senderId, receiverId, bookingId, message, "", "");
        });


        binding.assignPrice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String assignPrice = binding.assignPriceEditText.getText().toString().trim();
                String assignCommission = binding.assignCommissionEditText.getText().toString().trim();
                if (assignPrice.isEmpty()) {
                    Toast.makeText(ChatDetailsPage.this, "Please add commission", Toast.LENGTH_SHORT).show();
                    binding.assignPriceEditText.setError("Please add amount");
                    return;
                }

                if (assignCommission.isEmpty()) {
                    Toast.makeText(ChatDetailsPage.this, "Please add commission", Toast.LENGTH_SHORT).show();
                    binding.assignCommissionEditText.setError("Please add amount");
                    return;
                }

                binding.assignPriceEditText.setText("");
                binding.assignCommissionEditText.setText("");
                addMessage(senderId, receiverId, bookingId, "Booking Price : " + assignPrice +
                        "\nVendor Commission : "+assignCommission, assignPrice, assignCommission);
            }
        });

        // Initialize the runnable task
        runnable = new Runnable() {
            @Override
            public void run() {
                try {
                    getChatList(senderId, receiverId, bookingId, false);
                    handler.postDelayed(this, 1000); // Re-run every 3 seconds
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };

    }


    private void getChatList(String senderId, String receiverId, String bookingId, boolean isReset) {
        if (isReset) {
            showProgressDialog();
        }

        String tag_json_obj = "json_ChatList_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_chat", "get_chat");
        params.put("sender_id", senderId);
        params.put("reciver_id", receiverId);
        params.put("booking_id", bookingId);

        Log.d(TAG, "getChatList params: " + String.valueOf(params));

        @SuppressLint("NotifyDataSetChanged") CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.VENDOR_CHAT, params, response -> {
            try {
                // Check the "status" key in response
                Log.d(TAG, "getChatList response: " + String.valueOf(response));
                boolean status = response.getBoolean("status");
                boolean bookingStatus = false;
                if (response.has("booking_status")) {
                    bookingStatus = response.getBoolean("booking_status");
                }

                Log.d(TAG, "getChatList response: " + String.valueOf(response));
                if( bookingStatus && (bookingModel != null && !bookingModel.getStatus().equalsIgnoreCase("vendor_pass")) && !Constant.getString(ChatDetailsPage.this, Session.VENDOR_ID).equalsIgnoreCase(bookingModel.getPost_by_id()) &&
                        !Constant.getString(ChatDetailsPage.this, Session.VENDOR_ID).equalsIgnoreCase(bookingModel.getVendor_id())){
                    bookingStatus = false;
                }

                chatListAdapter.setChatStatus(bookingStatus);

                if (bookingStatus) {
                    binding.sendMessageLayout.setVisibility(View.VISIBLE);
                    binding.chatStatus.setVisibility(View.GONE);
                    if (bookingModel.getPost_by_id().equalsIgnoreCase(Constant.getString(ChatDetailsPage.this, Session.VENDOR_ID))) {
                        binding.assignPaymentLayout.setVisibility(View.VISIBLE);
                        binding.shareDetailsButton.setVisibility(View.GONE);
                    } else {
                        binding.assignPaymentLayout.setVisibility(View.GONE);
                        binding.shareDetailsButton.setVisibility(View.VISIBLE);
                    }
                } else {
                    binding.chatStatus.setVisibility(View.VISIBLE);
                    binding.sendMessageLayout.setVisibility(View.GONE);
                    binding.shareDetailsButton.setVisibility(View.GONE);
                    binding.assignPaymentLayout.setVisibility(View.GONE);
                }

                if (status) {
                    // Parse the JSON array under the key "0"
                    Gson gson = new Gson();
                    Type listType = new TypeToken<ArrayList<ChatItemModel>>() {
                    }.getType();
                    ArrayList<ChatItemModel> tempList = gson.fromJson(response.getJSONArray("0").toString(), listType);

                    for (ChatItemModel chatItemModel : tempList) {
                        if (chatItemModel.getFile() != null && !chatItemModel.getFile().isEmpty() && !chatItemModel.getFile().equalsIgnoreCase("[]")) {
                            showDetailsPage = false;
                            break;
                        }
                    }

                    Log.d(TAG, "showDetailsPage:- " + String.valueOf(showDetailsPage) + " isPosted:- " + String.valueOf(isPosted) + " bookingStatus:- " + String.valueOf(bookingStatus));

                    if (!showDetailsPage && !isPosted && bookingStatus) {
                        binding.shareDetailsButton.setVisibility(View.GONE);
                    }
                    
                    /*if (showDetailsPage && !isPosted && bookingStatus) {
                        binding.shareDetailsButton.setVisibility(View.VISIBLE);
                    } else */

                    if (isReset) {
                        chatList.clear(); // Clear old data
                        chatList.addAll(tempList); // Add new data
                        try {
                            chatListAdapter.notifyDataSetChanged(); // Notify adapter
                            binding.vendorRecyclerView.scrollToPosition(chatList.size() - 1);
                        } catch (Exception e) {
//                            throw new RuntimeException(e);
                        }
                    } else {
                        if (chatList.size() != tempList.size()) {
                            getChatList(senderId, receiverId, bookingId, true);
                        }
                    }
                    // Now `vendorList` contains the parsed data
                    // You can use `vendorList` in your ArrayList<VendorListItemModel> as needed
                } else {
                    binding.sendMessageLayout.setVisibility(View.VISIBLE);
                    binding.chatStatus.setVisibility(View.GONE);
                }

            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(ChatDetailsPage.this, "Parsing error", Toast.LENGTH_SHORT).show();
//                throw new RuntimeException(e);
            }

            hideProgressDialog();
        }, error -> {
            hideProgressDialog();
            error.printStackTrace();
            Log.d(TAG, "Volley Error: " + error.getMessage());
        });

        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    /*private void getChatList(String senderId, String receiverId, String bookingId) {
        String tag_json_obj = "json_ChatList_req";
        Map<String, String> params = new HashMap<>();
        params.put("get_chat", "get_chat");
        params.put("sender_id", senderId);
        params.put("reciver_id", receiverId);
        params.put("booking_id", bookingId);

        Log.d(TAG, String.valueOf(params));

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.VENDOR_CHAT, params, response -> {
            try {
                // Check the "status" key in response
                Log.d(TAG, String.valueOf(response.getBoolean("status")));
                Log.d(TAG, String.valueOf(response));
                boolean status = response.getBoolean("status");
                boolean bookingStatus = true;
                if (response.has("booking_status")) {
                    bookingStatus = response.getBoolean("booking_status");
                }
                if (bookingStatus) {
                    binding.sendMessageLayout.setVisibility(View.VISIBLE);
                    binding.chatStatus.setVisibility(View.GONE);
                } else {
                    binding.chatStatus.setVisibility(View.VISIBLE);
                    binding.sendMessageLayout.setVisibility(View.GONE);
                    binding.shareDetailsButton.setVisibility(View.GONE);
                    binding.assignPaymentLayout.setVisibility(View.GONE);
                }
                if (status) {
                    // Parse the JSON array under the key "0"
                    Gson gson = new Gson();
                    Type listType = new TypeToken<ArrayList<ChatItemModel>>() {
                    }.getType();
                    ArrayList<ChatItemModel> tempList = gson.fromJson(response.getJSONArray("0").toString(), listType);

                    for (ChatItemModel chatItemModel : tempList) {
                        if (chatItemModel.getFile() != null && !chatItemModel.getFile().isEmpty() && !chatItemModel.getFile().equalsIgnoreCase("[]")) {
                            showDetailsPage = false;
                            break;
                        }
                    }

                    Log.d(TAG, "showDetailsPage:- " + String.valueOf(showDetailsPage) + " isPosted:- " + String.valueOf(isPosted) + " bookingStatus:- " + String.valueOf(bookingStatus));

                    if (showDetailsPage && !isPosted && bookingStatus) {
                        binding.shareDetailsButton.setVisibility(View.VISIBLE);
                    } else if (!showDetailsPage && !isPosted && bookingStatus) {
                        binding.shareDetailsButton.setVisibility(View.GONE);
                    }

                    if (chatList.size() != tempList.size()) {
                        chatList.clear(); // Clear old data
                        chatList.addAll(tempList); // Add new data
                        chatListAdapter.notifyDataSetChanged(); // Notify adapter
                    }
                    // Now `vendorList` contains the parsed data
                    // You can use `vendorList` in your ArrayList<VendorListItemModel> as needed
                } *//*else {
                    // Handle the case where status is false
                    Toast.makeText(ChatDetailsPage.this, "Failed to fetch data", Toast.LENGTH_SHORT).show();
                }*//*
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(ChatDetailsPage.this, "Parsing error", Toast.LENGTH_SHORT).show();
                throw new RuntimeException(e);
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(ChatDetailsPage.this, getResources().getString(R.string.connection_time_out), 1);
            }
        });

        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }*/

    private void addMessage(String senderId, String receiverId, String bookingId,
                            String message, String assignPrice, String assignCommission) {
        String tag_json_obj = "json_addMessage_req";
        Map<String, String> params = new HashMap<>();
        params.put("add_chat", "add_chat");
        params.put("sender_id", senderId);
        params.put("reciver_id", receiverId);
        params.put("booking_id", bookingId);
        params.put("msg", message);
        params.put("assign_price", assignPrice);
        params.put("assign_commission", assignCommission);
        Log.d(TAG, "addMessage params: "+ params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.VENDOR_CHAT, params, response -> {
            try {
                // Check the "status" key in response
                Log.d(TAG, String.valueOf(response.getBoolean("status")));
                boolean status = response.getBoolean("status");
                if (status) {
//                    getChatList(senderId, receiverId, bookingId);
                } else {
                    // Handle the case where status is false
                    Toast.makeText(ChatDetailsPage.this, "Server is not Working", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Failed to fetch data");
                }
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(ChatDetailsPage.this, "Parsing error", Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(ChatDetailsPage.this, getResources().getString(R.string.connection_time_out), 1);
            }
        });

        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void addMessageWithFiles(String senderId, String receiverId, String bookingId, String message, ArrayList<String> imageUrls) {
        new FetchImagesTask(senderId, receiverId, bookingId, message, imageUrls).execute();
    }


    @SuppressLint("StaticFieldLeak")
    private class FetchImagesTask extends AsyncTask<Void, Void, Map<String, VolleyMultipartRequest.DataPart>> {
        private String senderId, receiverId, bookingId, message;
        private ArrayList<String> imageUrls;


        public FetchImagesTask(String senderId, String receiverId, String bookingId, String message, ArrayList<String> imageUrls) {
            this.senderId = senderId;
            this.receiverId = receiverId;
            this.bookingId = bookingId;
            this.message = message;
            this.imageUrls = imageUrls;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            // Initialize and show the progress dialog
            if (progressDialog == null) {
                progressDialog = new ProgressDialog(ChatDetailsPage.this);
            }
            progressDialog.setMessage("Uploading images, please wait...");
            progressDialog.setCancelable(false);
            if (progressDialog != null && !progressDialog.isShowing()) {
                progressDialog.show();
            }
        }

        @Override
        protected Map<String, VolleyMultipartRequest.DataPart> doInBackground(Void... voids) {
            Map<String, VolleyMultipartRequest.DataPart> fileParams = new HashMap<>();
            long maxSize = 1024 * 1024;

            for (int i = 0; i < imageUrls.size(); i++) {
                try {
                    URL url = new URL(imageUrls.get(i));
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.connect();
                    InputStream input = new BufferedInputStream(conn.getInputStream());

                    // Save original file
                    File tempFile = File.createTempFile("original_" + i, ".jpg", getCacheDir());
                    BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(tempFile));
                    byte[] buffer = new byte[1024];
                    int bytesRead;
                    while ((bytesRead = input.read(buffer)) != -1) {
                        out.write(buffer, 0, bytesRead);
                    }
                    out.close();
                    input.close();

                    long originalSize = tempFile.length();
                    Log.d(TAG, "Original image [" + i + "] size: " + (originalSize / 1024) + " KB");

                    // Compress
                    String compressedName = "compressed_image_" + i + ".jpg";
                    CommonLogic.CompressedImageResult result = compressImage(tempFile, maxSize, compressedName);
                    if (result == null || result.file == null) continue;

                    long compressedSize = result.file.length();
                    Log.d(TAG, "Compressed image [" + i + "] size: " + (compressedSize / 1024) + " KB");

                    // Convert to byte[]
                    byte[] imageData = readFileAsByteArray(result.file.getAbsolutePath());

                    // Add to request
                    fileParams.put("files[" + i + "]", new VolleyMultipartRequest.DataPart(compressedName, imageData, "image/jpeg"));

                    // Clean up
                    tempFile.delete();
                    result.file.delete();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            return fileParams;
        }


        @Override
        protected void onPostExecute(Map<String, VolleyMultipartRequest.DataPart> fileParams) {
            // Prepare text parameters
            Map<String, String> params = new HashMap<>();
            params.put("add_chat", "add_chat");
            params.put("sender_id", senderId);
            params.put("reciver_id", receiverId);
            params.put("booking_id", bookingId);
            params.put("msg", message);
            Log.d(TAG, "add Message params: "+ params);

            // Create and send the multipart request
            VolleyMultipartRequest multipartRequest = new VolleyMultipartRequest(
                    Request.Method.POST,
                    BaseUrl.VENDOR_CHAT,
                    params,
                    fileParams,
                    response -> {
                        // Dismiss the progress dialog
                        dismissDialog();
                        Log.d(TAG, "Message onPostExecute response: "+response);
                        try {
                            boolean status = response.getBoolean("status");
                            if (status) {
                                binding.shareDetailsButton.setVisibility(View.GONE);
                                Log.d(TAG, "Message sent successfully");
                            } else {
                                Toast.makeText(ChatDetailsPage.this, "Failed to send message", Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(ChatDetailsPage.this, "Parsing error", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        Log.d(TAG, "Message onPostExecute error: "+error.getMessage());
                        // Dismiss the progress dialog
                        dismissDialog();
                        error.printStackTrace();
                        Toast.makeText(ChatDetailsPage.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
            );

            // Add the request to the request queue
            MultiLanguageApp.getInstance().addToRequestQueue(multipartRequest, "json_addMessage_req");
        }
    }

    private void dismissDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }


    // Helper function to convert image file path or URL to byte array
    private byte[] readFileAsByteArray(String pathOrUrl) throws IOException {
        InputStream inputStream;

        if (pathOrUrl.startsWith("http")) {
            URL url = new URL(pathOrUrl);
            inputStream = url.openStream();
        } else {
            File file = new File(pathOrUrl);
            inputStream = new FileInputStream(file);
        }

        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];

        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }

        inputStream.close();
        return byteBuffer.toByteArray();
    }

    public void getBookingList(String bookingId) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_booking", "fetch");
        params.put("updated_api_booking", "anything");
        params.put("vendor_id", Constant.getString(ChatDetailsPage.this, Session.VENDOR_ID));
        params.put("booking_id", bookingId);
        params.put("screen", "details");
        Log.e(TAG, "getBookingList params: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d(TAG,"getBookingListData response: " + response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    Log.d("getBookingListData", "working");
                    JSONArray jsonArray = response.getJSONArray("0");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        if (jsonObject.getString("id").equalsIgnoreCase(bookingId)) {
                            Log.e("TAG", "onSuccess: " + jsonObject);
                            BookingModel model = new Gson().fromJson(jsonObject.toString(), BookingModel.class);
                            model.setId(jsonObject.getString("id"));
                            model.setStatus(jsonObject.getString("status"));
                            model.setBooking_from(jsonObject.getString("booking_from"));
                            model.setBooking_to(jsonObject.getString("booking_to"));
                            model.setPickup_date(jsonObject.getString("pickup_date"));
                            model.setPickup_time(jsonObject.getString("pickup_time"));
                            model.setPickup_address(jsonObject.getString("pickup_address"));
                            model.setPrice(jsonObject.getString("price"));
                            model.setCab_type(jsonObject.getString("cab_type"));
//                            model.setCarrier(jsonObject.getString("carrier"));
                            model.setTrip_type(jsonObject.getString("trip_type"));
                            model.setToll_tax(jsonObject.getString("toll_tax"));
                            model.setDriver_id(jsonObject.getString("driver_id"));
                            model.setDrop_date(jsonObject.getString("drop_date"));
//                            model.setVendor_name(jsonObject.getString("vendor_name"));
//                            model.setSecure(jsonObject.getString("secure"));
                            model.setCab_id(jsonObject.getString("cab_id"));
//                            model.setCust_mob(jsonObject.getString("cust_mob"));
//                            model.setVendor_profile(jsonObject.getString("vendor_profile"));
                            model.setImage(BaseUrl.BASE_URL + jsonObject.getString("image"));
                            model.setAdmin_commission(jsonObject.getString("admin_commission"));
                            if (jsonObject.has("driver_name"))
                                model.setDriver_name(jsonObject.getString("driver_name"));
                            if (jsonObject.has("cab_no"))
                                model.setCab_no(jsonObject.getString("cab_no"));
                            if (jsonObject.has("user_contact"))
                                model.setContact(jsonObject.getString("user_contact"));
                            if (jsonObject.has("accept_time"))
                                model.setAccept_time(jsonObject.getString("accept_time"));
                            if (jsonObject.has("booking_days"))
                                model.setBooking_days(jsonObject.getString("booking_days"));
                            if (jsonObject.has("number_of_passenger"))
                                model.setNo_of_people(jsonObject.getString("number_of_passenger"));
                            if (jsonObject.has("booking_hrs"))
                                model.setBooking_hrs(jsonObject.getString("booking_hrs"));
                            if (jsonObject.has("distance"))
                                model.setDistance(jsonObject.getString("distance"));
                            model.setTax(jsonObject.getString("tax"));
                            if (jsonObject.has("cab_image"))
                                model.setCab_image(jsonObject.getString("cab_image"));
                            if (jsonObject.has("luggage"))
                                model.setLuggage(jsonObject.getString("luggage"));
                            if (jsonObject.has("remark"))
                                model.setRemark(jsonObject.getString("remark"));
                            if (jsonObject.has("night_charge"))
                                model.setNight_charge(jsonObject.getString("night_charge"));
                            if (jsonObject.has("parking"))
                                model.setParking(jsonObject.getString("parking"));
                            if (jsonObject.has("extra_price"))
                                model.setExtra_price(jsonObject.getString("extra_price"));
                            if (jsonObject.has("user_contact"))
                                model.setCustomer_contact(jsonObject.getString("user_contact"));

                            setData(model);
                            bookingModel = model;
                            chatListAdapter.updateAdapter(model);
                            getChatList(senderId, receiverId, bookingId, true);
                            break;
                        }
                    }
                } else {
                    Constant.showToast(ChatDetailsPage.this, response.getString("message"), 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {

            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    @SuppressLint("SetTextI18n")
    public void setData(BookingModel bookingModel) {
        binding.bookingId.setText("ID: " + bookingModel.getPickup_date().replace("-", "")+bookingModel.getId());
        binding.dateText.setText(Html.fromHtml(BaseUrl.convertDateFormat(bookingModel.getPickup_date(), "yyyy-MM-dd", "dd-MM-yyyy")) + " @ " + bookingModel.getPickup_time());

        if (bookingModel.getBooking_from() != null) {
            String city = BaseUrl.extractCity(bookingModel.getBooking_from());
            if (city.isEmpty() || city.equalsIgnoreCase("city not found")) {
                binding.bookingFrom.setText(bookingModel.getBooking_from());
            } else {
                binding.bookingFrom.setText(city);
            }
        }

        /*Drawable startDrawable = ContextCompat.getDrawable(ChatDetailsPage.this, R.drawable.arrow_back_icon);
        Drawable endDrawable = ContextCompat.getDrawable(ChatDetailsPage.this, R.drawable.arrow_forward_icon);

        Objects.requireNonNull(startDrawable).setBounds(0, 0, startDrawable.getIntrinsicWidth(), startDrawable.getIntrinsicHeight());
        Objects.requireNonNull(endDrawable).setBounds(0, 0, endDrawable.getIntrinsicWidth(), endDrawable.getIntrinsicHeight());

        binding.tvTripType.setCompoundDrawables(startDrawable, null, endDrawable, null);*/
        binding.tvTripType.setText(bookingModel.getTrip_type());

        if (bookingModel.getBooking_to() != null) {
            String city = BaseUrl.extractCity(bookingModel.getBooking_to());
            if (city.isEmpty() || city.equalsIgnoreCase("city not found")) {
                binding.bookingTo.setText(bookingModel.getBooking_to());
            } else {
                binding.bookingTo.setText(city);
            }
        }

//        Picasso.get().load(BaseUrl.IMAGE_URL_ADMIN + bookingModel.getCab_image()).placeholder(R.drawable.ic_car).into(binding.carImage);

        if (bookingModel.getCab_type() != null) {
            binding.bookingCabType.setText(bookingModel.getCab_type());
        }

        if (bookingModel.getPrice() != null && !bookingModel.getPrice().equalsIgnoreCase("0")) {
            binding.bookingPrice.setText(getResources().getString(R.string.currency) + bookingModel.getPrice());
        } else {
            binding.bookingPriceLayout.setVisibility(View.GONE);
        }

        int vendorAmount = (Integer.parseInt(bookingModel.getPrice()) - Integer.parseInt(bookingModel.getAdmin_commission()));
        binding.vendorPrice.setText(getResources().getString(R.string.currency) + vendorAmount);

        if (vendorAmount <= 0) {
            binding.vendorPriceLayout.setVisibility(View.GONE);
        }

        if (bookingModel.getAdmin_commission() != null && !bookingModel.getAdmin_commission().equalsIgnoreCase("0")) {
            binding.vendorCommission.setText(getResources().getString(R.string.currency) + bookingModel.getAdmin_commission());
        } else {
            binding.commissionLayout.setVisibility(View.GONE);
        }

        binding.shareDetailsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                shareDriverDetailsDialog();
            }
        });
    }

    private void shareDriverDetailsDialog() {
        createProgressDialog();
        if (driverLists.isEmpty() || cab_type_list.isEmpty()) {
            getCabData();
        } else {
            showAssignDialog();
        }
    }

    private void createProgressDialog() {
        if (progressDialog == null) {
            progressDialog = new ProgressDialog(ChatDetailsPage.this);
            progressDialog.setTitle("Getting Data");
            progressDialog.setMessage("Please Wait...");
            progressDialog.setCancelable(false);
            progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);

        }
    }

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

    private void getCabData() {
        BaseUrl.showProgressDialog(progressDialog);
        cab_type_list.clear();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_vendor_cab", "anything");
        params.put("vendor_id", Constant.getString(ChatDetailsPage.this, Session.VENDOR_ID));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.CAB_LIST, params, new Response.Listener<JSONObject>() {

            @Override
            public void onResponse(JSONObject response) {
                Log.d(TAG, response.toString());

                try {
                    // BaseUrl.hideProgressDialog(progressDialog);
                    boolean status = response.getBoolean("status");
                    if (status) {
                        cab_type_list.clear();
                        //cabListAdapter.notifyDataSetChanged();
                        JSONArray jsonArray = response.getJSONArray("0");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            Log.e("TAG", "onSuccess: " + jsonObject);
                            CabListModel model = new CabListModel();
                            model.setId(jsonObject.getString("id"));
                            model.setCab_name(jsonObject.getString("cab_name"));
                            model.setType(jsonObject.getString("type"));
                            model.setRc_no(jsonObject.getString("rc_no"));
//                            model.setIns_number(jsonObject.getString("in_id"));

                            model.setRc_image(jsonObject.getString("rc_img"));
                            model.setRc_back(jsonObject.getString("rc_img_back"));
                            model.setCarfront(jsonObject.getString("cab_img"));
                            model.setCarback(jsonObject.getString("cab_back_img"));
                            cab_type_list.add(model);
                        }
                        getDriverData();
                        //cabListAdapter.notifyDataSetChanged();
                    } else {
                        BaseUrl.hideProgressDialog(progressDialog);
                        Constant.showToast(ChatDetailsPage.this, "You Have No Cab Add At least 1 Cab", 1);
                    }
                } catch (JSONException e) {
                    BaseUrl.hideProgressDialog(progressDialog);
                    e.printStackTrace();
//                    throw new RuntimeException(e);
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                VolleyLog.d("TAG", "Error: " + error.getMessage());
                BaseUrl.hideProgressDialog(progressDialog);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void getDriverData() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_vendor_driver", "anything");
        params.put("vendor_id", Constant.getString(ChatDetailsPage.this, Session.VENDOR_ID));
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.DRIVER_LIST_API, params, new Response.Listener<JSONObject>() {

            @Override
            public void onResponse(JSONObject response) {
                Log.d(TAG, response.toString());

                try {
                    boolean status = response.getBoolean("status");
                    if (status) {
                        driverLists.clear();
                        // driverAdapter.notifyDataSetChanged();
                        JSONArray jsonArray = response.getJSONArray("0");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            Log.e("TAG", "onSuccess: " + jsonObject);
                            DriverList model = new DriverList();
                            model.setId(jsonObject.getString("id"));
                            model.setContact(jsonObject.getString("contact"));
                            model.setAlternate_contact(jsonObject.getString("alternate_contact"));
                            model.setD_l_no(jsonObject.getString("d_l_no"));
                            model.setDriver_name(jsonObject.getString("driver_name"));
                            model.setVendor_id(jsonObject.getString("vendor_id"));

                            model.setDlimage(jsonObject.getString("dl_img"));
                            model.setAdharf(jsonObject.getString("aadhar_front"));
                            model.setAdharb(jsonObject.getString("aadhar_back"));
                            model.setSelfie(jsonObject.getString("picture"));
                            driverLists.add(model);
                        }
                        BaseUrl.hideProgressDialog(progressDialog);
                        showAssignDialog();
                        // driverAdapter.notifyDataSetChanged();
                    } else {
                        BaseUrl.hideProgressDialog(progressDialog);
                        Constant.showToast(ChatDetailsPage.this, "You Have No Driver Add At least 1 Driver", 1);
                    }
                } catch (JSONException e) {
                    BaseUrl.hideProgressDialog(progressDialog);
                    e.printStackTrace();
//                    throw new RuntimeException(e);
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                VolleyLog.d("TAG", "Error: " + error.getMessage());
                BaseUrl.hideProgressDialog(progressDialog);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void showAssignDialog() {
        Log.e(TAG, "showBlockDialog: dialog show");
        final Dialog dialog = new Dialog(ChatDetailsPage.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.assign_to_driver);
        Window window = dialog.getWindow();

        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);


        MaterialButton button = dialog.findViewById(R.id.assign_btn);
        button.setText("Share");
        Spinner driverSpiner = dialog.findViewById(R.id.driver_spinner);
        Spinner cabSpiner = dialog.findViewById(R.id.cab_spinner);
        ImageView cancel = dialog.findViewById(R.id.cancel_dialog);

        driverSpiner.setAdapter(new ArrayAdapter<DriverList>(ChatDetailsPage.this, R.layout.spinner_item, driverLists));
        driverSpiner.setSelection(0);

        cabSpiner.setAdapter(new ArrayAdapter<CabListModel>(ChatDetailsPage.this, R.layout.spinner_item, cab_type_list));
        cabSpiner.setSelection(0);

        driverSpiner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                driverPosition = position;

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        cabSpiner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                cabPostion = position;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        button.setOnClickListener(v -> {
            ArrayList<String> cabImages = new ArrayList<>();
            cabImages.add(BaseUrl.BASE_URL + cab_type_list.get(cabPostion).getRc_image());
            cabImages.add(BaseUrl.BASE_URL + cab_type_list.get(cabPostion).getRc_back());
            cabImages.add(BaseUrl.BASE_URL + cab_type_list.get(cabPostion).getCarfront());
            cabImages.add(BaseUrl.BASE_URL + cab_type_list.get(cabPostion).getCarback());

            String cabData = "Model: " + cab_type_list.get(cabPostion).getCab_name() + "\nType: " + cab_type_list.get(cabPostion).getType() +
                    "\nRc Number: " + cab_type_list.get(cabPostion).getRc_no();
            addMessageWithFiles(senderId, receiverId, bookingId, cabData, cabImages);

            ArrayList<String> driverImages = new ArrayList<>();
            driverImages.add(BaseUrl.BASE_URL + driverLists.get(driverPosition).getSelfie());
            driverImages.add(BaseUrl.BASE_URL + driverLists.get(driverPosition).getDlimage());
            driverImages.add(BaseUrl.BASE_URL + driverLists.get(driverPosition).getAdharf());
            driverImages.add(BaseUrl.BASE_URL + driverLists.get(driverPosition).getAdharb());

            String driverData = "Driver Name: " + driverLists.get(driverPosition).getDriver_name() + "\nContact Number: " + driverLists.get(driverPosition).getContact();
            addMessageWithFiles(senderId, receiverId, bookingId, driverData, driverImages);
            dialog.cancel();
            dialog.dismiss();
        });
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.cancel();
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    @Override
    public void onPayButtonClick(ChatItemModel chatItem) {
        chatItemForPayment = chatItem;
        assignBookingAmount = chatItem.getAssign_price();
        assignCommission = chatItem.getAssign_commission();
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("anything", "1");
        params.put("amount", chatItem.getAssign_price());
        Log.d(TAG, "PayButton Params" + params);

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.razorpayOrder, params, response -> {
            Log.d(TAG, "response" + response.toString());
            try {
                // Parse the response string into a JSONObject
                JSONObject responseObject = new JSONObject(String.valueOf(response));
                if (responseObject.getJSONObject("orders").has("error")){
                    Log.d(TAG, "attemptWallet response error");
                    Constant.showToast(ChatDetailsPage.this, "Server not responding, please try after some time", 1);
                    BaseUrl.transactionFailed(TAG, ChatDetailsPage.this, chatItem.getAssign_price(), "Cab Payment",
                            "razorpay key not working");
                    return;
                }

                boolean status = response.getBoolean("status");
                if (status) {

                    // Get the "orders" JSONObject from the response
                    JSONObject ordersObject = responseObject.getJSONObject("orders");

                    // Extract the "id" field from the "orders" object
                    String orderId = ordersObject.getString("id");
                    String amount = ordersObject.getString("amount");
                    GetApiKey(amount, chatItem.getBooking_id(), orderId);
                } else {
                    Constant.showToast(ChatDetailsPage.this, "Something went wrong... Please Try Again Later!", 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            VolleyLog.d("TAG", "Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new
                DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void GetApiKey(final String Amount, final String id, String orderId) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("anything", "anything");

        /////////GETTING RAZORPAY KEY/////////////
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.PAYMENT_METHOD, params, response -> {
            Log.d("TAG", "response" + response.toString());
            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    String rzr_pay_key = response.getString("msg");
                    if (rzr_pay_key.length() > 7) {
                        getPaymentMethod(Constant.getString(ChatDetailsPage.this, Session.FULL_NAME),
                                Amount,
                                Constant.getString(ChatDetailsPage.this, Session.EMAIL),
                                Constant.getString(ChatDetailsPage.this, Session.CONTACT),
                                rzr_pay_key,
                                "Payment to accept the booking Booking Id (" + id + ")", orderId);
                    } else Constant.showToast(ChatDetailsPage.this, "Something went wrong...", 1);
                } else {
                    Constant.showToast(ChatDetailsPage.this, "Something went wrong... Please Try Again Later!", 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            VolleyLog.d("TAG", "Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new
                DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void getPaymentMethod(String name, String amount, String email, String phone, String key, String description, String orderId) {
        final Checkout co = new Checkout();
        co.setKeyID(key);
        try {
            JSONObject options = new JSONObject();

            options.put("name", name);
            options.put("description", description);
            //You can omit the image option to fetch the image from dashboard
            options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.png");
            options.put("currency", "INR");

            options.put("amount", amount);
            options.put("order_id", orderId);

            JSONObject preFill = new JSONObject();

            preFill.put("email", email);

            preFill.put("contact", phone);

            options.put("prefill", preFill);

            co.open(ChatDetailsPage.this, options);

        } catch (Exception e) {
            Constant.showToast(this, "Error in payment: " + e.getMessage(), 1);
            e.printStackTrace();
        }
    }

    @Override
    public void onPaymentSuccess(String s) {
        try {
            AcceptBooking(bookingId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public void onPaymentError(int i, String s) {
        Constant.showToast(ChatDetailsPage.this, "Payment has been cancelled or failed ", 1);
        if (chatItemForPayment != null && chatItemForPayment.getAssign_price() != null && !chatItemForPayment.getAssign_price().isEmpty()) {
            BaseUrl.transactionFailed(TAG, ChatDetailsPage.this, chatItemForPayment.getAssign_price(), "Cab Payment", s);
        }
    }

    public void AcceptBooking(final String id) {
        createProgressDialog();
        progressDialog.setTitle("Updating Data");
        BaseUrl.showProgressDialog(progressDialog);

        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("updated_api_booking", "anything");
        params.put("update_booking", "upd");
        params.put("booking_id", id);
        params.put("vendor_id", Constant.getString(ChatDetailsPage.this, Session.VENDOR_ID));
        params.put("status", "confirmed");

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.BOOKING_API, params, response -> {
            Log.d(TAG, response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    updateBookingPrice(id, assignBookingAmount, assignCommission);
                    Constant.showToast(ChatDetailsPage.this, "Accept Successfully...", 1);
                    /*int UserAmount = Integer.parseInt(Constant.getString(ChatDetailsPage.this, Session.WALLET_AMOUNT));
//                        Log.e("TAG", "onResponse: " + UserAmount);
                    int balanceLeft = UserAmount - Integer.parseInt(adminCommission);
//                        Log.e("TAG", "onResponse: " + balanceLeft);
                    Constant.setString(ChatDetailsPage.this, Session.WALLET_AMOUNT, String.valueOf(balanceLeft));
                    Intent serviceIntent = new Intent(ChatDetailsPage.this, AddMoneyToWallet.class);
                    serviceIntent.putExtra("points", Constant.getString(ChatDetailsPage.this, Session.WALLET_AMOUNT));
                    serviceIntent.putExtra("action", "Admin Commission Amount for booking id: " + id);
                    serviceIntent.putExtra("txn_type", "debit");
                    serviceIntent.putExtra("txn_amount", adminCommission);
                    startService(serviceIntent);*/

                } else {
                    if (response.getString("message").equalsIgnoreCase("This Booking is Already Assign to Another Vendor")) {
                        Constant.showToast(ChatDetailsPage.this, response.getString("message"), 1);
                        return;
                    }
                    Constant.showToast(ChatDetailsPage.this, "Not Updated Try Again...", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
//            throw new RuntimeException(error);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    public void updateBookingPrice(String bookingId, String bookingPrice, String commission) {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("booking_id", bookingId);
        params.put("booking_amount", bookingPrice);
        params.put("vendor_commission", commission);

        Log.d(TAG, "AcceptBooking params: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.UPDATE_BOOKING_PRICE, params, response -> {
            Log.d(TAG, response.toString());
            try {
                hideProgressDialog();
                boolean status = response.getBoolean("status");
                if (status) {
                    Intent intent = new Intent(ChatDetailsPage.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                }
            } catch (JSONException e) {
                hideProgressDialog();
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            Log.d(TAG, "Volley Error: " + error.getMessage());
            hideProgressDialog();
//            throw new RuntimeException(error);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    @Override
    public void onBackPressed() {
        if (binding.viewImage.getVisibility() == View.VISIBLE) {
            binding.viewImage.setVisibility(View.GONE);
            binding.viewImageCrossIcon.setVisibility(View.GONE);
        } else {
            super.onBackPressed();
        }

    }
}