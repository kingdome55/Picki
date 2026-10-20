package com.sidutech.express.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.sidutech.express.R;
import com.sidutech.express.enity.ExpressItem;
import com.sidutech.express.util.CompanyStyleUtil;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class DeliveryListAdapter extends BaseAdapter {
    private final Context context;
    private final List<ExpressItem> items;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private final SimpleDateFormat receivedTimeFormat = new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault());

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    public DeliveryListAdapter(Context context, List<ExpressItem> items) {
        this.context = context;
        this.items = items;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.items.size();
    }

    @Override // android.widget.Adapter
    public ExpressItem getItem(int position) {
        return this.items.get(position);
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder;
        if (convertView == null) {
            convertView = LayoutInflater.from(this.context).inflate(R.layout.item_delivery_detail, parent, false);
            viewHolder = new ViewHolder();
            viewHolder.tvTime = (TextView) convertView.findViewById(R.id.tv_time);
            viewHolder.tvLocation = (TextView) convertView.findViewById(R.id.tv_location);
            viewHolder.tvCode = (TextView) convertView.findViewById(R.id.tv_code);
            viewHolder.tvCompany = (TextView) convertView.findViewById(R.id.tv_company);
            viewHolder.tvStatus = (TextView) convertView.findViewById(R.id.tv_status);
            viewHolder.tvReceivedTime = (TextView) convertView.findViewById(R.id.tv_received_time);
            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
        ExpressItem item = getItem(position);
        viewHolder.tvTime.setText(this.timeFormat.format(item.getDate()));
        viewHolder.tvLocation.setText(item.getAddress());
        viewHolder.tvCode.setText(item.getPickupCode());
        viewHolder.tvCompany.setText(item.getCompany());
        CompanyStyleUtil.setCompanyStyle(viewHolder.tvCompany, item.getCompany());
        if (item.isReceived()) {
            viewHolder.tvStatus.setText("已签收");
            viewHolder.tvStatus.setTextColor(this.context.getResources().getColor(R.color.green));
            if (item.getReceivedDate() != null) {
                viewHolder.tvReceivedTime.setText("签收时间 " + this.receivedTimeFormat.format(item.getReceivedDate()));
                viewHolder.tvReceivedTime.setVisibility(0);
            } else {
                viewHolder.tvReceivedTime.setVisibility(8);
            }
        } else {
            viewHolder.tvStatus.setText("未签收");
            viewHolder.tvStatus.setTextColor(this.context.getResources().getColor(R.color.red));
            viewHolder.tvReceivedTime.setText("签收时间 --");
        }
        return convertView;
    }

    private static class ViewHolder {
        TextView tvCode;
        TextView tvCompany;
        TextView tvLocation;
        TextView tvReceivedTime;
        TextView tvStatus;
        TextView tvTime;

        private ViewHolder() {
        }
    }
}
