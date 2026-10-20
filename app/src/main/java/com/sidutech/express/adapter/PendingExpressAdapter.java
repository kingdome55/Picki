package com.sidutech.express.adapter;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.sidutech.express.R;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.enity.ExpressItem;
import com.sidutech.express.util.SharedPreferencesUtil;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class PendingExpressAdapter extends RecyclerView.Adapter<PendingExpressAdapter.ViewHolder> {
    private final List<ExpressItem> items;
    private final HashMap<Long, Boolean> selectedItems = new HashMap<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

    public PendingExpressAdapter(List<ExpressItem> items) {
        this.items = items;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pending_express, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final ViewHolder holder, int position) {
        final ExpressItem expressItem = this.items.get(position);
        holder.tvAddress.setText(expressItem.getAddress());
        holder.tvCode.setText(expressItem.getPickupCode());
        holder.tvCompany.setText(expressItem.getCompany());
        holder.tvDate.setText(this.dateFormat.format(expressItem.getDate()));
        holder.btnMore.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.adapter.PendingExpressAdapter$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PendingExpressAdapter.this.m349lambda$onBindViewHolder$0$comsidutechexpressadapterPendingExpressAdapter(holder, expressItem, view);
            }
        });
        holder.checkBox.setChecked(this.selectedItems.containsKey(Long.valueOf(expressItem.getId())) && this.selectedItems.get(Long.valueOf(expressItem.getId())).booleanValue());
        holder.checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.sidutech.express.adapter.PendingExpressAdapter$$ExternalSyntheticLambda1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                PendingExpressAdapter.this.m350lambda$onBindViewHolder$1$comsidutechexpressadapterPendingExpressAdapter(expressItem, compoundButton, z);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onBindViewHolder$0$com-sidutech-express-adapter-PendingExpressAdapter, reason: not valid java name */
    /* synthetic */ void m349lambda$onBindViewHolder$0$comsidutechexpressadapterPendingExpressAdapter(ViewHolder viewHolder, ExpressItem expressItem, View view) {
        showPopupMenu(viewHolder.btnMore, expressItem);
    }

    /* JADX INFO: renamed from: lambda$onBindViewHolder$1$com-sidutech-express-adapter-PendingExpressAdapter, reason: not valid java name */
    /* synthetic */ void m350lambda$onBindViewHolder$1$comsidutechexpressadapterPendingExpressAdapter(ExpressItem expressItem, CompoundButton compoundButton, boolean z) {
        this.selectedItems.put(Long.valueOf(expressItem.getId()), Boolean.valueOf(z));
    }

    private void showPopupMenu(View anchor, final ExpressItem item) {
        final Context context = anchor.getContext();
        PopupMenu popupMenu = new PopupMenu(context, anchor);
        popupMenu.getMenuInflater().inflate(R.menu.express_item_menu, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.sidutech.express.adapter.PendingExpressAdapter$$ExternalSyntheticLambda2
            @Override // android.widget.PopupMenu.OnMenuItemClickListener
            public final boolean onMenuItemClick(MenuItem menuItem) {
                return PendingExpressAdapter.this.m352lambda$showPopupMenu$2$comsidutechexpressadapterPendingExpressAdapter(context, item, menuItem);
            }
        });
        popupMenu.show();
    }

    /* JADX INFO: renamed from: lambda$showPopupMenu$2$com-sidutech-express-adapter-PendingExpressAdapter, reason: not valid java name */
    /* synthetic */ boolean m352lambda$showPopupMenu$2$comsidutechexpressadapterPendingExpressAdapter(Context context, ExpressItem expressItem, MenuItem menuItem) {
        if (menuItem.getItemId() != R.id.action_raw_sms) {
            return false;
        }
        showRawSmsDialog(context, expressItem.getRawSms());
        return true;
    }

    private void showCompanyDialog(final Context context, ExpressItem item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("纠正快递公司显示");
        View viewInflate = LayoutInflater.from(context).inflate(R.layout.dialog_correction_company, (ViewGroup) null);
        TextView textView = (TextView) viewInflate.findViewById(R.id.tv_sms_content);
        final EditText editText = (EditText) viewInflate.findViewById(R.id.et_company);
        textView.setText(item.getRawSms());
        editText.setText(item.getCompany());
        builder.setView(viewInflate);
        builder.setPositiveButton("确定", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.adapter.PendingExpressAdapter$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                PendingExpressAdapter.this.m351lambda$showCompanyDialog$3$comsidutechexpressadapterPendingExpressAdapter(editText, context, dialogInterface, i);
            }
        });
        builder.setNegativeButton("取消", (DialogInterface.OnClickListener) null);
        builder.create().show();
    }

    /* JADX INFO: renamed from: lambda$showCompanyDialog$3$com-sidutech-express-adapter-PendingExpressAdapter, reason: not valid java name */
    /* synthetic */ void m351lambda$showCompanyDialog$3$comsidutechexpressadapterPendingExpressAdapter(EditText editText, Context context, DialogInterface dialogInterface, int i) {
        String strTrim = editText.getText().toString().trim();
        if (!strTrim.isEmpty()) {
            SharedPreferencesUtil.saveCompanyRule(context, strTrim);
        }
        ExpressItemDao.getInstance(context).applyCorrectionRules(new ArrayList(), new ArrayList(SharedPreferencesUtil.getCompanyRules(context)));
        List<ExpressItem> allUnreceived = ExpressItemDao.getInstance(context).getAllUnreceived();
        this.items.clear();
        this.items.addAll(allUnreceived);
        notifyDataSetChanged();
    }

    private void showRawSmsDialog(Context context, String rawSms) {
        new AlertDialog.Builder(context).setTitle("原短信").setMessage(rawSms).setPositiveButton("确定", (DialogInterface.OnClickListener) null).show();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.items.size();
    }

    public void clearSelections() {
        this.selectedItems.clear();
        notifyDataSetChanged();
    }

    public List<Long> getSelectedIds() {
        ArrayList arrayList = new ArrayList();
        for (Long l : this.selectedItems.keySet()) {
            if (this.selectedItems.get(l).booleanValue()) {
                arrayList.add(l);
            }
        }
        return arrayList;
    }

    public void updateItems(List<ExpressItem> newItems) {
        this.items.clear();
        this.items.addAll(newItems);
        this.selectedItems.clear();
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageButton btnMore;
        CheckBox checkBox;
        TextView tvAddress;
        TextView tvCode;
        TextView tvCompany;
        TextView tvDate;

        public ViewHolder(View itemView) {
            super(itemView);
            this.checkBox = (CheckBox) itemView.findViewById(R.id.cb_select);
            this.tvAddress = (TextView) itemView.findViewById(R.id.tv_address);
            this.tvCode = (TextView) itemView.findViewById(R.id.tv_code);
            this.tvCompany = (TextView) itemView.findViewById(R.id.tv_company);
            this.tvDate = (TextView) itemView.findViewById(R.id.tv_date);
            this.btnMore = (ImageButton) itemView.findViewById(R.id.btn_more);
        }
    }
}
