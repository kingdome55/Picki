package com.sidutech.express.adapter;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.sidutech.express.R;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.enity.AddressGroup;
import com.sidutech.express.enity.ExpressItem;
import com.sidutech.express.util.SharedPreferencesUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AddressGroupAdapter extends RecyclerView.Adapter<AddressGroupAdapter.GroupViewHolder> {
    private final Context context;
    private final List<AddressGroup> groups;
    private final GroupSelectionListener selectionListener;

    public interface GroupSelectionListener {
        void onSelectionChanged(int selectedCount, int totalCount);
    }

    public void setGroups(List<AddressGroup> groups) {
        this.groups.clear();
        this.groups.addAll(groups);
        notifyDataSetChanged();
    }

    public AddressGroupAdapter(Context context, List<AddressGroup> groups, GroupSelectionListener selectionListener) {
        this.context = context;
        this.groups = groups;
        this.selectionListener = selectionListener;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public GroupViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new GroupViewHolder(LayoutInflater.from(this.context).inflate(R.layout.item_address_group2, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final GroupViewHolder holder, int position) {
        final AddressGroup addressGroup = this.groups.get(position);
        holder.tvAddress.setText(addressGroup.getAddress());
        holder.tvCount.setText(this.context.getString(R.string.unreceived_count, Integer.valueOf(addressGroup.getItems().size())));
        holder.btnSelectAll.setChecked(addressGroup.isSelected());
        holder.btnSelectAll.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.adapter.AddressGroupAdapter$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AddressGroupAdapter.this.m332lambda$onBindViewHolder$0$comsidutechexpressadapterAddressGroupAdapter(addressGroup, view);
            }
        });
        holder.btnCorrectAddress.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.adapter.AddressGroupAdapter$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AddressGroupAdapter.this.m333lambda$onBindViewHolder$1$comsidutechexpressadapterAddressGroupAdapter(addressGroup, view);
            }
        });
        setupItemsRecyclerView(holder.rvItems, addressGroup, position);
        holder.btnSortItems.setVisibility(SharedPreferencesUtil.isShowSortButton(this.context) ? 0 : 8);
        holder.btnSortItems.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.adapter.AddressGroupAdapter$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AddressGroupAdapter.lambda$onBindViewHolder$2(addressGroup, holder, view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onBindViewHolder$0$com-sidutech-express-adapter-AddressGroupAdapter, reason: not valid java name */
    /* synthetic */ void m332lambda$onBindViewHolder$0$comsidutechexpressadapterAddressGroupAdapter(AddressGroup addressGroup, View view) {
        updateGroupSelection(addressGroup, !addressGroup.isSelected());
    }

    /* JADX INFO: renamed from: lambda$onBindViewHolder$1$com-sidutech-express-adapter-AddressGroupAdapter, reason: not valid java name */
    /* synthetic */ void m333lambda$onBindViewHolder$1$comsidutechexpressadapterAddressGroupAdapter(AddressGroup addressGroup, View view) {
        showCorrectionDialog(this.context, addressGroup);
    }

    static /* synthetic */ void lambda$onBindViewHolder$2(AddressGroup addressGroup, GroupViewHolder groupViewHolder, View view) {
        addressGroup.setSortMode(addressGroup.getSortMode() == 1 ? 2 : 1);
        sortGroupItems(addressGroup);
        ExpressItemAdapter expressItemAdapter = (ExpressItemAdapter) groupViewHolder.rvItems.getAdapter();
        if (expressItemAdapter != null) {
            expressItemAdapter.updateItems(addressGroup.getItems());
        }
    }

    private void updateGroupSelection(AddressGroup group, boolean selected) {
        group.setSelected(selected);
        Iterator<ExpressItem> it = group.getItems().iterator();
        while (it.hasNext()) {
            it.next().setSelected(selected);
        }
        notifyDataSetChanged();
        notifySelectionChanged();
    }

    private void showCorrectionDialog(final Context context, final AddressGroup group) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("纠正收件地址显示");
        View viewInflate = LayoutInflater.from(context).inflate(R.layout.dialog_correction, (ViewGroup) null);
        TextView textView = (TextView) viewInflate.findViewById(R.id.tv_sms_content);
        final EditText editText = (EditText) viewInflate.findViewById(R.id.et_address);
        List<ExpressItem> items = group.getItems();
        if (items != null) {
            textView.setText(items.get(0).getRawSms());
        }
        editText.setText(group.getAddress());
        builder.setView(viewInflate);
        builder.setPositiveButton("确定", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.adapter.AddressGroupAdapter$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                AddressGroupAdapter.this.m334lambda$showCorrectionDialog$3$comsidutechexpressadapterAddressGroupAdapter(context, editText, group, dialogInterface, i);
            }
        });
        builder.setNegativeButton("取消", (DialogInterface.OnClickListener) null);
        builder.create().show();
    }

    /* JADX INFO: renamed from: lambda$showCorrectionDialog$3$com-sidutech-express-adapter-AddressGroupAdapter, reason: not valid java name */
    /* synthetic */ void m334lambda$showCorrectionDialog$3$comsidutechexpressadapterAddressGroupAdapter(Context context, EditText editText, AddressGroup addressGroup, DialogInterface dialogInterface, int i) {
        if (!SharedPreferencesUtil.checkRuleLimitLocally(context, true)) {
            Toast.makeText(context, "非会员最多只能保存2条地址规则", 0).show();
            return;
        }
        String strTrim = editText.getText().toString().trim();
        if (!strTrim.isEmpty()) {
            SharedPreferencesUtil.saveAddressRule(context, strTrim);
        }
        ExpressItemDao.getInstance(context).applyCorrectionRules(new ArrayList(SharedPreferencesUtil.getAddressRules(context)), new ArrayList());
        updateGroupAddress(addressGroup, strTrim);
        notifyDataSetChanged();
    }

    private void updateGroupAddress(AddressGroup group, String newAddress) {
        AddressGroup next;
        Iterator<AddressGroup> it = this.groups.iterator();
        while (true) {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
            if (next != group && next.getAddress().equals(newAddress)) {
                break;
            }
        }
        if (next != null) {
            next.getItems().addAll(group.getItems());
            this.groups.remove(group);
        } else {
            group.setAddress(newAddress);
            Iterator<ExpressItem> it2 = group.getItems().iterator();
            while (it2.hasNext()) {
                it2.next().setAddress(newAddress);
            }
        }
    }

    public static void sortGroupItems(AddressGroup group) {
        List<ExpressItem> items = group.getItems();
        if (items == null || items.isEmpty()) {
            return;
        }
        int sortMode = group.getSortMode();
        final Comparator comparator = new Comparator() { // from class: com.sidutech.express.adapter.AddressGroupAdapter$$ExternalSyntheticLambda4
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return AddressGroupAdapter.lambda$sortGroupItems$4((ExpressItem) obj, (ExpressItem) obj2);
            }
        };
        if (sortMode == 1) {
            Collections.sort(items, comparator);
        } else {
            Collections.sort(items, new Comparator() { // from class: com.sidutech.express.adapter.AddressGroupAdapter$$ExternalSyntheticLambda5
                @Override // java.util.Comparator
                public final int compare(Object obj, Object obj2) {
                    return comparator.compare((ExpressItem) obj2, (ExpressItem) obj);
                }
            });
        }
    }

    static /* synthetic */ int lambda$sortGroupItems$4(ExpressItem expressItem, ExpressItem expressItem2) {
        String pickupCode = expressItem.getPickupCode();
        String pickupCode2 = expressItem2.getPickupCode();
        int iExtractNumber = extractNumber(pickupCode);
        int iExtractNumber2 = extractNumber(pickupCode2);
        if (iExtractNumber != iExtractNumber2) {
            return Integer.compare(iExtractNumber, iExtractNumber2);
        }
        return pickupCode.compareTo(pickupCode2);
    }

    private static int extractNumber(String code) {
        if (code == null) {
            return Integer.MAX_VALUE;
        }
        StringBuilder sb = new StringBuilder();
        for (char c : code.toCharArray()) {
            if (!Character.isDigit(c)) {
                break;
            }
            sb.append(c);
        }
        if (sb.length() == 0) {
            return Integer.MAX_VALUE;
        }
        try {
            return Integer.parseInt(sb.toString());
        } catch (NumberFormatException unused) {
            return Integer.MAX_VALUE;
        }
    }

    private void updateGroupSelection(AddressGroup group, boolean selected, GroupViewHolder holder) {
        group.setSelected(selected);
        Iterator<ExpressItem> it = group.getItems().iterator();
        while (it.hasNext()) {
            it.next().setSelected(selected);
        }
        notifyDataSetChanged();
        notifySelectionChanged();
    }

    private void setupItemsRecyclerView(RecyclerView recyclerView, final AddressGroup group, int groupPosition) {
        ExpressItemAdapter expressItemAdapter = (ExpressItemAdapter) recyclerView.getAdapter();
        if (expressItemAdapter == null) {
            ExpressItemAdapter expressItemAdapter2 = new ExpressItemAdapter(this.context, group.getItems(), new ExpressItemAdapter.ItemSelectionListener() { // from class: com.sidutech.express.adapter.AddressGroupAdapter.1
                @Override // com.sidutech.express.adapter.ExpressItemAdapter.ItemSelectionListener
                public void onItemSelected(ExpressItem item, boolean selected) {
                    if (!selected && group.isSelected()) {
                        group.setSelected(false);
                        AddressGroupAdapter.this.notifyDataSetChanged();
                    }
                    AddressGroupAdapter.this.notifySelectionChanged();
                }
            }, new ExpressItemAdapter.OnItemDeleteListener() { // from class: com.sidutech.express.adapter.AddressGroupAdapter.2
                @Override // com.sidutech.express.adapter.ExpressItemAdapter.OnItemDeleteListener
                public void onItemDeleted(int positionInGroup) {
                    AddressGroupAdapter.this.handleItemDeleted(group, positionInGroup);
                }

                @Override // com.sidutech.express.adapter.ExpressItemAdapter.OnItemDeleteListener
                public void onGroupShouldRemove() {
                    AddressGroupAdapter.this.handleGroupRemoval(group);
                }

                @Override // com.sidutech.express.adapter.ExpressItemAdapter.OnItemDeleteListener
                public void onItemCountChanged(int newCount) {
                    group.getItems().size();
                    AddressGroupAdapter addressGroupAdapter = AddressGroupAdapter.this;
                    addressGroupAdapter.notifyItemChanged(addressGroupAdapter.groups.indexOf(group));
                }
            });
            recyclerView.setLayoutManager(new LinearLayoutManager(this.context));
            recyclerView.setAdapter(expressItemAdapter2);
            recyclerView.setItemAnimator(null);
            return;
        }
        expressItemAdapter.updateItems(group.getItems());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleItemDeleted(AddressGroup group, int positionInGroup) {
        if (group.getItems().isEmpty()) {
            handleGroupRemoval(group);
        }
        notifySelectionChanged();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGroupRemoval(AddressGroup group) {
        int iIndexOf = this.groups.indexOf(group);
        if (iIndexOf != -1) {
            this.groups.remove(iIndexOf);
            notifyItemRemoved(iIndexOf);
            notifySelectionChanged();
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.groups.size();
    }

    public void selectAllGroups(boolean select) {
        for (AddressGroup addressGroup : this.groups) {
            addressGroup.setSelected(select);
            Iterator<ExpressItem> it = addressGroup.getItems().iterator();
            while (it.hasNext()) {
                it.next().setSelected(select);
            }
        }
        notifyDataSetChanged();
        notifySelectionChanged();
    }

    public List<Long> getSelectedItemIds() {
        ArrayList arrayList = new ArrayList();
        Iterator<AddressGroup> it = this.groups.iterator();
        while (it.hasNext()) {
            for (ExpressItem expressItem : it.next().getItems()) {
                if (expressItem.isSelected()) {
                    arrayList.add(Long.valueOf(expressItem.getId()));
                }
            }
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySelectionChanged() {
        if (this.selectionListener != null) {
            int i = 0;
            int size = 0;
            for (AddressGroup addressGroup : this.groups) {
                size += addressGroup.getItems().size();
                Iterator<ExpressItem> it = addressGroup.getItems().iterator();
                while (it.hasNext()) {
                    if (it.next().isSelected()) {
                        i++;
                    }
                }
            }
            this.selectionListener.onSelectionChanged(i, size);
        }
    }

    static class GroupViewHolder extends RecyclerView.ViewHolder {
        ImageButton btnCorrectAddress;
        CheckBox btnSelectAll;
        ImageButton btnSortItems;
        RecyclerView rvItems;
        TextView tvAddress;
        TextView tvCount;

        GroupViewHolder(View itemView) {
            super(itemView);
            this.btnSelectAll = (CheckBox) itemView.findViewById(R.id.btn_site_select_all);
            this.tvAddress = (TextView) itemView.findViewById(R.id.tv_group_address);
            this.tvCount = (TextView) itemView.findViewById(R.id.tv_item_count);
            this.rvItems = (RecyclerView) itemView.findViewById(R.id.rv_group_items);
            this.btnCorrectAddress = (ImageButton) itemView.findViewById(R.id.btn_correct_address);
            this.btnSortItems = (ImageButton) itemView.findViewById(R.id.btn_sort_items);
        }
    }
}
