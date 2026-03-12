package com.ayesha.stockwise.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import com.ayesha.stockwise.R;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;


import com.ayesha.stockwise.database.DatabaseHelper;
import com.ayesha.stockwise.models.Product;
import com.ayesha.stockwise.models.StockTransaction;

import android.content.Intent;
import android.graphics.Color;

import androidx.cardview.widget.CardView;
import java.util.List;
import java.util.Locale;



public class ReportsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView tvTotalProducts, tvTotalCategories, tvLowStockCount;
    private TextView tvTotalStockValue, tvTotalSellingValue, tvPotentialProfit;
    private TextView tvTotalTransactions, tvTotalStockIn, tvTotalStockOut;
    private TextView tvStockInValue, tvStockOutValue;
    private TextView tvProfitLabel, tvRealizedProfit, tvRealizedLabel;
    private CardView cardExport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        dbHelper = DatabaseHelper.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Reports & Analytics");
        }

        initViews();
        loadReportData();
    }

    private void initViews() {
        tvTotalProducts = findViewById(R.id.tv_total_products);
        tvTotalCategories = findViewById(R.id.tv_total_categories);
        tvLowStockCount = findViewById(R.id.tv_low_stock_count);
        tvTotalStockValue = findViewById(R.id.tv_total_stock_value);
        tvTotalSellingValue = findViewById(R.id.tv_total_selling_value);
        tvPotentialProfit = findViewById(R.id.tv_potential_profit);
        tvTotalTransactions = findViewById(R.id.tv_total_transactions);
        tvTotalStockIn = findViewById(R.id.tv_total_stock_in);
        tvTotalStockOut = findViewById(R.id.tv_total_stock_out);
        tvStockInValue = findViewById(R.id.tv_stock_in_value);
        tvStockOutValue = findViewById(R.id.tv_stock_out_value);
        tvProfitLabel    = findViewById(R.id.tv_profit_label);
        tvRealizedProfit = findViewById(R.id.tv_realized_profit);
        tvRealizedLabel  = findViewById(R.id.tv_realized_label);
        cardExport       = findViewById(R.id.card_export);
    }

    private void loadReportData() {
        // Inventory summary
        tvTotalProducts.setText(String.valueOf(dbHelper.getTotalProducts()));
        tvTotalCategories.setText(String.valueOf(dbHelper.getTotalCategories()));
        tvLowStockCount.setText(String.valueOf(dbHelper.getLowStockCount()));

        // Stock valuation
        List<Product> products = dbHelper.getAllProducts();
        double totalPurchaseValue = 0;
        double totalSellingValue = 0;
        for (Product p : products) {
            totalPurchaseValue += p.getCurrentStock() * p.getPurchasePrice();
            totalSellingValue += p.getCurrentStock() * p.getSellingPrice();
        }
        double potentialProfit = totalSellingValue - totalPurchaseValue;

        String currency = com.ayesha.stockwise.activities.SettingsActivity.getCurrency(this);
        tvTotalStockValue.setText(currency + String.format(Locale.US, "%.2f", totalPurchaseValue));
        tvTotalSellingValue.setText(currency + String.format(Locale.US, "%.2f", totalSellingValue));

        // Dynamic profit OR loss label + colour
        if (potentialProfit >= 0) {
            tvProfitLabel.setText("Potential Profit");
            tvPotentialProfit.setTextColor(Color.parseColor("#2E7D32")); // green
            tvPotentialProfit.setText(currency + String.format(Locale.US, "%.2f", potentialProfit));
        } else {
            tvProfitLabel.setText("Potential Loss");
            tvPotentialProfit.setTextColor(Color.parseColor("#C62828")); // red
            tvPotentialProfit.setText("-" + currency + String.format(Locale.US, "%.2f", Math.abs(potentialProfit)));
        }

        // Transaction summary
        List<StockTransaction> transactions = dbHelper.getAllTransactions();
        int stockInCount = 0, stockOutCount = 0;
        double stockInValue = 0, stockOutValue = 0;
        for (StockTransaction t : transactions) {
            if (t.isStockIn()) {
                stockInCount++;
                stockInValue += t.getTotalValue();
            } else {
                stockOutCount++;
                stockOutValue += t.getTotalValue();
            }
        }

        tvTotalTransactions.setText(String.valueOf(transactions.size()));
        tvTotalStockIn.setText(String.valueOf(stockInCount));
        tvTotalStockOut.setText(String.valueOf(stockOutCount));
        tvStockInValue.setText(currency + String.format(Locale.US, "%.2f", stockInValue));
        tvStockOutValue.setText(currency + String.format(Locale.US, "%.2f", stockOutValue));

        // Realized profit = sum of (selling_price - purchase_price) * qty for all Stock OUT
        double realizedProfit = 0;
        for (StockTransaction t : transactions) {
            if (!t.isStockIn()) {
                realizedProfit += t.getProfit();
            }
        }

        tvRealizedLabel.setText(realizedProfit >= 0 ? "Realized Profit (from sales)" : "Realized Loss (from sales)");
        tvRealizedProfit.setTextColor(Color.parseColor(realizedProfit >= 0 ? "#2E7D32" : "#C62828"));
        if (realizedProfit >= 0) {
            tvRealizedProfit.setText(currency + String.format(Locale.US, "%.2f", realizedProfit));
        } else {
            tvRealizedProfit.setText("-" + currency + String.format(Locale.US, "%.2f", Math.abs(realizedProfit)));
        }

        // Wire export button
        cardExport.setOnClickListener(v ->
                startActivity(new Intent(this, ExportReportsActivity.class)));
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}