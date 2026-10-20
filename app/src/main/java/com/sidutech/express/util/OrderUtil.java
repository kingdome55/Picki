package com.sidutech.express.util;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class OrderUtil {
    private static final String KEY_ORDER = "order_list";
    private static final String PREF_NAME = "address_order";

    public static void saveAddressOrder(Context context, List<String> order) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, 0);
        sharedPreferences.edit().putString(KEY_ORDER, new Gson().toJson(order)).apply();
    }

    public static List<String> getAddressOrder(Context context) {
        String string = context.getSharedPreferences(PREF_NAME, 0).getString(KEY_ORDER, null);
        if (string == null) {
            return new ArrayList();
        }
        return (List) new Gson().fromJson(string, new TypeToken<List<String>>() { // from class: com.sidutech.express.util.OrderUtil.1
        }.getType());
    }
}
