package com.ayesha.stockwise.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.ayesha.stockwise.adapters.ProductAdapter;
import com.ayesha.stockwise.database.DatabaseHelper;
import com.ayesha.stockwise.models.Product;

import java.util.List;
import com.ayesha.stockwise.R;


public class LowStockActivity extends AppCompatActivity implements ProductAdapter.OnProductClickListener {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private DatabaseHelper dbHelper;
    private TextView tvEmpty, tvCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_low_stock);

        dbHelper = DatabaseHelper.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Low Stock Alert");
        }

        recyclerView = findViewById(R.id.recycler_view);
        tvEmpty = findViewById(R.id.tv_empty);
        tvCount = findViewById(R.id.tv_count);

        adapter = new ProductAdapter(this, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadLowStockProducts();
    }

    private void loadLowStockProducts() {
        List<Product> products = dbHelper.getLowStockProducts();
        adapter.setProducts(products);

        if (products.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            tvCount.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            tvCount.setVisibility(View.VISIBLE);
            tvCount.setText(products.size() + " product(s) with low stock");
        }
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
        intent.putExtra("transaction_type", "IN");
        startActivity(intent);
    }

    @Override
    public void onDeleteProduct(Product product) {}

    @Override
    protected void onResume() {
        super.onResume();
        loadLowStockProducts();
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
