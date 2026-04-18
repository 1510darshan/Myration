package com.RKTech.myration.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.RKTech.myration.Models.DashboardInventory;
import com.RKTech.myration.R;

import java.util.List;

public class DashboardInventroyItemRecyclerViewAdapter extends
        RecyclerView.Adapter<DashboardInventroyItemRecyclerViewAdapter.ViewHolder> {

    private final Context context;
    private final List<DashboardInventory> dashboardInventoryList;


    String DistributedStatement;

    public DashboardInventroyItemRecyclerViewAdapter(Context context, List<DashboardInventory> dashboardInventoryList) {
        this.context = context;
        this.dashboardInventoryList = dashboardInventoryList;
    }



    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_inventory,parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DashboardInventroyItemRecyclerViewAdapter.ViewHolder holder, int position) {
        DashboardInventory dashboardInventory = dashboardInventoryList.get(position);

        DistributedStatement = "Distributed: "+dashboardInventory.getQuantity()+"kg Today";
        holder.ItemName.setText(dashboardInventory.getItemName());
        holder.Quantity.setText(DistributedStatement);
    }

    @Override
    public int getItemCount() {
        return dashboardInventoryList == null ? 0 : dashboardInventoryList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{

        TextView ItemName, Quantity;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ItemName = itemView.findViewById(R.id.tvItemName);
            Quantity = itemView.findViewById(R.id.tvDistributed);
        }


    }
}
