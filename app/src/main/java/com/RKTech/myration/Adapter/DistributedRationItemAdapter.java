package com.RKTech.myration.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.RKTech.myration.R;

import java.util.List;

public class DistributedRationItemAdapter extends RecyclerView.Adapter<DistributedRationItemAdapter.ViewHolder> {

    private final Context context;
    private final List<DistributionHistoryAdapter.DistributedRationItem> items;

    public DistributedRationItemAdapter(Context context, List<DistributionHistoryAdapter.DistributedRationItem> items) {
        this.context = context;
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_distributed_ration, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DistributionHistoryAdapter.DistributedRationItem item = items.get(position);

        holder.tvRationName.setText(item.getRationName());
        holder.tvQuantity.setText(item.getQuantity() + " " + item.getUnit());
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRationName, tvQuantity;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvRationName = itemView.findViewById(R.id.tvRationName);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
        }
    }
}