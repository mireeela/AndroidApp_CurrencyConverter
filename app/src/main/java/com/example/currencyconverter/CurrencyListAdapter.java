package com.example.currencyconverter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

public class CurrencyListAdapter extends BaseAdapter {
    private List<String> currencies;
    private ExchangeRateDatabase database;
    public CurrencyListAdapter(List<String> currencies,
                                   ExchangeRateDatabase database) {
        this.currencies = currencies;
        this.database = database;
    }

    @Override
    public int getCount() {
        return currencies.size();
    }

    @Override
    public Object getItem(int position) {
        return currencies.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View view, ViewGroup parent) {
        Context context = parent.getContext();
        if (view == null) {
            LayoutInflater inflater =
                    (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            view = inflater.inflate(R.layout.adapter_currency_list, parent, false);
        }
        String currency = currencies.get(position);

        TextView textCurrency = view.findViewById(R.id.textCurrency);
        TextView textRate = view.findViewById(R.id.textRate);

        double rate = database.getExchangeRate(currency);

        textCurrency.setText(currency);
        textRate.setText("1 EUR = " + String.format("%.2f", rate));

        return view;

    }
}
