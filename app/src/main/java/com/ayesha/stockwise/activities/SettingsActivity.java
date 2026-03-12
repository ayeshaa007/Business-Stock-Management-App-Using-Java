package com.ayesha.stockwise.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.ayesha.stockwise.R;
import com.ayesha.stockwise.utils.PinManager;

public class SettingsActivity extends AppCompatActivity {

    public static final String PREFS_NAME   = "stockwise_prefs";
    public static final String KEY_CURRENCY = "currency_symbol";

    // Padded so symbols align in a vertical column — all same width using spaces
    // Format: "SYM   Name (CODE)"  — symbol is left, rest padded to align
    private static final String[] CURRENCY_LABELS = {
            "$       US Dollar         (USD)",
            "€       Euro              (EUR)",
            "£       British Pound     (GBP)",
            "Rs      Pakistani Rupee   (PKR)",
            "₹       Indian Rupee      (INR)",
            "د.إ     UAE Dirham        (AED)",
            "﷼       Saudi Riyal       (SAR)",
            "¥       Japanese Yen      (JPY)",
            "¥       Chinese Yuan      (CNY)",
            "₺       Turkish Lira      (TRY)"
    };

    private static final String[] CURRENCY_SYMBOLS = {
            "$", "€", "£", "Rs", "₹", "د.إ", "﷼", "¥", "¥", "₺"
    };

    // What the preview shows per currency
    private static final String[] CURRENCY_PREVIEWS = {
            "$ 1,000.00",
            "€ 1,000.00",
            "£ 1,000.00",
            "Rs 1,000.00",
            "₹ 1,000.00",
            "د.إ 1,000.00",
            "﷼ 1,000.00",
            "¥ 1,000.00",
            "¥ 1,000.00",
            "₺ 1,000.00"
    };

    private PinManager pinManager;
    private SharedPreferences prefs;

    private TextView tvPinSummary, tvPinBadge, tvCurrencyPreview, tvSavedBadge;
    private LinearLayout rowPinSecurity;
    private Spinner spinnerCurrency;

    private int selectedCurrencyIndex = 0;
    private boolean spinnerReady = false;
    private boolean openingPinActivity = false; // prevents onResume loop

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        pinManager = new PinManager(this);
        prefs      = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        initViews();
        updatePinStatus();
        setupCurrencySpinner();
        setupListeners();
    }

    private void initViews() {
        tvPinSummary    = findViewById(R.id.tv_pin_summary);
        tvPinBadge      = findViewById(R.id.tv_pin_badge);
        rowPinSecurity  = findViewById(R.id.row_pin_security);
        spinnerCurrency = findViewById(R.id.spinner_currency);
        tvCurrencyPreview = findViewById(R.id.tv_currency_preview);
        tvSavedBadge    = findViewById(R.id.tv_currency_saved_badge);
    }

    private void updatePinStatus() {
        if (pinManager.isPinSet()) {
            tvPinSummary.setText("App lock is enabled");
            tvPinBadge.setText("ON");
            tvPinBadge.setBackgroundColor(0xFF4CAF50);
        } else {
            tvPinSummary.setText("App lock is disabled");
            tvPinBadge.setText("OFF");
            tvPinBadge.setBackgroundColor(0xFFBBBBBB);
        }
    }

    private void setupCurrencySpinner() {
        // Use monospace-style layout for aligned symbols
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                CURRENCY_LABELS
        ) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView tv = view.findViewById(android.R.id.text1);
                tv.setTypeface(android.graphics.Typeface.MONOSPACE);
                tv.setTextSize(14);
                tv.setPadding(8, 0, 8, 0);
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = view.findViewById(android.R.id.text1);
                tv.setTypeface(android.graphics.Typeface.MONOSPACE);
                tv.setTextSize(14);
                tv.setPadding(24, 18, 24, 18);
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCurrency.setAdapter(adapter);

        // Pre-select saved currency
        String savedSymbol = prefs.getString(KEY_CURRENCY, "$");
        for (int i = 0; i < CURRENCY_SYMBOLS.length; i++) {
            if (CURRENCY_SYMBOLS[i].equals(savedSymbol)) {
                spinnerCurrency.setSelection(i);
                selectedCurrencyIndex = i;
                tvCurrencyPreview.setText(CURRENCY_PREVIEWS[i]);
                break;
            }
        }

        // Small delay so initial setSelection doesn't trigger auto-save
        new Handler(Looper.getMainLooper()).postDelayed(() -> spinnerReady = true, 300);

        spinnerCurrency.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCurrencyIndex = position;
                tvCurrencyPreview.setText(CURRENCY_PREVIEWS[position]);

                if (!spinnerReady) return; // skip initial trigger

                // Auto-save immediately
                String symbol = CURRENCY_SYMBOLS[position];
                prefs.edit().putString(KEY_CURRENCY, symbol).apply();

                // Show "Saved ✓" badge briefly
                tvSavedBadge.setVisibility(View.VISIBLE);
                new Handler(Looper.getMainLooper()).postDelayed(
                        () -> tvSavedBadge.setVisibility(View.GONE), 2000
                );
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupListeners() {
        rowPinSecurity.setOnClickListener(v -> {
            openingPinActivity = true;
            startActivity(new Intent(SettingsActivity.this, SetPinActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        openingPinActivity = false; // reset flag when we come back
        updatePinStatus();          // just refresh the ON/OFF badge
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // Call anywhere to get the current currency symbol
    public static String getCurrency(android.content.Context context) {
        return context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE)
                .getString(KEY_CURRENCY, "$");
    }
}