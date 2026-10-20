package com.sidutech.express.enmus;

import androidx.exifinterface.media.ExifInterface;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public enum AppCodeType {
    CAR("车辆管理", "mini"),
    RENAME("重命名", ExifInterface.GPS_MEASUREMENT_2D);

    private static final Map<String, AppCodeType> CODE_MAP = new HashMap();
    private final String code;
    private final String type;

    static {
        for (AppCodeType appCodeType : values()) {
            CODE_MAP.put(appCodeType.getCode(), appCodeType);
        }
    }

    AppCodeType(String type, String code) {
        this.type = type;
        this.code = code;
    }

    public String getType() {
        return this.type;
    }

    public String getCode() {
        return this.code;
    }

    public static boolean containsCode(String code) {
        return CODE_MAP.containsKey(code);
    }
}
