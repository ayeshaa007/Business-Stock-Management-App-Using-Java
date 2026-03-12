package com.ayesha.stockwise.activities;

import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ayesha.stockwise.R;
import com.ayesha.stockwise.adapters.TransactionAdapter;
import com.ayesha.stockwise.database.DatabaseHelper;
import com.ayesha.stockwise.models.StockTransaction;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private DatabaseHelper dbHelper;
    private TextView tvEmpty;

    // Summary card views
    private TextView tvWeekRevenue, tvWeekProfit, tvWeekProfitLabel;
    private TextView tvMonthRevenue, tvMonthProfit, tvMonthProfitLabel;
    private TextView tvAlltimeProfit, tvAlltimeBadge;
    private View weekProfitBar, monthProfitBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_history);

        dbHelper = DatabaseHelper.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Transaction History");
        }

        recyclerView = findViewById(R.id.recycler_view);
        tvEmpty      = findViewById(R.id.tv_empty);

        adapter = new TransactionAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Summary card views
        tvWeekRevenue      = findViewById(R.id.tv_week_revenue);
        tvWeekProfit       = findViewById(R.id.tv_week_profit);
        tvWeekProfitLabel  = findViewById(R.id.tv_week_profit_label);
        weekProfitBar      = findViewById(R.id.week_profit_bar);
        tvMonthRevenue     = findViewById(R.id.tv_month_revenue);
        tvMonthProfit      = findViewById(R.id.tv_month_profit);
        tvMonthProfitLabel = findViewById(R.id.tv_month_profit_label);
        monthProfitBar     = findViewById(R.id.month_profit_bar);
        tvAlltimeProfit    = findViewById(R.id.tv_alltime_profit);
        tvAlltimeBadge     = findViewById(R.id.tv_alltime_badge);

        loadTransactions();
    }

    private void loadTransactions() {
        List<StockTransaction> transactions = dbHelper.getAllTransactions();
        adapter.setTransactions(transactions);
        tvEmpty.setVisibility(transactions.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(transactions.isEmpty() ? View.GONE : View.VISIBLE);
        loadSummaryCards(transactions);
    }

    private void loadSummaryCards(List<StockTransaction> transactions) {
        String currency = SettingsActivity.getCurrency(this);

        // Get start of current week
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        String weekStart = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());

        // Get current month prefix  e.g. "2026-03"
        String monthStart = new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date());

        double weekRevenue = 0, weekProfit = 0;
        double monthRevenue = 0, monthProfit = 0;
        double alltimeProfit = 0;

        for (StockTransaction t : transactions) {
            if (!t.isStockIn()) {
                double rev    = t.getRevenue();
                double profit = t.getProfit();
                alltimeProfit += profit;

                String date = t.getTransactionDate();
                if (date != null) {
                    // Week: date >= weekStart (string comparison works for yyyy-MM-dd)
                    if (date.length() >= 10 && date.substring(0, 10).compareTo(weekStart) >= 0) {
                        weekRevenue += rev;
                        weekProfit  += profit;
                    }
                    // Month: date starts with "yyyy-MM"
                    if (date.startsWith(monthStart)) {
                        monthRevenue += rev;
                        monthProfit  += profit;
                    }
                }
            }
        }

        // Week
        tvWeekRevenue.setText(currency + String.format(Locale.US, "%.2f", weekRevenue));
        setProfitView(tvWeekProfit, tvWeekProfitLabel, weekProfitBar, weekProfit, currency);

        // Month
        tvMonthRevenue.setText(currency + String.format(Locale.US, "%.2f", monthRevenue));
        setProfitView(tvMonthProfit, tvMonthProfitLabel, monthProfitBar, monthProfit, currency);

        // All time banner
        tvAlltimeProfit.setText(currency + String.format(Locale.US, "%.2f", Math.abs(alltimeProfit)));
        if (alltimeProfit >= 0) {
            tvAlltimeBadge.setText("PROFIT");
            tvAlltimeBadge.setBackgroundColor(Color.parseColor("#2E7D32"));
        } else {
            tvAlltimeBadge.setText("LOSS");
            tvAlltimeBadge.setBackgroundColor(Color.parseColor("#C62828"));
        }
    }

    private void setProfitView(TextView tvValue, TextView tvLabel,
                               View bar, double profit, String currency) {
        if (profit >= 0) {
            tvLabel.setText("Profit");
            tvValue.setText(currency + String.format(Locale.US, "%.2f", profit));
            tvValue.setTextColor(Color.parseColor("#2E7D32"));
            bar.setBackgroundColor(Color.parseColor("#2E7D32"));
        } else {
            tvLabel.setText("Loss");
            tvValue.setText("-" + currency + String.format(Locale.US, "%.2f", Math.abs(profit)));
            tvValue.setTextColor(Color.parseColor("#C62828"));
            bar.setBackgroundColor(Color.parseColor("#C62828"));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTransactions();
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