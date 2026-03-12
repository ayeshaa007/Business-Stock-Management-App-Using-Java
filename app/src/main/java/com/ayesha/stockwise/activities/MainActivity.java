package com.ayesha.stockwise.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import androidx.activity.OnBackPressedCallback;

import com.ayesha.stockwise.database.DatabaseHelper;
import com.google.android.material.navigation.NavigationView;
import com.ayesha.stockwise.R;
import com.ayesha.stockwise.activities.SettingsActivity;
import java.util.Locale;
import android.graphics.Color;
import com.ayesha.stockwise.models.Category;
import com.ayesha.stockwise.models.Product;
import com.ayesha.stockwise.models.StockTransaction;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;



public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private DatabaseHelper dbHelper;
    private SharedPreferences prefs;

    private TextView tvTotalProducts, tvLowStock, tvTotalValue, tvTotalTransactions;
    private TextView tvTotalCategories, tvWelcome;
    private CardView cardProducts, cardLowStock, cardReports, cardCategories, cardTransactions;
    private CardView cardLowStockAction, cardReportsAction, cardAnalyticsAction;

    private PieChart pieChart;
    private LineChart lineChart;
    private BarChart barChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = DatabaseHelper.getInstance(this);
        prefs = getSharedPreferences("StockManagementPrefs", MODE_PRIVATE);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        initViews();
        setNavigationHeader(navigationView);
        loadDashboardStats();
        setupCardListeners();
        loadCharts();

        cardProducts.setScaleX(0.9f);
        cardProducts.setScaleY(0.9f);
        cardProducts.animate().scaleX(1).scaleY(1).setDuration(300);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });
    }

    private void initViews() {
        tvTotalProducts = findViewById(R.id.tv_total_products);
        tvLowStock = findViewById(R.id.tv_low_stock);
        tvTotalValue = findViewById(R.id.tv_total_value);
        tvTotalTransactions = findViewById(R.id.tv_total_transactions);
        tvTotalCategories = findViewById(R.id.tv_total_categories);
        tvWelcome = findViewById(R.id.tv_welcome);

        cardProducts = findViewById(R.id.card_products);
        cardLowStock = findViewById(R.id.card_low_stock);
        cardReports = findViewById(R.id.card_reports);
        cardCategories = findViewById(R.id.card_categories);
        cardTransactions = findViewById(R.id.card_transactions);

        cardLowStockAction  = findViewById(R.id.card_low_stock_action);
        cardReportsAction   = findViewById(R.id.card_reports_action);
        cardAnalyticsAction = findViewById(R.id.card_analytics_action);

        pieChart  = findViewById(R.id.pie_chart);
        lineChart = findViewById(R.id.line_chart);
        barChart  = findViewById(R.id.bar_chart);
    }

    private void setNavigationHeader(NavigationView navigationView) {
        View headerView = navigationView.getHeaderView(0);
        if (headerView != null) {
            TextView tvNavName = headerView.findViewById(R.id.tv_nav_name);
            TextView tvNavUsername = headerView.findViewById(R.id.tv_nav_username);
            tvNavName.setText("Stock Manager");
            tvNavUsername.setText("Inventory Control");
            tvWelcome.setText("Welcome!");
        }
    }

    private void loadDashboardStats() {
        int totalProducts = dbHelper.getTotalProducts();
        int lowStockCount = dbHelper.getLowStockCount();
        double totalValue = dbHelper.getTotalStockValue();
        int totalTransactions = dbHelper.getTotalTransactions();
        int totalCategories = dbHelper.getTotalCategories();

        tvTotalProducts.setText(String.valueOf(totalProducts));
        tvLowStock.setText(String.valueOf(lowStockCount));
        String currency = SettingsActivity.getCurrency(this);
        tvTotalValue.setText(currency + String.format(Locale.US, "%.2f", totalValue));
        tvTotalTransactions.setText(String.valueOf(totalTransactions));
        tvTotalCategories.setText(String.valueOf(totalCategories));
    }

    private void setupCardListeners() {
        cardProducts.setOnClickListener(v ->
                startActivity(new Intent(this, ProductListActivity.class)));

        cardLowStock.setOnClickListener(v ->
                startActivity(new Intent(this, LowStockActivity.class)));

        cardReports.setOnClickListener(v ->
                startActivity(new Intent(this, ReportsActivity.class)));

        cardCategories.setOnClickListener(v ->
                startActivity(new Intent(this, CategoryActivity.class)));

        cardTransactions.setOnClickListener(v ->
                startActivity(new Intent(this, TransactionHistoryActivity.class)));

        cardLowStockAction.setOnClickListener(v ->
                startActivity(new Intent(this, LowStockActivity.class)));

        cardReportsAction.setOnClickListener(v ->
                startActivity(new Intent(this, ReportsActivity.class)));

        cardAnalyticsAction.setOnClickListener(v ->
                startActivity(new Intent(this, AnalyticsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();

        com.ayesha.stockwise.utils.PinManager pinManager =
                new com.ayesha.stockwise.utils.PinManager(this);

        if (pinManager.isPinSet() &&
                !getIntent().getBooleanExtra("pin_verified", false)) {
            startActivity(new Intent(this, PinActivity.class));
            finish();
            return;
        }

        loadDashboardStats();
        loadCharts();
    }

    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_dashboard) {
            // Already here
        } else if (id == R.id.nav_products) {
            startActivity(new Intent(this, ProductListActivity.class));
        } else if (id == R.id.nav_categories) {
            startActivity(new Intent(this, CategoryActivity.class));
        } else if (id == R.id.nav_stock_in) {
            Intent intent = new Intent(this, StockUpdateActivity.class);
            intent.putExtra("transaction_type", "IN");
            startActivity(intent);
        } else if (id == R.id.nav_stock_out) {
            Intent intent = new Intent(this, StockUpdateActivity.class);
            intent.putExtra("transaction_type", "OUT");
            startActivity(intent);
        } else if (id == R.id.nav_transactions) {
            startActivity(new Intent(this, TransactionHistoryActivity.class));
        } else if (id == R.id.nav_reports) {
            startActivity(new Intent(this, ReportsActivity.class));
        } else if (id == R.id.nav_low_stock) {
            startActivity(new Intent(this, LowStockActivity.class));
        } else if (id == R.id.nav_analytics) {
            // ← THIS WAS MISSING: wire up the Analytics screen
            startActivity(new Intent(this, AnalyticsActivity.class));
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    // ─────────────────────────────────────────────────────────────
    //  CHARTS
    // ─────────────────────────────────────────────────────────────
    private void loadCharts() {
        setupPieChart();
        setupLineChart();
        setupBarChart();
    }

    private void setupPieChart() {
        List<Category> categories = dbHelper.getAllCategories();
        List<Product>  products   = dbHelper.getAllProducts();

        ArrayList<PieEntry> entries = new ArrayList<>();
        for (Category cat : categories) {
            int count = 0;
            for (Product p : products) {
                if (p.getCategoryId() == cat.getId()) count++;
            }
            if (count > 0) entries.add(new PieEntry(count, cat.getName()));
        }

        if (entries.isEmpty()) {
            pieChart.clear();
            pieChart.setNoDataText("Add products to see chart");
            pieChart.invalidate();
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);

        pieChart.setData(new PieData(dataSet));
        pieChart.setCenterText("By Category");
        pieChart.setCenterTextSize(13f);
        pieChart.getDescription().setEnabled(false);
        pieChart.getLegend().setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        pieChart.animateY(1000, Easing.EaseInOutQuad);
        pieChart.invalidate();
    }

    private void setupLineChart() {
        List<Product> products = dbHelper.getAllProducts();

        ArrayList<Entry>  entries = new ArrayList<>();
        ArrayList<String> labels  = new ArrayList<>();
        int index = 0;

        for (Product p : products) {
            float value = (float)(p.getCurrentStock() * p.getPurchasePrice());
            entries.add(new Entry(index, value));
            labels.add(p.getName());
            index++;
        }

        if (entries.isEmpty()) {
            lineChart.clear();
            lineChart.setNoDataText("Add products to see chart");
            lineChart.invalidate();
            return;
        }

        LineDataSet dataSet = new LineDataSet(entries, "Stock Value");
        dataSet.setColor(Color.parseColor("#4CAF50"));
        dataSet.setCircleColor(Color.parseColor("#2E7D32"));
        dataSet.setLineWidth(3f);
        dataSet.setCircleRadius(5f);
        dataSet.setValueTextSize(9f);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(Color.parseColor("#A5D6A7"));

        lineChart.setData(new LineData(dataSet));
        lineChart.getDescription().setEnabled(false);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelRotationAngle(-35f);

        lineChart.getAxisLeft().setAxisMinimum(0);
        lineChart.getAxisRight().setEnabled(false);
        lineChart.animateX(1200);
        lineChart.invalidate();
    }

    private void setupBarChart() {
        List<StockTransaction> transactions = dbHelper.getAllTransactions();

        // Show most recent 10, oldest first (left to right on chart)
        if (transactions.size() > 10)
            transactions = transactions.subList(0, 10);
        Collections.reverse(transactions); // oldest first for natural left-to-right reading

        if (transactions.isEmpty()) {
            barChart.clear();
            barChart.setNoDataText("No transactions yet");
            barChart.invalidate();
            return;
        }

        ArrayList<BarEntry>  inEntries  = new ArrayList<>();
        ArrayList<BarEntry>  outEntries = new ArrayList<>();
        ArrayList<String>    labels     = new ArrayList<>();
        int index = 0;

        for (StockTransaction t : transactions) {
            if (t.isStockIn()) {
                inEntries.add(new BarEntry(index, t.getQuantity()));
                outEntries.add(new BarEntry(index, 0f));
            } else {
                inEntries.add(new BarEntry(index, 0f));
                outEntries.add(new BarEntry(index, t.getQuantity()));
            }
            labels.add("T" + (index + 1));
            index++;
        }

        BarDataSet inSet  = new BarDataSet(inEntries,  "Stock IN");
        inSet.setColor(Color.parseColor("#4CAF50"));
        inSet.setDrawValues(false);

        BarDataSet outSet = new BarDataSet(outEntries, "Stock OUT");
        outSet.setColor(Color.parseColor("#F44336"));
        outSet.setDrawValues(false);

        float barWidth    = 0.35f;
        float groupSpace  = 0.2f;
        float barSpace    = 0.05f;
        int   groupCount  = transactions.size();

        BarData data = new BarData(inSet, outSet);
        data.setBarWidth(barWidth);

        barChart.setData(data);
        barChart.getDescription().setEnabled(false);
        barChart.groupBars(0f, groupSpace, barSpace);

        // Set x axis range correctly so all groups are visible
        barChart.getXAxis().setAxisMinimum(0f);
        float groupWidth = barWidth * 2 + groupSpace + barSpace * 2; // = 1.0f
        barChart.getXAxis().setAxisMaximum(groupWidth * groupCount);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(groupWidth);
        xAxis.setCenterAxisLabels(true);
        xAxis.setLabelCount(groupCount);

        barChart.getAxisLeft().setAxisMinimum(0);
        barChart.getAxisRight().setEnabled(false);
        barChart.setVisibleXRangeMaximum(groupCount);
        barChart.invalidate();
    }

}