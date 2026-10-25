package com.sidutech.express.adapter;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.sidutech.express.R;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.enity.ExpressItem;
import com.sidutech.express.util.CompanyStyleUtil;
import com.sidutech.express.util.UserInfoUtil;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ExpressItemAdapter extends RecyclerView.Adapter<ExpressItemAdapter.ItemViewHolder> {
    private static final String KEY_DELETE_COUNT_PREFIX = "delete_count_";
    private static final String PREF_NAME = "delete_limit";
    private final Context context;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault());
    private final OnItemDeleteListener deleteListener;
    private final ExpressItemDao expressItemDao;
    private List<ExpressItem> items;
    private final ItemSelectionListener selectionListener;

    public interface ItemSelectionListener {
        void onItemSelected(ExpressItem item, boolean selected);
    }

    public interface OnItemDeleteListener {
        void onGroupShouldRemove();

        void onItemCountChanged(int newCount);

        void onItemDeleted(int position);
    }

    public ExpressItemAdapter(Context context, List<ExpressItem> items, ItemSelectionListener selectionListener, OnItemDeleteListener deleteListener) {
        this.context = context;
        this.items = items;
        this.selectionListener = selectionListener;
        this.deleteListener = deleteListener;
        this.expressItemDao = ExpressItemDao.getInstance(context);
    }

    public void updateItems(List<ExpressItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ItemViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ItemViewHolder(LayoutInflater.from(this.context).inflate(R.layout.item_address_express2, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final ItemViewHolder holder, final int position) {
        final ExpressItem expressItem = this.items.get(position);
        holder.tvCode.setText(expressItem.getPickupCode());
        holder.tvCompany.setText(expressItem.getCompany());
        holder.tvDate.setText(this.dateFormat.format(expressItem.getDate()));
        if (expressItem.getDetailAddress() != null && !expressItem.getDetailAddress().isEmpty()) {
            holder.tvDetailAddress.setText(expressItem.getDetailAddress());
            holder.tvDetailAddress.setVisibility(0);
        } else {
            holder.tvDetailAddress.setVisibility(8);
        }
        CompanyStyleUtil.setCompanyStyle(holder.tvCompany, expressItem.getCompany());
        holder.btnCheck.setImageResource(expressItem.isSelected() ? R.drawable.ios_checked : R.drawable.ios_unchecked);
        holder.btnCheck.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.adapter.ExpressItemAdapter$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ExpressItemAdapter.this.m345lambda$onBindViewHolder$0$comsidutechexpressadapterExpressItemAdapter(expressItem, holder, view);
            }
        });
        holder.btnMore.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.adapter.ExpressItemAdapter$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ExpressItemAdapter.this.m346lambda$onBindViewHolder$1$comsidutechexpressadapterExpressItemAdapter(expressItem, view, position);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onBindViewHolder$0$com-sidutech-express-adapter-ExpressItemAdapter, reason: not valid java name */
    /* synthetic */ void m345lambda$onBindViewHolder$0$comsidutechexpressadapterExpressItemAdapter(ExpressItem expressItem, ItemViewHolder itemViewHolder, View view) {
        boolean z = !expressItem.isSelected();
        expressItem.setSelected(z);
        itemViewHolder.btnCheck.setImageResource(z ? R.drawable.ios_checked : R.drawable.ios_unchecked);
        ItemSelectionListener itemSelectionListener = this.selectionListener;
        if (itemSelectionListener != null) {
            itemSelectionListener.onItemSelected(expressItem, z);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.items.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: showItemMenu, reason: merged with bridge method [inline-methods] */
    public void m346lambda$onBindViewHolder$1$comsidutechexpressadapterExpressItemAdapter(final ExpressItem item, View anchor, final int position) {
        PopupMenu popupMenu = new PopupMenu(this.context, anchor);
        popupMenu.getMenuInflater().inflate(R.menu.express_item_menu, popupMenu.getMenu());
        MenuItem menuItemFindItem = popupMenu.getMenu().findItem(R.id.action_delete);
        if (menuItemFindItem != null) {
            SpannableString spannableString = new SpannableString(menuItemFindItem.getTitle());
            spannableString.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this.context, R.color.red)), 0, spannableString.length(), 33);
            menuItemFindItem.setTitle(spannableString);
        }
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.sidutech.express.adapter.ExpressItemAdapter$$ExternalSyntheticLambda3
            @Override // android.widget.PopupMenu.OnMenuItemClickListener
            public final boolean onMenuItemClick(MenuItem menuItem) {
                return ExpressItemAdapter.this.m348lambda$showItemMenu$2$comsidutechexpressadapterExpressItemAdapter(item, position, menuItem);
            }
        });
        popupMenu.show();
    }

    /* JADX INFO: renamed from: lambda$showItemMenu$2$com-sidutech-express-adapter-ExpressItemAdapter, reason: not valid java name */
    /* synthetic */ boolean m348lambda$showItemMenu$2$comsidutechexpressadapterExpressItemAdapter(ExpressItem expressItem, int i, MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.action_raw_sms) {
            showRawSmsDialog(expressItem);
            return true;
        }
        if (menuItem.getItemId() == R.id.action_delete) {
            showDeleteConfirmDialog(i);
            return true;
        }
        if (menuItem.getItemId() != R.id.action_copy_code) {
            return false;
        }
        copyPickupCode(expressItem);
        return true;
    }

    private void copyPickupCode(ExpressItem item) {
        String pickupCode = item.getPickupCode();
        if (TextUtils.isEmpty(pickupCode)) {
            Toast.makeText(this.context, "取件码为空", 0).show();
        } else {
            ((ClipboardManager) this.context.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("取件码", pickupCode));
            Toast.makeText(this.context, "取件码已复制", 0).show();
        }
    }

    private void showDeleteConfirmDialog(final int position) {
        new AlertDialog.Builder(this.context).setTitle("删除确认").setMessage("确定要删除这条快递信息吗？").setPositiveButton("确定", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.adapter.ExpressItemAdapter$$ExternalSyntheticLambda4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ExpressItemAdapter.this.m347lambda$showDeleteConfirmDialog$3$comsidutechexpressadapterExpressItemAdapter(position, dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: renamed from: lambda$showDeleteConfirmDialog$3$com-sidutech-express-adapter-ExpressItemAdapter, reason: not valid java name */
    /* synthetic */ void m347lambda$showDeleteConfirmDialog$3$comsidutechexpressadapterExpressItemAdapter(int i, DialogInterface dialogInterface, int i2) {
        deleteItem(i);
    }

    private void deleteItem(final int position) {
        if (position < 0 || position >= this.items.size()) {
            return;
        }
        if (false && !isVip() && getCurrentMonthDeleteCount() >= 3) { // 删除上限已取消
            ((Activity) this.context).runOnUiThread(new Runnable() { // from class: com.sidutech.express.adapter.ExpressItemAdapter$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    ExpressItemAdapter.this.m342lambda$deleteItem$4$comsidutechexpressadapterExpressItemAdapter();
                }
            });
            return;
        }
        final ExpressItem expressItem = this.items.get(position);
        final int size = this.items.size() - 1;
        this.items.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, this.items.size() - position);
        new Thread(new Runnable() { // from class: com.sidutech.express.adapter.ExpressItemAdapter$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                ExpressItemAdapter.this.m344lambda$deleteItem$6$comsidutechexpressadapterExpressItemAdapter(expressItem, size, position);
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$deleteItem$4$com-sidutech-express-adapter-ExpressItemAdapter, reason: not valid java name */
    /* synthetic */ void m342lambda$deleteItem$4$comsidutechexpressadapterExpressItemAdapter() {
        Toast.makeText(this.context, "本月删除已达3条上限，请开通会员", 0).show();
    }

    /* JADX INFO: renamed from: lambda$deleteItem$6$com-sidutech-express-adapter-ExpressItemAdapter, reason: not valid java name */
    /* synthetic */ void m344lambda$deleteItem$6$comsidutechexpressadapterExpressItemAdapter(ExpressItem expressItem, final int i, final int i2) {
        this.expressItemDao.deleteItem(expressItem.getId());
        if (!isVip()) {
            incrementCurrentMonthDeleteCount();
        }
        ((Activity) this.context).runOnUiThread(new Runnable() { // from class: com.sidutech.express.adapter.ExpressItemAdapter$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                ExpressItemAdapter.this.m343lambda$deleteItem$5$comsidutechexpressadapterExpressItemAdapter(i, i2);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$deleteItem$5$com-sidutech-express-adapter-ExpressItemAdapter, reason: not valid java name */
    /* synthetic */ void m343lambda$deleteItem$5$comsidutechexpressadapterExpressItemAdapter(int i, int i2) {
        OnItemDeleteListener onItemDeleteListener = this.deleteListener;
        if (onItemDeleteListener != null) {
            onItemDeleteListener.onItemCountChanged(i);
            this.deleteListener.onItemDeleted(i2);
            if (i == 0) {
                this.deleteListener.onGroupShouldRemove();
            }
        }
    }

    private void showRawSmsDialog(ExpressItem item) {
        new AlertDialog.Builder(this.context).setTitle("原短信").setMessage(item.getRawSms()).setPositiveButton("确定", (DialogInterface.OnClickListener) null).show();
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        ImageView btnCheck;
        View btnMore;
        TextView tvCode;
        TextView tvCompany;
        TextView tvDate;
        TextView tvDetailAddress;

        ItemViewHolder(View itemView) {
            super(itemView);
            this.btnCheck = (ImageView) itemView.findViewById(R.id.btn_check);
            this.tvCode = (TextView) itemView.findViewById(R.id.tv_code);
            this.tvDetailAddress = (TextView) itemView.findViewById(R.id.tv_detail_address);
            this.tvCompany = (TextView) itemView.findViewById(R.id.tv_company);
            this.tvDate = (TextView) itemView.findViewById(R.id.tv_date);
            this.btnMore = itemView.findViewById(R.id.btn_more);
        }
    }

    private int getCurrentMonthDeleteCount() {
        return this.context.getSharedPreferences(PREF_NAME, 0).getInt(getCurrentMonthKey(), 0);
    }

    private void incrementCurrentMonthDeleteCount() {
        SharedPreferences sharedPreferences = this.context.getSharedPreferences(PREF_NAME, 0);
        String currentMonthKey = getCurrentMonthKey();
        sharedPreferences.edit().putInt(currentMonthKey, sharedPreferences.getInt(currentMonthKey, 0) + 1).apply();
    }

    private String getCurrentMonthKey() {
        return KEY_DELETE_COUNT_PREFIX + new SimpleDateFormat("yyyy_MM", Locale.getDefault()).format(new Date());
    }

    private boolean isVip() {
        return UserInfoUtil.isValidVip(this.context) || UserInfoUtil.isValidUltra(this.context);
    }
}
