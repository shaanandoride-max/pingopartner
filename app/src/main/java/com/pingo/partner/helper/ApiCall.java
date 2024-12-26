package com.pingo.partner.helper;

import static com.pingo.partner.helper.Constant.OKK_HTTP_TIMEOUT;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ApiCall {
    //GET network request
    public static OkHttpClient client;

    //POST network request
    public static String POST(String url, RequestBody body) throws IOException {
        Request request = new Request.Builder()
                .head()
                .url(url)
                .header("Accept-Encoding", "identity")
                .addHeader("Connection", "close")
                .post(body)
                .build();
        Response response = getClient().newCall(request).execute();
        return response.body().string();
    }


    public static synchronized OkHttpClient getClient() {
        if (client == null) {
            client = new OkHttpClient.Builder()
                    .callTimeout(OKK_HTTP_TIMEOUT, TimeUnit.SECONDS)
                    .readTimeout(OKK_HTTP_TIMEOUT, TimeUnit.SECONDS)
                    .writeTimeout(OKK_HTTP_TIMEOUT, TimeUnit.SECONDS)
                    .connectTimeout(OKK_HTTP_TIMEOUT, TimeUnit.SECONDS)
                    .retryOnConnectionFailure(true)
                    .build();
        }
        return client;
    }
}
