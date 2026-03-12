package com.ayesha.stockwise.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PinManager {

    private static final String PREFS_NAME = "pin_prefs";
    private static final String KEY_PIN    = "user_pin";

    private final SharedPreferences prefs;

    public PinManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** Returns true if a PIN has been set */
    public boolean isPinSet() {
        return prefs.contains(KEY_PIN);
    }

    /** Saves (or replaces) the PIN */
    public void savePin(String pin) {
        prefs.edit().putString(KEY_PIN, pin).apply();
    }

    /** Returns true if the entered PIN matches the saved one */
    public boolean checkPin(String enteredPin) {
        String savedPin = prefs.getString(KEY_PIN, null);
        return savedPin != null && savedPin.equals(enteredPin);
    }

    /** Removes the PIN entirely (disables lock) */
    public void deletePin() {
        prefs.edit().remove(KEY_PIN).apply();
    }
}