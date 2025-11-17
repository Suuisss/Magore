package com.example.magoze_app.ui.wallet;

import android.content.Context;
import android.graphics.Color; // Thêm import cho lớp Color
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

    public TransactionAdapter(@NonNull Context context, List<Transaction> transactions) {
        super(context, 0, transactions);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_transaction, parent, false);
        }

        Transaction transaction = getItem(position);

        TextView tvDescription = convertView.findViewById(R.id.tv_transaction_description);
        TextView tvDate = convertView.findViewById(R.id.tv_transaction_date);
        TextView tvAmount = convertView.findViewById(R.id.tv_transaction_amount);

        if (transaction != null) {
            tvDescription.setText(transaction.getDescription());

            if (transaction.getTimestamp() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                tvDate.setText(sdf.format(transaction.getTimestamp().toDate()));
            }

            double amount = transaction.getAmount();
            String formattedAmount = String.format(Locale.GERMANY, "%,.0fđ", Math.abs(amount));

            // SỬA ĐỔI: Dùng mã màu hex trực tiếp
            if (amount >= 0) {
                tvAmount.setText("+" + formattedAmount);
                tvAmount.setTextColor(Color.parseColor("#4CAF50"));
            } else {
                tvAmount.setText("-" + formattedAmount);
                tvAmount.setTextColor(Color.parseColor("#F44336"));
            }
        }

        return convertView;
    }
}
