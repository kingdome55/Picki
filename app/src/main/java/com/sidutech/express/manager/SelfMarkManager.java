package com.sidutech.express.manager;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.ListAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.cardview.widget.CardView;
import androidx.core.widget.NestedScrollView;
import com.sidutech.express.Login.SessionManager;
import com.sidutech.express.MainActivity;
import com.sidutech.express.MeActivity;
import com.sidutech.express.R;
import com.sidutech.express.adapter.SelfMarkAdapter;
import com.sidutech.express.dao.PunchRecordDao;
import com.sidutech.express.database.ExpressDbHelper;
import com.sidutech.express.enity.CalendarDay;
import com.sidutech.express.enity.PunchRecord;
import com.sidutech.express.serverenity.GetMarkTimeReq;
import com.sidutech.express.serverenity.GetMarkTimeRes;
import com.sidutech.express.serverenity.SaveMarkTimeReq;
import com.sidutech.express.serverenity.SaveMarkTimeRes;
import com.sidutech.express.util.HttpUtils;
import com.sidutech.express.util.JsonUtil;
import com.sidutech.express.util.StringUtils;
import com.sidutech.express.util.URL;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* JADX INFO: loaded from: classes2.dex */
public class SelfMarkManager {
    private ImageButton btnEditInfo;
    private Button btnPunch;
    private ImageButton btnSaveInfoIcon;
    private Context context;
    private Calendar currentCalendar;
    private SimpleDateFormat displayDateFormat;
    private EditText etEmergencyEmail;
    private EditText etPersonName;
    private GridView gvCalendar;
    private CalendarListener listener;
    private SimpleDateFormat monthYearFormat;
    private CardView punchContainer;
    private PunchRecordDao punchRecordDao;
    private Map<String, Boolean> punchRecords;
    private SimpleDateFormat queryDateFormat;
    private CalendarDay selectedDay;
    private TextView tvMonthYear;
    private TextView tvPunchStatus;

    public interface CalendarListener {
        void onCalendarViewCreated(View calendarView);

        void onMonthChanged();

        void onPunchSuccess();
    }

    private void loadLastPunchInfo() {
    }

    public SelfMarkManager(Context context, PunchRecordDao punchRecordDao, CalendarListener listener) {
        this.context = context;
        this.punchRecordDao = punchRecordDao;
        this.punchRecordDao = new PunchRecordDao(context);
        this.listener = listener;
        initFormats();
    }

    private void initFormats() {
        this.monthYearFormat = new SimpleDateFormat("yyyy年MM月", Locale.getDefault());
        this.queryDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        this.displayDateFormat = new SimpleDateFormat("MM月dd日", Locale.getDefault());
        this.currentCalendar = Calendar.getInstance();
    }

    public View createCalendarView() {
        try {
            NestedScrollView nestedScrollView = new NestedScrollView(this.context);
            nestedScrollView.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
            nestedScrollView.setId(R.id.calendar_scroll_view);
            View viewInflate = View.inflate(this.context, R.layout.layout_selfmark_container, null);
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
            return null;
        }
    }

    private void initCalendarViews(View calendarContainer) {
        this.punchContainer = (CardView) calendarContainer.findViewById(R.id.punch_container);
        this.gvCalendar = (GridView) calendarContainer.findViewById(R.id.gv_calendar);
        this.tvMonthYear = (TextView) calendarContainer.findViewById(R.id.tv_month_year);
        this.tvPunchStatus = (TextView) calendarContainer.findViewById(R.id.tv_punch_status);
        this.btnPunch = (Button) calendarContainer.findViewById(R.id.btn_punch);
        this.etPersonName = (EditText) calendarContainer.findViewById(R.id.et_person_name);
        this.etEmergencyEmail = (EditText) calendarContainer.findViewById(R.id.et_emergency_email);
        this.btnEditInfo = (ImageButton) calendarContainer.findViewById(R.id.btn_edit_info);
        this.btnSaveInfoIcon = (ImageButton) calendarContainer.findViewById(R.id.btn_save_info_icon);
        if (StringUtils.isEmpty(this.etPersonName.getText()) || StringUtils.isEmpty(this.etEmergencyEmail.getText())) {
            resetSaveState();
        }
        ImageButton imageButton = (ImageButton) calendarContainer.findViewById(R.id.btn_prev_month);
        ImageButton imageButton2 = (ImageButton) calendarContainer.findViewById(R.id.btn_next_month);
        if (imageButton != null && imageButton2 != null) {
            imageButton.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.manager.SelfMarkManager$$ExternalSyntheticLambda2
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    SelfMarkManager.this.m370lambda$initCalendarViews$0$comsidutechexpressmanagerSelfMarkManager(view);
                }
            });
            imageButton2.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.manager.SelfMarkManager$$ExternalSyntheticLambda3
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    SelfMarkManager.this.m371lambda$initCalendarViews$1$comsidutechexpressmanagerSelfMarkManager(view);
                }
            });
        }
        GridView gridView = this.gvCalendar;
        if (gridView != null) {
            gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.sidutech.express.manager.SelfMarkManager$$ExternalSyntheticLambda4
                @Override // android.widget.AdapterView.OnItemClickListener
                public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                    SelfMarkManager.this.m372lambda$initCalendarViews$2$comsidutechexpressmanagerSelfMarkManager(adapterView, view, i, j);
                }
            });
        }
        this.btnPunch.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.manager.SelfMarkManager$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SelfMarkManager.this.m373lambda$initCalendarViews$3$comsidutechexpressmanagerSelfMarkManager(view);
            }
        });
        loadUserInfo();
        this.btnEditInfo.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.manager.SelfMarkManager$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SelfMarkManager.this.m374lambda$initCalendarViews$4$comsidutechexpressmanagerSelfMarkManager(view);
            }
        });
        this.btnSaveInfoIcon.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.manager.SelfMarkManager$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SelfMarkManager.this.m375lambda$initCalendarViews$5$comsidutechexpressmanagerSelfMarkManager(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$initCalendarViews$0$com-sidutech-express-manager-SelfMarkManager, reason: not valid java name */
    /* synthetic */ void m370lambda$initCalendarViews$0$comsidutechexpressmanagerSelfMarkManager(View view) {
        changeMonth(-1);
    }

    /* JADX INFO: renamed from: lambda$initCalendarViews$1$com-sidutech-express-manager-SelfMarkManager, reason: not valid java name */
    /* synthetic */ void m371lambda$initCalendarViews$1$comsidutechexpressmanagerSelfMarkManager(View view) {
        changeMonth(1);
    }

    /* JADX INFO: renamed from: lambda$initCalendarViews$2$com-sidutech-express-manager-SelfMarkManager, reason: not valid java name */
    /* synthetic */ void m372lambda$initCalendarViews$2$comsidutechexpressmanagerSelfMarkManager(AdapterView adapterView, View view, int i, long j) {
        CalendarDay calendarDay = (CalendarDay) adapterView.getItemAtPosition(i);
        if (calendarDay == null || !calendarDay.isCurrentMonth()) {
            return;
        }
        showPunchInterface(calendarDay);
    }

    /* JADX INFO: renamed from: lambda$initCalendarViews$3$com-sidutech-express-manager-SelfMarkManager, reason: not valid java name */
    /* synthetic */ void m373lambda$initCalendarViews$3$comsidutechexpressmanagerSelfMarkManager(View view) {
        handlePunchAction();
    }

    /* JADX INFO: renamed from: lambda$initCalendarViews$4$com-sidutech-express-manager-SelfMarkManager, reason: not valid java name */
    /* synthetic */ void m374lambda$initCalendarViews$4$comsidutechexpressmanagerSelfMarkManager(View view) {
        handleEditInfoAction();
    }

    /* JADX INFO: renamed from: lambda$initCalendarViews$5$com-sidutech-express-manager-SelfMarkManager, reason: not valid java name */
    /* synthetic */ void m375lambda$initCalendarViews$5$comsidutechexpressmanagerSelfMarkManager(View view) {
        handleSaveIconAction();
    }

    public void loadCalendarData() {
        new Thread(new Runnable() { // from class: com.sidutech.express.manager.SelfMarkManager$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                SelfMarkManager.this.m378lambda$loadCalendarData$8$comsidutechexpressmanagerSelfMarkManager();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$loadCalendarData$8$com-sidutech-express-manager-SelfMarkManager, reason: not valid java name */
    /* synthetic */ void m378lambda$loadCalendarData$8$comsidutechexpressmanagerSelfMarkManager() {
        this.punchRecords = this.punchRecordDao.getMonthPunchRecords(this.currentCalendar.get(1), this.currentCalendar.get(2));
        Context context = this.context;
        if (context instanceof MainActivity) {
            ((MainActivity) context).runOnUiThread(new Runnable() { // from class: com.sidutech.express.manager.SelfMarkManager$$ExternalSyntheticLambda8
                @Override // java.lang.Runnable
                public final void run() {
                    SelfMarkManager.this.setupCalendar();
                }
            });
            ((MainActivity) this.context).runOnUiThread(new Runnable() { // from class: com.sidutech.express.manager.SelfMarkManager$$ExternalSyntheticLambda9
                @Override // java.lang.Runnable
                public final void run() {
                    SelfMarkManager.this.m377lambda$loadCalendarData$7$comsidutechexpressmanagerSelfMarkManager();
                }
            });
        }
    }

    /* JADX INFO: renamed from: lambda$loadCalendarData$7$com-sidutech-express-manager-SelfMarkManager, reason: not valid java name */
    /* synthetic */ void m377lambda$loadCalendarData$7$comsidutechexpressmanagerSelfMarkManager() {
        new Handler().postDelayed(new Runnable() { // from class: com.sidutech.express.manager.SelfMarkManager$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SelfMarkManager.this.m376lambda$loadCalendarData$6$comsidutechexpressmanagerSelfMarkManager();
            }
        }, 200L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: autoSelectToday, reason: merged with bridge method [inline-methods] */
    public void m376lambda$loadCalendarData$6$comsidutechexpressmanagerSelfMarkManager() {
        Calendar calendar = Calendar.getInstance();
        int i = this.currentCalendar.get(1);
        int i2 = this.currentCalendar.get(2);
        int i3 = calendar.get(1);
        int i4 = calendar.get(2);
        if (i == i3 && i2 == i4) {
            int i5 = calendar.get(5);
            Calendar calendar2 = Calendar.getInstance();
            calendar2.set(1, i);
            calendar2.set(2, i2);
            calendar2.set(5, 1);
            CalendarDay calendarDay = new CalendarDay(i5, true, calendar2);
            if (!SessionManager.isLogIn(this.context.getSharedPreferences("config", 0))) {
                showInitNoLoginPunchInterface(calendarDay);
            } else {
                showPunchInterface(calendarDay);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setupCalendar() {
        if (this.tvMonthYear != null) {
            this.tvMonthYear.setText(this.monthYearFormat.format(this.currentCalendar.getTime()));
        }
        final List<CalendarDay> listGenerateCalendarDays = generateCalendarDays();
        CalendarDay calendarDay = this.selectedDay;
        SelfMarkAdapter selfMarkAdapter = new SelfMarkAdapter(this.context, listGenerateCalendarDays, this.punchRecords, this.currentCalendar, calendarDay != null ? calendarDay.getCalendar() : null);
        GridView gridView = this.gvCalendar;
        if (gridView != null) {
            gridView.setAdapter((ListAdapter) selfMarkAdapter);
            this.gvCalendar.post(new Runnable() { // from class: com.sidutech.express.manager.SelfMarkManager$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    SelfMarkManager.this.m379lambda$setupCalendar$9$comsidutechexpressmanagerSelfMarkManager(listGenerateCalendarDays);
                }
            });
        }
        CardView cardView = this.punchContainer;
        if (cardView != null) {
            cardView.setVisibility(8);
        }
    }

    /* JADX INFO: renamed from: lambda$setupCalendar$9$com-sidutech-express-manager-SelfMarkManager, reason: not valid java name */
    /* synthetic */ void m379lambda$setupCalendar$9$comsidutechexpressmanagerSelfMarkManager(List list) {
        setupDynamicCalendarHeight(list.size());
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
        this.punchContainer.setVisibility(8);
        loadCalendarData();
        CalendarListener calendarListener = this.listener;
        if (calendarListener != null) {
            calendarListener.onMonthChanged();
        }
    }

    private void showPunchInterface(CalendarDay day) {
        if (day == null) {
            return;
        }
        if (!SessionManager.isLogIn(this.context.getSharedPreferences("config", 0))) {
            this.context.startActivity(new Intent(this.context, (Class<?>) MeActivity.class));
            Toast.makeText(this.context, "请先登录", 0).show();
            return;
        }
        this.selectedDay = day;
        setupCalendar();
        this.punchContainer.setVisibility(0);
        this.tvPunchStatus.setText(this.displayDateFormat.format(day.getCalendar().getTime()) + " " + new SimpleDateFormat("EEEE", Locale.getDefault()).format(day.getCalendar().getTime()));
        boolean zIsSameDay = isSameDay(day.getCalendar(), Calendar.getInstance());
        boolean zHasPunchedOnDate = this.punchRecordDao.hasPunchedOnDate(this.queryDateFormat.format(day.getCalendar().getTime()));
        if (!zIsSameDay) {
            this.btnPunch.setText("非当天日,不能打卡");
            this.btnPunch.setEnabled(false);
            this.btnPunch.setBackgroundColor(this.context.getResources().getColor(R.color.grey));
        } else if (zHasPunchedOnDate) {
            this.btnPunch.setText("已打卡");
            this.btnPunch.setEnabled(false);
            this.btnPunch.setBackgroundColor(this.context.getResources().getColor(R.color.grey));
        } else {
            this.btnPunch.setText("打卡");
            this.btnPunch.setEnabled(true);
            this.btnPunch.setBackgroundColor(this.context.getResources().getColor(R.color.green));
        }
        loadLastPunchInfo();
    }

    private void showInitNoLoginPunchInterface(CalendarDay day) {
        if (day == null) {
            return;
        }
        this.selectedDay = day;
        setupCalendar();
        this.punchContainer.setVisibility(0);
        this.tvPunchStatus.setText(this.displayDateFormat.format(day.getCalendar().getTime()) + " " + new SimpleDateFormat("EEEE", Locale.getDefault()).format(day.getCalendar().getTime()));
        this.queryDateFormat.format(day.getCalendar().getTime());
        this.btnPunch.setText("打卡");
        this.btnPunch.setEnabled(true);
        this.btnPunch.setBackgroundColor(this.context.getResources().getColor(R.color.green));
        resetEditState();
    }

    private void handlePunchAction() {
        if (!SessionManager.isLogIn(this.context.getSharedPreferences("config", 0))) {
            this.context.startActivity(new Intent(this.context, (Class<?>) MeActivity.class));
            Toast.makeText(this.context, "请先登录", 0).show();
            return;
        }
        if (this.selectedDay == null) {
            Toast.makeText(this.context, "请先选择日期", 0).show();
            return;
        }
        SharedPreferences sharedPreferences = this.context.getSharedPreferences("user_personal_info", 0);
        String string = sharedPreferences.getString("person_name", "");
        String string2 = sharedPreferences.getString(ExpressDbHelper.COLUMN_EMERGENCY_EMAIL, "");
        if (string.isEmpty() || string2.isEmpty()) {
            Toast.makeText(this.context, "请先输入姓名和紧急联系人后保存", 0).show();
            return;
        }
        if (this.punchRecordDao.hasPunchedOnDate(this.queryDateFormat.format(this.selectedDay.getCalendar().getTime()))) {
            Toast.makeText(this.context, "今天已经打卡过了", 0).show();
            return;
        }
        PunchRecord punchRecord = new PunchRecord();
        punchRecord.setPunchTime(new Date());
        if (this.punchRecordDao.insertPunchRecord(punchRecord) > 0) {
            doMark();
            Toast.makeText(this.context, "打卡成功", 0).show();
            this.btnPunch.setText("已打卡");
            this.btnPunch.setEnabled(false);
            this.btnPunch.setBackgroundColor(this.context.getResources().getColor(R.color.grey));
            loadCalendarData();
            CalendarListener calendarListener = this.listener;
            if (calendarListener != null) {
                calendarListener.onPunchSuccess();
                return;
            }
            return;
        }
        Toast.makeText(this.context, "打卡失败，请重试", 0).show();
    }

    private void submitInfoToServer(String personName, String emergencyEmail) {
        String string = this.context.getSharedPreferences("config", 0).getString("openid", "");
        if (TextUtils.isEmpty(string)) {
            Toast.makeText(this.context, "用户信息获取失败，请重新登录", 0).show();
            return;
        }
        SaveMarkTimeReq saveMarkTimeReq = new SaveMarkTimeReq();
        saveMarkTimeReq.setUserId(string);
        saveMarkTimeReq.setUserName(personName);
        saveMarkTimeReq.setEmail(emergencyEmail);
        saveMarkTimeReq.setPhone("");
        saveMarkTimeReq.setExt("");
        HttpUtils.asyncPost(URL.SAVE_MARK_TIME, JsonUtil.toJson(saveMarkTimeReq), new AnonymousClass1());
    }

    /* JADX INFO: renamed from: com.sidutech.express.manager.SelfMarkManager$1, reason: invalid class name */
    class AnonymousClass1 implements Callback {
        AnonymousClass1() {
        }

        @Override // okhttp3.Callback
        public void onFailure(Call call, final IOException e) {
            SelfMarkManager.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.manager.SelfMarkManager$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass1.this.m380lambda$onFailure$0$comsidutechexpressmanagerSelfMarkManager$1(e);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onFailure$0$com-sidutech-express-manager-SelfMarkManager$1, reason: not valid java name */
        /* synthetic */ void m380lambda$onFailure$0$comsidutechexpressmanagerSelfMarkManager$1(IOException iOException) {
            Toast.makeText(SelfMarkManager.this.context, "网络请求失败，请检查网络连接", 0).show();
            Log.e("SelfMarkManager", "提交信息失败", iOException);
        }

        @Override // okhttp3.Callback
        public void onResponse(Call call, Response response) throws IOException {
            final String strString = response.body().string();
            SelfMarkManager.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.manager.SelfMarkManager$1$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass1.this.m381lambda$onResponse$1$comsidutechexpressmanagerSelfMarkManager$1(strString);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onResponse$1$com-sidutech-express-manager-SelfMarkManager$1, reason: not valid java name */
        /* synthetic */ void m381lambda$onResponse$1$comsidutechexpressmanagerSelfMarkManager$1(String str) {
            try {
                SaveMarkTimeRes saveMarkTimeRes = (SaveMarkTimeRes) JsonUtil.fromJson(str, SaveMarkTimeRes.class);
                if (saveMarkTimeRes != null && saveMarkTimeRes.isSuccess()) {
                    SelfMarkManager.this.recordModification();
                    SelfMarkManager.this.resetEditState();
                } else {
                    String msg = saveMarkTimeRes != null ? saveMarkTimeRes.getMsg() : "保存失败";
                    Toast.makeText(SelfMarkManager.this.context, msg, 0).show();
                    Log.e("SelfMarkManager", "保存失败: " + msg);
                }
            } catch (Exception e) {
                Toast.makeText(SelfMarkManager.this.context, "解析响应失败", 0).show();
                Log.e("SelfMarkManager", "解析响应失败", e);
            }
        }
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
        this.punchRecords = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void runOnUiThread(Runnable action) {
        Context context = this.context;
        if (context instanceof MainActivity) {
            ((MainActivity) context).runOnUiThread(action);
        } else if (context instanceof Activity) {
            ((Activity) context).runOnUiThread(action);
        }
    }

    private String desensitizeName(String name) {
        if (TextUtils.isEmpty(name)) {
            return "";
        }
        if (name.length() == 1) {
            return name + "*";
        }
        return name.length() == 2 ? name.charAt(0) + "*" : name.charAt(0) + "***" + name.charAt(name.length() - 1);
    }

    private String desensitizeEmail(String email) {
        if (TextUtils.isEmpty(email)) {
            return "";
        }
        int iIndexOf = email.indexOf(64);
        if (iIndexOf <= 0) {
            return email;
        }
        String strSubstring = email.substring(0, iIndexOf);
        String strSubstring2 = email.substring(iIndexOf);
        if (strSubstring.length() <= 2) {
            return strSubstring.substring(0, 1) + "***" + strSubstring2;
        }
        return strSubstring.substring(0, 2) + "***" + strSubstring2;
    }

    private boolean canModifyToday() {
        SharedPreferences sharedPreferences = this.context.getSharedPreferences("user_modify_info", 0);
        String str = this.queryDateFormat.format(new Date());
        String string = sharedPreferences.getString("last_modify_date", "");
        int i = sharedPreferences.getInt("modify_count", 0);
        if (str.equals(string)) {
            return i < 2;
        }
        sharedPreferences.edit().putString("last_modify_date", str).putInt("modify_count", 0).apply();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void recordModification() {
        SharedPreferences sharedPreferences = this.context.getSharedPreferences("user_modify_info", 0);
        sharedPreferences.edit().putString("last_modify_date", this.queryDateFormat.format(new Date())).putInt("modify_count", sharedPreferences.getInt("modify_count", 0) + 1).apply();
    }

    private int getRemainingModifications() {
        SharedPreferences sharedPreferences = this.context.getSharedPreferences("user_modify_info", 0);
        String str = this.queryDateFormat.format(new Date());
        String string = sharedPreferences.getString("last_modify_date", "");
        int i = sharedPreferences.getInt("modify_count", 0);
        if (str.equals(string)) {
            return 2 - i;
        }
        return 2;
    }

    private void saveUserInfoToLocal(String personName, String emergencyEmail) {
        this.context.getSharedPreferences("user_personal_info", 0).edit().putString("person_name", personName).putString(ExpressDbHelper.COLUMN_EMERGENCY_EMAIL, emergencyEmail).apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void displayDesensitizedInfo(String personName, String emergencyEmail) {
        String strDesensitizeName = desensitizeName(personName);
        String strDesensitizeEmail = desensitizeEmail(emergencyEmail);
        this.etPersonName.setText(strDesensitizeName);
        this.etEmergencyEmail.setText(strDesensitizeEmail);
        saveUserInfoToLocal(strDesensitizeName, strDesensitizeEmail);
    }

    private void loadUserInfo() {
        SharedPreferences sharedPreferences = this.context.getSharedPreferences("user_personal_info", 0);
        String string = sharedPreferences.getString("person_name", "");
        String string2 = sharedPreferences.getString(ExpressDbHelper.COLUMN_EMERGENCY_EMAIL, "");
        if (TextUtils.isEmpty(string) || TextUtils.isEmpty(string2)) {
            fetchUserInfoFromServer();
            return;
        }
        this.etPersonName.setText(string);
        this.etEmergencyEmail.setText(string2);
        resetEditState();
    }

    private void showModificationHint(String hint) {
        Toast.makeText(this.context, hint, 0).show();
    }

    private void restoreOriginalInfo() {
        SharedPreferences sharedPreferences = this.context.getSharedPreferences("user_personal_info", 0);
        String string = sharedPreferences.getString("person_name", "");
        String string2 = sharedPreferences.getString(ExpressDbHelper.COLUMN_EMERGENCY_EMAIL, "");
        this.etPersonName.setText(string);
        this.etEmergencyEmail.setText(string2);
        this.etPersonName.requestFocus();
        this.etPersonName.setEnabled(true);
        this.etEmergencyEmail.setEnabled(true);
        this.btnEditInfo.setVisibility(8);
        this.btnSaveInfoIcon.setVisibility(0);
    }

    private void fetchUserInfoFromServer() {
        String string = this.context.getSharedPreferences("config", 0).getString("openid", "");
        if (TextUtils.isEmpty(string)) {
            return;
        }
        GetMarkTimeReq getMarkTimeReq = new GetMarkTimeReq();
        getMarkTimeReq.setUserId(string);
        HttpUtils.asyncPost(URL.GET_MARK_TIME, JsonUtil.toJson(getMarkTimeReq), new AnonymousClass2());
    }

    /* JADX INFO: renamed from: com.sidutech.express.manager.SelfMarkManager$2, reason: invalid class name */
    class AnonymousClass2 implements Callback {
        AnonymousClass2() {
        }

        @Override // okhttp3.Callback
        public void onFailure(Call call, final IOException e) {
            SelfMarkManager.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.manager.SelfMarkManager$2$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass2.this.m382lambda$onFailure$0$comsidutechexpressmanagerSelfMarkManager$2(e);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onFailure$0$com-sidutech-express-manager-SelfMarkManager$2, reason: not valid java name */
        /* synthetic */ void m382lambda$onFailure$0$comsidutechexpressmanagerSelfMarkManager$2(IOException iOException) {
            Toast.makeText(SelfMarkManager.this.context, "获取用户信息失败，请检查网络连接", 0).show();
            Log.e("SelfMarkManager", "获取用户信息失败", iOException);
        }

        @Override // okhttp3.Callback
        public void onResponse(Call call, Response response) throws IOException {
            final String strString = response.body().string();
            SelfMarkManager.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.manager.SelfMarkManager$2$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass2.this.m383lambda$onResponse$1$comsidutechexpressmanagerSelfMarkManager$2(strString);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onResponse$1$com-sidutech-express-manager-SelfMarkManager$2, reason: not valid java name */
        /* synthetic */ void m383lambda$onResponse$1$comsidutechexpressmanagerSelfMarkManager$2(String str) {
            try {
                GetMarkTimeRes getMarkTimeRes = (GetMarkTimeRes) JsonUtil.fromJson(str, GetMarkTimeRes.class);
                if (getMarkTimeRes == null || !getMarkTimeRes.isSuccess()) {
                    return;
                }
                SelfMarkManager.this.displayDesensitizedInfo(getMarkTimeRes.getUserName(), getMarkTimeRes.getEmail());
                SelfMarkManager.this.resetEditState();
                Log.d("SelfMarkManager", "用户信息获取成功");
            } catch (Exception e) {
                Toast.makeText(SelfMarkManager.this.context, "解析用户信息失败", 0).show();
                Log.e("SelfMarkManager", "解析用户信息失败", e);
            }
        }
    }

    private void handleEditInfoAction() {
        if (!canModifyToday()) {
            Toast.makeText(this.context, "今天修改次数已达上限（2次）", 0).show();
        } else {
            fetchUserInfoFromServerForEdit();
        }
    }

    private void handleSaveIconAction() {
        String strTrim = this.etPersonName.getText().toString().trim();
        String strTrim2 = this.etEmergencyEmail.getText().toString().trim();
        if (strTrim.isEmpty()) {
            Toast.makeText(this.context, "请输入姓名", 0).show();
            return;
        }
        if (strTrim.length() > 4) {
            Toast.makeText(this.context, "姓名不能超过4个字", 0).show();
            this.etPersonName.requestFocus();
            return;
        }
        if (strTrim2.isEmpty()) {
            Toast.makeText(this.context, "请输入紧急联系人邮箱", 0).show();
            return;
        }
        if (!isValidEmail(strTrim2)) {
            Toast.makeText(this.context, "请输入有效的邮箱地址", 0).show();
            this.etEmergencyEmail.requestFocus();
            return;
        }
        displayDesensitizedInfo(strTrim, strTrim2);
        this.etPersonName.setEnabled(false);
        this.etEmergencyEmail.setEnabled(false);
        this.btnEditInfo.setVisibility(0);
        this.btnSaveInfoIcon.setVisibility(8);
        if (!canModifyToday()) {
            Toast.makeText(this.context, "今天修改次数已达上限（2次）", 0).show();
        } else {
            submitInfoToServer(strTrim, strTrim2);
        }
    }

    private boolean isValidEmail(String email) {
        return email.matches("[a-zA-Z0-9._-]+@[a-zA-Z0-9._-]+\\.+[a-z]+");
    }

    private void fetchUserInfoFromServerForEdit() {
        SharedPreferences sharedPreferences = this.context.getSharedPreferences("config", 0);
        String string = sharedPreferences.getString("openid", "");
        if (!SessionManager.isLogIn(sharedPreferences)) {
            this.context.startActivity(new Intent(this.context, (Class<?>) MeActivity.class));
            Toast.makeText(this.context, "请先登录", 0).show();
        } else {
            GetMarkTimeReq getMarkTimeReq = new GetMarkTimeReq();
            getMarkTimeReq.setUserId(string);
            HttpUtils.asyncPost(URL.GET_MARK_TIME, JsonUtil.toJson(getMarkTimeReq), new AnonymousClass3());
        }
    }

    /* JADX INFO: renamed from: com.sidutech.express.manager.SelfMarkManager$3, reason: invalid class name */
    class AnonymousClass3 implements Callback {
        AnonymousClass3() {
        }

        @Override // okhttp3.Callback
        public void onFailure(Call call, final IOException e) {
            SelfMarkManager.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.manager.SelfMarkManager$3$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass3.this.m384lambda$onFailure$0$comsidutechexpressmanagerSelfMarkManager$3(e);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onFailure$0$com-sidutech-express-manager-SelfMarkManager$3, reason: not valid java name */
        /* synthetic */ void m384lambda$onFailure$0$comsidutechexpressmanagerSelfMarkManager$3(IOException iOException) {
            Toast.makeText(SelfMarkManager.this.context, "获取用户信息失败，请检查网络连接", 0).show();
            Log.e("SelfMarkManager", "获取用户信息失败", iOException);
        }

        @Override // okhttp3.Callback
        public void onResponse(Call call, Response response) throws IOException {
            final String strString = response.body().string();
            SelfMarkManager.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.manager.SelfMarkManager$3$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass3.this.m385lambda$onResponse$1$comsidutechexpressmanagerSelfMarkManager$3(strString);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onResponse$1$com-sidutech-express-manager-SelfMarkManager$3, reason: not valid java name */
        /* synthetic */ void m385lambda$onResponse$1$comsidutechexpressmanagerSelfMarkManager$3(String str) {
            try {
                GetMarkTimeRes getMarkTimeRes = (GetMarkTimeRes) JsonUtil.fromJson(str, GetMarkTimeRes.class);
                if (getMarkTimeRes == null || !getMarkTimeRes.isSuccess()) {
                    SelfMarkManager.this.resetSaveState();
                } else {
                    String userName = getMarkTimeRes.getUserName();
                    String email = getMarkTimeRes.getEmail();
                    SelfMarkManager.this.etPersonName.setText(userName);
                    SelfMarkManager.this.etEmergencyEmail.setText(email);
                    SelfMarkManager.this.resetSaveState();
                    Log.d("SelfMarkManager", "用户信息获取成功（编辑模式）");
                }
            } catch (Exception e) {
                Toast.makeText(SelfMarkManager.this.context, "解析用户信息失败", 0).show();
                Log.e("SelfMarkManager", "解析用户信息失败", e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetEditState() {
        this.etPersonName.setEnabled(false);
        this.etEmergencyEmail.setEnabled(false);
        this.btnEditInfo.setVisibility(0);
        this.btnSaveInfoIcon.setVisibility(8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetSaveState() {
        this.etPersonName.setEnabled(true);
        this.etEmergencyEmail.setEnabled(true);
        this.btnEditInfo.setVisibility(8);
        this.btnSaveInfoIcon.setVisibility(0);
    }

    private boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(1) == cal2.get(1) && cal1.get(2) == cal2.get(2) && cal1.get(5) == cal2.get(5);
    }

    private void doMark() {
        String string = this.context.getSharedPreferences("config", 0).getString("openid", "");
        if (TextUtils.isEmpty(string)) {
            Toast.makeText(this.context, "用户信息获取失败，请重新登录", 0).show();
            return;
        }
        SaveMarkTimeReq saveMarkTimeReq = new SaveMarkTimeReq();
        saveMarkTimeReq.setUserId(string);
        HttpUtils.asyncPost(URL.DO_MARK, JsonUtil.toJson(saveMarkTimeReq), new AnonymousClass4());
    }

    /* JADX INFO: renamed from: com.sidutech.express.manager.SelfMarkManager$4, reason: invalid class name */
    class AnonymousClass4 implements Callback {
        AnonymousClass4() {
        }

        @Override // okhttp3.Callback
        public void onFailure(Call call, final IOException e) {
            SelfMarkManager.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.manager.SelfMarkManager$4$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass4.this.m386lambda$onFailure$0$comsidutechexpressmanagerSelfMarkManager$4(e);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onFailure$0$com-sidutech-express-manager-SelfMarkManager$4, reason: not valid java name */
        /* synthetic */ void m386lambda$onFailure$0$comsidutechexpressmanagerSelfMarkManager$4(IOException iOException) {
            Toast.makeText(SelfMarkManager.this.context, "网络请求失败，请检查网络连接", 0).show();
            Log.e("SelfMarkManager", "提交信息失败", iOException);
        }

        @Override // okhttp3.Callback
        public void onResponse(Call call, Response response) throws IOException {
            final String strString = response.body().string();
            SelfMarkManager.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.manager.SelfMarkManager$4$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass4.this.m387lambda$onResponse$1$comsidutechexpressmanagerSelfMarkManager$4(strString);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onResponse$1$com-sidutech-express-manager-SelfMarkManager$4, reason: not valid java name */
        /* synthetic */ void m387lambda$onResponse$1$comsidutechexpressmanagerSelfMarkManager$4(String str) {
            try {
            } catch (Exception e) {
                Toast.makeText(SelfMarkManager.this.context, "解析响应失败", 0).show();
                Log.e("SelfMarkManager", "解析响应失败", e);
            }
        }
    }
}
