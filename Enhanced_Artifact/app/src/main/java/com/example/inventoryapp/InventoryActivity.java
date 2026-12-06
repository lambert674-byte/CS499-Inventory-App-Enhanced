package com.example.inventoryapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import android.Manifest;
import android.content.pm.PackageManager;
import android.telephony.SmsManager;

import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class InventoryActivity extends AppCompatActivity {

    private EditText editItemName;
    private EditText editQuantity;
    private TableLayout tableInventory;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        editItemName = findViewById(R.id.editItemName);
        editQuantity = findViewById(R.id.editQuantity);
        tableInventory = findViewById(R.id.tableInventory);

        Button addItemButton = findViewById(R.id.buttonAddItem);
        Button notificationButton = findViewById(R.id.buttonNotifications);

        databaseHelper = new DatabaseHelper(this);

        // Display all items currently stored in SQLite.
        loadInventoryItems();

        // Add a new item to the database.
        addItemButton.setOnClickListener(v -> addInventoryItem());

        // Open notification settings.
        notificationButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    InventoryActivity.this,
                    NotificationActivity.class
            );
            startActivity(intent);
        });
    }

    /**
     * Adds a new inventory item to SQLite.
     */
    private void addInventoryItem() {

        String itemName = editItemName.getText().toString().trim();
        String quantityText = editQuantity.getText().toString().trim();

        if (itemName.isEmpty() || quantityText.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please enter an item name and quantity.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        int quantity;

        try {
            quantity = Integer.parseInt(quantityText);
        } catch (NumberFormatException e) {
            Toast.makeText(
                    this,
                    "Quantity must be a valid number.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        boolean added = databaseHelper.addInventoryItem(
                itemName,
                quantity
        );

        if (added) {
            Toast.makeText(
                    this,
                    "Item added.",
                    Toast.LENGTH_SHORT
            ).show();

            editItemName.setText("");
            editQuantity.setText("");

            loadInventoryItems();

            sendLowInventorySms(itemName, quantity);

        } else {
            Toast.makeText(
                    this,
                    "Unable to add item.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    /**
     * Reads all inventory items from SQLite
     * and displays them in the table.
     */
    private void loadInventoryItems() {

        // Remove every row except the header row.
        while (tableInventory.getChildCount() > 1) {
            tableInventory.removeViewAt(1);
        }

        Cursor cursor = databaseHelper.getAllInventoryItems();

        if (cursor.moveToFirst()) {

            do {
                int itemId = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.ITEM_ID
                        )
                );

                String itemName = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.ITEM_NAME
                        )
                );

                int quantity = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.ITEM_QUANTITY
                        )
                );

                addInventoryRow(
                        itemId,
                        itemName,
                        quantity
                );

            } while (cursor.moveToNext());
        }

        cursor.close();
    }

    /**
     * Creates one visible table row for an inventory item.
     */
    private void addInventoryRow(
            int itemId,
            String itemName,
            int quantity) {

        TableRow row = new TableRow(this);
        row.setPadding(6, 6, 6, 6);

        TextView nameView = new TextView(this);
        nameView.setText(itemName);
        nameView.setPadding(8, 8, 8, 8);

        TableRow.LayoutParams nameParams =
                new TableRow.LayoutParams(
                        0,
                        TableRow.LayoutParams.WRAP_CONTENT,
                        2
                );

        nameView.setLayoutParams(nameParams);

        TextView quantityView = new TextView(this);
        quantityView.setText(String.valueOf(quantity));
        quantityView.setPadding(8, 8, 8, 8);

        TableRow.LayoutParams quantityParams =
                new TableRow.LayoutParams(
                        0,
                        TableRow.LayoutParams.WRAP_CONTENT,
                        1
                );

        quantityView.setLayoutParams(quantityParams);

        Button updateButton = new Button(this);
        updateButton.setText("Update");
        updateButton.setAllCaps(false);
        updateButton.setSingleLine(true);
        updateButton.setTextSize(12);
        updateButton.setMinWidth(0);
        updateButton.setMinimumWidth(0);
        updateButton.setMinHeight(0);
        updateButton.setMinimumHeight(0);
        updateButton.setPadding(4, 12, 4, 12);


        TableRow.LayoutParams updateParams =
                new TableRow.LayoutParams(
                        0,
                        TableRow.LayoutParams.WRAP_CONTENT,
                        1
                );

        updateButton.setLayoutParams(updateParams);

        Button deleteButton = new Button(this);
        deleteButton.setText("Delete");
        deleteButton.setAllCaps(false);
        deleteButton.setSingleLine(true);
        deleteButton.setTextSize(12);
        deleteButton.setMinWidth(0);
        deleteButton.setMinimumWidth(0);
        deleteButton.setMinHeight(0);
        deleteButton.setMinimumHeight(0);
        deleteButton.setPadding(4, 12, 4, 12);


        TableRow.LayoutParams deleteParams =
                new TableRow.LayoutParams(
                        0,
                        TableRow.LayoutParams.WRAP_CONTENT,
                        1
                );

        deleteButton.setLayoutParams(deleteParams);

        updateButton.setOnClickListener(v ->
                showUpdateDialog(
                        itemId,
                        itemName,
                        quantity
                )
        );

        deleteButton.setOnClickListener(v ->
                deleteInventoryItem(
                        itemId,
                        itemName
                )
        );

        row.addView(nameView);
        row.addView(quantityView);
        row.addView(updateButton);
        row.addView(deleteButton);

        tableInventory.addView(row);
    }

    /**
     * Opens a dialog that allows the user
     * to update an item's name and quantity.
     */
    private void showUpdateDialog(
            int itemId,
            String currentName,
            int currentQuantity) {

        EditText itemNameInput = new EditText(this);
        itemNameInput.setHint("Item Name");
        itemNameInput.setText(currentName);

        EditText quantityInput = new EditText(this);
        quantityInput.setHint("Quantity");
        quantityInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        quantityInput.setText(String.valueOf(currentQuantity));

        TableLayout dialogLayout = new TableLayout(this);
        dialogLayout.setPadding(40, 20, 40, 20);

        dialogLayout.addView(itemNameInput);
        dialogLayout.addView(quantityInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Update Item")
                .setView(dialogLayout)
                .setPositiveButton("Update", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {

            Button updateButton =
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE);

            updateButton.setOnClickListener(v -> {

                String newName =
                        itemNameInput.getText().toString().trim();

                String newQuantityText =
                        quantityInput.getText().toString().trim();

                if (newName.isEmpty() ||
                        newQuantityText.isEmpty()) {

                    Toast.makeText(
                            this,
                            "Enter a name and quantity.",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                int newQuantity;

                try {
                    newQuantity =
                            Integer.parseInt(newQuantityText);
                } catch (NumberFormatException e) {

                    Toast.makeText(
                            this,
                            "Quantity must be a valid number.",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                boolean updated =
                        databaseHelper.updateInventoryItem(
                                itemId,
                                newName,
                                newQuantity
                        );

                if (updated) {

                    Toast.makeText(
                            this,
                            "Item updated.",
                            Toast.LENGTH_SHORT
                    ).show();

                    dialog.dismiss();

                    loadInventoryItems();

                    sendLowInventorySms(newName, newQuantity);

                } else {

                    Toast.makeText(
                            this,
                            "Unable to update item.",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        });

        dialog.show();
    }

    /**
     * Confirms and deletes an inventory item.
     */
    private void deleteInventoryItem(
            int itemId,
            String itemName) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Item")
                .setMessage(
                        "Delete \"" + itemName + "\"?"
                )
                .setPositiveButton(
                        "Delete",
                        (dialog, which) -> {

                            boolean deleted =
                                    databaseHelper
                                            .deleteInventoryItem(itemId);

                            if (deleted) {

                                Toast.makeText(
                                        this,
                                        "Item deleted.",
                                        Toast.LENGTH_SHORT
                                ).show();

                                loadInventoryItems();

                            } else {

                                Toast.makeText(
                                        this,
                                        "Unable to delete item.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                )
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void sendLowInventorySms(String itemName, int quantity) {

        if (quantity > 5) {
            return;
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
        ) != PackageManager.PERMISSION_GRANTED) {

            Toast.makeText(
                    this,
                    "Low inventory detected, but SMS permission is not enabled.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        try {

            SmsManager smsManager = SmsManager.getDefault();

            String message =
                    "Low inventory alert: " +
                            itemName +
                            " only has " +
                            quantity +
                            " remaining.";

            // Emulator test number.
            String phoneNumber = "6505551212";

            smsManager.sendTextMessage(
                    phoneNumber,
                    null,
                    message,
                    null,
                    null
            );

            Toast.makeText(
                    this,
                    "Low inventory SMS sent.",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Low inventory detected, but SMS could not be sent.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}