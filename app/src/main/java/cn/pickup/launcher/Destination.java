package cn.pickup.launcher;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public enum Destination {
    CAINIAO("cainiao", "菜鸟出库码", "菜", "com.cainiao.wireless", new String[]{"cainiao://desktop/station_code"}, "https://market.m.taobao.com/app/cn-yz/multi-activity/authCode.html?bizEntry=ALIPAY_GUOGUO", true),
    TAOBAO("taobao", "淘宝身份码", "淘", "com.taobao.taobao", new String[]{"taobao://m.taobao.com/tbopen/index.html?h5Url=https%3A%2F%2Fpages-fast.m.taobao.com%2Fwow%2Fz%2Funiapp%2F1011717%2Flast-mile-fe%2Fend-collect-platform%2Fidentity-code%3Fx-ssr%3Dtrue", "tbopen://m.taobao.com/tbopen/index.html?h5Url=https%3A%2F%2Fpages-fast.m.taobao.com%2Fwow%2Fz%2Funiapp%2F1011717%2Flast-mile-fe%2Fend-collect-platform%2Fidentity-code%3Fx-ssr%3Dtrue"}, "https://pages-fast.m.taobao.com/wow/z/uniapp/1011717/last-mile-fe/end-collect-platform/identity-code?x-ssr=true"),
    TAOBAO_PENDING("taobao_pending", "淘宝待取快递", "淘", "com.taobao.taobao", new String[]{"taobao://m.taobao.com/tbopen/index.html?h5Url=https%3A%2F%2Fpages-fast.m.taobao.com%2Fwow%2Fz%2Funiapp%2F1100333%2Flast-mile-fe%2Fm-end-school-tab%2Fhome", "tbopen://m.taobao.com/tbopen/index.html?h5Url=https%3A%2F%2Fpages-fast.m.taobao.com%2Fwow%2Fz%2Funiapp%2F1100333%2Flast-mile-fe%2Fm-end-school-tab%2Fhome"}, "https://pages-fast.m.taobao.com/wow/z/uniapp/1100333/last-mile-fe/m-end-school-tab/home"),
    PINDUODUO("pinduoduo", "拼多多身份码", "拼", "com.xunmeng.pinduoduo", new String[]{"pinduoduo://com.xunmeng.pinduoduo/mdkd/package?tab=ID_CODE&entry_source=11&refer_page_name=login&refer_page_sn=10169", "pinduoduo://com.xunmeng.pinduoduo/mdkd/package?tab=ID_CODE&entry_source=11", "pinduoduo://com.xunmeng.pinduoduo/mdkd/package"}, "https://m.pinduoduo.net/mdkd/package?entry_source=18&extra_params=from_wx_jump%3D1&p_channel=0"),
    PINDUODUO_PENDING("pinduoduo_pending", "拼多多待取快递", "拼", "com.xunmeng.pinduoduo", new String[]{"pinduoduo://com.xunmeng.pinduoduo/mdkd/package"}, "https://m.pinduoduo.net/mdkd/package?entry_source=18&extra_params=from_wx_jump%3D1&p_channel=0"),
    JD("jd", "京东待取快递", "京", "com.jingdong.app.mall", new String[]{"openjd://virtual?params=%7B%22category%22%3A%22jump%22%2C%22des%22%3A%22orderlist%22%7D"}, "https://order.jd.com/center/list.action"),
    CAINIAO_PENDING("cainiao_pending", "菜鸟待取快递", "菜", "com.cainiao.wireless", new String[]{"cainiao://desktop/station_code"}, "https://market.m.taobao.com/app/cn-yz/multi-activity/authCode.html?bizEntry=ALIPAY_GUOGUO", true),
    XHS("xhs", "小红书待取快递", "书", "com.xingin.xhs", new String[]{"xhsdiscover://rn/lancer-order/order/list"}, "https://www.xiaohongshu.com/");

    public final String[] appUris;
    public final String key;
    public final String mark;
    public final boolean openAppWhenDeepLinkUnavailable;
    public final String packageName;
    public final String title;
    public final String webUri;

    Destination(String key, String title, String mark, String packageName, String[] appUris, String webUri) {
        this(key, title, mark, packageName, appUris, webUri, false);
    }

    Destination(String key, String title, String mark, String packageName, String[] appUris, String webUri, boolean openAppWhenDeepLinkUnavailable) {
        this.key = key;
        this.title = title;
        this.mark = mark;
        this.packageName = packageName;
        this.appUris = appUris;
        this.webUri = webUri;
        this.openAppWhenDeepLinkUnavailable = openAppWhenDeepLinkUnavailable;
    }

    public static Destination fromKey(String value) {
        if (value == null) {
            return null;
        }
        String lowerCase = value.toLowerCase(Locale.ROOT);
        for (Destination destination : values()) {
            if (destination.key.equals(lowerCase)) {
                return destination;
            }
        }
        return null;
    }

    public void launch(Context context) {
        String str;
        Intent launchIntentForPackage;
        for (String str2 : this.appUris) {
            try {
                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(str2));
                String str3 = this.packageName;
                if (str3 != null && !str3.isEmpty()) {
                    intent.setPackage(this.packageName);
                }
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
                return;
            } catch (ActivityNotFoundException | Exception unused) {
            }
        }
        if (this.openAppWhenDeepLinkUnavailable && (str = this.packageName) != null && !str.isEmpty() && (launchIntentForPackage = context.getPackageManager().getLaunchIntentForPackage(this.packageName)) != null) {
            launchIntentForPackage.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                context.startActivity(launchIntentForPackage);
                return;
            } catch (Exception unused2) {
            }
        }
        try {
            Intent intent2 = new Intent("android.intent.action.VIEW", Uri.parse(this.webUri));
            intent2.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent2);
        } catch (Exception unused3) {
            Toast.makeText(context, "打开" + this.title + "失败", 0).show();
        }
    }
}
