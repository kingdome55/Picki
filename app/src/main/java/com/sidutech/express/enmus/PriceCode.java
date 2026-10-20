package com.sidutech.express.enmus;

import androidx.exifinterface.media.ExifInterface;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public enum PriceCode {
    RENAME("重命名", "mini"),
    CODE_ACCESS("通行无忧", ExifInterface.GPS_MEASUREMENT_2D),
    express("取件婆婆", ExifInterface.GPS_MEASUREMENT_3D);

    private static final Map<String, PriceCode> CODE_MAP = new HashMap();
    private final String code;
    private final String type;

    static {
        for (PriceCode priceCode : values()) {
            CODE_MAP.put(priceCode.getCode(), priceCode);
        }
    }

    PriceCode(String type, String code) {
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
