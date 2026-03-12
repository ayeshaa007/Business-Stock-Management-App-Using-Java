package com.ayesha.stockwise.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;


import com.ayesha.stockwise.database.DatabaseHelper;
import com.ayesha.stockwise.models.Category;
import com.ayesha.stockwise.models.Product;

import java.util.ArrayList;
import java.util.List;
import com.ayesha.stockwise.R;

public class AddProductActivity extends AppCompatActivity {

    private EditText etName, etSku, etDescription, etPurchasePrice, etSellingPrice;
    private EditText etCurrentStock, etMinimumStock, etUnit;
    private Spinner spinnerCategory;
    private Button btnSave;
    private DatabaseHelper dbHelper;
    private List<Category> categories;
    private int productId = -1;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        dbHelper = DatabaseHelper.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Check mode
        productId = getIntent().getIntExtra("product_id", -1);
        isEditMode = "edit".equals(getIntent().getStringExtra("mode")) && productId != -1;

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(isEditMode ? "Edit Product" : "Add Product");
        }

        initViews();
        loadCategories();

        if (isEditMode) {
            loadProductData();
        }

        btnSave.setOnClickListener(v -> saveProduct());
    }

    private void initViews() {
        etName = findViewById(R.id.et_name);
        etSku = findViewById(R.id.et_sku);
        etDescription = findViewById(R.id.et_description);
        etPurchasePrice = findViewById(R.id.et_purchase_price);
        etSellingPrice = findViewById(R.id.et_selling_price);
        etCurrentStock = findViewById(R.id.et_current_stock);
        etMinimumStock = findViewById(R.id.et_minimum_stock);
        etUnit = findViewById(R.id.et_unit);
        spinnerCategory = findViewById(R.id.spinner_category);
        btnSave = findViewById(R.id.btn_save);
    }

    private void loadCategories() {
        categories = dbHelper.getAllCategories();
        List<String> categoryNames = new ArrayList<>();
        for (Category cat : categories) {
            categoryNames.add(cat.getName());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categoryNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void loadProductData() {
        Product product = dbHelper.getProductById(productId);
        if (product == null) return;

        etName.setText(product.getName());
        etSku.setText(product.getSku());
        etDescription.setText(product.getDescription());
        etPurchasePrice.setText(String.valueOf(product.getPurchasePrice()));
        etSellingPrice.setText(String.valueOf(product.getSellingPrice()));
        etCurrentStock.setText(String.valueOf(product.getCurrentStock()));
        etMinimumStock.setText(String.valueOf(product.getMinimumStock()));
        etUnit.setText(product.getUnit());

        // Set category spinner
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId() == product.getCategoryId()) {
                spinnerCategory.setSelection(i);
                break;
            }
        }
    }

    private void saveProduct() {
        if (!validateInputs()) return;

        Product product = new Product();
        product.setName(etName.getText().toString().trim());
        product.setSku(etSku.getText().toString().trim());
        product.setDescription(etDescription.getText().toString().trim());
        product.setPurchasePrice(Double.parseDouble(etPurchasePrice.getText().toString().trim()));
        product.setSellingPrice(Double.parseDouble(etSellingPrice.getText().toString().trim()));
        product.setCurrentStock(Integer.parseInt(etCurrentStock.getText().toString().trim()));
        product.setMinimumStock(Integer.parseInt(etMinimumStock.getText().toString().trim()));
        product.setUnit(etUnit.getText().toString().trim());

        int selectedCategoryIndex = spinnerCategory.getSelectedItemPosition();
        if (selectedCategoryIndex >= 0 && selectedCategoryIndex < categories.size()) {
            product.setCategoryId(categories.get(selectedCategoryIndex).getId());
        }

        if (isEditMode) {
            product.setId(productId);
            if (dbHelper.updateProduct(product)) {
                Toast.makeText(this, "Product updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update product.", Toast.LENGTH_SHORT).show();
            }
        } else {
            long result = dbHelper.addProduct(product);
            if (result != -1) {
                Toast.makeText(this, "Product added successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to add product. SKU may already exist.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private boolean validateInputs() {
        if (TextUtils.isEmpty(etName.getText())) {
            etName.setError("Product name is required");
            etName.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(etSku.getText())) {
            etSku.setError("SKU is required");
            etSku.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(etPurchasePrice.getText())) {
            etPurchasePrice.setError("Purchase price is required");
            etPurchasePrice.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(etSellingPrice.getText())) {
            etSellingPrice.setError("Selling price is required");
            etSellingPrice.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(etCurrentStock.getText())) {
            etCurrentStock.setError("Current stock is required");
            etCurrentStock.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(etMinimumStock.getText())) {
            etMinimumStock.setError("Minimum stock is required");
            etMinimumStock.requestFocus();
            return false;
        }
        if (categories.isEmpty()) {
            Toast.makeText(this, "Please add a category first.", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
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
