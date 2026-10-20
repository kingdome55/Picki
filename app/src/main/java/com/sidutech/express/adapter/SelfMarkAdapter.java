package com.sidutech.express.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import com.sidutech.express.R;
import com.sidutech.express.enity.CalendarDay;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class SelfMarkAdapter extends BaseAdapter {
    private final Context context;
    private final Calendar currentCalendar;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final List<CalendarDay> days;
    private final Map<String, Boolean> punchRecords;
    private Calendar selectedDate;

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    public SelfMarkAdapter(Context context, List<CalendarDay> days, Map<String, Boolean> punchRecords, Calendar currentCalendar, Calendar selectedDate) {
        this.context = context;
        this.days = days;
        this.punchRecords = punchRecords;
        this.currentCalendar = currentCalendar;
        this.selectedDate = selectedDate;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.days.size();
    }

    @Override // android.widget.Adapter
    public CalendarDay getItem(int position) {
        return this.days.get(position);
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder;
        boolean z = false;
        if (convertView == null) {
            convertView = LayoutInflater.from(this.context).inflate(R.layout.item_calendar_day, parent, false);
            viewHolder = new ViewHolder();
            viewHolder.tvDay = (TextView) convertView.findViewById(R.id.tv_day);
            viewHolder.layoutDelivery = (LinearLayout) convertView.findViewById(R.id.layout_delivery);
            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
        convertView.setBackgroundColor(-1);
        viewHolder.layoutDelivery.setVisibility(0);
        viewHolder.layoutDelivery.removeAllViews();
        CalendarDay item = getItem(position);
        viewHolder.tvDay.setText(String.valueOf(item.getDay()));
        if (item.isCurrentMonth()) {
            viewHolder.tvDay.setTextColor(ViewCompat.MEASURED_STATE_MASK);
            String str = this.dateFormat.format(item.getCalendar().getTime());
            Map<String, Boolean> map = this.punchRecords;
            if (map != null && map.containsKey(str) && this.punchRecords.get(str).booleanValue()) {
                z = true;
            }
            if (z) {
                showPunchIndicator(viewHolder);
            }
            Calendar calendar = item.getCalendar();
            if (this.selectedDate != null && calendar.get(1) == this.selectedDate.get(1) && calendar.get(2) == this.selectedDate.get(2) && calendar.get(5) == this.selectedDate.get(5)) {
                viewHolder.tvDay.setBackgroundResource(R.drawable.bg_selected_circle);
                viewHolder.tvDay.setTextColor(-1);
            } else {
                viewHolder.tvDay.setBackgroundResource(android.R.color.transparent);
                viewHolder.tvDay.setTextColor(ViewCompat.MEASURED_STATE_MASK);
            }
        } else {
            viewHolder.tvDay.setText("");
            viewHolder.tvDay.setBackgroundResource(android.R.color.transparent);
            viewHolder.layoutDelivery.removeAllViews();
        }
        return convertView;
    }

    private void showPunchIndicator(ViewHolder holder) {
        View viewInflate = LayoutInflater.from(this.context).inflate(R.layout.item_delivery_indicator, (ViewGroup) holder.layoutDelivery, false);
        viewInflate.findViewById(R.id.dot).setBackground(ContextCompat.getDrawable(this.context, R.drawable.bg_green_dot));
        holder.layoutDelivery.addView(viewInflate);
        holder.layoutDelivery.requestLayout();
    }

    public void setSelectedDate(Calendar selectedDate) {
        this.selectedDate = selectedDate;
        notifyDataSetChanged();
    }

    private static class ViewHolder {
        LinearLayout layoutDelivery;
        TextView tvDay;

        private ViewHolder() {
        }
    }
}
