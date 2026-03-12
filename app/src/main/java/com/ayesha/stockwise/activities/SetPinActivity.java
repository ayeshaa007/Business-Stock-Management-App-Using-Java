package com.ayesha.stockwise.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.ayesha.stockwise.R;
import com.ayesha.stockwise.utils.PinManager;

public class SetPinActivity extends AppCompatActivity {

    // Modes
    private static final int MODE_NONE    = 0;
    private static final int MODE_CREATE  = 1;
    private static final int MODE_VERIFY_OLD = 2; // verify old PIN before changing
    private static final int MODE_CHANGE  = 3;
    private static final int MODE_VERIFY_DELETE = 4; // verify PIN before deleting

    private int currentMode = MODE_NONE;
    private StringBuilder pinInput = new StringBuilder();
    private String firstPin = ""; // used during confirm step

    private PinManager pinManager;

    // Views
    private TextView tvPinStatus, tvPinBadge, tvKeypadTitle;
    private CardView cardPinEntry;
    private LinearLayout btnCreatePin, btnChangePin, btnDeletePin;
    private View dividerChange;
    private TextView dot1, dot2, dot3, dot4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_pin);

        pinManager = new PinManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        initViews();
        updateStatusUI();
        setupActionButtons();
        setupKeypad();

        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (cardPinEntry != null && cardPinEntry.getVisibility() == View.VISIBLE) {
                    hideKeypad();
                } else {
                    finish();
                }
            }
        });
        setResult(RESULT_OK);
    }

    private void initViews() {
        tvPinStatus   = findViewById(R.id.tv_pin_status);
        tvPinBadge    = findViewById(R.id.tv_pin_badge);
        tvKeypadTitle = findViewById(R.id.tv_keypad_title);
        cardPinEntry  = findViewById(R.id.card_pin_entry);

        btnCreatePin  = findViewById(R.id.btn_create_pin);
        btnChangePin  = findViewById(R.id.btn_change_pin);
        btnDeletePin  = findViewById(R.id.btn_delete_pin);
        dividerChange = findViewById(R.id.divider_change);
        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);
        dot4 = findViewById(R.id.dot4);
    }

    private void updateStatusUI() {
        boolean pinSet = pinManager.isPinSet();

        if (pinSet) {
            tvPinStatus.setText("PIN is active — app is locked on launch");
            tvPinBadge.setText("ON");
            tvPinBadge.setBackgroundColor(0xFF4CAF50);

            btnCreatePin.setVisibility(View.GONE);
            btnChangePin.setVisibility(View.VISIBLE);
            dividerChange.setVisibility(View.VISIBLE);
            btnDeletePin.setVisibility(View.VISIBLE);
        } else {
            tvPinStatus.setText("PIN not set — app opens without lock");
            tvPinBadge.setText("OFF");
            tvPinBadge.setBackgroundColor(0xFFBBBBBB);

            btnCreatePin.setVisibility(View.VISIBLE);
            btnChangePin.setVisibility(View.GONE);
            dividerChange.setVisibility(View.GONE);
            btnDeletePin.setVisibility(View.GONE);
        }
    }

    private void setupActionButtons() {
        btnCreatePin.setOnClickListener(v -> startMode(MODE_CREATE, "Set New PIN"));

        btnChangePin.setOnClickListener(v -> startMode(MODE_VERIFY_OLD, "Enter Current PIN"));

        btnDeletePin.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Remove PIN")
                    .setMessage("Are you sure you want to disable PIN lock?")
                    .setPositiveButton("Remove", (d, w) ->
                            startMode(MODE_VERIFY_DELETE, "Enter Current PIN to Confirm"))
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        findViewById(R.id.btn_cancel_entry).setOnClickListener(v -> hideKeypad());
    }

    private void startMode(int mode, String title) {
        currentMode = mode;
        firstPin = "";                          // always reset confirm step
        pinInput.setLength(0);                  // always clear input
        tvKeypadTitle.setText(title);
        updateDots();
        cardPinEntry.setVisibility(View.VISIBLE);
    }

    private void hideKeypad() {
        currentMode = MODE_NONE;
        firstPin = "";
        pinInput.setLength(0);
        updateDots();                           // reset dots to empty circles
        cardPinEntry.setVisibility(View.GONE);
    }

    private void setupKeypad() {
        int[] numIds = {R.id.button0, R.id.button1, R.id.button2, R.id.button3,
                R.id.button4, R.id.button5, R.id.button6, R.id.button7,
                R.id.button8, R.id.button9};

        for (int id : numIds) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> {
                if (pinInput.length() < 4) {
                    pinInput.append(((Button) v).getText().toString());
                    updateDots();
                }
            });
        }

        findViewById(R.id.buttonDelete).setOnClickListener(v -> {
            if (pinInput.length() > 0) {
                pinInput.deleteCharAt(pinInput.length() - 1);
                updateDots();
            }
        });

        findViewById(R.id.buttonOk).setOnClickListener(v -> handleOk());
    }

    private void handleOk() {
        String entered = pinInput.toString();

        if (entered.length() < 4) {
            Toast.makeText(this, "Please enter a 4-digit PIN", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (currentMode) {

            case MODE_CREATE:
                if (firstPin.isEmpty()) {
                    // First entry — ask to confirm
                    firstPin = entered;
                    pinInput.setLength(0);
                    updateDots();
                    tvKeypadTitle.setText("Confirm PIN");
                } else {
                    // Second entry — confirm match
                    if (firstPin.equals(entered)) {
                        pinManager.savePin(entered);
                        Toast.makeText(this, "PIN created successfully!", Toast.LENGTH_SHORT).show();
                        hideKeypad();
                        updateStatusUI();
                    } else {
                        Toast.makeText(this, "PINs don't match. Try again.", Toast.LENGTH_SHORT).show();
                        firstPin = "";
                        pinInput.setLength(0);
                        updateDots();
                        tvKeypadTitle.setText("Set New PIN");
                    }
                }
                break;

            case MODE_VERIFY_OLD:
                // Verify current PIN before allowing change
                if (pinManager.checkPin(entered)) {
                    pinInput.setLength(0);
                    updateDots();
                    currentMode = MODE_CHANGE;
                    tvKeypadTitle.setText("Enter New PIN");
                } else {
                    Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
                    pinInput.setLength(0);
                    updateDots();
                }
                break;

            case MODE_CHANGE:
                if (firstPin.isEmpty()) {
                    firstPin = entered;
                    pinInput.setLength(0);
                    updateDots();
                    tvKeypadTitle.setText("Confirm New PIN");
                } else {
                    if (firstPin.equals(entered)) {
                        pinManager.savePin(entered);
                        Toast.makeText(this, "PIN changed successfully!", Toast.LENGTH_SHORT).show();
                        hideKeypad();
                        updateStatusUI();
                    } else {
                        Toast.makeText(this, "PINs don't match. Try again.", Toast.LENGTH_SHORT).show();
                        firstPin = "";
                        pinInput.setLength(0);
                        updateDots();
                        tvKeypadTitle.setText("Enter New PIN");
                    }
                }
                break;

            case MODE_VERIFY_DELETE:
                if (pinManager.checkPin(entered)) {
                    pinManager.deletePin();
                    Toast.makeText(this, "PIN removed. App lock disabled.", Toast.LENGTH_SHORT).show();
                    hideKeypad();
                    updateStatusUI();
                } else {
                    Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
                    pinInput.setLength(0);
                    updateDots();
                }
                break;
        }
    }

    private void updateDots() {
        TextView[] dots = {dot1, dot2, dot3, dot4};
        for (int i = 0; i < 4; i++) {
            dots[i].setText(i < pinInput.length() ? "●" : "○");
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        if (cardPinEntry != null && cardPinEntry.getVisibility() == View.VISIBLE) {
            hideKeypad();
        } else {
            finish();
        }
        return true;
    }


}