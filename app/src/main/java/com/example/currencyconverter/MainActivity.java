package com.example.currencyconverter;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {
    Spinner spinner;
    Spinner spinner2;
    ExchangeRateDatabase exchangeRateDatabase;
    String[] currencies;
    Button button;
    Toolbar toolbar;
    EditText editText;
    private static final int NOTIFICATION_PERMISSION_REQUEST_CODE = 101;


    private static final String PREFS_NAME = "currency_prefs";
    private static final String KEY_SOURCE_POS = "source_pos";
    private static final String KEY_TARGET_POS = "target_pos";
    private static final String KEY_VALUE = "entered_value";


    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //----- app bar -----
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        //----- spinners -----
        spinner = findViewById(R.id.spinner);
        spinner2 = findViewById(R.id.spinner2);

        //----- currency list -----
        //exchangeRateDatabase = new ExchangeRateDatabase();
        exchangeRateDatabase = ExchangeRateDatabase.getInstance();
        exchangeRateDatabase.loadRates(this);

        currencies = exchangeRateDatabase.getCurrencies();

        CurrencyItemAdapter adapter = new CurrencyItemAdapter(exchangeRateDatabase);

        spinner.setAdapter(adapter);
        spinner2.setAdapter(adapter);

        AdapterView.OnItemSelectedListener currencyListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = parent.getItemAtPosition(position).toString();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };

        spinner.setOnItemSelectedListener(currencyListener);
        spinner2.setOnItemSelectedListener(currencyListener);

        //----- button -----
        button = findViewById(R.id.button);
        button.setOnClickListener(v -> calculateCurrency());


        //----- store values -----
        editText = findViewById(R.id.editText);
        SharedPreferences prefs =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        int sourcePos = prefs.getInt(KEY_SOURCE_POS, 0);
        int targetPos = prefs.getInt(KEY_TARGET_POS, 0);
        String value = prefs.getString(KEY_VALUE, "");

        spinner.setSelection(sourcePos);
        spinner2.setSelection(targetPos);
        editText.setText(value);

        //----- worker update daily -----
        PeriodicWorkRequest currencyUpdateWork =
                new PeriodicWorkRequest.Builder(
                        CurrencyUpdateWorker.class,
                        24,
                        TimeUnit.HOURS
                ).build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "CurrencyUpdateWork",
                ExistingPeriodicWorkPolicy.KEEP,
                currencyUpdateWork
        );

        //----- notification -----
        checkNotificationPermission();
        createNotificationChannel(this);





    }

    //----- button calculate function -----
    public void calculateCurrency(){
        //----- input sum ediText-----
        EditText editText = findViewById(R.id.editText);
        String text = editText.getText().toString().trim();
        if (text.isEmpty()) return;
        double input_value = Double.parseDouble(text);

        //----- exchange -----
        String fromCurrency = spinner.getSelectedItem().toString();
        String toCurrency = spinner2.getSelectedItem().toString();
        double exchanged = exchangeRateDatabase.convert(input_value, fromCurrency, toCurrency);
        String result = String.format("%.2f", exchanged);

        //----- show result textView -----
        TextView textView3 = findViewById(R.id.textView3);
        textView3.setText(result);
    }
    //----- app bar -----
    @Override
    public boolean onCreateOptionsMenu(Menu menu){
        getMenuInflater().inflate(R.menu.my_menu, menu);
        MenuItem menuItem = menu.findItem(R.id.menu_currencyList);
        menuItem.setVisible(true);
        menuItem.setTitle("Currency List");


        menu.findItem(R.id.menu_currencyConverter).setVisible(false);
        menu.findItem(R.id.menu_refreshRates).setVisible(false);


        return true;
    }
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_currencyList) {
            startActivity(new Intent(this, CurrencyListActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    //----- store values -----
    @Override
    protected void onPause() {
        super.onPause();

        SharedPreferences prefs =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        SharedPreferences.Editor editor = prefs.edit();

        editor.putInt(KEY_SOURCE_POS, spinner.getSelectedItemPosition());
        editor.putInt(KEY_TARGET_POS, spinner2.getSelectedItemPosition());
        editor.putString(KEY_VALUE, editText.getText().toString());

        editor.apply();
    }


    //----- notifications -----
    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "currency_update_channel",
                    "Updated Currencies!",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Everything fresh...");

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_REQUEST_CODE
                );
            }
        }
    }



}