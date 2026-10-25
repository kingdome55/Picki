# =============================================================================
#  取取 ProGuard / R8 规则（安全基线 P0）
#
#  设计原则：
#   1. 默认全部混淆，只对「按名字被外部引用」的东西开口子
#   2. 不使用 -repackageclasses —— 微信 SDK 靠固定路径
#      「com.sidutech.express.wxapi.WXEntryActivity」回调，改包名会静默打死
#      微信登录与支付（回调收不到且无任何报错，属于最难排查的线上事故）
#   3. 保留行号，保证混淆后线上崩溃仍可定位
# =============================================================================

# ---------- 基础 ----------
-allowaccessmodification
-optimizationpasses 5
-dontpreverify
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# 泛型 / 注解 / 内部类：Gson 与各类回调依赖
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes InnerClasses
-keepattributes EnclosingMethod
-keepattributes Exceptions

# ---------- 日志剥离 ----------
# release 包不保留任何 Log 调用，避免业务痕迹与调试信息外泄
-assumenosideeffects class android.util.Log {
    public static *** v(...);
    public static *** d(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
}

# ---------- 微信（最高优先级，缺一条就登不上） ----------
# 回调 Activity 必须保留原始包名 + 类名
-keep class com.sidutech.express.wxapi.** { *; }
-keep class com.tencent.mm.opensdk.** { *; }
-keep class com.tencent.wxop.** { *; }
-keep class com.tencent.mm.sdk.** { *; }
-dontwarn com.tencent.**

# ---------- JSON 实体（Gson 靠字段名反序列化，共 22 处 fromJson） ----------
-keep class com.sidutech.express.enity.** { *; }
-keep class com.sidutech.express.serverenity.** { *; }
-keep class com.sidutech.express.resenity.** { *; }
-keep class com.sidutech.express.enmus.** { *; }
-keep class cn.pickup.launcher.** { *; }
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ---------- 清单中声明的组件（R8 无法从 XML 推断引用） ----------
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep public class * extends android.appwidget.AppWidgetProvider
-keep public class * extends android.app.backup.BackupAgentHelper
-keep public class * extends android.preference.Preference

# 自定义 View 若被 XML 直接引用（本项目以代码构造为主，保留以防万一）
-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

# ---------- 布局里 android:onClick 绑定的方法 ----------
# 本项目 activity_correction_rules.xml 用到 onClick="onAddAddressRule"，
# 不保留则方法被改名 → 点击直接崩溃
-keepclassmembers class * extends android.app.Activity {
    public void *(android.view.View);
}

# ---------- 桌面小组件（RemoteViews 按资源 id 取控件） ----------
-keep class com.sidutech.express.ExpressWidgetProvider { *; }
-keep class com.sidutech.express.WidgetAddedReceiver { *; }

# ---------- WorkManager Worker（必须保留类名） ----------
# WorkManager 会把 Worker 的全限定类名序列化进自己的数据库，
# 执行时用 Class.forName() 反射实例化。类名被混淆 → 重启后任务静默失效，
# 且不会有任何异常日志，属于必须显式 keep 的硬约束。
-keep class com.sidutech.express.heart.AlarmCheckWorker { *; }
-keep class com.sidutech.express.heart.SaveExpressWorker { *; }

# ---------- 注意：不要 keep 整个 heart 包 ----------
# heart 包里的 ExpressUtil 是本项目最核心的资产（取件码/地址/公司解析），
# 一旦被 -keep class ...heart.** { *; } 整体保留，方法名会原样留在 APK 里，
# 等同于把护城河直接送给逆向者。它的调用方 SmsReceiver 与 Worker 已单独 keep，
# ExpressUtil 本身必须参与混淆。

# ---------- 网络与序列化库 ----------
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-keep class com.google.gson.** { *; }

# Glide 官方 ProGuard 段（缺了会导致头像 / 图片静默不显示，不报错）
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule { <init>(...); }
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
    **[] $VALUES;
    public *;
}

-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# ---------- 原生方法（P1 下沉 native 后启用） ----------
# -keepclasseswithmembernames class * {
#     native <methods>;
# }
