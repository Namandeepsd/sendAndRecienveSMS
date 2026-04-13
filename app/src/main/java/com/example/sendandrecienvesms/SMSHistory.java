package com.example.sendandrecienvesms;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sms_history")
public class SMSHistory {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String phoneNumber;
    private String message;
    private String type;        // "SENT" or "RECEIVED"
    private long timestamp;

    // Constructor
    public SMSHistory(String phoneNumber, String message, String type) {
        this.phoneNumber = phoneNumber;
        this.message = message;
        this.type = type;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getMessage() {
        return message;
    }

    public String getType() {
        return type;
    }

    public long getTimestamp() {
        return timestamp;
    }

    // Setters (Required by Room)
    public void setId(int id) {
        this.id = id;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}