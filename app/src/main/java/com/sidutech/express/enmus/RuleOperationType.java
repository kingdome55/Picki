package com.sidutech.express.enmus;

import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public enum RuleOperationType {
    ADD("添加", "add"),
    DELETE("删除", "delete"),
    QUERY("查询", "query");

    private static final Map<String, RuleOperationType> CODE_MAP = new HashMap();
    private final String code;
    private final String type;

    static {
        for (RuleOperationType ruleOperationType : values()) {
            CODE_MAP.put(ruleOperationType.getCode(), ruleOperationType);
        }
    }

    RuleOperationType(String type, String code) {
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
