package com.example.foundit.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foundit.databinding.ItemRowBinding;
import com.example.foundit.model.Item;
import com.example.foundit.ui.ImageUtil;

import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.VH> {

    public interface OnItemClick {
        void onClick(Item item);
    }

    private List<Item> items;
    private final OnItemClick listener;

    public ItemAdapter(List<Item> items, OnItemClick listener) {
        this.items = items;
        this.listener = listener;
    }

    public void setItems(List<Item> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRowBinding b = ItemRowBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Item item = items.get(position);
        holder.b.tvName.setText(item.getName());
        holder.b.tvType.setText(item.getStatusLabel());
        holder.b.tvType.setTextColor(item.isReturned() ? 0xFF2E7D32 : 0xFFC62828);
        holder.b.tvLocation.setText(item.getLocation());
        holder.b.tvDate.setText(item.getDate());
        ImageUtil.load(holder.b.ivPhoto, item.getPhoto(), 200);
        holder.itemView.setOnClickListener(v -> listener.onClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemRowBinding b;

        VH(ItemRowBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
