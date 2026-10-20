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
import com.sidutech.express.enity.ExpressItem;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class CalendarAdapter extends BaseAdapter {
    private final Context context;
    private final Calendar currentCalendar;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final List<CalendarDay> days;
    private final Map<String, List<ExpressItem>> expressData;
    private Calendar selectedDate;

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    public CalendarAdapter(Context context, List<CalendarDay> days, Map<String, List<ExpressItem>> expressData, Calendar currentCalendar, Calendar selectedDate) {
        this.context = context;
        this.days = days;
        this.expressData = expressData;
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
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 1;
        viewHolder.tvDay.setLayoutParams(layoutParams);
        CalendarDay item = getItem(position);
        viewHolder.tvDay.setText(String.valueOf(item.getDay()));
        if (item.isCurrentMonth()) {
            viewHolder.tvDay.setTextColor(ViewCompat.MEASURED_STATE_MASK);
            showDeliveryIndicators(viewHolder, item);
            Calendar calendar = item.getCalendar();
            if (this.selectedDate != null && calendar.get(1) == this.selectedDate.get(1) && calendar.get(2) == this.selectedDate.get(2) && calendar.get(5) == this.selectedDate.get(5)) {
                viewHolder.tvDay.setBackgroundResource(R.drawable.bg_today_circle);
                viewHolder.tvDay.setTextColor(-1);
            }
        } else {
            viewHolder.tvDay.setText("");
            viewHolder.tvDay.setBackgroundResource(android.R.color.transparent);
            viewHolder.layoutDelivery.removeAllViews();
        }
        return convertView;
    }

    private void showDeliveryIndicators(ViewHolder holder, CalendarDay day) {
        List<ExpressItem> list = this.expressData.get(this.dateFormat.format(day.getCalendar().getTime()));
        if (list != null && !list.isEmpty()) {
            Iterator<ExpressItem> it = list.iterator();
            int i = 0;
            int i2 = 0;
            while (it.hasNext()) {
                if (it.next().isReceived()) {
                    i++;
                } else {
                    i2++;
                }
            }
            holder.layoutDelivery.removeAllViews();
            if (i > 0 && i2 > 0) {
                holder.layoutDelivery.addView(LayoutInflater.from(this.context).inflate(R.layout.item_delivery_indicator_mixed, (ViewGroup) holder.layoutDelivery, false));
            } else if (i > 0) {
                View viewInflate = LayoutInflater.from(this.context).inflate(R.layout.item_delivery_indicator, (ViewGroup) holder.layoutDelivery, false);
                viewInflate.findViewById(R.id.dot).setBackground(ContextCompat.getDrawable(this.context, R.drawable.bg_green_dot));
                holder.layoutDelivery.addView(viewInflate);
            } else if (i2 > 0) {
                View viewInflate2 = LayoutInflater.from(this.context).inflate(R.layout.item_delivery_indicator, (ViewGroup) holder.layoutDelivery, false);
                viewInflate2.findViewById(R.id.dot).setBackground(ContextCompat.getDrawable(this.context, R.drawable.bg_red_dot));
                holder.layoutDelivery.addView(viewInflate2);
            }
        } else {
            holder.layoutDelivery.removeAllViews();
        }
        holder.layoutDelivery.requestLayout();
    }

    private static class ViewHolder {
        LinearLayout layoutDelivery;
        TextView tvDay;

        private ViewHolder() {
        }
    }
}
