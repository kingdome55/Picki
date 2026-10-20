package com.sidutech.express.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.sidutech.express.R;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.enity.ExpressItem;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ReceivedExpressAdapter extends RecyclerView.Adapter<ReceivedExpressAdapter.ViewHolder> {
    private List<ExpressItem> receivedItems;

    public ReceivedExpressAdapter(List<ExpressItem> items) {
        this.receivedItems = items;
    }

    public void updateItems(List<ExpressItem> newItems) {
        this.receivedItems = newItems;
        notifyDataSetChanged();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_received_express, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final ViewHolder holder, int position) {
        final ExpressItem expressItem = this.receivedItems.get(position);
        holder.tvAddress.setText(expressItem.getAddress());
        holder.btnMore.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.adapter.ReceivedExpressAdapter$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ReceivedExpressAdapter.this.m353lambda$onBindViewHolder$0$comsidutechexpressadapterReceivedExpressAdapter(holder, expressItem, view);
            }
        });
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("HH:mm", Locale.getDefault());
        holder.tvArrivalTime.setText(simpleDateFormat.format(expressItem.getDate()));
        holder.tvReceiveTime.setText(simpleDateFormat.format(expressItem.getReceivedDate()));
        holder.tvTimeShort.setText(simpleDateFormat2.format(expressItem.getReceivedDate()));
        holder.tvCode.setText(expressItem.getPickupCode());
        holder.tvCompany.setText(expressItem.getCompany());
    }

    /* JADX INFO: renamed from: lambda$onBindViewHolder$0$com-sidutech-express-adapter-ReceivedExpressAdapter, reason: not valid java name */
    /* synthetic */ void m353lambda$onBindViewHolder$0$comsidutechexpressadapterReceivedExpressAdapter(ViewHolder viewHolder, ExpressItem expressItem, View view) {
        showPopupMenu(viewHolder.btnMore, expressItem);
    }

    private void showPopupMenu(View anchor, final ExpressItem item) {
        final Context context = anchor.getContext();
        PopupMenu popupMenu = new PopupMenu(context, anchor);
        popupMenu.getMenuInflater().inflate(R.menu.received_item_menu, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.sidutech.express.adapter.ReceivedExpressAdapter$$ExternalSyntheticLambda0
            @Override // android.widget.PopupMenu.OnMenuItemClickListener
            public final boolean onMenuItemClick(MenuItem menuItem) {
                return ReceivedExpressAdapter.this.m354lambda$showPopupMenu$1$comsidutechexpressadapterReceivedExpressAdapter(context, item, menuItem);
            }
        });
        popupMenu.show();
    }

    /* JADX INFO: renamed from: lambda$showPopupMenu$1$com-sidutech-express-adapter-ReceivedExpressAdapter, reason: not valid java name */
    /* synthetic */ boolean m354lambda$showPopupMenu$1$comsidutechexpressadapterReceivedExpressAdapter(Context context, ExpressItem expressItem, MenuItem menuItem) {
        if (menuItem.getItemId() != R.id.action_mark_unreceived) {
            return false;
        }
        markAsUnreceived(context, expressItem);
        return true;
    }

    private void markAsUnreceived(Context context, ExpressItem item) {
        ExpressItemDao.getInstance(context).updateItemReceivedStatus(item.getId(), false);
        int iIndexOf = this.receivedItems.indexOf(item);
        if (iIndexOf < 0 || iIndexOf >= this.receivedItems.size()) {
            return;
        }
        this.receivedItems.remove(iIndexOf);
        notifyItemRemoved(iIndexOf);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.receivedItems.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageButton btnMore;
        TextView tvAddress;
        TextView tvArrivalTime;
        TextView tvCode;
        TextView tvCompany;
        TextView tvReceiveTime;
        TextView tvStatus;
        TextView tvTimeShort;

        ViewHolder(View itemView) {
            super(itemView);
            this.tvAddress = (TextView) itemView.findViewById(R.id.tv_address);
            this.tvCode = (TextView) itemView.findViewById(R.id.tv_code);
            this.tvCompany = (TextView) itemView.findViewById(R.id.tv_company);
            this.tvArrivalTime = (TextView) itemView.findViewById(R.id.tv_arrival_time);
            this.tvReceiveTime = (TextView) itemView.findViewById(R.id.tv_receive_time);
            this.tvTimeShort = (TextView) itemView.findViewById(R.id.tv_time_short);
            this.tvStatus = (TextView) itemView.findViewById(R.id.tv_status);
            this.btnMore = (ImageButton) itemView.findViewById(R.id.btn_more);
        }
    }
}
