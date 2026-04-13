package com.example.sendandrecienvesms;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.material.textfield.TextInputEditText;

public class SendSmsActivity extends AppCompatActivity {

    private TextInputEditText etNumber, etMessage;
    private Button btnSend;
    private static final int SMS_PERMISSION_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sms_chat);

        etNumber = findViewById(R.id.etNumber);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        btnSend.setOnClickListener(v -> {
            if (checkPermissions()) {
                sendSMS();
            } else {
                requestPermissions();
            }
        });
    }

    private boolean checkPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermissions() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.SEND_SMS, Manifest.permission.POST_NOTIFICATIONS},
                SMS_PERMISSION_CODE);
    }

    private void sendSMS() {
        String number = etNumber.getText().toString().trim();
        String message = etMessage.getText().toString().trim();

        if (number.isEmpty() || message.isEmpty()) {
            Toast.makeText(this, "Please enter number and message", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(number, null, message, null, null);

            // Save to Database in background
            AppDatabase db = AppDatabase.getInstance(this);
            SMSHistory sentSms = new SMSHistory(number, message, "SENT");
            AppDatabase.databaseWriteExecutor.execute(() -> {
                db.smsDao().insert(sentSms);
            });

            Toast.makeText(this, "SMS Sent Successfully!", Toast.LENGTH_SHORT).show();
            finish(); // Go back to home screen
        } catch (Exception e) {
            Toast.makeText(this, "Failed to send: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            sendSMS();
        } else {
            Toast.makeText(this, "Permission Denied", Toast.LENGTH_LONG).show();
        }
    }
}
