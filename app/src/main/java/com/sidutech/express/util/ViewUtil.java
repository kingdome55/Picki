package com.sidutech.express.util;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ListAdapter;
import android.widget.ListView;

/* JADX INFO: loaded from: classes2.dex */
public class ViewUtil {
    public static void hideOneInputMethod(Activity act, View v) {
        ((InputMethodManager) act.getSystemService("input_method")).hideSoftInputFromWindow(v.getWindowToken(), 0);
    }

    /**
     * 让 ListView 在 ScrollView / 固定布局里按内容撑开。
     * ListView 在 wrap_content 下只会测量出一行的高度，必须手动逐行累加。
     */
    public static void resizeListView(ListView listView) {
        if (listView == null) {
            return;
        }
        ListAdapter adapter = listView.getAdapter();
        if (adapter == null) {
            return;
        }
        int total = listView.getPaddingTop() + listView.getPaddingBottom();
        int spec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        for (int i = 0; i < adapter.getCount(); i++) {
            View item = adapter.getView(i, null, listView);
            item.measure(spec, spec);
            total += item.getMeasuredHeight();
            if (i > 0) {
                total += listView.getDividerHeight();
            }
        }
        ViewGroup.LayoutParams params = listView.getLayoutParams();
        params.height = total;
        listView.setLayoutParams(params);
    }
}
