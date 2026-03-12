package com.ayesha.stockwise.activities;

import android.graphics.Color;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;

import com.ayesha.stockwise.R;
import com.ayesha.stockwise.database.DatabaseHelper;
import com.ayesha.stockwise.models.Category;
import com.ayesha.stockwise.models.Product;
import com.ayesha.stockwise.models.StockTransaction;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AnalyticsActivity extends AppCompatActivity {

    private PieChart pieChart;
    private LineChart lineChart;
    private BarChart barChart;
    private DatabaseHelper dbHelper;

    private TextView tvStatProducts, tvStatCategories, tvStatTransactions;
    private boolean firstLoad = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        dbHelper = DatabaseHelper.getInstance(this);

        pieChart = findViewById(R.id.pie_chart_analytics);
        lineChart = findViewById(R.id.line_chart);
        barChart = findViewById(R.id.bar_chart);

        tvStatProducts    = findViewById(R.id.tv_stat_products);
        tvStatCategories  = findViewById(R.id.tv_stat_categories);
        tvStatTransactions= findViewById(R.id.tv_stat_transactions);

        loadStats();
        loadCharts();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
        loadCharts();
        firstLoad = false;
    }

    private void loadStats() {
        tvStatProducts.setText(String.valueOf(dbHelper.getTotalProducts()));
        tvStatCategories.setText(String.valueOf(dbHelper.getTotalCategories()));
        tvStatTransactions.setText(String.valueOf(dbHelper.getTotalTransactions()));
    }

    private void loadCharts() {
        setupPieChart();
        setupLineChart();
        setupBarChart();
    }

    // PIE CHART - PRODUCTS PER CATEGORY
    private void setupPieChart() {

        List<Category> categories = dbHelper.getAllCategories();
        List<Product> products = dbHelper.getAllProducts();

        ArrayList<PieEntry> entries = new ArrayList<>();

        for (Category category : categories) {

            int count = 0;

            for (Product product : products) {
                if (product.getCategoryId() == category.getId()) {
                    count++;
                }
            }

            if (count > 0)
                entries.add(new PieEntry(count, category.getName()));
        }

        if (entries.isEmpty()) {
            pieChart.clear();
            pieChart.setNoDataText("No product data");
            pieChart.invalidate();
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "Products by Category");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData data = new PieData(dataSet);

        pieChart.setData(data);
        pieChart.setCenterText("Category Distribution");
        pieChart.setCenterTextSize(15f);
        pieChart.getDescription().setEnabled(false);

        Legend legend = pieChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);

        if (firstLoad) pieChart.animateY(800);
        pieChart.invalidate();
    }


    // LINE CHART - STOCK VALUE PER PRODUCT
    private void setupLineChart() {

        List<Product> products = dbHelper.getAllProducts();

        ArrayList<Entry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        int index = 0;

        for (Product product : products) {

            float value = (float) (product.getCurrentStock() * product.getPurchasePrice());

            entries.add(new Entry(index, value));
            labels.add(product.getName());

            index++;
        }

        if (entries.isEmpty()) {
            lineChart.clear();
            lineChart.setNoDataText("No product data");
            lineChart.invalidate();
            return;
        }

        LineDataSet dataSet = new LineDataSet(entries, "Stock Value");
        dataSet.setColor(Color.parseColor("#4CAF50"));
        dataSet.setCircleColor(Color.parseColor("#2E7D32"));
        dataSet.setLineWidth(3f);
        dataSet.setCircleRadius(5f);
        dataSet.setValueTextSize(10f);

        LineData data = new LineData(dataSet);

        lineChart.setData(data);
        lineChart.getDescription().setEnabled(false);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelRotationAngle(-35);

        YAxis left = lineChart.getAxisLeft();
        left.setAxisMinimum(0);

        lineChart.getAxisRight().setEnabled(false);

        if (firstLoad) lineChart.animateX(800);
        lineChart.invalidate();
    }


    // BAR CHART - STOCK IN VS OUT
    private void setupBarChart() {

        List<StockTransaction> transactions = dbHelper.getAllTransactions();

        // Show most recent 10, oldest first for natural reading
        if (transactions.size() > 10)
            transactions = transactions.subList(0, 10);
        Collections.reverse(transactions);

        if (transactions.isEmpty()) {
            barChart.clear();
            barChart.setNoDataText("No transactions");
            barChart.invalidate();
            return;
        }

        ArrayList<BarEntry> inEntries  = new ArrayList<>();
        ArrayList<BarEntry> outEntries = new ArrayList<>();
        ArrayList<String>   labels     = new ArrayList<>();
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

        BarDataSet inSet = new BarDataSet(inEntries, "Stock IN");
        inSet.setColor(Color.parseColor("#4CAF50"));
        inSet.setDrawValues(false);

        BarDataSet outSet = new BarDataSet(outEntries, "Stock OUT");
        outSet.setColor(Color.parseColor("#F44336"));
        outSet.setDrawValues(false);

        float barWidth   = 0.35f;
        float groupSpace = 0.2f;
        float barSpace   = 0.05f;
        int   groupCount = transactions.size();

        BarData data = new BarData(inSet, outSet);
        data.setBarWidth(barWidth);

        barChart.setData(data);
        barChart.getDescription().setEnabled(false);
        barChart.groupBars(0f, groupSpace, barSpace);

        barChart.getXAxis().setAxisMinimum(0f);
        float groupWidth = barWidth * 2 + groupSpace + barSpace * 2; // = 1.0f
        barChart.getXAxis().setAxisMaximum(groupWidth * groupCount);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(groupWidth);
        xAxis.setCenterAxisLabels(true);
        xAxis.setLabelCount(groupCount);

        YAxis left = barChart.getAxisLeft();
        left.setAxisMinimum(0);

        barChart.getAxisRight().setEnabled(false);
        barChart.setVisibleXRangeMaximum(groupCount);
        if (firstLoad) barChart.animateY(800);
        barChart.invalidate();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}