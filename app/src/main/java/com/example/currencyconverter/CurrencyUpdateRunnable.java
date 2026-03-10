package com.example.currencyconverter;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import android.view.PixelCopy;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Iterator;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class CurrencyUpdateRunnable implements Runnable{
    private static final String TAG = "CurrencyUpdate";
    private final Activity activity;
    private final ExchangeRateDatabase database;
    private final Runnable onFinished;

    public CurrencyUpdateRunnable(Activity activity, ExchangeRateDatabase database, Runnable onFinished) {
        this.activity = activity;
        this.database = database;
        this.onFinished = onFinished;
    }

    private static volatile boolean isUpdating = false;

    @Override
    public void run() {
        if (isUpdating) return;
        isUpdating = true;

        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url("https://www.floatrates.com/daily/eur.json").build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                isUpdating = false;
            }


            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        //----- toast -----
                        Toast.makeText(activity, "Currency rates updated", Toast.LENGTH_SHORT).show();
                        //----- notification -----
                        NotificationCompat.Builder builder = new NotificationCompat.Builder(activity, "currency_update_channel")
                                .setSmallIcon(R.drawable.ic_launcher_background)
                                .setContentTitle("Updated Currencies!")
                                .setContentText("Everything fresh...")
                                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

                        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(activity);

                        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS)
                                == PackageManager.PERMISSION_GRANTED) {
                            notificationManager.notify(1, builder.build());
                        }
                    }
                });

                try{
                    if(!response.isSuccessful()) return;
                    String jsonData = response.body().string();
                    JSONObject root = new JSONObject(jsonData);
                    Iterator<String> keys = root.keys();
                    while(keys.hasNext()){
                        String key = keys.next();
                        JSONObject currencyObject = root.getJSONObject(key);
                        String code = currencyObject.getString("code");
                        double rate = currencyObject.getDouble("rate");
                        database.setExchangeRate(code, rate);

                    }
                    database.saveRates(activity);

                } catch (JSONException e) {
                    Log.e(TAG, "update failed", e);
                } finally {
                    isUpdating = false;
                    activity.runOnUiThread(() -> {
                        if (onFinished != null) onFinished.run();


                    });
                }
            }
        });

    }








}
