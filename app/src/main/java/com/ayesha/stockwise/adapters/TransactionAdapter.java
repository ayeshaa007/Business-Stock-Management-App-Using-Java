package com.ayesha.stockwise.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;


import com.ayesha.stockwise.models.StockTransaction;
import com.ayesha.stockwise.R;
import com.ayesha.stockwise.activities.SettingsActivity;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;



public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private Context context;
    private List<StockTransaction> transactions = new ArrayList<>();

    public TransactionAdapter(Context context) {
        this.context = context;
    }

    public void setTransactions(List<StockTransaction> transactions) {
        this.transactions = transactions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        StockTransaction transaction = transactions.get(position);

        String currency = SettingsActivity.getCurrency(context);

        holder.tvProductName.setText(transaction.getProductName());
        holder.tvProductSku.setText(transaction.getProductSku() != null ? "SKU: " + transaction.getProductSku() : "");
        holder.tvDate.setText(transaction.getTransactionDate());
        holder.tvQuantity.setText((transaction.isStockIn() ? "+" : "-") + transaction.getQuantity() + " units");
        holder.tvStockChange.setText(transaction.getStockBefore() + " → " + transaction.getStockAfter());

        if (transaction.isStockIn()) {
            // Stock IN = asset acquired — show cost
            double cost = transaction.getCost();
            holder.tvTotalValue.setText("Cost: " + currency + String.format(Locale.US, "%.2f", cost));
            holder.tvTotalValue.setTextColor(Color.parseColor("#E65100"));

            holder.tvType.setText("STOCK IN");
            holder.tvType.setBackgroundColor(ContextCompat.getColor(context, R.color.green));
            holder.tvQuantity.setTextColor(ContextCompat.getColor(context, R.color.green));

            // Show asset badge
            holder.tvProfitLoss.setVisibility(View.VISIBLE);
            holder.tvProfitLoss.setText("ASSET");
            holder.tvProfitLoss.setBackgroundColor(Color.parseColor("#1565C0"));
            holder.tvProfitLoss.setTextColor(Color.WHITE);

        } else {
            // Stock OUT = sale — show revenue + profit or loss
            double revenue = transaction.getRevenue();
            double profit  = transaction.getProfit();

            holder.tvTotalValue.setText("Revenue: " + currency + String.format(Locale.US, "%.2f", revenue));
            holder.tvTotalValue.setTextColor(Color.parseColor("#1565C0"));

            holder.tvType.setText("STOCK OUT");
            holder.tvType.setBackgroundColor(ContextCompat.getColor(context, R.color.red));
            holder.tvQuantity.setTextColor(ContextCompat.getColor(context, R.color.red));

            // Show profit or loss badge
            holder.tvProfitLoss.setVisibility(View.VISIBLE);
            if (profit >= 0) {
                holder.tvProfitLoss.setText("+" + currency + String.format(Locale.US, "%.2f", profit) + " PROFIT");
                holder.tvProfitLoss.setBackgroundColor(Color.parseColor("#2E7D32"));
            } else {
                holder.tvProfitLoss.setText(currency + String.format(Locale.US, "%.2f", profit) + " LOSS");
                holder.tvProfitLoss.setBackgroundColor(Color.parseColor("#C62828"));
            }
            holder.tvProfitLoss.setTextColor(Color.WHITE);
        }

        if (transaction.getNotes() != null && !transaction.getNotes().isEmpty()) {
            holder.tvNotes.setVisibility(View.VISIBLE);
            holder.tvNotes.setText("Note: " + transaction.getNotes());
        } else {
            holder.tvNotes.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvProductSku, tvType, tvDate, tvQuantity, tvStockChange, tvTotalValue, tvNotes, tvProfitLoss;

        TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tv_product_name);
            tvProductSku = itemView.findViewById(R.id.tv_product_sku);
            tvType = itemView.findViewById(R.id.tv_transaction_type);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvQuantity = itemView.findViewById(R.id.tv_quantity);
            tvStockChange = itemView.findViewById(R.id.tv_stock_change);
            tvTotalValue = itemView.findViewById(R.id.tv_total_value);
            tvNotes = itemView.findViewById(R.id.tv_notes);
            tvProfitLoss = itemView.findViewById(R.id.tv_profit_loss);
        }
    }
}