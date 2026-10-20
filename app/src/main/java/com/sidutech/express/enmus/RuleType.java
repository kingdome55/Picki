package com.sidutech.express.enmus;

import com.sidutech.express.database.ExpressDbHelper;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public enum RuleType {
    ADDRESS("地址", ExpressDbHelper.COLUMN_ADDRESS),
    COMPANY("公司", ExpressDbHelper.COLUMN_COMPANY);

    private static final Map<String, RuleType> CODE_MAP = new HashMap();
    private final String code;
    private final String type;

    static {
        for (RuleType ruleType : values()) {
            CODE_MAP.put(ruleType.getCode(), ruleType);
        }
    }

    RuleType(String type, String code) {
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
