package com.sidutech.express.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.sidutech.express.R;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.enity.DateGroup;
import com.sidutech.express.enity.ExpressItem;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class DateGroupAdapter extends RecyclerView.Adapter<DateGroupAdapter.ViewHolder> {
    private List<DateGroup> groups;
    private OnGroupClickListener onGroupClickListener;

    public interface OnGroupClickListener {
        void onGroupClick(int position);
    }

    public void setOnGroupClickListener(OnGroupClickListener listener) {
        this.onGroupClickListener = listener;
    }

    public DateGroupAdapter(List<DateGroup> groups) {
        this.groups = groups;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_date_group, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final ViewHolder holder, final int position) {
        int i;
        final DateGroup dateGroup = this.groups.get(position);
        final List<ExpressItem> expressItems = dateGroup.getExpressItems();
        holder.tvDate.setText(dateGroup.getDate());
        Iterator<ExpressItem> it = expressItems.iterator();
        int i2 = 0;
        while (it.hasNext()) {
            if (it.next().isReceived()) {
                i2++;
            }
        }
        int size = expressItems.size();
        boolean z = i2 == size;
        holder.rbDate.setOnCheckedChangeListener(null);
        holder.rbDate.setChecked(z);
        final boolean z2 = z;
        holder.rbDate.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.sidutech.express.adapter.DateGroupAdapter$$ExternalSyntheticLambda2
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z3) {
                DateGroupAdapter.this.m336lambda$onBindViewHolder$1$comsidutechexpressadapterDateGroupAdapter(z2, dateGroup, position, expressItems, holder, compoundButton, z3);
            }
        });
        if (z) {
            holder.tvSignCount.setText("全部签收");
            holder.tvUnSignCount.setVisibility(8);
            if (dateGroup.isExpandedByUser()) {
                i = 0;
            } else {
                dateGroup.setExpanded(false);
                i = 0;
            }
        } else {
            holder.tvSignCount.setText("已签收:" + i2);
            holder.tvUnSignCount.setText("待签收:" + (size - i2));
            i = 0;
            holder.tvUnSignCount.setVisibility(0);
            dateGroup.setExpandedByUser(false);
        }
        holder.itemView.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.adapter.DateGroupAdapter$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DateGroupAdapter.this.m337lambda$onBindViewHolder$2$comsidutechexpressadapterDateGroupAdapter(holder, dateGroup, position, view);
            }
        });
        if (dateGroup.isExpanded()) {
            holder.rvExpressItems.setVisibility(i);
            holder.ivExpand.setRotation(180.0f);
            initExpressAdapter(holder.rvExpressItems, dateGroup, position);
        } else {
            holder.rvExpressItems.setVisibility(8);
            holder.ivExpand.setRotation(0.0f);
        }
    }

    /* JADX INFO: renamed from: lambda$onBindViewHolder$1$com-sidutech-express-adapter-DateGroupAdapter, reason: not valid java name */
    /* synthetic */ void m336lambda$onBindViewHolder$1$comsidutechexpressadapterDateGroupAdapter(boolean z, DateGroup dateGroup, int i, final List list, final ViewHolder viewHolder, CompoundButton compoundButton, final boolean z2) {
        if (z && z2) {
            dateGroup.setExpanded(true);
            dateGroup.setExpandedByUser(true);
            notifyItemChanged(i);
        } else if (!z) {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                ((ExpressItem) it.next()).setReceived(z2);
            }
            new Thread(new Runnable() { // from class: com.sidutech.express.adapter.DateGroupAdapter$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    DateGroupAdapter.lambda$onBindViewHolder$0(viewHolder, list, z2);
                }
            }).start();
        }
        notifyItemChanged(i);
    }

    static /* synthetic */ void lambda$onBindViewHolder$0(ViewHolder viewHolder, List list, boolean z) {
        ExpressItemDao expressItemDao = ExpressItemDao.getInstance(viewHolder.itemView.getContext().getApplicationContext());
        ArrayList arrayList = new ArrayList();
        Iterator it = list.iterator();
        while (it.hasNext()) {
            arrayList.add(Long.valueOf(((ExpressItem) it.next()).getId()));
        }
        expressItemDao.bulkUpdateReceivedStatus(arrayList, z);
    }

    /* JADX INFO: renamed from: lambda$onBindViewHolder$2$com-sidutech-express-adapter-DateGroupAdapter, reason: not valid java name */
    /* synthetic */ void m337lambda$onBindViewHolder$2$comsidutechexpressadapterDateGroupAdapter(ViewHolder viewHolder, DateGroup dateGroup, int i, View view) {
        if (view != viewHolder.rbDate) {
            dateGroup.setExpanded(!dateGroup.isExpanded());
            dateGroup.setExpandedByUser(true);
            notifyItemChanged(i);
        }
    }

    private int calculateSignedCount(DateGroup group) {
        Iterator<ExpressItem> it = group.getExpressItems().iterator();
        int i = 0;
        while (it.hasNext()) {
            if (it.next().isReceived()) {
                i++;
            }
        }
        return i;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        List<DateGroup> list = this.groups;
        if (list != null) {
            return list.size();
        }
        return 0;
    }

    private void initExpressAdapter(RecyclerView rv, DateGroup group, final int groupPosition) {
        ExpressAdapter expressAdapter = new ExpressAdapter(group.getExpressItems());
        expressAdapter.setOnCheckChangeListener(new ExpressAdapter.OnCheckChangeListener() { // from class: com.sidutech.express.adapter.DateGroupAdapter$$ExternalSyntheticLambda1
            @Override // com.sidutech.express.adapter.ExpressAdapter.OnCheckChangeListener
            public final void onCheckChanged() {
                DateGroupAdapter.this.m335lambda$initExpressAdapter$3$comsidutechexpressadapterDateGroupAdapter(groupPosition);
            }
        });
        rv.setLayoutManager(new LinearLayoutManager(rv.getContext()));
        rv.setAdapter(expressAdapter);
    }

    /* JADX INFO: renamed from: lambda$initExpressAdapter$3$com-sidutech-express-adapter-DateGroupAdapter, reason: not valid java name */
    /* synthetic */ void m335lambda$initExpressAdapter$3$comsidutechexpressadapterDateGroupAdapter(int i) {
        notifyItemChanged(i);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivExpand;
        CheckBox rbDate;
        RecyclerView rvExpressItems;
        TextView tvDate;
        TextView tvSignCount;
        TextView tvUnSignCount;

        ViewHolder(View itemView) {
            super(itemView);
            this.rbDate = (CheckBox) itemView.findViewById(R.id.rbDate);
            this.tvDate = (TextView) itemView.findViewById(R.id.tvDate);
            this.ivExpand = (ImageView) itemView.findViewById(R.id.ivExpand);
            this.rvExpressItems = (RecyclerView) itemView.findViewById(R.id.rvExpressItems);
            this.tvSignCount = (TextView) itemView.findViewById(R.id.tvSignCount);
            this.tvUnSignCount = (TextView) itemView.findViewById(R.id.tvUnSignCount);
        }
    }
}
