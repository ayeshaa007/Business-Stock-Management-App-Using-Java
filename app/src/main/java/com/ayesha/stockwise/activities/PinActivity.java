package com.ayesha.stockwise.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ayesha.stockwise.R;
import com.ayesha.stockwise.utils.PinManager;

public class PinActivity extends AppCompatActivity {

    private StringBuilder pinInput = new StringBuilder();
    private PinManager pinManager;

    private TextView dot1, dot2, dot3, dot4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin);

        pinManager = new PinManager(this);

        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);
        dot4 = findViewById(R.id.dot4);

        TextView title = findViewById(R.id.txtTitle);
        title.setText("Enter PIN to Unlock");

        setupKeypad();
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

        findViewById(R.id.buttonOk).setOnClickListener(v -> {
            String entered = pinInput.toString();
            if (entered.length() < 4) {
                Toast.makeText(this, "Enter your 4-digit PIN", Toast.LENGTH_SHORT).show();
                return;
            }
            if (pinManager.checkPin(entered)) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.putExtra("pin_verified", true);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Incorrect PIN. Try again.", Toast.LENGTH_SHORT).show();
                pinInput.setLength(0);
                updateDots();
            }
        });
    }

    private void updateDots() {
        TextView[] dots = {dot1, dot2, dot3, dot4};
        for (int i = 0; i < 4; i++) {
            dots[i].setText(i < pinInput.length() ? "●" : "○");
        }
    }

    @Override
    public void onBackPressed() {
        // Prevent bypassing PIN by pressing back
        finishAffinity();
    }
}