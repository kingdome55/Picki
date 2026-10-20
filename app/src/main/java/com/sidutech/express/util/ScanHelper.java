package com.sidutech.express.util;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.core.motion.utils.TypedValues;

/* JADX INFO: loaded from: classes2.dex */
public class ScanHelper {
    private static final String PDD_PACKAGE = "com.xunmeng.pinduoduo";
    private static final String TAOBAO_PACKAGE = "com.taobao.taobao";
    private static final String WECHAT_PACKAGE = "com.tencent.mm";
    private Context context;

    static /* synthetic */ void lambda$showAppNotInstalledDialog$2(DialogInterface dialogInterface, int i) {
    }

    public ScanHelper(Context context) {
        this.context = context;
    }

    public void openWechatScan() {
        try {
            try {
                Intent intent = new Intent();
                intent.setComponent(new ComponentName("com.tencent.mm", "com.tencent.mm.ui.LauncherUI"));
                intent.putExtra("LauncherUI.From.Scaner.Shortcut", true);
                intent.setFlags(335544320);
                if (isPackageInstalled("com.tencent.mm")) {
                    this.context.startActivity(intent);
                    return;
                }
                return;
            } catch (Exception unused) {
                Toast.makeText(this.context, "打开微信失败", 0).show();
            }
        } catch (Exception unused2) {
            Intent launchIntentForPackage = this.context.getPackageManager().getLaunchIntentForPackage("com.tencent.mm");
            if (launchIntentForPackage != null) {
                this.context.startActivity(launchIntentForPackage);
                return;
            }
            return;
        }
        Toast.makeText(this.context, "打开微信失败", 0).show();
    }

    public void openTaobaoScan() {
        try {
            if (!isPackageInstalled(TAOBAO_PACKAGE)) {
                showAppNotInstalledDialog("淘宝");
            } else {
                if (tryOpenWithTaobaoScheme()) {
                    return;
                }
                showTaobaoScanGuideAndLaunch();
            }
        } catch (Exception unused) {
            launchTaobaoApp();
        }
    }

    public void openPddScan() {
        try {
            if (!isPackageInstalled(PDD_PACKAGE)) {
                showAppNotInstalledDialog("拼多多");
            } else {
                if (tryPddScanDirect()) {
                    return;
                }
                openPddMainWithDetailedGuide();
            }
        } catch (Exception unused) {
            openPddMainWithDetailedGuide();
        }
    }

    private boolean tryOpenWithTaobaoScheme() {
        try {
            Intent intent = new Intent("android.intent.action.VIEW");
            intent.setData(Uri.parse("taobao://tb.cn/n/scancode"));
            intent.setPackage(TAOBAO_PACKAGE);
            intent.setFlags(335544320);
            intent.putExtra(TypedValues.TransitionType.S_FROM, "external_app");
            intent.putExtra("source", "express_app");
            this.context.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException | Exception unused) {
            return false;
        }
    }

    private boolean tryPddScanDirect() {
        try {
            String[] strArr = {"pinduoduo://scan", "pinduoduo://com.xunmeng.pinduoduo/scan", "pinduoduo://scanner", "pdd://scan"};
            for (int i = 0; i < 4; i++) {
                if (tryOpenWithScheme(strArr[i], PDD_PACKAGE)) {
                    return true;
                }
            }
        } catch (Exception unused) {
        }
        return false;
    }

    private boolean tryOpenWithScheme(String scheme, String packageName) {
        try {
            Intent intent = new Intent("android.intent.action.VIEW");
            intent.setData(Uri.parse(scheme));
            intent.setPackage(packageName);
            intent.setFlags(335544320);
            intent.putExtra(TypedValues.TransitionType.S_FROM, "external_app");
            intent.putExtra("source", "express_app");
            intent.putExtra("scan_type", "qrcode");
            this.context.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException | Exception unused) {
            return false;
        }
    }

    private void showTaobaoScanGuideAndLaunch() {
        new AlertDialog.Builder(this.context).setTitle("淘宝扫码取件指引").setMessage("请按以下步骤在淘宝内使用扫码功能：\n\n📍 方法一：首页扫码\n• 打开淘宝后，点击首页右上角的「扫码」图标\n• 在扫码页面选择「扫码取件」\n• 对准快递柜二维码扫描\n\n📦 方法二：菜鸟包裹\n• 在淘宝首页点击「我的淘宝」\n• 找到并点击「菜鸟」入口\n• 在菜鸟页面点击「扫码取件」").setPositiveButton("立即打开淘宝", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.util.ScanHelper$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.m393lambda$showTaobaoScanGuideAndLaunch$0$comsidutechexpressutilScanHelper(dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: renamed from: lambda$showTaobaoScanGuideAndLaunch$0$com-sidutech-express-util-ScanHelper, reason: not valid java name */
    /* synthetic */ void m393lambda$showTaobaoScanGuideAndLaunch$0$comsidutechexpressutilScanHelper(DialogInterface dialogInterface, int i) {
        launchTaobaoApp();
    }

    private void openPddMainWithDetailedGuide() {
        try {
            try {
                showPddScanGuideDialog();
                new Handler().postDelayed(new Runnable() { // from class: com.sidutech.express.util.ScanHelper$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.m392lambda$openPddMainWithDetailedGuide$1$comsidutechexpressutilScanHelper();
                    }
                }, 800L);
            } catch (Exception unused) {
                Toast.makeText(this.context, "打开拼多多失败", 0).show();
            }
        } catch (Exception unused2) {
            Intent launchIntentForPackage = this.context.getPackageManager().getLaunchIntentForPackage(PDD_PACKAGE);
            if (launchIntentForPackage != null) {
                this.context.startActivity(launchIntentForPackage);
            }
        }
    }

    /* JADX INFO: renamed from: lambda$openPddMainWithDetailedGuide$1$com-sidutech-express-util-ScanHelper, reason: not valid java name */
    /* synthetic */ void m392lambda$openPddMainWithDetailedGuide$1$comsidutechexpressutilScanHelper() {
        try {
            Intent launchIntentForPackage = this.context.getPackageManager().getLaunchIntentForPackage(PDD_PACKAGE);
            if (launchIntentForPackage != null) {
                launchIntentForPackage.addFlags(335544320);
                this.context.startActivity(launchIntentForPackage);
            }
        } catch (Exception unused) {
            Toast.makeText(this.context, "打开拼多多失败", 0).show();
        }
    }

    private void showPddScanGuideDialog() {
        new AlertDialog.Builder(this.context).setTitle("拼多多扫码取件指引").setMessage("请按以下步骤在拼多多内完成扫码：\n\n📱 方法一：首页扫码\n• 打开拼多多后，点击首页右上角「扫码」图标\n• 选择「扫码取件」功能\n• 对准快递二维码扫描\n\n📦 方法二：包裹页面\n• 在拼多多首页点击「个人中心」\n• 找到「我的包裹」或「待收货」\n• 点击「扫码取件」按钮").setPositiveButton("打开拼多多", (DialogInterface.OnClickListener) null).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    private void launchTaobaoApp() {
        try {
            Intent launchIntentForPackage = this.context.getPackageManager().getLaunchIntentForPackage(TAOBAO_PACKAGE);
            if (launchIntentForPackage != null) {
                launchIntentForPackage.addFlags(335544320);
                this.context.startActivity(launchIntentForPackage);
            }
        } catch (Exception unused) {
            Toast.makeText(this.context, "打开淘宝失败", 0).show();
        }
    }

    private boolean isPackageInstalled(String packageName) {
        try {
            this.context.getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (Exception unused) {
            return false;
        }
    }

    private void showAppNotInstalledDialog(String appName) {
        new AlertDialog.Builder(this.context).setTitle("应用未安装").setMessage("您未安装" + appName + "，是否前往下载？").setPositiveButton("前往下载", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.util.ScanHelper$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ScanHelper.lambda$showAppNotInstalledDialog$2(dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX WARN: Code duplicated, block: B:19:0x003a  */
    private void openAppStore(String appName) {
        byte b;
        String str = "";
        try {
            int iHashCode = appName.hashCode();
            if (iHashCode != 779763) {
                if (iHashCode != 895173) {
                    if (iHashCode == 25081660 && appName.equals("拼多多")) {
                        b = 1;
                    } else {
                        b = -1;
                    }
                } else if (appName.equals("淘宝")) {
                    b = 0;
                } else {
                    b = -1;
                }
            } else if (appName.equals("微信")) {
                b = 2;
            } else {
                b = -1;
            }
            if (b == 0) {
                str = TAOBAO_PACKAGE;
            } else if (b == 1) {
                str = PDD_PACKAGE;
            } else if (b == 2) {
                str = "com.tencent.mm";
            }
            Intent intent = new Intent("android.intent.action.VIEW");
            intent.setData(Uri.parse("market://details?id=".concat(str)));
            this.context.startActivity(intent);
        } catch (Exception unused) {
            Intent intent2 = new Intent("android.intent.action.VIEW");
            intent2.setData(Uri.parse("https://play.google.com/store/apps/details?id=".concat(str)));
            this.context.startActivity(intent2);
        }
    }
}
