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

    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public TransactionAdapter(@NonNull Context context, @NonNull List<Transaction> transactions) {
        super(context, 0, transactions);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_transaction, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Transaction transaction = getItem(position);
        if (transaction != null) {
            holder.bind(transaction);
        }

        return convertView;
    }

    private class ViewHolder {
        TextView tvDescription;
        TextView tvDate;
        TextView tvAmount;

        ViewHolder(View view) {
            tvDescription = view.findViewById(R.id.tv_transaction_description);
            tvDate = view.findViewById(R.id.tv_transaction_date);
            tvAmount = view.findViewById(R.id.tv_transaction_amount);
        }

        void bind(Transaction transaction) {
            tvDescription.setText(transaction.getDescription());

            if (transaction.getTimestamp() != null) {
                tvDate.setText(sdf.format(transaction.getTimestamp().toDate()));
            } else {
                tvDate.setText("-");
            }

            double amount = transaction.getAmount();
            String formattedAmount = String.format(Locale.GERMANY, "%,.0fđ", Math.abs(amount));

            if (amount >= 0) {
                tvAmount.setText("+" + formattedAmount);
                tvAmount.setTextColor(Color.parseColor("#4CAF50")); // xanh
            } else {
                tvAmount.setText("-" + formattedAmount);
                tvAmount.setTextColor(Color.parseColor("#F44336")); // đỏ
            }
        }
    }
}
