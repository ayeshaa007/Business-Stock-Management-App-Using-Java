package com.ayesha.stockwise.activities;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.ayesha.stockwise.adapters.CategoryAdapter;
import com.ayesha.stockwise.database.DatabaseHelper;
import com.ayesha.stockwise.models.Category;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import com.ayesha.stockwise.R;

public class CategoryActivity extends AppCompatActivity implements CategoryAdapter.OnCategoryClickListener {

    private RecyclerView recyclerView;
    private CategoryAdapter adapter;
    private DatabaseHelper dbHelper;
    private TextView tvEmpty;
    private FloatingActionButton fabAddCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        dbHelper = DatabaseHelper.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Categories");
        }

        recyclerView = findViewById(R.id.recycler_view);
        tvEmpty = findViewById(R.id.tv_empty);
        fabAddCategory = findViewById(R.id.fab_add_category);

        adapter = new CategoryAdapter(this, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        fabAddCategory.setOnClickListener(v -> showCategoryDialog(null));
        loadCategories();
    }

    private void loadCategories() {
        List<Category> categories = dbHelper.getAllCategories();
        adapter.setCategories(categories);
        tvEmpty.setVisibility(categories.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(categories.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onEditCategory(Category category) {
        showCategoryDialog(category);
    }

    @Override
    public void onDeleteCategory(Category category) {
        if (category.getProductCount() > 0) {
            new AlertDialog.Builder(this)
                    .setTitle("Cannot Delete")
                    .setMessage("This category has " + category.getProductCount() + " product(s). Remove or reassign the products first.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Delete Category")
                .setMessage("Delete \"" + category.getName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteCategory(category.getId())) {
                        loadCategories();
                        Toast.makeText(this, "Category deleted", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showCategoryDialog(Category existingCategory) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_category);
        dialog.getWindow().setLayout(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT);

        EditText etName = dialog.findViewById(R.id.et_category_name);
        EditText etDescription = dialog.findViewById(R.id.et_category_description);
        Button btnSave = dialog.findViewById(R.id.btn_save);
        Button btnCancel = dialog.findViewById(R.id.btn_cancel);
        TextView tvTitle = dialog.findViewById(R.id.tv_dialog_title);

        if (existingCategory != null) {
            tvTitle.setText("Edit Category");
            etName.setText(existingCategory.getName());
            etDescription.setText(existingCategory.getDescription());
        } else {
            tvTitle.setText("Add Category");
        }

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String description = etDescription.getText().toString().trim();





            if (TextUtils.isEmpty(name)) {
                etName.setError("Category name is required");
                return;
            }

            Category category = new Category();
            category.setName(name);
            category.setDescription(description);

            if (existingCategory != null) {
                category.setId(existingCategory.getId());
                if (dbHelper.updateCategory(category)) {
                    Toast.makeText(this, "Category updated!", Toast.LENGTH_SHORT).show();
                }
            } else {
                long result = dbHelper.addCategory(category);
                if (result != -1) {
                    Toast.makeText(this, "Category added!", Toast.LENGTH_SHORT).show();
                }
            }
            loadCategories();
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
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