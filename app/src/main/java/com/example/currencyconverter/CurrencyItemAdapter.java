package com.example.currencyconverter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;


public class CurrencyItemAdapter extends BaseAdapter {
    ExchangeRateDatabase rateDb;
    public CurrencyItemAdapter(ExchangeRateDatabase db) {
        rateDb = db;
    }
    @Override
    public int getCount() {
        return rateDb.getCurrencies().length;
    }

    @Override
    public Object getItem(int position) {
        return rateDb.getCurrencies()[position];
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Context context = parent.getContext();

        if (convertView == null) {
            convertView = View.inflate(context, R.layout.item_currency, null);
        }

        String currencyName = rateDb.getCurrencies()[position];

        ImageView imageViewFlag = convertView.findViewById(R.id.imageViewFlag);
        TextView textViewCurrency = convertView.findViewById(R.id.textViewCurrency);

        textViewCurrency.setText(currencyName);

        int resId = context.getResources().getIdentifier(
                "flag_" + currencyName.toLowerCase(),
                "drawable",
                context.getPackageName()
        );

        if (resId != 0) {
            imageViewFlag.setImageResource(resId);
        } else {
            imageViewFlag.setImageDrawable(null);
        }

        return convertView;



    }
}