package com.example.currencyconverter;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class CurrencyListActivity extends AppCompatActivity {

    public ListView listView;
    ExchangeRateDatabase exchangeRateDatabase;
    Toolbar toolbar;
    CurrencyListAdapter adapter;
    String[] currencyArray;
    List<String> currencyList;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_currency_list);

        listView = findViewById(R.id.listView);
        //exchangeRateDatabase = new ExchangeRateDatabase();
        exchangeRateDatabase = ExchangeRateDatabase.getInstance();
        exchangeRateDatabase.loadRates(this);

        currencyArray = exchangeRateDatabase.getCurrencies();
        currencyList = new ArrayList<>(Arrays.asList(currencyArray));

        adapter = new CurrencyListAdapter(currencyList, exchangeRateDatabase);

        listView.setAdapter(adapter);


        //----- app bar -----
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        //----- maps -----
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                showMap(parent, position);
            }
        });



    }

    //----- app bar -----
    @Override
    public boolean onCreateOptionsMenu(Menu menu){
        getMenuInflater().inflate(R.menu.my_menu, menu);
        MenuItem menuItem = menu.findItem(R.id.menu_currencyConverter);
        menuItem.setTitle("Currency Converter");
        MenuItem menuItem2 = menu.findItem(R.id.menu_refreshRates);
        menuItem2.setTitle("Refresh Rates");

        menuItem.setVisible(true);
        menuItem2.setVisible(true);

        menu.findItem(R.id.menu_currencyList).setVisible(false);

        return true;
    }
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_currencyConverter) {
            startActivity(new Intent(this, MainActivity.class));
            return true;
        } else if (item.getItemId() == R.id.menu_refreshRates) {

            CurrencyUpdateRunnable runnable = new CurrencyUpdateRunnable(
                    this,
                    exchangeRateDatabase,
                    () -> adapter.notifyDataSetChanged()

            );
           //runnable.run();
           new Thread(runnable).start();

            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    //----- maps -----
    public void showMap(AdapterView<?> parent, int position){
        String currency = (String) parent.getItemAtPosition(position);
        String capital = exchangeRateDatabase.getCapital(currency);

        if (capital != null) {
            Uri uri = Uri.parse("geo:0,0?q=" + Uri.encode(capital));
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
        }
    }





}

