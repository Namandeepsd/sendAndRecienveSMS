package com.example.sendandrecienvesms;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import android.util.Log;
import androidx.core.app.NotificationCompat;

public class SmsReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "SMS_NOTIFICATION_CHANNEL";
    private static final String TAG = "SmsReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction())) {
            
            Log.d(TAG, "SMS Received broadcast caught!");
            
            final PendingResult pendingResult = goAsync();
            
            SmsMessage[] messages = Telephony.Sms.Intents.getMessagesFromIntent(intent);
            if (messages != null && messages.length > 0) {
                for (SmsMessage sms : messages) {
                    String sender = sms.getDisplayOriginatingAddress();
                    String body = sms.getMessageBody();
                    
                    Log.d(TAG, "From: " + sender + ", Message: " + body);

                    // Save to Database in background
                    AppDatabase db = AppDatabase.getInstance(context.getApplicationContext());
                    SMSHistory received = new SMSHistory(sender, body, "RECEIVED");
                    
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        try {
                            db.smsDao().insert(received);
                            Log.d(TAG, "SMS saved to database");
                            // Show Notification after saving
                            showNotification(context, sender, body);
                        } catch (Exception e) {
                            Log.e(TAG, "Error saving SMS", e);
                        } finally {
                            pendingResult.finish();
                        }
                    });
                }
            } else {
                Log.w(TAG, "No messages found in intent");
                pendingResult.finish();
            }
        }
    }

    private void showNotification(Context context, String sender, String message) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, 
                    "SMS Notifications", 
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Shows notifications for incoming SMS");
            nm.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("New SMS from " + sender)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true);

        // Using a unique ID for each notification
        nm.notify((int) System.currentTimeMillis(), builder.build());
    }
}
