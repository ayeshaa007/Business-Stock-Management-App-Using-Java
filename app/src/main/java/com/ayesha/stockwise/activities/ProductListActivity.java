package com.ayesha.stockwise.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ayesha.stockwise.R;
import com.ayesha.stockwise.adapters.ProductAdapter;
import com.ayesha.stockwise.database.DatabaseHelper;
import com.ayesha.stockwise.models.Product;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;


public class ProductListActivity extends AppCompatActivity implements ProductAdapter.OnProductClickListener {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private DatabaseHelper dbHelper;
    private EditText etSearch;
    private TextView tvEmpty;
    private FloatingActionButton fabAddProduct;
    private List<Product> productList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Products");
        }

        dbHelper = DatabaseHelper.getInstance(this);
        initViews();
        setupRecyclerView();
        setupSearch();
        loadProducts();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recycler_view);
        etSearch = findViewById(R.id.et_search);
        tvEmpty = findViewById(R.id.tv_empty);
        fabAddProduct = findViewById(R.id.fab_add_product);
        fabAddProduct.setOnClickListener(v ->
                startActivity(new Intent(this, AddProductActivity.class)));
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter(this, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    loadProducts();
                } else {
                    List<Product> filtered = dbHelper.searchProducts(query);
                    updateList(filtered);
                }
            }
        });
    }

    private void loadProducts() {
        productList = dbHelper.getAllProducts();
        updateList(productList);
    }

    private void updateList(List<Product> products) {
        adapter.setProducts(products);
        tvEmpty.setVisibility(products.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(products.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onProductClick(Product product) {
        Intent intent = new Intent(this, AddProductActivity.class);
        intent.putExtra("product_id", product.getId());
        intent.putExtra("mode", "edit");
        startActivity(intent);
    }

    @Override
    public void onStockUpdate(Product product) {
        Intent intent = new Intent(this, StockUpdateActivity.class);
        intent.putExtra("product_id", product.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteProduct(Product product) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Product")
                .setMessage("Are you sure you want to delete \"" + product.getName() + "\"? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteProduct(product.getId())) {
                        loadProducts();
                        android.widget.Toast.makeText(this, "Product deleted successfully", android.widget.Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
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
