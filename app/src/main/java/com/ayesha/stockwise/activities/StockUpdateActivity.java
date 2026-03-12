package com.ayesha.stockwise.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;


import com.ayesha.stockwise.database.DatabaseHelper;
import com.ayesha.stockwise.models.Product;

import java.util.ArrayList;
import java.util.List;
import com.ayesha.stockwise.R;
import com.ayesha.stockwise.models.StockTransaction;


public class StockUpdateActivity extends AppCompatActivity {

    private Spinner spinnerProduct;
    private RadioGroup rgTransactionType;
    private RadioButton rbStockIn, rbStockOut;
    private EditText etQuantity, etPricePerUnit, etNotes;
    private TextView tvCurrentStock, tvProductSku, tvCurrentStockLabel;
    private Button btnUpdate;
    private DatabaseHelper dbHelper;
    private List<Product> products;
    private int preselectedProductId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock_update);

        dbHelper = DatabaseHelper.getInstance(this);
        preselectedProductId = getIntent().getIntExtra("product_id", -1);
        String transactionType = getIntent().getStringExtra("transaction_type");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Stock Update");
        }

        initViews();
        loadProducts();

        if ("OUT".equals(transactionType)) {
            rbStockOut.setChecked(true);
        } else {
            rbStockIn.setChecked(true);
        }

        spinnerProduct.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                updateProductInfo(position);
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        btnUpdate.setOnClickListener(v -> processStockUpdate());
    }

    private void initViews() {
        spinnerProduct = findViewById(R.id.spinner_product);
        rgTransactionType = findViewById(R.id.rg_transaction_type);
        rbStockIn = findViewById(R.id.rb_stock_in);
        rbStockOut = findViewById(R.id.rb_stock_out);
        etQuantity = findViewById(R.id.et_quantity);
        etPricePerUnit = findViewById(R.id.et_price_per_unit);
        etNotes = findViewById(R.id.et_notes);
        tvCurrentStock = findViewById(R.id.tv_current_stock);
        tvProductSku = findViewById(R.id.tv_product_sku);
        tvCurrentStockLabel = findViewById(R.id.tv_current_stock_label);
        btnUpdate = findViewById(R.id.btn_update);
    }

    private void loadProducts() {
        products = dbHelper.getAllProducts();
        List<String> productNames = new ArrayList<>();
        int preselectedIndex = 0;
        for (int i = 0; i < products.size(); i++) {
            productNames.add(products.get(i).getName());
            if (products.get(i).getId() == preselectedProductId) {
                preselectedIndex = i;
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, productNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProduct.setAdapter(adapter);

        if (preselectedProductId != -1 && preselectedIndex >= 0) {
            spinnerProduct.setSelection(preselectedIndex);
        }
    }

    private void updateProductInfo(int position) {
        if (position < 0 || position >= products.size()) return;
        Product product = products.get(position);
        tvCurrentStock.setText(product.getCurrentStock() + " " + product.getUnit());
        tvProductSku.setText("SKU: " + product.getSku());
        etPricePerUnit.setText(String.valueOf(product.getPurchasePrice()));
    }

    private void processStockUpdate() {
        int selectedIndex = spinnerProduct.getSelectedItemPosition();
        if (selectedIndex < 0 || selectedIndex >= products.size()) {
            Toast.makeText(this, "Please select a product", Toast.LENGTH_SHORT).show();
            return;
        }

        String quantityStr = etQuantity.getText().toString().trim();
        if (TextUtils.isEmpty(quantityStr)) {
            etQuantity.setError("Quantity is required");
            etQuantity.requestFocus();
            return;
        }

        int quantity = Integer.parseInt(quantityStr);
        if (quantity <= 0) {
            etQuantity.setError("Quantity must be greater than 0");
            etQuantity.requestFocus();
            return;
        }

        Product product = products.get(selectedIndex);
        String transactionType = rbStockIn.isChecked() ? "IN" : "OUT";

        if ("OUT".equals(transactionType) && quantity > product.getCurrentStock()) {
            Toast.makeText(this,
                    "Insufficient stock! Available: " + product.getCurrentStock(),
                    Toast.LENGTH_LONG).show();
            return;
        }

        double pricePerUnit = 0;
        String priceStr = etPricePerUnit.getText().toString().trim();
        if (!TextUtils.isEmpty(priceStr)) {
            pricePerUnit = Double.parseDouble(priceStr);
        }

        int stockAfter = "IN".equals(transactionType) ?
                product.getCurrentStock() + quantity :
                product.getCurrentStock() - quantity;

        StockTransaction transaction = new StockTransaction(
                product.getId(), transactionType, quantity, pricePerUnit,
                etNotes.getText().toString().trim(),
                product.getCurrentStock(), stockAfter);

        long result = dbHelper.addTransaction(transaction);
        if (result != -1) {
            String msg = "IN".equals(transactionType) ?
                    "Stock added successfully! New stock: " + stockAfter :
                    "Stock removed successfully! New stock: " + stockAfter;
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update stock.", Toast.LENGTH_SHORT).show();
        }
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
