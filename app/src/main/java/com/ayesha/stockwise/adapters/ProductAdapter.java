package com.ayesha.stockwise.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;


import com.ayesha.stockwise.models.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import com.ayesha.stockwise.R;
import com.ayesha.stockwise.activities.SettingsActivity;


public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private Context context;
    private List<Product> products = new ArrayList<>();
    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
        void onStockUpdate(Product product);
        void onDeleteProduct(Product product);
    }

    public ProductAdapter(Context context, OnProductClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);

        holder.tvName.setText(product.getName());
        holder.tvSku.setText("SKU: " + product.getSku());
        holder.tvCategory.setText(product.getCategoryName() != null ? product.getCategoryName() : "Uncategorized");
        holder.tvStock.setText(product.getCurrentStock() + " " + product.getUnit());
        String currency = SettingsActivity.getCurrency(context);
        if (holder.tvPurchasePrice != null)
            holder.tvPurchasePrice.setText(currency + String.format(Locale.US, "%.2f", product.getPurchasePrice()));
        if (holder.tvSellingPrice != null)
            holder.tvSellingPrice.setText(currency + String.format(Locale.US, "%.2f", product.getSellingPrice()));

        // Stock status color
        if (product.isLowStock()) {
            holder.tvStock.setTextColor(ContextCompat.getColor(context, R.color.red));
            holder.tvStockStatus.setText("LOW STOCK");
            holder.tvStockStatus.setTextColor(android.graphics.Color.WHITE);
            holder.tvStockStatus.setVisibility(View.VISIBLE);
        } else {
            holder.tvStock.setTextColor(ContextCompat.getColor(context, R.color.green));
            holder.tvStockStatus.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> listener.onProductClick(product));
        holder.btnStockUpdate.setOnClickListener(v -> listener.onStockUpdate(product));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteProduct(product));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvSku, tvCategory, tvStock, tvPrice, tvStockStatus;
        TextView tvPurchasePrice, tvSellingPrice;
        ImageButton btnStockUpdate, btnDelete;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_product_name);
            tvSku = itemView.findViewById(R.id.tv_product_sku);
            tvCategory = itemView.findViewById(R.id.tv_product_category);
            tvStock = itemView.findViewById(R.id.tv_product_stock);
            tvPrice         = itemView.findViewById(R.id.tv_product_price);
            tvPurchasePrice = itemView.findViewById(R.id.tv_purchase_price);
            tvSellingPrice  = itemView.findViewById(R.id.tv_selling_price);
            tvStockStatus = itemView.findViewById(R.id.tv_stock_status);
            btnStockUpdate = itemView.findViewById(R.id.btn_stock_update);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}