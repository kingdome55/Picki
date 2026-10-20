package com.sidutech.express.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.sidutech.express.AlarmSettingActivity;
import com.sidutech.express.R;
import com.sidutech.express.enity.DaySetting;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class DaySettingAdapter extends RecyclerView.Adapter<DaySettingAdapter.ViewHolder> {
    private Context context;
    private List<DaySetting> daySettings;
    private OnTimeClickListener listener;

    public interface OnTimeClickListener {
        void onTimeClick(DaySetting setting, int position);
    }

    public DaySettingAdapter(List<DaySetting> daySettings, Context context, OnTimeClickListener listener) {
        this.daySettings = daySettings;
        this.context = context;
        this.listener = listener;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_day_setting, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final ViewHolder holder, final int position) {
        final DaySetting daySetting = this.daySettings.get(position);
        holder.tvDay.setText(daySetting.getDayOfWeek());
        holder.tvTime.setText(String.format("%02d:%02d", Integer.valueOf(daySetting.getHour()), Integer.valueOf(daySetting.getMinute())));
        holder.switchActive.setChecked(daySetting.isActive());
        updateTimeTextColor(holder.tvTime, daySetting.isActive());
        setSwitchColors(holder.switchActive);
        if (position == this.daySettings.size() - 1) {
            holder.divider.setVisibility(8);
        } else {
            holder.divider.setVisibility(0);
        }
        holder.itemView.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.adapter.DaySettingAdapter$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DaySettingAdapter.this.m338lambda$onBindViewHolder$0$comsidutechexpressadapterDaySettingAdapter(daySetting, position, view);
            }
        });
        holder.switchActive.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.sidutech.express.adapter.DaySettingAdapter$$ExternalSyntheticLambda1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                DaySettingAdapter.this.m339lambda$onBindViewHolder$1$comsidutechexpressadapterDaySettingAdapter(daySetting, holder, compoundButton, z);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onBindViewHolder$0$com-sidutech-express-adapter-DaySettingAdapter, reason: not valid java name */
    /* synthetic */ void m338lambda$onBindViewHolder$0$comsidutechexpressadapterDaySettingAdapter(DaySetting daySetting, int i, View view) {
        OnTimeClickListener onTimeClickListener = this.listener;
        if (onTimeClickListener != null) {
            onTimeClickListener.onTimeClick(daySetting, i);
        }
    }

    /* JADX INFO: renamed from: lambda$onBindViewHolder$1$com-sidutech-express-adapter-DaySettingAdapter, reason: not valid java name */
    /* synthetic */ void m339lambda$onBindViewHolder$1$comsidutechexpressadapterDaySettingAdapter(DaySetting daySetting, ViewHolder viewHolder, CompoundButton compoundButton, boolean z) {
        daySetting.setActive(z);
        updateTimeTextColor(viewHolder.tvTime, z);
        Context context = this.context;
        if (context instanceof AlarmSettingActivity) {
            ((AlarmSettingActivity) context).saveSettings();
        }
    }

    private void setSwitchColors(SwitchMaterial switchMaterial) {
        switchMaterial.setTrackTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked}, new int[]{-16842912}}, new int[]{ContextCompat.getColor(this.context, R.color.switch_track_checked), ContextCompat.getColor(this.context, R.color.switch_track_unchecked)}));
        switchMaterial.setThumbTintList(ColorStateList.valueOf(ContextCompat.getColor(this.context, android.R.color.white)));
    }

    private void updateTimeTextColor(TextView textView, boolean active) {
        int color;
        if (active) {
            color = ContextCompat.getColor(this.context, R.color.blue);
        } else {
            color = ContextCompat.getColor(this.context, R.color.grey);
        }
        textView.setTextColor(color);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.daySettings.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        View divider;
        SwitchMaterial switchActive;
        TextView tvDay;
        TextView tvTime;

        public ViewHolder(View itemView) {
            super(itemView);
            this.tvDay = (TextView) itemView.findViewById(R.id.tv_day);
            this.tvTime = (TextView) itemView.findViewById(R.id.tv_time);
            this.switchActive = (SwitchMaterial) itemView.findViewById(R.id.switch_active);
            this.divider = itemView.findViewById(R.id.divider_line);
        }
    }
}
