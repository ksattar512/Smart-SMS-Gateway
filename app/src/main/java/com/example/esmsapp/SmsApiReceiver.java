package com.example.esmsapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.util.Log;
import android.widget.Toast;

public class SmsApiReceiver extends BroadcastReceiver {

    private static final String TAG = "SmsApiReceiver";
    public static final String ACTION_SEND_SMS = "com.example.esmsapp.action.SEND_SMS";
    public static final String EXTRA_PHONE_NUMBER = "com.example.esmsapp.extra.PHONE_NUMBER";
    public static final String EXTRA_MESSAGE = "com.example.esmsapp.extra.MESSAGE";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "Broadcast received with action: " + intent.getAction());

        if (ACTION_SEND_SMS.equals(intent.getAction())) {
            String phoneNumber = intent.getStringExtra(EXTRA_PHONE_NUMBER);
            String message = intent.getStringExtra(EXTRA_MESSAGE);

            Log.d(TAG, "Phone number from intent: " + phoneNumber);
            Log.d(TAG, "Message from intent: " + message);

            if (phoneNumber == null || message == null) {
                Log.e(TAG, "API Error: Phone number or message is missing from intent extras.");
                Toast.makeText(context, "API Error: Phone number or message is missing.", Toast.LENGTH_LONG).show();
                return;
            }

            try {
                Log.d(TAG, "Attempting to send SMS...");
                SmsManager smsManager = SmsManager.getDefault();
                smsManager.sendTextMessage(phoneNumber, null, message, null, null);
                Log.d(TAG, "SMS send command issued successfully.");
                Toast.makeText(context, "SMS sent via API.", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Log.e(TAG, "SMS failed to send.", e);
                Toast.makeText(context, "SMS could not be sent. Check app permissions.", Toast.LENGTH_LONG).show();
            }
        }
    }
}
