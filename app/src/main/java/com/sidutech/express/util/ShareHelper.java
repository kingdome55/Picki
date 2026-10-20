package com.sidutech.express.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.net.Uri;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import com.sidutech.express.R;
import com.sidutech.express.enity.ExpressItem;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class ShareHelper {
    private static final String WECHAT_PACKAGE = "com.tencent.mm";
    private final Context context;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault());

    public interface ShareListener {
        void onError(String message);

        void onSuccess();
    }

    public ShareHelper(Context context) {
        this.context = context;
    }

    public void shareSelectedItems(List<ExpressItem> items, ShareListener listener) {
        if (items == null || items.isEmpty()) {
            if (listener != null) {
                listener.onError("请先勾选要分享的快递");
                return;
            }
            return;
        }
        Bitmap bitmapCreateShareImage = createShareImage(items);
        if (bitmapCreateShareImage == null) {
            if (listener != null) {
                listener.onError("生成图片失败");
                return;
            }
            return;
        }
        File fileSaveBitmapToFile = saveBitmapToFile(bitmapCreateShareImage);
        if (fileSaveBitmapToFile == null) {
            if (listener != null) {
                listener.onError("保存图片失败");
            }
        } else {
            if (!shareToWeChat(fileSaveBitmapToFile) || listener == null) {
                return;
            }
            listener.onSuccess();
        }
    }

    private Bitmap createShareImage(List<ExpressItem> items) {
        int iDpToPx = dpToPx(16);
        int iDpToPx2 = dpToPx(70);
        int iDpToPx3 = dpToPx(50);
        int iDpToPx4 = dpToPx(48);
        int iDpToPx5 = dpToPx(120);
        int iDpToPx6 = dpToPx(8);
        int iDpToPx7 = dpToPx(20);
        Map<String, List<ExpressItem>> mapGroupByAddress = groupByAddress(items);
        Paint paint = new Paint();
        paint.setTextSize(dpToPx(13));
        paint.setAntiAlias(true);
        Iterator<Map.Entry<String, List<ExpressItem>>> it = mapGroupByAddress.entrySet().iterator();
        float f = 0.0f;
        while (it.hasNext()) {
            Iterator<ExpressItem> it2 = it.next().getValue().iterator();
            while (it2.hasNext()) {
                float fMeasureText = paint.measureText("到达时间 " + this.dateFormat.format(it2.next().getDate()));
                if (fMeasureText > f) {
                    f = fMeasureText;
                }
            }
        }
        int size = iDpToPx3;
        int size2 = 0;
        for (Map.Entry<String, List<ExpressItem>> entry : mapGroupByAddress.entrySet()) {
            size = size + iDpToPx4 + (entry.getValue().size() * iDpToPx2) + iDpToPx6;
            size2 += entry.getValue().size();
        }
        int i = size + iDpToPx5 + iDpToPx7;
        int iDpToPx8 = dpToPx(360);
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(iDpToPx8, i, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        Paint paint2 = new Paint();
        paint2.setColor(-1);
        paint2.setStyle(Paint.Style.FILL);
        float f2 = iDpToPx8;
        canvas.drawRect(0.0f, 0.0f, f2, i, paint2);
        Paint paint3 = new Paint();
        paint3.setColor(ContextCompat.getColor(this.context, R.color.black));
        paint3.setTextSize(dpToPx(20));
        paint3.setTypeface(Typeface.DEFAULT_BOLD);
        paint3.setAntiAlias(true);
        String str = "📦 共" + size2 + "件包裹待领取";
        float f3 = iDpToPx;
        canvas.drawText(str, f3, dpToPx(32) + 0, paint3);
        Paint paint4 = new Paint();
        paint4.setColor(ContextCompat.getColor(this.context, R.color.divider_gray));
        paint4.setStrokeWidth(1.0f);
        int i2 = iDpToPx8 - iDpToPx;
        float f4 = i2;
        canvas.drawLine(f3, dpToPx(45) + 0, f4, dpToPx(45) + 0, paint4);
        int i3 = iDpToPx3 + 0;
        Paint paint5 = new Paint();
        paint5.setColor(ContextCompat.getColor(this.context, R.color.text_secondary));
        paint5.setTextSize(dpToPx(13));
        paint5.setAntiAlias(true);
        paint5.setLinearText(true);
        float fFloor = (float) Math.floor((i2 - dpToPx(12)) - f);
        Iterator<Map.Entry<String, List<ExpressItem>>> it3 = mapGroupByAddress.entrySet().iterator();
        while (it3.hasNext()) {
            Map.Entry<String, List<ExpressItem>> next = it3.next();
            String key = next.getKey();
            List<ExpressItem> value = next.getValue();
            Iterator<Map.Entry<String, List<ExpressItem>>> it4 = it3;
            Paint paint6 = new Paint();
            int i4 = iDpToPx5;
            paint6.setColor(-1);
            paint6.setStyle(Paint.Style.FILL);
            float f5 = i3;
            int i5 = iDpToPx6;
            int i6 = i3 + iDpToPx4;
            int i7 = iDpToPx4;
            float f6 = f4;
            canvas.drawRect(f3, f5, f6, i6 + (value.size() * iDpToPx2), paint6);
            Paint paint7 = new Paint();
            float f7 = fFloor;
            paint7.setColor(ContextCompat.getColor(this.context, R.color.divider_gray));
            paint7.setStyle(Paint.Style.STROKE);
            paint7.setStrokeWidth(1.0f);
            canvas.drawRect(f3, f5, f6, (value.size() * iDpToPx2) + i6, paint7);
            Paint paint8 = new Paint();
            paint8.setColor(ContextCompat.getColor(this.context, R.color.station_header_bg));
            paint8.setStyle(Paint.Style.FILL);
            float f8 = i6;
            canvas.drawRect(f3, f5, f6, f8, paint8);
            Paint paint9 = new Paint();
            paint9.setColor(ContextCompat.getColor(this.context, R.color.wechat_green));
            paint9.setStrokeWidth(dpToPx(4));
            canvas.drawLine(f3, f5, f3, f8, paint9);
            Paint paint10 = new Paint();
            paint10.setColor(ContextCompat.getColor(this.context, R.color.wechat_green));
            paint10.setTextSize(dpToPx(16));
            paint10.setTypeface(Typeface.DEFAULT_BOLD);
            paint10.setAntiAlias(true);
            canvas.drawText("📍 " + key, dpToPx(12) + iDpToPx, i3 + dpToPx(30), paint10);
            Paint paint11 = new Paint();
            paint11.setColor(ContextCompat.getColor(this.context, R.color.station_count_bg));
            paint11.setStyle(Paint.Style.FILL);
            String str2 = value.size() + "件";
            Paint paint12 = new Paint();
            paint12.setColor(ContextCompat.getColor(this.context, R.color.text_secondary));
            paint12.setTextSize(dpToPx(13));
            paint12.setAntiAlias(true);
            float fMeasureText2 = f4 - paint12.measureText(str2);
            float f9 = f4;
            int i8 = i2;
            int i9 = iDpToPx2;
            Paint paint13 = paint5;
            canvas.drawRoundRect(fMeasureText2 - dpToPx(20), i3 + dpToPx(12), i2 - dpToPx(8), dpToPx(36) + i3, dpToPx(14), dpToPx(14), paint11);
            canvas.drawText(str2, fMeasureText2 - dpToPx(14), i3 + dpToPx(30), paint12);
            int i10 = i6;
            int i11 = 0;
            while (i11 < value.size()) {
                ExpressItem expressItem = value.get(i11);
                Paint paint14 = new Paint();
                paint14.setColor(ContextCompat.getColor(this.context, R.color.black));
                paint14.setTextSize(dpToPx(20));
                paint14.setTypeface(Typeface.create(Typeface.DEFAULT, 1));
                paint14.setAntiAlias(true);
                String pickupCode = expressItem.getPickupCode();
                float fDpToPx = dpToPx(12) + iDpToPx;
                float fDpToPx2 = dpToPx(24) + i10;
                canvas.drawText(pickupCode, fDpToPx, fDpToPx2, paint14);
                String detailAddress = expressItem.getDetailAddress();
                if (detailAddress != null && !detailAddress.isEmpty()) {
                    Paint paint15 = new Paint();
                    paint15.setColor(ContextCompat.getColor(this.context, R.color.text_secondary));
                    paint15.setTextSize(dpToPx(14));
                    paint15.setAntiAlias(true);
                    Paint paint16 = new Paint();
                    paint16.setColor(ContextCompat.getColor(this.context, R.color.cabinet_bg));
                    paint16.setStyle(Paint.Style.FILL);
                    float fMeasureText3 = f3 + paint14.measureText(pickupCode) + dpToPx(24);
                    Rect rect = new Rect();
                    paint15.getTextBounds(detailAddress, 0, detailAddress.length(), rect);
                    int iDpToPx9 = dpToPx(8);
                    float f10 = iDpToPx9;
                    float fDpToPx3 = dpToPx(4);
                    canvas.drawRoundRect((rect.left + fMeasureText3) - f10, (rect.top + fDpToPx2) - fDpToPx3, rect.right + fMeasureText3 + f10, rect.bottom + fDpToPx2 + fDpToPx3, dpToPx(12), dpToPx(12), paint16);
                    canvas.drawText(detailAddress, fMeasureText3, fDpToPx2, paint15);
                }
                float fDpToPx4 = dpToPx(48) + i10;
                Paint paint17 = new Paint();
                paint17.setColor(ContextCompat.getColor(this.context, R.color.text_primary));
                paint17.setTextSize(dpToPx(15));
                paint17.setTypeface(Typeface.DEFAULT_BOLD);
                paint17.setAntiAlias(true);
                Paint.FontMetrics fontMetrics = paint17.getFontMetrics();
                canvas.drawText(expressItem.getCompany(), dpToPx(12) + iDpToPx, (((fontMetrics.descent - fontMetrics.ascent) / 2.0f) + fDpToPx4) - fontMetrics.descent, paint17);
                String str3 = "到达时间 " + this.dateFormat.format(expressItem.getDate());
                Paint.FontMetrics fontMetrics2 = paint13.getFontMetrics();
                float f11 = (fDpToPx4 + ((fontMetrics2.descent - fontMetrics2.ascent) / 2.0f)) - fontMetrics2.descent;
                float f12 = f7;
                Paint paint18 = paint13;
                canvas.drawText(str3, f12, f11, paint18);
                int i12 = i11;
                if (i12 < value.size() - 1) {
                    Paint paint19 = new Paint();
                    paint19.setColor(ContextCompat.getColor(this.context, R.color.divider_gray));
                    paint19.setStrokeWidth(1.0f);
                    int i13 = i10 + i9;
                    canvas.drawLine(dpToPx(12) + iDpToPx, i13 - dpToPx(4), i8 - dpToPx(12), i13 - dpToPx(4), paint19);
                }
                i10 += i9;
                i11 = i12 + 1;
                paint13 = paint18;
                f7 = f12;
            }
            i3 = i10 + i5;
            paint5 = paint13;
            fFloor = f7;
            it3 = it4;
            iDpToPx5 = i4;
            iDpToPx6 = i5;
            iDpToPx4 = i7;
            f4 = f9;
            i2 = i8;
            iDpToPx2 = i9;
        }
        float f13 = f4;
        Paint paint20 = new Paint();
        paint20.setColor(ContextCompat.getColor(this.context, R.color.qr_bg));
        paint20.setStyle(Paint.Style.FILL);
        float f14 = i3;
        float f15 = i3 + iDpToPx5;
        canvas.drawRoundRect(f3, f14, f13, f15, dpToPx(20), dpToPx(20), paint20);
        Paint paint21 = new Paint();
        paint21.setColor(ContextCompat.getColor(this.context, R.color.wechat_green));
        paint21.setStyle(Paint.Style.STROKE);
        paint21.setStrokeWidth(1.0f);
        canvas.drawRoundRect(f3, f14, f13, f15, dpToPx(20), dpToPx(20), paint21);
        int iDpToPx10 = i3 + dpToPx(20);
        Paint paint22 = new Paint();
        paint22.setColor(ContextCompat.getColor(this.context, R.color.wechat_green));
        paint22.setTextSize(dpToPx(18));
        paint22.setTypeface(Typeface.create("sans-serif-black", 1));
        paint22.setAntiAlias(true);
        canvas.drawText("取件婆婆APP", (f2 - paint22.measureText("取件婆婆APP")) / 2.0f, iDpToPx10, paint22);
        int iDpToPx11 = iDpToPx10 + dpToPx(30);
        Paint paint23 = new Paint();
        paint23.setColor(ContextCompat.getColor(this.context, R.color.text_primary));
        paint23.setTextSize(dpToPx(15));
        paint23.setTypeface(Typeface.create("sans-serif", 1));
        paint23.setAntiAlias(true);
        canvas.drawText("小米  华为  oppo  vivo  荣耀  三星  应用宝", (f2 - paint23.measureText("小米  华为  oppo  vivo  荣耀  三星  应用宝")) / 2.0f, iDpToPx11, paint23);
        int iDpToPx12 = iDpToPx11 + dpToPx(25);
        Paint paint24 = new Paint();
        paint24.setColor(ContextCompat.getColor(this.context, R.color.text_secondary));
        paint24.setTextSize(dpToPx(14));
        paint24.setTypeface(Typeface.create("sans-serif", 0));
        paint24.setAntiAlias(true);
        canvas.drawText("应用市场下载·本地处理·安全有保障", (f2 - paint24.measureText("应用市场下载·本地处理·安全有保障")) / 2.0f, iDpToPx12, paint24);
        int iDpToPx13 = iDpToPx12 + dpToPx(25);
        Paint paint25 = new Paint();
        paint25.setColor(ContextCompat.getColor(this.context, R.color.text_light));
        paint25.setTextSize(dpToPx(11));
        paint25.setAntiAlias(true);
        String str4 = "生成时间: " + this.dateFormat.format(new Date());
        canvas.drawText(str4, (f2 - paint25.measureText(str4)) / 2.0f, iDpToPx13, paint25);
        return bitmapCreateBitmap;
    }

    private Map<String, List<ExpressItem>> groupByAddress(List<ExpressItem> items) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (ExpressItem expressItem : items) {
            String address = expressItem.getAddress();
            if (!linkedHashMap.containsKey(address)) {
                linkedHashMap.put(address, new ArrayList());
            }
            ((List) linkedHashMap.get(address)).add(expressItem);
        }
        return linkedHashMap;
    }

    private File saveBitmapToFile(Bitmap bitmap) {
        File file = new File(this.context.getExternalCacheDir(), "share_images");
        if (!file.exists()) {
            file.mkdirs();
        }
        File file2 = new File(file, "share_express_" + System.currentTimeMillis() + ".png");
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            try {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream);
                fileOutputStream.flush();
                fileOutputStream.close();
                return file2;
            } catch (Throwable th) {
                try {
                    fileOutputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private boolean shareToWeChat(File imageFile) {
        if (!isWeChatInstalled()) {
            Toast.makeText(this.context, "请先安装微信", 0).show();
            return false;
        }
        try {
            Uri uriForFile = FileProvider.getUriForFile(this.context, this.context.getPackageName() + ".fileprovider", imageFile);
            Intent intent = new Intent();
            intent.setAction("android.intent.action.SEND");
            intent.setPackage("com.tencent.mm");
            intent.setType("image/*");
            intent.putExtra("android.intent.extra.STREAM", uriForFile);
            intent.addFlags(1);
            this.context.startActivity(Intent.createChooser(intent, "分享到"));
            return true;
        } catch (ActivityNotFoundException unused) {
            Toast.makeText(this.context, "未找到可用的分享应用", 0).show();
            return false;
        }
    }

    private boolean isWeChatInstalled() {
        try {
            this.context.getPackageManager().getPackageInfo("com.tencent.mm", 0);
            return true;
        } catch (PackageManager.NameNotFoundException unused) {
            return false;
        }
    }

    private int dpToPx(int dp) {
        return (int) ((dp * this.context.getResources().getDisplayMetrics().density) + 0.5f);
    }
}
