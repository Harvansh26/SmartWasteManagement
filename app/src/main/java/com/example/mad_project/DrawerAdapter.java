// DrawerAdapter.java
package com.example.mad_project;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DrawerAdapter extends RecyclerView.Adapter<DrawerAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(String item);
    }

    private List<String> drawerItems;
    private OnItemClickListener listener;

    public DrawerAdapter(List<String> drawerItems, OnItemClickListener listener) {
        this.drawerItems = drawerItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.drawer_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String item = drawerItems.get(position);
        holder.drawerItemText.setText(item);
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return drawerItems.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView drawerItemText;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            drawerItemText = itemView.findViewById(R.id.drawer_item_text);
 }
}
}
