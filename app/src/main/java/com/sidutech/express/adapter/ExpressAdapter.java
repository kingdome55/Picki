package com.sidutech.express.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.sidutech.express.R;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.enity.ExpressItem;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ExpressAdapter extends RecyclerView.Adapter<ExpressAdapter.ViewHolder> {
    private OnCheckChangeListener checkChangeListener;
    private List<ExpressItem> items;

    public interface OnCheckChangeListener {
        void onCheckChanged();
    }

    public void setOnCheckChangeListener(OnCheckChangeListener listener) {
        this.checkChangeListener = listener;
    }

    public ExpressAdapter(List<ExpressItem> expressItems) {
        this.items = expressItems;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_express, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final ViewHolder holder, int position) {
        final ExpressItem expressItem = this.items.get(position);
        holder.tvAddress.setText(expressItem.getAddress());
        holder.tvPickupCode.setText(expressItem.getPickupCode());
        holder.tvCompany.setText(expressItem.getCompany());
        holder.rbExpress.setChecked(expressItem.isReceived());
        holder.rbExpress.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.sidutech.express.adapter.ExpressAdapter$$ExternalSyntheticLambda0
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                ExpressAdapter.this.m340lambda$onBindViewHolder$0$comsidutechexpressadapterExpressAdapter(expressItem, compoundButton, z);
            }
        });
        holder.rbExpress.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.sidutech.express.adapter.ExpressAdapter$$ExternalSyntheticLambda1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                ExpressAdapter.this.m341lambda$onBindViewHolder$2$comsidutechexpressadapterExpressAdapter(expressItem, holder, compoundButton, z);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onBindViewHolder$0$com-sidutech-express-adapter-ExpressAdapter, reason: not valid java name */
    /* synthetic */ void m340lambda$onBindViewHolder$0$comsidutechexpressadapterExpressAdapter(ExpressItem expressItem, CompoundButton compoundButton, boolean z) {
        expressItem.setReceived(z);
        OnCheckChangeListener onCheckChangeListener = this.checkChangeListener;
        if (onCheckChangeListener != null) {
            onCheckChangeListener.onCheckChanged();
        }
    }

    /* JADX INFO: renamed from: lambda$onBindViewHolder$2$com-sidutech-express-adapter-ExpressAdapter, reason: not valid java name */
    /* synthetic */ void m341lambda$onBindViewHolder$2$comsidutechexpressadapterExpressAdapter(final ExpressItem expressItem, final ViewHolder viewHolder, CompoundButton compoundButton, final boolean z) {
        expressItem.setReceived(z);
        new Thread(new Runnable() { // from class: com.sidutech.express.adapter.ExpressAdapter$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                ExpressItemDao.getInstance(viewHolder.itemView.getContext().getApplicationContext()).updateItemReceivedStatus(expressItem.getId(), z);
            }
        }).start();
        OnCheckChangeListener onCheckChangeListener = this.checkChangeListener;
        if (onCheckChangeListener != null) {
            onCheckChangeListener.onCheckChanged();
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        List<ExpressItem> list = this.items;
        if (list != null) {
            return list.size();
        }
        return 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox rbExpress;
        TextView tvAddress;
        TextView tvCompany;
        TextView tvPickupCode;

        ViewHolder(View itemView) {
            super(itemView);
            this.rbExpress = (CheckBox) itemView.findViewById(R.id.rbExpress);
            this.tvAddress = (TextView) itemView.findViewById(R.id.tvAddress);
            this.tvPickupCode = (TextView) itemView.findViewById(R.id.tvPickupCode);
            this.tvCompany = (TextView) itemView.findViewById(R.id.tvCompany);
        }
    }
}
