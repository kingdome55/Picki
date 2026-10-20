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
public class IdentityCodeHelper {
    private static final String CAINIAO_PACKAGE = "com.cainiao.wireless";
    private static final String PDD_PACKAGE = "com.xunmeng.pinduoduo";
    private static final String TAOBAO_PACKAGE = "com.taobao.taobao";
    private Context context;

    public IdentityCodeHelper(Context context) {
        this.context = context;
    }

    public void openTaobaoIdentity() {
        try {
            if (!isPackageInstalled(TAOBAO_PACKAGE)) {
                showAppNotInstalledDialog("淘宝");
                return;
            }
            try {
                Intent intent = new Intent("android.intent.action.VIEW");
                intent.setData(Uri.parse("taobao://m.taobao.com/tbopen/index.html?h5Url=https://pages-fast.m.taobao.com/wow/z/uniapp/1011717/last-mile-fe/end-collect-platform/identity-code"));
                intent.setPackage(TAOBAO_PACKAGE);
                intent.setFlags(335544320);
                intent.putExtra("source", "external_app");
                intent.putExtra(TypedValues.TransitionType.S_FROM, "express_app");
                this.context.startActivity(intent);
            } catch (ActivityNotFoundException unused) {
                String[] strArr = {"taobao://m.taobao.com/tbopen/index.html?h5Url=https://pages.tmall.com/wow/z/uniapp/1011717/last-mile-fe/end-collect-platform/identity-code", "taobao://pages.tmall.com/wow/z/uniapp/1011717/last-mile-fe/end-collect-platform/identity-code"};
                for (int i = 0; i < 2; i++) {
                    String str = strArr[i];
                    try {
                        Intent intent2 = new Intent("android.intent.action.VIEW");
                        intent2.setData(Uri.parse(str));
                        intent2.setPackage(TAOBAO_PACKAGE);
                        intent2.setFlags(335544320);
                        this.context.startActivity(intent2);
                        return;
                    } catch (ActivityNotFoundException unused2) {
                    }
                }
                try {
                    Intent intent3 = new Intent("android.intent.action.VIEW");
                    intent3.setData(Uri.parse("https://pages.tmall.com/wow/z/uniapp/1011717/last-mile-fe/end-collect-platform/identity-code"));
                    intent3.setPackage(TAOBAO_PACKAGE);
                    intent3.setFlags(335544320);
                    this.context.startActivity(intent3);
                } catch (ActivityNotFoundException unused3) {
                    Intent intent4 = new Intent("android.intent.action.VIEW");
                    intent4.setData(Uri.parse("https://pages.tmall.com/wow/z/uniapp/1011717/last-mile-fe/end-collect-platform/identity-code"));
                    this.context.startActivity(intent4);
                }
            }
        } catch (Exception unused4) {
            showTaobaoIdentityGuide();
            new Handler().postDelayed(new Runnable() { // from class: com.sidutech.express.util.IdentityCodeHelper$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m389lambda$openTaobaoIdentity$0$comsidutechexpressutilIdentityCodeHelper();
                }
            }, 1000L);
        }
    }

    /* JADX INFO: renamed from: lambda$openTaobaoIdentity$0$com-sidutech-express-util-IdentityCodeHelper, reason: not valid java name */
    /* synthetic */ void m389lambda$openTaobaoIdentity$0$comsidutechexpressutilIdentityCodeHelper() {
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

    public void openCainiaoIdentity() {
        try {
            if (!isPackageInstalled(CAINIAO_PACKAGE)) {
                showAppNotInstalledDialog("菜鸟");
                return;
            }
            Intent launchIntentForPackage = this.context.getPackageManager().getLaunchIntentForPackage(CAINIAO_PACKAGE);
            if (launchIntentForPackage != null) {
                launchIntentForPackage.addFlags(335544320);
                this.context.startActivity(launchIntentForPackage);
            }
        } catch (Exception unused) {
        }
    }

    public void openPddIdentity() {
        String[] strArr = {"pinduoduo://com.xunmeng.pinduoduo/mdkd/package", "pinduoduo://com.xunmeng.pinduoduo/", "pinduoduo://"};
        for (int i = 0; i < 3; i++) {
            try {
                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(strArr[i]));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                this.context.startActivity(intent);
                return;
            } catch (Exception unused) {
            }
        }
        try {
            Intent launchIntentForPackage = this.context.getPackageManager().getLaunchIntentForPackage(PDD_PACKAGE);
            if (launchIntentForPackage != null) {
                launchIntentForPackage.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                this.context.startActivity(launchIntentForPackage);
            } else {
                showAppNotInstalledDialog("拼多多");
            }
        } catch (Exception unused2) {
            Toast.makeText(this.context, "打开拼多多失败", 0).show();
        }
    }

    private boolean tryCainiaoScheme() {
        try {
            String[] strArr = {"cainiao://outPackageCode", "cainiao://outpackagecode", "cainiao://package/out", "cainiao://identityCode"};
            for (int i = 0; i < 4; i++) {
                String str = strArr[i];
                try {
                    Intent intent = new Intent("android.intent.action.VIEW");
                    intent.setData(Uri.parse(str));
                    intent.setPackage(CAINIAO_PACKAGE);
                    intent.setFlags(335544320);
                    this.context.startActivity(intent);
                    return true;
                } catch (ActivityNotFoundException unused) {
                }
            }
        } catch (Exception unused2) {
        }
        return false;
    }

    private boolean tryCainiaoActivity() {
        try {
            String[] strArr = {"com.cainiao.wireless.homepage.view.home.HomeActivity", "com.cainiao.wireless.homepage.view.home.MainActivity", "com.cainiao.wireless.scan.ScanActivity"};
            for (int i = 0; i < 3; i++) {
                String str = strArr[i];
                try {
                    Intent intent = new Intent();
                    intent.setComponent(new ComponentName(CAINIAO_PACKAGE, str));
                    intent.setFlags(335544320);
                    intent.putExtra("target_page", "out_package_code");
                    intent.putExtra("page_type", "identity_code");
                    intent.putExtra("from_external", true);
                    this.context.startActivity(intent);
                    return true;
                } catch (ActivityNotFoundException | SecurityException unused) {
                }
            }
        } catch (Exception unused2) {
        }
        return false;
    }

    private void openCainiaoWithDetailedGuide() {
        try {
            try {
                showCainiaoOutPackageGuideDialog();
                new Handler().postDelayed(new Runnable() { // from class: com.sidutech.express.util.IdentityCodeHelper$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.m388lambda$openCainiaoWithDetailedGuide$1$comsidutechexpressutilIdentityCodeHelper();
                    }
                }, 1500L);
            } catch (Exception unused) {
                Toast.makeText(this.context, "打开菜鸟失败", 0).show();
            }
        } catch (Exception unused2) {
            Intent launchIntentForPackage = this.context.getPackageManager().getLaunchIntentForPackage(CAINIAO_PACKAGE);
            if (launchIntentForPackage != null) {
                this.context.startActivity(launchIntentForPackage);
            }
        }
    }

    /* JADX INFO: renamed from: lambda$openCainiaoWithDetailedGuide$1$com-sidutech-express-util-IdentityCodeHelper, reason: not valid java name */
    /* synthetic */ void m388lambda$openCainiaoWithDetailedGuide$1$comsidutechexpressutilIdentityCodeHelper() {
        try {
            Intent launchIntentForPackage = this.context.getPackageManager().getLaunchIntentForPackage(CAINIAO_PACKAGE);
            if (launchIntentForPackage != null) {
                launchIntentForPackage.addFlags(335544320);
                this.context.startActivity(launchIntentForPackage);
            }
        } catch (Exception unused) {
            Toast.makeText(this.context, "打开菜鸟失败", 0).show();
        }
    }

    private void showTaobaoIdentityGuide() {
        new AlertDialog.Builder(this.context).setTitle("淘宝身份码使用指引").setMessage("请按以下步骤在淘宝内找到身份码：\n\n📍 方法一：菜鸟包裹\n• 打开淘宝后，点击「我的淘宝」\n• 找到并进入「菜鸟」\n• 在菜鸟页面点击「身份码」\n\n📦 方法二：搜索进入\n• 在淘宝首页搜索「身份码」\n• 或搜索「菜鸟身份码」").setPositiveButton("知道了", (DialogInterface.OnClickListener) null).show();
    }

    private void showCainiaoOutPackageGuideDialog() {
        new AlertDialog.Builder(this.context).setTitle("菜鸟出库码使用指引").setMessage("请按以下步骤在菜鸟裹裹内找到出库码：\n\n📱 方法一：首页直接进入\n• 打开菜鸟裹裹后，在首页找到「出库码」\n• 或在首页搜索「出库码」\n\n📦 方法二：我的页面\n• 点击右下角「我的」\n• 找到「身份码」或「出库码」入口\n\n🎯 方法三：扫码功能\n• 在首页点击扫码图标\n• 选择「出库码」功能").setPositiveButton("立即打开菜鸟", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.util.IdentityCodeHelper$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.m391lambda$showCainiaoOutPackageGuideDialog$2$comsidutechexpressutilIdentityCodeHelper(dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: renamed from: lambda$showCainiaoOutPackageGuideDialog$2$com-sidutech-express-util-IdentityCodeHelper, reason: not valid java name */
    /* synthetic */ void m391lambda$showCainiaoOutPackageGuideDialog$2$comsidutechexpressutilIdentityCodeHelper(DialogInterface dialogInterface, int i) {
        try {
            Intent launchIntentForPackage = this.context.getPackageManager().getLaunchIntentForPackage(CAINIAO_PACKAGE);
            if (launchIntentForPackage != null) {
                this.context.startActivity(launchIntentForPackage);
            }
        } catch (Exception unused) {
            Toast.makeText(this.context, "打开菜鸟失败", 0).show();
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

    private void showAppNotInstalledDialog(final String appName) {
        new AlertDialog.Builder(this.context).setTitle("应用未安装").setMessage("您未安装" + appName + "，是否前往下载？").setPositiveButton("前往下载", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.util.IdentityCodeHelper$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.m390lambda$showAppNotInstalledDialog$3$comsidutechexpressutilIdentityCodeHelper(appName, dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: renamed from: lambda$showAppNotInstalledDialog$3$com-sidutech-express-util-IdentityCodeHelper, reason: not valid java name */
    /* synthetic */ void m390lambda$showAppNotInstalledDialog$3$comsidutechexpressutilIdentityCodeHelper(String str, DialogInterface dialogInterface, int i) {
        openAppStore(str);
    }

    /* JADX WARN: Code duplicated, block: B:19:0x003a  */
    private void openAppStore(String appName) {
        byte b;
        String str = "";
        try {
            int iHashCode = appName.hashCode();
            if (iHashCode != 895173) {
                if (iHashCode != 1086915) {
                    if (iHashCode == 25081660 && appName.equals("拼多多")) {
                        b = 2;
                    } else {
                        b = -1;
                    }
                } else if (appName.equals("菜鸟")) {
                    b = 1;
                } else {
                    b = -1;
                }
            } else if (appName.equals("淘宝")) {
                b = 0;
            } else {
                b = -1;
            }
            if (b == 0) {
                str = TAOBAO_PACKAGE;
            } else if (b == 1) {
                str = CAINIAO_PACKAGE;
            } else if (b == 2) {
                str = PDD_PACKAGE;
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
