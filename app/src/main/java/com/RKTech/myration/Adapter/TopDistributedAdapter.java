package com.RKTech.myration.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.RKTech.myration.Models.TopDistributedItem;
import com.RKTech.myration.R;

import java.util.List;
import java.util.Locale;

public class TopDistributedAdapter extends RecyclerView.Adapter<TopDistributedAdapter.ViewHolder> {

    private final Context context;
    private final List<TopDistributedItem> itemList;

    public TopDistributedAdapter(Context context, List<TopDistributedItem> itemList) {
        this.context = context;
        this.itemList = itemList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_top_distributed, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        try {
            TopDistributedItem item = itemList.get(position);

            // Set rank
            holder.tvRank.setText(String.valueOf(item.getRank()));

            // Set item name
            holder.tvItemName.setText(item.getItemName());

            // Set quantity
            String quantityText = String.format(Locale.getDefault(), "%.0f %s distributed",
                    item.getQuantity(), item.getUnit());
            holder.tvItemQuantity.setText(quantityText);

            // Set percentage
            holder.tvPercentage.setText(String.format(Locale.getDefault(), "%.0f%%", item.getPercentage()));

            // Set progress bar
            holder.progressBar.setProgress((int) item.getPercentage());

            // Set rank badge color based on position
            if (position == 0) {
                holder.tvRank.setBackgroundResource(R.drawable.rank_badge_gold);
            } else if (position == 1) {
                holder.tvRank.setBackgroundResource(R.drawable.rank_badge_silver);
            } else if (position == 2) {
                holder.tvRank.setBackgroundResource(R.drawable.rank_badge_bronze);
            } else {
                holder.tvRank.setBackgroundResource(R.drawable.rank_badge_background);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return itemList == null ? 0 : itemList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRank, tvItemName, tvItemQuantity, tvPercentage;
        ProgressBar progressBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRank = itemView.findViewById(R.id.tvRank);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvItemQuantity = itemView.findViewById(R.id.tvItemQuantity);
            tvPercentage = itemView.findViewById(R.id.tvPercentage);
            progressBar = itemView.findViewById(R.id.progressBar);
        }
    }
}