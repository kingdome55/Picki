package com.sidutech.express.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.sidutech.express.R;
import com.sidutech.express.VipActivity;
import com.sidutech.express.enity.DateGroup;
import com.sidutech.express.enity.ExpressItem;
import com.sidutech.express.util.CompanyStyleUtil;
import com.sidutech.express.util.UserInfoUtil;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ReceivedGroupedAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;
    private static final int TYPE_STATISTICS = 2;
    private final OnItemActionListener actionListener;
    private final Context context;
    private final List<DateGroup> groups;
    private StatisticsData statisticsData = new StatisticsData(0, 0, 0, 0);

    public interface OnItemActionListener {
        void onMarkUnreceived(ExpressItem item);
    }

    public static class StatisticsData {
        public int monthCount;
        public int todayCount;
        public int weekCount;
        public int yearCount;

        public StatisticsData(int todayCount, int weekCount, int monthCount, int yearCount) {
            this.todayCount = todayCount;
            this.weekCount = weekCount;
            this.monthCount = monthCount;
            this.yearCount = yearCount;
        }
    }

    public void updateGroups(List<DateGroup> newGroups) {
        this.groups.clear();
        this.groups.addAll(newGroups);
        notifyDataSetChanged();
    }

    public void updateAllData(List<DateGroup> newGroups, StatisticsData newStatistics) {
        this.groups.clear();
        if (newGroups != null) {
            this.groups.addAll(newGroups);
        }
        if (newStatistics == null) {
            newStatistics = new StatisticsData(0, 0, 0, 0);
        }
        this.statisticsData = newStatistics;
        notifyDataSetChanged();
    }

    public void updateStatistics(StatisticsData data) {
        this.statisticsData.todayCount = data.todayCount;
        this.statisticsData.weekCount = data.weekCount;
        this.statisticsData.monthCount = data.monthCount;
        this.statisticsData.yearCount = data.yearCount;
        notifyItemChanged(0);
    }

    public ReceivedGroupedAdapter(Context context, List<DateGroup> groups, OnItemActionListener listener) {
        this.context = context;
        this.groups = groups;
        this.actionListener = listener;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int position) {
        if (position == 0) {
            return 2;
        }
        int size = 1;
        for (DateGroup dateGroup : this.groups) {
            if (position == size) {
                return 0;
            }
            int i = size + 1;
            if (position < dateGroup.getExpressItems().size() + i) {
                return 1;
            }
            size = i + dateGroup.getExpressItems().size();
        }
        return 1;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(parent.getContext());
        if (viewType == 2) {
            return new StatisticsViewHolder(layoutInflaterFrom.inflate(R.layout.item_statistics_card, parent, false), this.context);
        }
        if (viewType == 0) {
            return new HeaderViewHolder(layoutInflaterFrom.inflate(R.layout.item_received_group_header, parent, false));
        }
        return new ItemViewHolder(layoutInflaterFrom.inflate(R.layout.item_received_express_card, parent, false), this.actionListener);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof StatisticsViewHolder) {
            ((StatisticsViewHolder) holder).bind(this.statisticsData);
            return;
        }
        int i = position - 1;
        int i2 = 0;
        for (DateGroup dateGroup : this.groups) {
            if (i == i2) {
                ((HeaderViewHolder) holder).bind(dateGroup, this.context);
                return;
            }
            i2++;
            List<ExpressItem> expressItems = dateGroup.getExpressItems();
            for (int i3 = 0; i3 < expressItems.size(); i3++) {
                if (i == i2) {
                    ((ItemViewHolder) holder).bind(expressItems.get(i3));
                    return;
                }
                i2++;
            }
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        Iterator<DateGroup> it = this.groups.iterator();
        int size = 1;
        while (it.hasNext()) {
            size = size + 1 + it.next().getExpressItems().size();
        }
        return size;
    }

    static class StatisticsViewHolder extends RecyclerView.ViewHolder {
        Context context;
        ImageView ivVipLock;
        TextView tvMonthCount;
        TextView tvTodayCount;
        TextView tvVipHint;
        TextView tvWeekCount;
        TextView tvYearCount;
        LinearLayout vipUnlockArea;

        StatisticsViewHolder(View itemView, Context context) {
            super(itemView);
            this.context = context;
            this.tvTodayCount = (TextView) itemView.findViewById(R.id.tv_today_count);
            this.tvWeekCount = (TextView) itemView.findViewById(R.id.tv_week_count);
            this.tvMonthCount = (TextView) itemView.findViewById(R.id.tv_month_count);
            this.tvYearCount = (TextView) itemView.findViewById(R.id.tv_year_count);
            this.ivVipLock = (ImageView) itemView.findViewById(R.id.iv_vip_lock);
            this.tvVipHint = (TextView) itemView.findViewById(R.id.tv_vip_hint);
            LinearLayout linearLayout = (LinearLayout) itemView.findViewById(R.id.vip_unlock_area);
            this.vipUnlockArea = linearLayout;
            if (linearLayout != null) {
                linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.adapter.ReceivedGroupedAdapter$StatisticsViewHolder$$ExternalSyntheticLambda0
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        StatisticsViewHolder.this.m355lambda$new$0$comsidutechexpressadapterReceivedGroupedAdapter$StatisticsViewHolder(view);
                    }
                });
            } else {
                this.tvVipHint.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.adapter.ReceivedGroupedAdapter$StatisticsViewHolder$$ExternalSyntheticLambda1
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        StatisticsViewHolder.this.m356lambda$new$1$comsidutechexpressadapterReceivedGroupedAdapter$StatisticsViewHolder(view);
                    }
                });
                this.ivVipLock.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.adapter.ReceivedGroupedAdapter$StatisticsViewHolder$$ExternalSyntheticLambda2
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        StatisticsViewHolder.this.m357lambda$new$2$comsidutechexpressadapterReceivedGroupedAdapter$StatisticsViewHolder(view);
                    }
                });
            }
        }

        /* JADX INFO: renamed from: lambda$new$0$com-sidutech-express-adapter-ReceivedGroupedAdapter$StatisticsViewHolder, reason: not valid java name */
        /* synthetic */ void m355lambda$new$0$comsidutechexpressadapterReceivedGroupedAdapter$StatisticsViewHolder(View view) {
            openVipActivity();
        }

        /* JADX INFO: renamed from: lambda$new$1$com-sidutech-express-adapter-ReceivedGroupedAdapter$StatisticsViewHolder, reason: not valid java name */
        /* synthetic */ void m356lambda$new$1$comsidutechexpressadapterReceivedGroupedAdapter$StatisticsViewHolder(View view) {
            openVipActivity();
        }

        /* JADX INFO: renamed from: lambda$new$2$com-sidutech-express-adapter-ReceivedGroupedAdapter$StatisticsViewHolder, reason: not valid java name */
        /* synthetic */ void m357lambda$new$2$comsidutechexpressadapterReceivedGroupedAdapter$StatisticsViewHolder(View view) {
            openVipActivity();
        }

        void bind(StatisticsData data) {
            if (UserInfoUtil.isValidVip(this.context)) {
                this.ivVipLock.setVisibility(8);
                this.tvVipHint.setVisibility(8);
                LinearLayout linearLayout = this.vipUnlockArea;
                if (linearLayout != null) {
                    linearLayout.setVisibility(8);
                }
                if (data != null) {
                    this.tvTodayCount.setText(String.valueOf(data.todayCount));
                    this.tvWeekCount.setText(String.valueOf(data.weekCount));
                    this.tvMonthCount.setText(String.valueOf(data.monthCount));
                    this.tvYearCount.setText(String.valueOf(data.yearCount));
                    return;
                }
                this.tvTodayCount.setText("0");
                this.tvWeekCount.setText("0");
                this.tvMonthCount.setText("0");
                this.tvYearCount.setText("0");
                return;
            }
            this.ivVipLock.setVisibility(0);
            this.tvVipHint.setVisibility(0);
            LinearLayout linearLayout2 = this.vipUnlockArea;
            if (linearLayout2 != null) {
                linearLayout2.setVisibility(0);
                this.vipUnlockArea.setClickable(true);
                this.vipUnlockArea.setFocusable(true);
            }
            this.tvVipHint.setEnabled(true);
            this.tvTodayCount.setText("***");
            this.tvWeekCount.setText("***");
            this.tvMonthCount.setText("***");
            this.tvYearCount.setText("***");
        }

        private void openVipActivity() {
            try {
                this.context.startActivity(new Intent(this.context, (Class<?>) VipActivity.class));
            } catch (Exception unused) {
            }
        }
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvCount;
        TextView tvDate;

        HeaderViewHolder(View itemView) {
            super(itemView);
            this.tvDate = (TextView) itemView.findViewById(R.id.tv_date);
            this.tvCount = (TextView) itemView.findViewById(R.id.tv_count);
        }

        void bind(DateGroup group, Context context) {
            this.tvDate.setText(formatDate(group.getDate(), context));
            this.tvCount.setText(group.getExpressItems().size() + "件");
        }

        private String formatDate(String dateStr, Context context) {
            try {
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy年MM月dd日", Locale.CHINA);
                SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("M月d日 EEEE", Locale.CHINA);
                Date date = simpleDateFormat.parse(dateStr);
                if (date != null) {
                    Calendar.getInstance();
                    Calendar calendar = Calendar.getInstance();
                    Calendar calendar2 = Calendar.getInstance();
                    calendar2.add(6, -1);
                    if (isSameDay(date, calendar.getTime())) {
                        return "今天";
                    }
                    return isSameDay(date, calendar2.getTime()) ? "昨天" : simpleDateFormat2.format(date);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return dateStr;
        }

        private boolean isSameDay(Date date1, Date date2) {
            Calendar calendar = Calendar.getInstance();
            Calendar calendar2 = Calendar.getInstance();
            calendar.setTime(date1);
            calendar2.setTime(date2);
            return calendar.get(1) == calendar2.get(1) && calendar.get(6) == calendar2.get(6);
        }
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView btnMarkUnreceived;
        TextView tvArrivalTime;
        TextView tvCompany;
        TextView tvLocation;
        TextView tvPickupCode;
        TextView tvSignTime;

        ItemViewHolder(final View itemView, final OnItemActionListener listener) {
            super(itemView);
            this.tvLocation = (TextView) itemView.findViewById(R.id.tv_location);
            this.tvPickupCode = (TextView) itemView.findViewById(R.id.tv_pickup_code);
            this.tvCompany = (TextView) itemView.findViewById(R.id.tv_company);
            this.tvArrivalTime = (TextView) itemView.findViewById(R.id.tv_arrival_time);
            this.tvSignTime = (TextView) itemView.findViewById(R.id.tv_sign_time);
            TextView textView = (TextView) itemView.findViewById(R.id.btn_mark_unreceived);
            this.btnMarkUnreceived = textView;
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.adapter.ReceivedGroupedAdapter$ItemViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ReceivedGroupedAdapter.ItemViewHolder.lambda$new$0(itemView, listener, view);
                }
            });
        }

        static /* synthetic */ void lambda$new$0(View view, OnItemActionListener onItemActionListener, View view2) {
            ExpressItem expressItem = (ExpressItem) view.getTag();
            if (expressItem == null || onItemActionListener == null) {
                return;
            }
            onItemActionListener.onMarkUnreceived(expressItem);
        }

        void bind(ExpressItem item) {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("HH:mm", Locale.getDefault());
            this.tvLocation.setText(item.getAddress());
            this.tvPickupCode.setText(item.getPickupCode());
            this.tvCompany.setText(item.getCompany());
            this.tvArrivalTime.setText(simpleDateFormat.format(item.getDate()));
            if (item.getReceivedDate() != null) {
                this.tvSignTime.setText(simpleDateFormat2.format(item.getReceivedDate()));
            }
            CompanyStyleUtil.setCompanyStyle(this.tvCompany, item.getCompany());
            this.itemView.setTag(item);
        }
    }
}
