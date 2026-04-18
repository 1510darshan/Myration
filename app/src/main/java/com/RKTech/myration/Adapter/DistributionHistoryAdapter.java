package com.RKTech.myration.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.RKTech.myration.Models.DistributionHistoryItem;
import com.RKTech.myration.R;

import java.util.List;

public class DistributionHistoryAdapter extends RecyclerView.Adapter<DistributionHistoryAdapter.ViewHolder> {

    private final Context context;
    private final List<DistributionHistoryItem> historyList;

    public DistributionHistoryAdapter(Context context, List<DistributionHistoryItem> historyList) {
        this.context = context;
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_distribution_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DistributionHistoryItem item = historyList.get(position);

        // Set month/year
        holder.tvMonthYear.setText(item.getMonthYear());

        // Set total quantity
        holder.tvTotalQuantity.setText(item.getTotalQuantity());

        // Set operator
        holder.tvOperator.setText(item.getOperator());

        // Set distribution time if available
        if (item.getDistributionTime() != null && !item.getDistributionTime().isEmpty()) {
            holder.tvDistributionTime.setText(item.getDistributionTime());
            holder.tvDistributionTime.setVisibility(View.VISIBLE);
        } else {
            holder.tvDistributionTime.setVisibility(View.GONE);
        }

        // Setup nested RecyclerView for distributed items
        setupDistributedItemsRecyclerView(holder.recyclerViewDistributedItems, item.getDistributedItems());
    }

    private void setupDistributedItemsRecyclerView(RecyclerView recyclerView, List<DistributedRationItem> items) {
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        DistributedRationItemAdapter adapter = new DistributedRationItemAdapter(context, items);
        recyclerView.setAdapter(adapter);
        recyclerView.setNestedScrollingEnabled(false);
    }

    @Override
    public int getItemCount() {
        return historyList != null ? historyList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMonthYear, tvTotalQuantity, tvOperator, tvDistributionTime;
        RecyclerView recyclerViewDistributedItems;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvMonthYear = itemView.findViewById(R.id.tvMonthYear);
            tvTotalQuantity = itemView.findViewById(R.id.tvTotalQuantity);
            tvOperator = itemView.findViewById(R.id.tvOperator);
            tvDistributionTime = itemView.findViewById(R.id.tvDistributionTime);
            recyclerViewDistributedItems = itemView.findViewById(R.id.recyclerViewDistributedItems);
        }
    }

    // Inner class for distributed ration items
    public static class DistributedRationItem {
        private String rationName;
        private String quantity;
        private String unit;

        public DistributedRationItem(String rationName, String quantity, String unit) {
            this.rationName = rationName;
            this.quantity = quantity;
            this.unit = unit;
        }

        public String getRationName() { return rationName; }
        public String getQuantity() { return quantity; }
        public String getUnit() { return unit; }
    }
}