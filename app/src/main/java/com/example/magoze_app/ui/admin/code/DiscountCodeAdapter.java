package com.example.magoze_app.ui.admin.code;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.model.DiscountCode;

import java.util.List;

public class DiscountCodeAdapter extends RecyclerView.Adapter<DiscountCodeAdapter.DiscountCodeViewHolder> {

    private final Context context;
    private final List<DiscountCode> discountCodeList;
    private final OnEditClickListener listener;

    public interface OnEditClickListener {
        void onEditClick(DiscountCode discountCode);
    }

    public DiscountCodeAdapter(Context context, List<DiscountCode> discountCodeList, OnEditClickListener listener) {
        this.context = context;
        this.discountCodeList = discountCodeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DiscountCodeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_discount_code, parent, false);
        return new DiscountCodeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DiscountCodeViewHolder holder, int position) {
        DiscountCode discountCode = discountCodeList.get(position);
        holder.tvDiscountName.setText(discountCode.getName());
        holder.ivEditDiscount.setOnClickListener(v -> listener.onEditClick(discountCode));
    }

    @Override
    public int getItemCount() {
        return discountCodeList.size();
    }

    static class DiscountCodeViewHolder extends RecyclerView.ViewHolder {
        TextView tvDiscountName;
        ImageView ivEditDiscount;

        public DiscountCodeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDiscountName = itemView.findViewById(R.id.tv_discount_name);
            ivEditDiscount = itemView.findViewById(R.id.iv_edit_discount);
        }
    }
}
