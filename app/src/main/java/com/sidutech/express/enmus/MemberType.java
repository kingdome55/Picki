package com.sidutech.express.enmus;

import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public enum MemberType {
    TRAVEL("游客", "travel"),
    FREE_MONTH("月免费", "free_month"),
    FREE_FOREVER("永久免费", "free_forever"),
    ULTRA_MONTH("月尊享会员", "ultra_month"),
    ULTRA_YEAR("年尊享会员", "ultra_year"),
    ULTRA_FOREVER("永久尊享会员", "ultra_forever"),
    PRO_M_YEAR("年付费畅享会员", "pro_m_year"),
    PRO_TRAVEL("试用畅享会员", "pro_travel"),
    PRO_MONTH("月畅享会员", "pro_month"),
    PRO_YEAR("年畅享会员", "pro_year");

    private static final Map<String, MemberType> CODE_MAP = new HashMap();
    private final String code;
    private final String type;

    static {
        for (MemberType memberType : values()) {
            CODE_MAP.put(memberType.getCode(), memberType);
        }
    }

    MemberType(String type, String code) {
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
