package com.sidutech.express.enmus;

import androidx.exifinterface.media.ExifInterface;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public enum MsgCodeType {
    RIG("注册", "mini"),
    LOGIN("登录", ExifInterface.GPS_MEASUREMENT_2D);

    private static final Map<String, MsgCodeType> CODE_MAP = new HashMap();
    private final String code;
    private final String type;

    static {
        for (MsgCodeType msgCodeType : values()) {
            CODE_MAP.put(msgCodeType.getCode(), msgCodeType);
        }
    }

    MsgCodeType(String type, String code) {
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
