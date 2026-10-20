package com.sidutech.express.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.sidutech.express.R;
import com.sidutech.express.enity.MeInfo;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class MeAdapter extends BaseAdapter {
    private LayoutInflater mInflater;
    private List<MeInfo> meInfoList;

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    public MeAdapter(Context context, List<MeInfo> meInfoListValue) {
        this.mInflater = LayoutInflater.from(context);
        this.meInfoList = meInfoListValue;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.meInfoList.size();
    }

    @Override // android.widget.Adapter
    public Object getItem(int position) {
        return this.meInfoList.get(position);
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder;
        if (convertView == null) {
            convertView = this.mInflater.inflate(R.layout.activity_me_item, parent, false);
            viewHolder = new ViewHolder();
            viewHolder.meNameTv = (TextView) convertView.findViewById(R.id.tv_meItemName);
            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
        viewHolder.meNameTv.setText(this.meInfoList.get(position).getName());
        return convertView;
    }

    private class ViewHolder {
        TextView meNameTv;

        private ViewHolder() {
        }
    }
}
