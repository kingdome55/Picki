package com.sidutech.express.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.sidutech.express.R;
import com.sidutech.express.enity.SettingItem;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class SettingsAdapter extends RecyclerView.Adapter<SettingsAdapter.ViewHolder> {
    private List<SettingItem> items;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(SettingItem.ItemType type);
    }

    public SettingsAdapter(List<SettingItem> items, OnItemClickListener listener) {
        this.items = new ArrayList(items);
        this.listener = listener;
    }

    public void updateItems(List<SettingItem> newItems) {
        this.items.clear();
        this.items.addAll(newItems);
        notifyDataSetChanged();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_setting, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder holder, int position) {
        final SettingItem settingItem = this.items.get(position);
        holder.tvTitle.setText(settingItem.getTitle());
        holder.itemView.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.adapter.SettingsAdapter$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SettingsAdapter.this.m358lambda$onBindViewHolder$0$comsidutechexpressadapterSettingsAdapter(settingItem, view);
            }
        });
        holder.tvTitle.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.primary_text_light));
    }

    /* JADX INFO: renamed from: lambda$onBindViewHolder$0$com-sidutech-express-adapter-SettingsAdapter, reason: not valid java name */
    /* synthetic */ void m358lambda$onBindViewHolder$0$comsidutechexpressadapterSettingsAdapter(SettingItem settingItem, View view) {
        OnItemClickListener onItemClickListener = this.listener;
        if (onItemClickListener != null) {
            onItemClickListener.onItemClick(settingItem.getType());
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;

        ViewHolder(View itemView) {
            super(itemView);
            this.tvTitle = (TextView) itemView.findViewById(R.id.tv_title);
        }
    }
}
