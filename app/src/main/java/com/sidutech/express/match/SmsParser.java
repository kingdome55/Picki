package com.sidutech.express.match;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes2.dex */
public class SmsParser {
    private static final Map<String, Pattern> RULES;

    static {
        HashMap map = new HashMap();
        RULES = map;
        map.put("cainiao", Pattern.compile("取件码：(\\S+)，地址：(\\S+)"));
        map.put("fengchao", Pattern.compile("丰巢柜(\\S+)，取件码：(\\d+)"));
    }
}
