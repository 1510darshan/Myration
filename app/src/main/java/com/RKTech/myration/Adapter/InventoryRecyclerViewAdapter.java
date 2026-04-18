package com.RKTech.myration.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.RKTech.myration.Models.Inventory;
import com.RKTech.myration.R;

import java.util.List;

public class InventoryRecyclerViewAdapter extends RecyclerView.Adapter<InventoryRecyclerViewAdapter.ViewHolder> {

    private final Context context;
    private final List<Inventory> inventoryList;
    private OnItemClickListener onItemClickListener;
    private OnItemLongClickListener onItemLongClickListener;  // ✅ NEW

    // Constructor
    public InventoryRecyclerViewAdapter(Context context, List<Inventory> inventoryList) {
        this.context = context;
        this.inventoryList = inventoryList;
    }

    // Interface for item click listener
    public interface OnItemClickListener {
        void onItemClick(Inventory item, int position);
    }

    // ✅ NEW: Interface for item long click listener
    public interface OnItemLongClickListener {
        void onItemLongClick(Inventory item, int position, View view);
    }

    // Method to set click listener
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    // ✅ NEW: Method to set long click listener
    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.onItemLongClickListener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStockName, tvQuantity, tvReceived, tvDistributed, tvAvailable,
                tvStockPercentage, tvStockStatus;
        View viewStatusIndicator;
        ProgressBar progressStockLevel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvStockName = itemView.findViewById(R.id.tvStockName);
            tvStockStatus = itemView.findViewById(R.id.tvStockStatus);
            viewStatusIndicator = itemView.findViewById(R.id.viewStatusIndicator);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvReceived = itemView.findViewById(R.id.tvReceived);
            tvDistributed = itemView.findViewById(R.id.tvDistributed);
            tvAvailable = itemView.findViewById(R.id.tvAvailable);
            tvStockPercentage = itemView.findViewById(R.id.tvStockPercentage);
            progressStockLevel = itemView.findViewById(R.id.progressStockLevel);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_stock, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        try {
            Inventory inventory = inventoryList.get(position);

            // Set stock name
            holder.tvStockName.setText(inventory.getStockName());

            // Parse values safely
            int quantity = parseIntSafely(inventory.getQuantity());
            int received = parseIntSafely(inventory.getReceived());
            int distributed = parseIntSafely(inventory.getDistributed());
            int available = parseIntSafely(inventory.getAvailable());

            // Set quantity with "kg" suffix
            holder.tvQuantity.setText(quantity + " kg");

            // Set received with "+" prefix and "kg" suffix
            holder.tvReceived.setText("+" + received + " kg");

            // Set distributed with "kg" suffix
            holder.tvDistributed.setText(distributed + " kg");

            // Set available with "kg" suffix
            holder.tvAvailable.setText(available + " kg");

            // Calculate and set stock level
            int stockLevel = parseIntSafely(inventory.getStockLevel());
            holder.tvStockPercentage.setText(stockLevel + "%");
            holder.progressStockLevel.setProgress(stockLevel);

            // Determine and set stock status
            String status;
            int statusColor;
            int indicatorColor;

            if (available == 0) {
                status = "Out of Stock";
                statusColor = context.getColor(R.color.error);
                indicatorColor = R.drawable.circle_red;
            } else if (available < 100) {
                status = "Low Stock";
                statusColor = context.getColor(R.color.warning);
                indicatorColor = R.drawable.circle_yellow;
            } else {
                status = "In Stock";
                statusColor = context.getColor(R.color.success);
                indicatorColor = R.drawable.circle_green;
            }

            holder.tvStockStatus.setText(status);
            holder.tvStockStatus.setTextColor(statusColor);

            if (holder.viewStatusIndicator != null) {
                holder.viewStatusIndicator.setBackgroundResource(indicatorColor);
            }

            // Set progress bar color based on stock level
            if (stockLevel < 30) {
                holder.progressStockLevel.setProgressTintList(
                        context.getColorStateList(R.color.error));
            } else if (stockLevel < 60) {
                holder.progressStockLevel.setProgressTintList(
                        context.getColorStateList(R.color.warning));
            } else {
                holder.progressStockLevel.setProgressTintList(
                        context.getColorStateList(R.color.success));
            }

            // ✅ Set click listener
            holder.itemView.setOnClickListener(v -> {
                if (onItemClickListener != null) {
                    onItemClickListener.onItemClick(inventory, position);
                }
            });

            // ✅ NEW: Set long click listener
            holder.itemView.setOnLongClickListener(v -> {
                if (onItemLongClickListener != null) {
                    onItemLongClickListener.onItemLongClick(inventory, position, v);
                    return true;  // Consume the long click event
                }
                return false;
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return inventoryList == null ? 0 : inventoryList.size();
    }

    // Helper method to safely parse integers
    private int parseIntSafely(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return 0;
        }
    }
}