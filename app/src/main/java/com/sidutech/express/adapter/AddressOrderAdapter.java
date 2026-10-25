package com.sidutech.express.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.sidutech.express.R;
import java.util.Collections;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AddressOrderAdapter extends RecyclerView.Adapter<AddressOrderAdapter.ViewHolder> {
    private List<String> addresses;
    private OnItemMoveListener onItemMoveListener;

    public interface OnItemMoveListener {
        void onItemMove(int fromPosition, int toPosition);
    }

    public AddressOrderAdapter(List<String> addresses, OnItemMoveListener listener) {
        this.addresses = addresses;
        this.onItemMoveListener = listener;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_address_order, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final ViewHolder holder, int position) {
        holder.tvAddress.setText(this.addresses.get(position));
        holder.tvIndex.setText(String.valueOf(position + 1));
        holder.ivDrag.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.sidutech.express.adapter.AddressOrderAdapter$$ExternalSyntheticLambda0
            @Override // android.view.View.OnLongClickListener
            public final boolean onLongClick(View view) {
                return AddressOrderAdapter.lambda$onBindViewHolder$0(holder, view);
            }
        });
    }

    static /* synthetic */ boolean lambda$onBindViewHolder$0(ViewHolder viewHolder, View view) {
        viewHolder.itemView.startDragAndDrop(null, new View.DragShadowBuilder(view), null, 0);
        return true;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.addresses.size();
    }

    public void onItemMove(int fromPosition, int toPosition) {
        OnItemMoveListener onItemMoveListener = this.onItemMoveListener;
        if (onItemMoveListener != null) {
            onItemMoveListener.onItemMove(fromPosition, toPosition);
        }
        Collections.swap(this.addresses, fromPosition, toPosition);
        notifyItemMoved(fromPosition, toPosition);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivDrag;
        TextView tvAddress;
        TextView tvIndex;

        ViewHolder(View itemView) {
            super(itemView);
            this.tvIndex = (TextView) itemView.findViewById(R.id.tv_index);
            this.tvAddress = (TextView) itemView.findViewById(R.id.tv_address);
            this.ivDrag = (ImageView) itemView.findViewById(R.id.iv_drag);
        }
    }
}
