package com.example.currencyconverter;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import org.json.JSONObject;
import java.io.IOException;
import java.util.Iterator;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class CurrencyUpdateWorker extends Worker {

    private static final String TAG = "CurrencyUpdateWorker";

    public CurrencyUpdateWorker(
            @NonNull Context context,
            @NonNull WorkerParameters params
    ) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {

        ExchangeRateDatabase database = ExchangeRateDatabase.getInstance();
        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url("https://www.floatrates.com/daily/eur.json")
                .build();

        try {
            Response response = client.newCall(request).execute();
            if (!response.isSuccessful()) return Result.retry();

            String jsonData = response.body().string();
            JSONObject root = new JSONObject(jsonData);

            Iterator<String> keys = root.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                JSONObject currencyObject = root.getJSONObject(key);
                String code = currencyObject.getString("code");
                double rate = currencyObject.getDouble("rate");

                database.setExchangeRate(code, rate);
            }

            database.setExchangeRate("EUR", 1.0);
            database.saveRates(getApplicationContext());

            Log.d(TAG, "Currency rates updated successfully");

            response.close();
            return Result.success();

        } catch (Exception e) {
            Log.e(TAG, "Currency update failed", e);
            return Result.retry();
        }
    }
}
