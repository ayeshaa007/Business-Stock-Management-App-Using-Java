package com.ayesha.stockwise.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;

import com.ayesha.stockwise.R;
import com.ayesha.stockwise.database.DatabaseHelper;
import com.ayesha.stockwise.models.Product;
import com.ayesha.stockwise.models.StockTransaction;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExportReportsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView btnExportInventory, btnExportTransactions, btnExportSalesReport;
    private TextView tvExportStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_export_reports);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Export Reports");

        dbHelper = DatabaseHelper.getInstance(this);
        initViews();
        setupClickListeners();
    }

    private void initViews() {
        btnExportInventory    = findViewById(R.id.btn_export_inventory);
        btnExportTransactions = findViewById(R.id.btn_export_transactions);
        btnExportSalesReport  = findViewById(R.id.btn_export_sales);
        tvExportStatus        = findViewById(R.id.tv_export_status);
    }

    private void setupClickListeners() {
        btnExportInventory.setOnClickListener(v -> exportInventoryReport());
        btnExportTransactions.setOnClickListener(v -> exportTransactionsReport());
        btnExportSalesReport.setOnClickListener(v -> exportSalesReport());
    }

    // ─────────────────────────────────────────────────────────────
    //  EXPORT METHODS
    // ─────────────────────────────────────────────────────────────

    private void exportInventoryReport() {
        try {
            List<Product> products = dbHelper.getAllProducts();
            File file = createCSVFile("inventory_" + getCurrentDateTime() + ".csv");
            String currency = SettingsActivity.getCurrency(this);

            BufferedWriter writer = new BufferedWriter(new FileWriter(file));
            writer.write("Product Name,SKU,Category,Current Stock,Min Stock,"
                    + "Purchase Price (" + currency + "),Selling Price (" + currency + ")\n");

            for (Product p : products) {
                writer.write(String.format(Locale.US, "%s,%s,%s,%d,%d,%.2f,%.2f\n",
                        p.getName(), p.getSku(), p.getCategoryName(),
                        p.getCurrentStock(), p.getMinimumStock(),
                        p.getPurchasePrice(), p.getSellingPrice()));
            }
            writer.close();

            tvExportStatus.setText("✓ Inventory report exported successfully!");
            shareFile(file, "Inventory Report");

        } catch (IOException e) {
            showError(e);
        }
    }

    private void exportTransactionsReport() {
        try {
            List<StockTransaction> transactions = dbHelper.getAllTransactions();
            File file = createCSVFile("transactions_" + getCurrentDateTime() + ".csv");
            String currency = SettingsActivity.getCurrency(this);

            BufferedWriter writer = new BufferedWriter(new FileWriter(file));
            writer.write("Date,Product,Type,Quantity,"
                    + "Price Per Unit (" + currency + "),Total Value (" + currency + ")\n");

            for (StockTransaction t : transactions) {
                writer.write(String.format(Locale.US, "%s,%s,%s,%d,%.2f,%.2f\n",
                        t.getTransactionDate(), t.getProductName(),
                        t.isStockIn() ? "IN" : "OUT",
                        t.getQuantity(), t.getPricePerUnit(), t.getTotalValue()));
            }
            writer.close();

            tvExportStatus.setText("✓ Transactions report exported successfully!");
            shareFile(file, "Transactions Report");

        } catch (IOException e) {
            showError(e);
        }
    }

    private void exportSalesReport() {
        try {
            List<Product> products = dbHelper.getAllProducts();
            File file = createCSVFile("sales_report_" + getCurrentDateTime() + ".csv");
            String currency = SettingsActivity.getCurrency(this);

            BufferedWriter writer = new BufferedWriter(new FileWriter(file));
            writer.write("Product,Current Stock,"
                    + "Potential Revenue (" + currency + "),"
                    + "Profit/Loss (" + currency + ")\n");

            for (Product p : products) {
                double revenue = p.getCurrentStock() * p.getSellingPrice();
                double cost    = p.getCurrentStock() * p.getPurchasePrice();
                writer.write(String.format(Locale.US, "%s,%d,%.2f,%.2f\n",
                        p.getName(), p.getCurrentStock(), revenue, revenue - cost));
            }
            writer.close();

            tvExportStatus.setText("✓ Sales report exported successfully!");
            shareFile(file, "Sales Report");

        } catch (IOException e) {
            showError(e);
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  SHARE — opens native Android share sheet (WhatsApp, Gmail,
    //  Google Drive, Bluetooth, etc.)
    // ─────────────────────────────────────────────────────────────
    private void shareFile(File file, String reportName) {
        try {
            Uri fileUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    file
            );

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/csv");
            shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "StockWise " + reportName);
            shareIntent.putExtra(Intent.EXTRA_TEXT,
                    "StockWise " + reportName + " — exported on " + getCurrentDateReadable());
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(shareIntent, "Share " + reportName + " via"));

        } catch (Exception e) {
            // Fallback if FileProvider fails — just show path
            Toast.makeText(this,
                    "Saved to: " + file.getAbsolutePath(),
                    Toast.LENGTH_LONG).show();
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  HELPERS
    // ─────────────────────────────────────────────────────────────
    private void showError(IOException e) {
        tvExportStatus.setText("✗ Export failed — " + e.getMessage());
        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
    }

    private File createCSVFile(String fileName) throws IOException {
        File directory = new File(getExternalFilesDir(null), "StockWiseReports");
        if (!directory.exists()) directory.mkdirs();
        return new File(directory, fileName);
    }

    private String getCurrentDateTime() {
        return new SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.US).format(new Date());
    }

    private String getCurrentDateReadable() {
        return new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(new Date());
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}