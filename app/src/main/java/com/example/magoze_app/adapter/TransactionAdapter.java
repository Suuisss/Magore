package com.example.magoze_app.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.magoze_app.R;
import com.example.magoze_app.model.Transaction;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends ArrayAdapter<Transaction> {

    public TransactionAdapter(@NonNull Context context, @NonNull List<Transaction> objects) {
        super(context, 0, objects);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_transaction, parent, false);
        }

        Transaction transaction = getItem(position);

        TextView tvType = convertView.findViewById(R.id.tv_transaction_type);
        TextView tvDetail = convertView.findViewById(R.id.tv_transaction_detail);
        TextView tvTimestamp = convertView.findViewById(R.id.tv_transaction_timestamp);
        TextView tvAmount = convertView.findViewById(R.id.tv_transaction_amount);

        if (transaction != null) {
            tvType.setText(transaction.getType());
            tvDetail.setText(transaction.getDetail());

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault());
            tvTimestamp.setText(sdf.format(transaction.getTimestamp()));

            if (transaction.getAmount() >= 0) {
                tvAmount.setText(String.format(Locale.GERMANY, "+%,.0fđ", transaction.getAmount()));
                tvAmount.setTextColor(Color.GREEN);
            } else {
                tvAmount.setText(String.format(Locale.GERMANY, "%,.0fđ", transaction.getAmount()));
                tvAmount.setTextColor(Color.RED);
            }
        }

        return convertView;
    }
}
