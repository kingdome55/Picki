package com.sidutech.express.manager;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.cardview.widget.CardView;
import androidx.core.widget.NestedScrollView;
import com.sidutech.express.Login.SessionManager;
import com.sidutech.express.MainActivity;
import com.sidutech.express.MeActivity;
import com.sidutech.express.R;
import com.sidutech.express.adapter.CalendarAdapter;
import com.sidutech.express.adapter.DeliveryListAdapter;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.enity.CalendarDay;
import com.sidutech.express.enity.ExpressItem;
import com.sidutech.express.serverenity.BizCountReq;
import com.sidutech.express.serverenity.BizCountRes;
import com.sidutech.express.util.Constant;
import com.sidutech.express.util.HttpUtils;
import com.sidutech.express.util.JsonUtil;
import com.sidutech.express.util.OutPutUtil;
import com.sidutech.express.util.URL;
import com.sidutech.express.util.VipUtil;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* JADX INFO: loaded from: classes2.dex */
public class CalendarManager {
    private Context context;
    private Calendar currentCalendar;
    private CardView deliveryDetailCard;
    private Map<String, List<ExpressItem>> expressData;
    private ExpressItemDao expressItemDao;
    private GridView gvCalendar;
    private CalendarListener listener;
    private ListView lvDeliveryList;
    private SimpleDateFormat monthYearFormat;
    private SimpleDateFormat queryDateFormat;
    private CalendarDay selectedDay;
    private TextView tvDetailDate;
    private TextView tvDetailHint;
    private TextView tvDetailSummary;
    private TextView tvMonthYear;

    public interface CalendarListener {
        void onCalendarViewCreated(View calendarView);

        void onMonthChanged();
    }

    private interface ValidateCallback {
        void onError(String message);

        void onFailure();

        void onSuccess();
    }

    public CalendarManager(Context context, ExpressItemDao expressItemDao, CalendarListener listener) {
        this.context = context;
        this.expressItemDao = expressItemDao;
        this.listener = listener;
        initFormats();
    }

    private void initFormats() {
        this.monthYearFormat = new SimpleDateFormat("yyyy年MM月", Locale.getDefault());
        this.queryDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        this.currentCalendar = Calendar.getInstance();
    }

    public View createCalendarView() {
        try {
            NestedScrollView nestedScrollView = new NestedScrollView(this.context);
            nestedScrollView.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
            nestedScrollView.setId(R.id.calendar_scroll_view);
            View viewInflate = View.inflate(this.context, R.layout.layout_calendar_container, null);
            nestedScrollView.addView(viewInflate);
            initCalendarViews(viewInflate);
            loadCalendarData();
            CalendarListener calendarListener = this.listener;
            if (calendarListener != null) {
                calendarListener.onCalendarViewCreated(nestedScrollView);
            }
            return nestedScrollView;
        } catch (Exception e) {
            Log.e("CalendarManager", "创建日历视图失败", e);
            Toast.makeText(this.context, "日历视图加载失败", 0).show();
            return null;
        }
    }

    private void initCalendarViews(View calendarContainer) {
        this.deliveryDetailCard = (CardView) calendarContainer.findViewById(R.id.delivery_detail_card);
        this.gvCalendar = (GridView) calendarContainer.findViewById(R.id.gv_calendar);
        this.tvMonthYear = (TextView) calendarContainer.findViewById(R.id.tv_month_year);
        this.tvDetailDate = (TextView) calendarContainer.findViewById(R.id.tv_detail_date);
        this.tvDetailSummary = (TextView) calendarContainer.findViewById(R.id.tv_detail_summary);
        this.lvDeliveryList = (ListView) calendarContainer.findViewById(R.id.lv_delivery_list);
        this.tvDetailHint = (TextView) calendarContainer.findViewById(R.id.tv_detail_hint);
        ImageButton imageButton = (ImageButton) calendarContainer.findViewById(R.id.btn_prev_month);
        ImageButton imageButton2 = (ImageButton) calendarContainer.findViewById(R.id.btn_next_month);
        if (imageButton != null && imageButton2 != null) {
            imageButton.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.manager.CalendarManager$$ExternalSyntheticLambda4
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    CalendarManager.this.m362lambda$initCalendarViews$0$comsidutechexpressmanagerCalendarManager(view);
                }
            });
            imageButton2.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.manager.CalendarManager$$ExternalSyntheticLambda5
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    CalendarManager.this.m363lambda$initCalendarViews$1$comsidutechexpressmanagerCalendarManager(view);
                }
            });
        }
        GridView gridView = this.gvCalendar;
        if (gridView != null) {
            gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.sidutech.express.manager.CalendarManager$$ExternalSyntheticLambda6
                @Override // android.widget.AdapterView.OnItemClickListener
                public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                    CalendarManager.this.m364lambda$initCalendarViews$2$comsidutechexpressmanagerCalendarManager(adapterView, view, i, j);
                }
            });
        }
    }

    /* JADX INFO: renamed from: lambda$initCalendarViews$0$com-sidutech-express-manager-CalendarManager, reason: not valid java name */
    /* synthetic */ void m362lambda$initCalendarViews$0$comsidutechexpressmanagerCalendarManager(View view) {
        changeMonth(-1);
    }

    /* JADX INFO: renamed from: lambda$initCalendarViews$1$com-sidutech-express-manager-CalendarManager, reason: not valid java name */
    /* synthetic */ void m363lambda$initCalendarViews$1$comsidutechexpressmanagerCalendarManager(View view) {
        changeMonth(1);
    }

    /* JADX INFO: renamed from: lambda$initCalendarViews$2$com-sidutech-express-manager-CalendarManager, reason: not valid java name */
    /* synthetic */ void m364lambda$initCalendarViews$2$comsidutechexpressmanagerCalendarManager(AdapterView adapterView, View view, int i, long j) {
        CalendarDay calendarDay = (CalendarDay) adapterView.getItemAtPosition(i);
        if (calendarDay == null || !calendarDay.isCurrentMonth()) {
            return;
        }
        showDeliveryDetails(calendarDay);
    }

    public void loadCalendarData() {
        new Thread(new Runnable() { // from class: com.sidutech.express.manager.CalendarManager$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                CalendarManager.this.m365lambda$loadCalendarData$3$comsidutechexpressmanagerCalendarManager();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$loadCalendarData$3$com-sidutech-express-manager-CalendarManager, reason: not valid java name */
    /* synthetic */ void m365lambda$loadCalendarData$3$comsidutechexpressmanagerCalendarManager() {
        this.expressData = this.expressItemDao.getExpressItemsByMonth(this.currentCalendar.get(1), this.currentCalendar.get(2));
        Context context = this.context;
        if (context instanceof MainActivity) {
            ((MainActivity) context).runOnUiThread(new Runnable() { // from class: com.sidutech.express.manager.CalendarManager$$ExternalSyntheticLambda8
                @Override // java.lang.Runnable
                public final void run() {
                    CalendarManager.this.setupCalendar();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setupCalendar() {
        if (this.tvMonthYear != null) {
            this.tvMonthYear.setText(this.monthYearFormat.format(this.currentCalendar.getTime()));
        }
        final List<CalendarDay> listGenerateCalendarDays = generateCalendarDays();
        CalendarDay calendarDay = this.selectedDay;
        final CalendarAdapter calendarAdapter = new CalendarAdapter(this.context, listGenerateCalendarDays, this.expressData, this.currentCalendar, calendarDay != null ? calendarDay.getCalendar() : null);
        GridView gridView = this.gvCalendar;
        if (gridView != null) {
            gridView.setAdapter((ListAdapter) calendarAdapter);
            this.gvCalendar.post(new Runnable() { // from class: com.sidutech.express.manager.CalendarManager$$ExternalSyntheticLambda10
                @Override // java.lang.Runnable
                public final void run() {
                    CalendarManager.this.m366lambda$setupCalendar$4$comsidutechexpressmanagerCalendarManager(listGenerateCalendarDays);
                }
            });
            this.gvCalendar.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.sidutech.express.manager.CalendarManager$$ExternalSyntheticLambda1
                @Override // android.widget.AdapterView.OnItemClickListener
                public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                    CalendarManager.this.m368lambda$setupCalendar$6$comsidutechexpressmanagerCalendarManager(calendarAdapter, adapterView, view, i, j);
                }
            });
        }
        CardView cardView = this.deliveryDetailCard;
        if (cardView != null) {
            cardView.setVisibility(8);
        }
    }

    /* JADX INFO: renamed from: lambda$setupCalendar$4$com-sidutech-express-manager-CalendarManager, reason: not valid java name */
    /* synthetic */ void m366lambda$setupCalendar$4$comsidutechexpressmanagerCalendarManager(List list) {
        setupDynamicCalendarHeight(list.size());
    }

    /* JADX INFO: renamed from: lambda$setupCalendar$6$com-sidutech-express-manager-CalendarManager, reason: not valid java name */
    /* synthetic */ void m368lambda$setupCalendar$6$comsidutechexpressmanagerCalendarManager(CalendarAdapter calendarAdapter, AdapterView adapterView, View view, int i, long j) {
        CalendarDay item = calendarAdapter.getItem(i);
        if (item == null || !item.isCurrentMonth()) {
            return;
        }
        showDeliveryDetails(item);
        final NestedScrollView nestedScrollView = (NestedScrollView) ((MainActivity) this.context).findViewById(R.id.calendar_scroll_view);
        if (nestedScrollView == null || this.deliveryDetailCard == null) {
            return;
        }
        nestedScrollView.post(new Runnable() { // from class: com.sidutech.express.manager.CalendarManager$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                CalendarManager.this.m367lambda$setupCalendar$5$comsidutechexpressmanagerCalendarManager(nestedScrollView);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$setupCalendar$5$com-sidutech-express-manager-CalendarManager, reason: not valid java name */
    /* synthetic */ void m367lambda$setupCalendar$5$comsidutechexpressmanagerCalendarManager(NestedScrollView nestedScrollView) {
        nestedScrollView.smoothScrollTo(0, this.deliveryDetailCard.getTop());
    }

    private List<CalendarDay> generateCalendarDays() {
        ArrayList arrayList = new ArrayList();
        Calendar calendar = (Calendar) this.currentCalendar.clone();
        calendar.set(5, 1);
        int i = calendar.get(7);
        int actualMaximum = calendar.getActualMaximum(5);
        Calendar calendar2 = (Calendar) calendar.clone();
        calendar2.add(2, -1);
        int actualMaximum2 = calendar2.getActualMaximum(5);
        for (int i2 = i - 1; i2 > 0; i2--) {
            arrayList.add(new CalendarDay((actualMaximum2 - i2) + 1, false, calendar2));
        }
        for (int i3 = 1; i3 <= actualMaximum; i3++) {
            arrayList.add(new CalendarDay(i3, true, calendar));
        }
        int size = arrayList.size();
        int iCeil = (int) Math.ceil(((double) size) / 7.0d);
        int i4 = (iCeil * 7) - size;
        if (i4 > 0) {
            Calendar calendar3 = (Calendar) calendar.clone();
            calendar3.add(2, 1);
            for (int i5 = 1; i5 <= i4; i5++) {
                arrayList.add(new CalendarDay(i5, false, calendar3));
            }
        }
        Log.d("CalendarRows", "月份: " + (this.currentCalendar.get(2) + 1) + ", 实际行数: " + iCeil + ", 总天数: " + arrayList.size());
        return arrayList;
    }

    private void changeMonth(int delta) {
        this.currentCalendar.add(2, delta);
        this.selectedDay = null;
        this.deliveryDetailCard.setVisibility(8);
        TextView textView = this.tvDetailHint;
        if (textView != null) {
            textView.setVisibility(0);
        }
        loadCalendarData();
        CalendarListener calendarListener = this.listener;
        if (calendarListener != null) {
            calendarListener.onMonthChanged();
        }
    }

    private void showDeliveryDetails(CalendarDay day) {
        if (day == null) {
            return;
        }
        if (!SessionManager.isLogIn(this.context.getSharedPreferences("config", 0))) {
            this.context.startActivity(new Intent(this.context, (Class<?>) MeActivity.class));
            Toast.makeText(this.context, "请先登录", 0).show();
            return;
        }
        String str = this.queryDateFormat.format(day.getCalendar().getTime());
        try {
            Map<String, List<ExpressItem>> map = this.expressData;
            List<ExpressItem> list = map != null ? map.get(str) : null;
            this.selectedDay = day;
            setupCalendar();
            VipUtil.getPlanType(this.context);
            showDeliveryContent(day, list);
            validateCount(new ValidateCallback() { // from class: com.sidutech.express.manager.CalendarManager.1
                @Override // com.sidutech.express.manager.CalendarManager.ValidateCallback
                public void onError(String message) {
                }

                @Override // com.sidutech.express.manager.CalendarManager.ValidateCallback
                public void onFailure() {
                }

                @Override // com.sidutech.express.manager.CalendarManager.ValidateCallback
                public void onSuccess() {
                }
            });
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(this.context, e.getMessage());
            CardView cardView = this.deliveryDetailCard;
            if (cardView != null) {
                cardView.setVisibility(8);
            }
        }
    }

    private void showDeliveryContent(CalendarDay day, List<ExpressItem> dayItems) {
        TextView textView;
        TextView textView2 = this.tvDetailHint;
        if (textView2 != null) {
            textView2.setVisibility(8);
        }
        CardView cardView = this.deliveryDetailCard;
        if (cardView != null) {
            cardView.setVisibility(0);
        }
        if (this.tvDetailDate != null) {
            this.tvDetailDate.setText(new SimpleDateFormat("MM月dd日", Locale.getDefault()).format(day.getCalendar().getTime()));
        }
        CardView cardView2 = this.deliveryDetailCard;
        if (cardView2 != null && (textView = (TextView) cardView2.findViewById(R.id.tv_detail_day_of_week)) != null) {
            textView.setText(new SimpleDateFormat("EEEE", Locale.getDefault()).format(day.getCalendar().getTime()));
        }
        if (dayItems != null && !dayItems.isEmpty()) {
            Iterator<ExpressItem> it = dayItems.iterator();
            int i = 0;
            int i2 = 0;
            while (it.hasNext()) {
                if (it.next().isReceived()) {
                    i++;
                } else {
                    i2++;
                }
            }
            TextView textView3 = this.tvDetailSummary;
            if (textView3 != null) {
                textView3.setText(String.format("已签收:%d 待签收:%d", Integer.valueOf(i), Integer.valueOf(i2)));
            }
            DeliveryListAdapter deliveryListAdapter = new DeliveryListAdapter(this.context, dayItems);
            ListView listView = this.lvDeliveryList;
            if (listView != null) {
                listView.setAdapter((ListAdapter) deliveryListAdapter);
                setListViewHeightBasedOnChildren(this.lvDeliveryList);
            }
        } else {
            TextView textView4 = this.tvDetailSummary;
            if (textView4 != null) {
                textView4.setText("已签收:0 待签收:0");
            }
            ArrayList arrayList = new ArrayList();
            ExpressItem expressItem = new ExpressItem();
            expressItem.setPickupCode("当天没有快递");
            expressItem.setDate(new Date());
            expressItem.setAddress("");
            expressItem.setCompany("");
            expressItem.setReceived(false);
            arrayList.add(expressItem);
            DeliveryListAdapter deliveryListAdapter2 = new DeliveryListAdapter(this.context, arrayList) { // from class: com.sidutech.express.manager.CalendarManager.2
                @Override // com.sidutech.express.adapter.DeliveryListAdapter, android.widget.Adapter
                public View getView(int position, View convertView, ViewGroup parent) {
                    View view = super.getView(position, convertView, parent);
                    view.findViewById(R.id.tv_time).setVisibility(8);
                    view.findViewById(R.id.tv_location).setVisibility(8);
                    view.findViewById(R.id.tv_company).setVisibility(8);
                    view.findViewById(R.id.tv_status).setVisibility(8);
                    view.findViewById(R.id.tv_received_time).setVisibility(8);
                    TextView textView5 = (TextView) view.findViewById(R.id.tv_code);
                    ViewGroup.LayoutParams layoutParams = textView5.getLayoutParams();
                    if (layoutParams instanceof LinearLayout.LayoutParams) {
                        ((LinearLayout.LayoutParams) layoutParams).gravity = 17;
                    }
                    textView5.setGravity(17);
                    textView5.setTextSize(16.0f);
                    textView5.setTextColor(androidx.core.content.ContextCompat.getColor(CalendarManager.this.context, R.color.color_text_tertiary));
                    view.setEnabled(false);
                    return view;
                }
            };
            ListView listView2 = this.lvDeliveryList;
            if (listView2 != null) {
                listView2.setAdapter((ListAdapter) deliveryListAdapter2);
                setListViewHeightBasedOnChildren(this.lvDeliveryList);
            }
        }
        final NestedScrollView nestedScrollView = (NestedScrollView) ((MainActivity) this.context).findViewById(R.id.calendar_scroll_view);
        if (nestedScrollView == null || this.deliveryDetailCard == null) {
            return;
        }
        nestedScrollView.post(new Runnable() { // from class: com.sidutech.express.manager.CalendarManager$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                CalendarManager.this.m369lambda$showDeliveryContent$7$comsidutechexpressmanagerCalendarManager(nestedScrollView);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$showDeliveryContent$7$com-sidutech-express-manager-CalendarManager, reason: not valid java name */
    /* synthetic */ void m369lambda$showDeliveryContent$7$comsidutechexpressmanagerCalendarManager(NestedScrollView nestedScrollView) {
        nestedScrollView.smoothScrollTo(0, this.deliveryDetailCard.getTop());
    }

    private void validateCount(final ValidateCallback callback) {
        String string = this.context.getSharedPreferences("config", 0).getString("openid", "");
        BizCountReq bizCountReq = new BizCountReq();
        bizCountReq.setUserId(string);
        bizCountReq.setBizCode(Constant.BIZ_CALENDAR_COUNT);
        bizCountReq.setAppId(Constant.APP_ID);
        HttpUtils.asyncPost(URL.BIZ_COUNT, JsonUtil.toJson(bizCountReq), new Callback() { // from class: com.sidutech.express.manager.CalendarManager.3
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                ValidateCallback validateCallback = callback;
                if (validateCallback != null) {
                    validateCallback.onError("网络请求失败");
                }
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    BizCountRes bizCountRes = (BizCountRes) JsonUtil.fromJson(response.body().string(), BizCountRes.class);
                    if (!bizCountRes.isSuccess()) {
                        ValidateCallback validateCallback = callback;
                        if (validateCallback != null) {
                            validateCallback.onError("验证失败");
                        }
                    } else if (bizCountRes.getBizCount().longValue() <= 0) {
                        ValidateCallback validateCallback2 = callback;
                        if (validateCallback2 != null) {
                            validateCallback2.onFailure();
                        }
                    } else {
                        ValidateCallback validateCallback3 = callback;
                        if (validateCallback3 != null) {
                            validateCallback3.onSuccess();
                        }
                    }
                } catch (Exception unused) {
                    ValidateCallback validateCallback4 = callback;
                    if (validateCallback4 != null) {
                        validateCallback4.onError("解析响应失败");
                    }
                }
            }
        });
    }

    private void runOnUiThread(Runnable action) {
        Context context = this.context;
        if (context instanceof MainActivity) {
            ((MainActivity) context).runOnUiThread(action);
        } else if (context instanceof Activity) {
            ((Activity) context).runOnUiThread(action);
        }
    }

    private void setListViewHeightBasedOnChildren(ListView listView) {
        ListAdapter adapter = listView.getAdapter();
        if (adapter == null) {
            return;
        }
        int measuredHeight = 0;
        for (int i = 0; i < adapter.getCount(); i++) {
            View view = adapter.getView(i, null, listView);
            view.measure(0, 0);
            measuredHeight += view.getMeasuredHeight();
        }
        ViewGroup.LayoutParams layoutParams = listView.getLayoutParams();
        layoutParams.height = measuredHeight + (listView.getDividerHeight() * (adapter.getCount() - 1));
        listView.setLayoutParams(layoutParams);
        listView.requestLayout();
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0011 A[PHI: r1
  0x0011: PHI (r1v5 int) = (r1v0 int), (r1v1 int) binds: [B:6:0x000f, B:9:0x0014] A[DONT_GENERATE, DONT_INLINE]] */
    private void setupDynamicCalendarHeight(int totalDays) {
        if (this.gvCalendar == null) {
            return;
        }
        int iCeil = (int) Math.ceil(((double) totalDays) / 7.0d);
        int i = 4;
        if (iCeil < 4) {
            iCeil = i;
        } else {
            i = 6;
            if (iCeil > 6) {
                iCeil = i;
            }
        }
        Log.d("CalendarHeight", "总天数: " + totalDays + ", 实际行数: " + iCeil);
        int paddingLeft = (((this.context.getResources().getDisplayMetrics().widthPixels - (this.gvCalendar.getPaddingLeft() + this.gvCalendar.getPaddingRight())) / 7) * iCeil) + this.gvCalendar.getPaddingTop() + this.gvCalendar.getPaddingBottom();
        ViewGroup.LayoutParams layoutParams = this.gvCalendar.getLayoutParams();
        layoutParams.height = paddingLeft;
        this.gvCalendar.setLayoutParams(layoutParams);
        this.gvCalendar.requestLayout();
        Log.d("CalendarHeight", "动态设置高度: " + paddingLeft + "px, 行数: " + iCeil);
    }

    public void refreshCalendar() {
        loadCalendarData();
    }

    public void destroy() {
        this.expressData = null;
    }

    public boolean checkDailySignLimit(int selectedCount, final String msg) {
        boolean zCanSignMoreItems = this.expressItemDao.canSignMoreItems(selectedCount);
        if (!zCanSignMoreItems) {
            final int todaySignedCount = this.expressItemDao.getTodaySignedCount();
            Context context = this.context;
            if (context instanceof MainActivity) {
                ((MainActivity) context).runOnUiThread(new Runnable() { // from class: com.sidutech.express.manager.CalendarManager$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        CalendarManager.this.m360lambda$checkDailySignLimit$8$comsidutechexpressmanagerCalendarManager(msg, todaySignedCount);
                    }
                });
            }
        }
        return zCanSignMoreItems;
    }

    /* JADX INFO: renamed from: lambda$checkDailySignLimit$8$com-sidutech-express-manager-CalendarManager, reason: not valid java name */
    /* synthetic */ void m360lambda$checkDailySignLimit$8$comsidutechexpressmanagerCalendarManager(String str, int i) {
        Toast.makeText(this.context, str + "，今天已签收" + i + "件，最多只能签收3件", 1).show();
    }

    public boolean checkTotalSignLimit(int selectedCount) {
        boolean zCanSignTotalItems = this.expressItemDao.canSignTotalItems(selectedCount);
        if (!zCanSignTotalItems) {
            this.expressItemDao.getSignedCount();
            Context context = this.context;
            if (context instanceof MainActivity) {
                ((MainActivity) context).runOnUiThread(new Runnable() { // from class: com.sidutech.express.manager.CalendarManager$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        CalendarManager.this.m361lambda$checkTotalSignLimit$9$comsidutechexpressmanagerCalendarManager();
                    }
                });
            }
        }
        return zCanSignTotalItems;
    }

    /* JADX INFO: renamed from: lambda$checkTotalSignLimit$9$com-sidutech-express-manager-CalendarManager, reason: not valid java name */
    /* synthetic */ void m361lambda$checkTotalSignLimit$9$comsidutechexpressmanagerCalendarManager() {
        Toast.makeText(this.context, "普通用户只能签收50件,请到小红书领会员", 1).show();
    }
}
