package com.example.inventoryapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class NotificationActivity extends AppCompatActivity {

    private TextView statusText;
    private EditText phoneNumberInput;

    private final ActivityResultLauncher<String> smsPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (isGranted) {
                            statusText.setText(
                                    "Status: SMS Notifications Enabled"
                            );

                            Toast.makeText(
                                    this,
                                    "SMS permission granted.",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {
                            statusText.setText(
                                    "Status: SMS Notifications Disabled"
                            );

                            Toast.makeText(
                                    this,
                                    "SMS permission denied. The rest of the app will continue to work.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        Button allowButton = findViewById(R.id.buttonAllowSms);
        Button denyButton = findViewById(R.id.buttonDenySms);
        Button testSmsButton = findViewById(R.id.buttonTestSms);

        statusText = findViewById(R.id.textStatus);
        phoneNumberInput = findViewById(R.id.editPhoneNumber);

        updatePermissionStatus();

        allowButton.setOnClickListener(v ->
                requestSmsPermission()
        );

        denyButton.setOnClickListener(v -> {
            statusText.setText(
                    "Status: SMS Notifications Disabled"
            );

            Toast.makeText(
                    this,
                    "SMS notifications disabled. Inventory features still work normally.",
                    Toast.LENGTH_LONG
            ).show();
        });

        testSmsButton.setOnClickListener(v ->
                sendTestSms()
        );
    }

    /**
     * Requests Android's SEND_SMS permission.
     */
    private void requestSmsPermission() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED) {

            statusText.setText(
                    "Status: SMS Notifications Enabled"
            );

            Toast.makeText(
                    this,
                    "SMS permission is already enabled.",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            smsPermissionLauncher.launch(
                    Manifest.permission.SEND_SMS
            );
        }
    }

    /**
     * Updates the screen based on the current permission state.
     */
    private void updatePermissionStatus() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED) {

            statusText.setText(
                    "Status: SMS Notifications Enabled"
            );

        } else {

            statusText.setText(
                    "Status: SMS Permission Not Granted"
            );
        }
    }

    /**
     * Sends a test low-inventory alert if permission was granted.
     */
    private void sendTestSms() {

        String phoneNumber =
                phoneNumberInput.getText().toString().trim();

        if (phoneNumber.isEmpty()) {

            Toast.makeText(
                    this,
                    "Enter a phone number first.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
        ) != PackageManager.PERMISSION_GRANTED) {

            Toast.makeText(
                    this,
                    "SMS permission has not been granted.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        try {

            SmsManager smsManager;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                smsManager = getSystemService(SmsManager.class);
            } else {
                smsManager = SmsManager.getDefault();
            }

            smsManager.sendTextMessage(
                    phoneNumber,
                    null,
                    "Inventory Alert: An inventory item is running low.",
                    null,
                    null
            );

            Toast.makeText(
                    this,
                    "Test SMS sent.",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to send SMS on this device.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}