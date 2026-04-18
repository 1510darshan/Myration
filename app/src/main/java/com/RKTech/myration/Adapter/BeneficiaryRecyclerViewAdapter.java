package com.RKTech.myration.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.RKTech.myration.Models.Beneficiary;
import com.RKTech.myration.R;

import java.util.List;

public class BeneficiaryRecyclerViewAdapter
        extends RecyclerView.Adapter<BeneficiaryRecyclerViewAdapter.ViewHolder> {

    private final Context context;
    private final List<Beneficiary> beneficiaryList;
    private OnItemClickListener onItemClickListener;
    private OnItemLongClickListener onItemLongClickListener;

    // Interface for item click listener
    public interface OnItemClickListener {
        void onItemClick(Beneficiary beneficiary, int position);
    }

    // Interface for item long click listener
    public interface OnItemLongClickListener {
        void onItemLongClick(Beneficiary beneficiary, int position, View view);
    }

    public BeneficiaryRecyclerViewAdapter(Context context, List<Beneficiary> beneficiaryList) {
        this.context = context;
        this.beneficiaryList = beneficiaryList;
    }

    // Setter for click listener
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    // Setter for long click listener
    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.onItemLongClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.beneficiary_card_background, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Beneficiary beneficiary = beneficiaryList.get(position);

        // Set data
        holder.tvName.setText(beneficiary.getName());
        holder.tvCardNo.setText(beneficiary.getRCNumber());

        // Set status icon
        if (beneficiary.getStatus() == 1) {
            holder.StatusImage.setImageResource(R.drawable.checked);
        } else {
            holder.StatusImage.setImageResource(R.drawable.remove);
        }

        // Set click listener
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(beneficiary, position);
            }
        });

        // Set long click listener
        holder.itemView.setOnLongClickListener(v -> {
            if (onItemLongClickListener != null) {
                onItemLongClickListener.onItemLongClick(beneficiary, position, v);
                return true; // Consume the long click
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return beneficiaryList == null ? 0 : beneficiaryList.size();
    }

    // ViewHolder class
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCardNo;
        ImageView StatusImage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            // Link views
            tvName = itemView.findViewById(R.id.tvItemName);
            tvCardNo = itemView.findViewById(R.id.tvRationCardNumber);
            StatusImage = itemView.findViewById(R.id.viewColorIndicator);
        }
    }
}