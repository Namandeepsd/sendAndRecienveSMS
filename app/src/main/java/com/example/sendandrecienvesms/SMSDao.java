package com.example.sendandrecienvesms;


import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface SMSDao {

    @Insert
    void insert(SMSHistory sms);

    @Query("SELECT * FROM sms_history ORDER BY timestamp DESC")
    LiveData<List<SMSHistory>> getAllSMS();

    @Query("SELECT * FROM sms_history WHERE phoneNumber LIKE '%' || :search || '%' ORDER BY timestamp DESC")
    LiveData<List<SMSHistory>> searchSMS(String search);
}