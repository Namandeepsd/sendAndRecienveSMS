package com.example.sendandrecienvesms;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SMSAdapter extends RecyclerView.Adapter<SMSAdapter.ViewHolder> {

    private List<SMSHistory> smsList;

    public SMSAdapter(List<SMSHistory> smsList) {
        this.smsList = smsList;
    }

    public void updateList(List<SMSHistory> newList) {
        this.smsList = newList;
        notifyDataSetChanged();
    }

     @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sms, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SMSHistory sms = smsList.get(position);

        holder.tvNumber.setText(sms.getPhoneNumber());
        holder.tvMessage.setText(sms.getMessage());
        holder.tvType.setText(sms.getType());

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault());
        holder.tvTime.setText(sdf.format(new Date(sms.getTimestamp())));

        // Color coding
        if (sms.getType().equals("SENT")) {
            holder.tvType.setTextColor(0xFF4CAF50); // Green
        } else {
            holder.tvType.setTextColor(0xFFFF9800); // Orange
        }
    }

    @Override
    public int getItemCount() {
        return smsList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNumber, tvMessage, tvType, tvTime;

        ViewHolder(View itemView) {
            super(itemView);
            tvNumber = itemView.findViewById(R.id.tvNumber);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvType = itemView.findViewById(R.id.tvType);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }
}