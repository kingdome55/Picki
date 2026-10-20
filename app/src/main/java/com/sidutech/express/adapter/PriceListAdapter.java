package com.sidutech.express.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import com.sidutech.express.R;
import com.sidutech.express.serverenity.VipPriceItem;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class PriceListAdapter extends BaseAdapter {
    private Context context;
    private List<VipPriceItem> priceItems;
    private int selectedPosition = -1;

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    public PriceListAdapter(Context context, List<VipPriceItem> priceItems) {
        this.context = context;
        this.priceItems = priceItems;
    }

    public void updateData(List<VipPriceItem> newItems) {
        this.priceItems = newItems;
        notifyDataSetChanged();
    }

    @Override // android.widget.Adapter
    public int getCount() {
        List<VipPriceItem> list = this.priceItems;
        if (list != null) {
            return list.size();
        }
        return 0;
    }

    @Override // android.widget.Adapter
    public VipPriceItem getItem(int position) {
        return this.priceItems.get(position);
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder;
        if (convertView == null) {
            convertView = LayoutInflater.from(this.context).inflate(R.layout.item_price_card, parent, false);
            viewHolder = new ViewHolder(convertView);
            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
        viewHolder.bindData(getItem(position), position == this.selectedPosition);
        return convertView;
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }

    public int getSelectedPosition() {
        return this.selectedPosition;
    }

    static class ViewHolder {
        private final CardView cardView;
        TextView tvBillingCycle;
        TextView tvDiscountText;
        TextView tvPlanName;
        TextView tvPrice;

        ViewHolder(View view) {
            this.cardView = (CardView) view;
            this.tvPlanName = (TextView) view.findViewById(R.id.tv_plan_name);
            this.tvPrice = (TextView) view.findViewById(R.id.tv_price);
            this.tvBillingCycle = (TextView) view.findViewById(R.id.tv_billing_cycle);
            this.tvDiscountText = (TextView) view.findViewById(R.id.tv_discount_text);
        }

        void bindData(VipPriceItem item, boolean isSelected) {
            this.tvPlanName.setText(item.getPlanName());
            this.tvPrice.setText(String.format("¥%s", item.getPrice()));
            this.tvBillingCycle.setText(getDailyPriceText(item.getBillingCycle()));
            if (item.getDiscountText() != null && !item.getDiscountText().isEmpty()) {
                this.tvDiscountText.setVisibility(0);
                this.tvDiscountText.setText(item.getDiscountText());
            } else {
                this.tvDiscountText.setVisibility(8);
            }
            if (isSelected) {
                this.cardView.setBackgroundResource(R.drawable.item_price_card_selected);
            } else {
                this.cardView.setBackgroundResource(R.drawable.item_price_card_normal);
            }
        }

        private String getDailyPriceText(String billingCycle) {
            billingCycle.hashCode();
            if (billingCycle.equals("yearly")) {
                return "0.07元/天";
            }
            return !billingCycle.equals("monthly") ? "" : "0.2元/天";
        }
    }
}
