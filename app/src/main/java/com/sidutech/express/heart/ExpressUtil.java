package com.sidutech.express.heart;

import android.content.Context;
import com.sidutech.express.util.SharedPreferencesUtil;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes2.dex */
public class ExpressUtil {
    private static Set<String> validSet;

    static {
        HashSet hashSet = new HashSet();
        validSet = hashSet;
        hashSet.add("快递");
        validSet.add("包裹");
        validSet.add("取件");
    }

    public static String extractCompany(Context context, String message, String sender) {
        CharSequence charSequence;
        try {
            if (isVerificationMessage(message)) {
                return null;
            }
            for (String str : SharedPreferencesUtil.getCompanyRules(context)) {
                CharSequence charSequence2 = charSequence;
                charSequence = (!message.contains(str) && (sender == null || !sender.contains(str))) ? charSequence2 : "YZ";
                return str;
            }
            CharSequence charSequence3 = charSequence;
            if (!isValidExpress(message)) {
                return null;
            }
            if (!message.contains("顺丰") && !sender.contains("SF") && !message.contains("SF")) {
                if (!message.contains("中通") && !sender.contains("ZT") && !message.contains("ZT")) {
                    if (!message.contains("圆通") && !sender.contains("YT") && !message.contains("YT")) {
                        if (!message.contains("申通") && !sender.contains("ST") && !message.contains("ST")) {
                            if (!message.contains("京东") && !sender.contains("JD") && !message.contains("JD")) {
                                if (!message.contains("极兔") && !sender.contains("JT") && !message.contains("JT")) {
                                    if (!message.contains("邮政") && !sender.contains(charSequence3) && !message.contains(charSequence3)) {
                                        String str2 = "丰巢";
                                        if (!message.contains(str2) && !sender.contains("FC") && !message.contains("FC")) {
                                            str2 = "韵达";
                                            if (!message.contains(str2) && !sender.contains("YD") && !message.contains("YD")) {
                                                if (message.contains("兔喜")) {
                                                    return "兔喜";
                                                }
                                                str2 = "快递柜";
                                                if (!message.contains(str2) && !message.contains("自提柜")) {
                                                    str2 = "代收点";
                                                    if (!message.contains(str2) && !message.contains("服务站")) {
                                                        if (message.contains("菜鸟") || sender.contains("CN") || message.contains("菜鸟驿站")) {
                                                            return "菜鸟";
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        return str2;
                                    }
                                    return "邮政";
                                }
                                return "极兔";
                            }
                            return "京东";
                        }
                        return "申通";
                    }
                    return "圆通";
                }
                return "中通";
            }
            return "顺丰";
        } catch (Exception unused) {
        }
        return null;
    }

    private static boolean isValidExpress(String msg) {
        Iterator<String> it = validSet.iterator();
        while (it.hasNext()) {
            if (msg.contains(it.next())) {
                return true;
            }
        }
        return false;
    }

    public static String extractCode(String message) {
        ArrayList arrayList = new ArrayList();
        try {
            String strReplace = message.replaceAll("\\s+", "").replaceAll("：", ":").replaceAll("，", ",").replaceAll("；", ";").replaceAll("、", ",").replace('*', '-');
            Matcher matcher = Pattern.compile("(?:取件码|取货码|提货码|码|凭证|取件)[:：]?\\s*(?:为|是)?\\s*[:]?\\s*([A-Z0-9\\-]+(?:\\s*[，,;；]\\s*[A-Z0-9\\-]+)*)", 2).matcher(strReplace);
            while (true) {
                if (!matcher.find()) {
                    break;
                }
                if (matcher.group(1) != null) {
                    for (String str : matcher.group(1).split("[\\s，,;；]+")) {
                        String strTrim = str.trim();
                        if (isValidCode(strTrim) && !arrayList.contains(strTrim)) {
                            arrayList.add(strTrim);
                        }
                    }
                }
            }
            if (!arrayList.isEmpty()) {
                return String.join(",", arrayList);
            }
            Matcher matcher2 = Pattern.compile("凭([A-Z0-9\\-]{4,10}(?:\\s*[，,;；]\\s*[A-Z0-9\\-]{4,10})*)", 2).matcher(strReplace);
            while (matcher2.find()) {
                if (matcher2.group(1) != null) {
                    for (String str2 : matcher2.group(1).split("[\\s，,;；]+")) {
                        String strTrim2 = str2.trim();
                        if (isValidCode(strTrim2) && !arrayList.contains(strTrim2)) {
                            arrayList.add(strTrim2);
                        }
                    }
                }
            }
            if (!arrayList.isEmpty()) {
                return String.join(",", arrayList);
            }
            Matcher matcher3 = Pattern.compile("\\b([A-Z0-9]{1,6}-[A-Z0-9]{1,6}(?:\\s*[，,;；]\\s*[A-Z0-9]{1,6}-[A-Z0-9]{1,6})*)\\b", 2).matcher(strReplace);
            while (matcher3.find()) {
                for (String str3 : matcher3.group(1).split("[\\s，,;；]+")) {
                    String strTrim3 = str3.trim();
                    if (isValidCode(strTrim3) && !arrayList.contains(strTrim3)) {
                        arrayList.add(strTrim3);
                    }
                }
            }
            if (!arrayList.isEmpty()) {
                return String.join(",", arrayList);
            }
            Matcher matcher4 = Pattern.compile("\\b([A-Z0-9]{4,6}-[A-Z0-9]{2,4})\\b", 2).matcher(strReplace);
            while (matcher4.find()) {
                String strGroup = matcher4.group(1);
                if (isValidCode(strGroup) && !arrayList.contains(strGroup)) {
                    arrayList.add(strGroup);
                }
            }
            if (!arrayList.isEmpty()) {
                return String.join(",", arrayList);
            }
            Matcher matcher5 = Pattern.compile("(?<![A-Z0-9])([A-Z0-9]{1,6}(?:-[A-Z0-9]{1,6}){1,2})(?![A-Z0-9])", 2).matcher(strReplace);
            ArrayList arrayList2 = new ArrayList();
            while (matcher5.find()) {
                String strGroup2 = matcher5.group(1);
                if (isValidCode(strGroup2) && !arrayList2.contains(strGroup2)) {
                    arrayList2.add(strGroup2);
                }
            }
            if (!arrayList2.isEmpty()) {
                return String.join(",", arrayList2);
            }
            Matcher matcher6 = Pattern.compile("\\b([A-Za-z0-9]{1,6}(?:-[A-Za-z0-9]{1,6}){1,2})\\b").matcher(strReplace);
            while (matcher6.find()) {
                String strGroup3 = matcher6.group(1);
                if (isValidCode(strGroup3) && !arrayList.contains(strGroup3)) {
                    arrayList.add(strGroup3);
                }
            }
            if (arrayList.isEmpty()) {
                return null;
            }
            return String.join(",", arrayList);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static boolean isValidCode(String code) {
        if (code == null || code.length() < 3 || code.length() > 12) {
            return false;
        }
        return code.matches("[A-Za-z0-9-]+");
    }

    public static String extractAddress(Context context, String message) {
        try {
            for (String str : SharedPreferencesUtil.getAddressRules(context)) {
                if (message.contains(str)) {
                    return str;
                }
            }
            Matcher matcher = Pattern.compile("已到达([\\u4e00-\\u9fa5]{2,30}店)").matcher(message);
            if (matcher.find()) {
                return matcher.group(1);
            }
            Matcher matcher2 = Pattern.compile("已到([\\u4e00-\\u9fa5]{2,30}店)").matcher(message);
            if (matcher2.find()) {
                return matcher2.group(1);
            }
            Matcher matcher3 = Pattern.compile("在([\\u4e00-\\u9fa5]{2,30}店)").matcher(message);
            if (matcher3.find()) {
                return matcher3.group(1);
            }
            Matcher matcher4 = Pattern.compile("(?:到|在|请至|送至)?([\\u4e00-\\u9fa5]{1,10}(?:快递柜|服务站|代收点|自提点|驿站))").matcher(message);
            if (matcher4.find()) {
                return matcher4.group(1);
            }
            Matcher matcher5 = Pattern.compile("(?<=到|在|请至|送至)[\\u4e00-\\u9fa5]{1,6}").matcher(message);
            if (matcher5.find()) {
                return matcher5.group(0);
            }
            Matcher matcher6 = Pattern.compile("(\\d+号楼|\\d+栋|\\d+区\\d+号)").matcher(message);
            if (matcher6.find()) {
                return matcher6.group(1);
            }
            return extractByKeywords(message);
        } catch (Exception unused) {
            return "未知地址";
        }
    }

    private static String extractByKeywords(String message) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        linkedHashMap.put("菜鸟驿站", 10);
        linkedHashMap.put("妈妈驿站", 9);
        linkedHashMap.put("丰巢", 8);
        linkedHashMap.put("快递柜", 7);
        linkedHashMap.put("服务站", 6);
        linkedHashMap.put("代收点", 5);
        linkedHashMap.put("自提柜", 4);
        linkedHashMap.put("号楼", 3);
        linkedHashMap.put("栋", 2);
        linkedHashMap.put("区", 1);
        String str = null;
        int i = 0;
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            String str2 = (String) entry.getKey();
            int iIntValue = ((Integer) entry.getValue()).intValue();
            if (message.contains(str2) && iIntValue > i) {
                i = iIntValue;
                str = str2;
            }
        }
        if (str == null) {
            return "快递点";
        }
        int iIndexOf = message.indexOf(str);
        return message.substring(Math.max(0, iIndexOf - 10), Math.min(message.length(), iIndexOf + str.length() + 10)).replaceAll("请到|请至|您的快递在|请凭.*取件", "").trim();
    }

    private static boolean isVerificationMessage(String message) {
        String[] strArr = {"验证码", "校验码", "动态码", "确认码", "登录验证", "安全验证", "切勿泄露", "非本人操作", "拒收", "京东金融", "寄件", "上门取件"};
        for (int i = 0; i < 12; i++) {
            if (message.contains(strArr[i])) {
                return true;
            }
        }
        return Pattern.compile("验证码[:：]\\s*\\d{6}").matcher(message).find();
    }

    public static String extractDetailAddress(String message) {
        try {
            Matcher matcher = Pattern.compile("云柜(\\d+号(?:\\d+号格口)?)").matcher(message);
            if (matcher.find()) {
                return "云柜" + matcher.group(1);
            }
            Matcher matcher2 = Pattern.compile("(\\d+号(?:[\\u4e00-\\u9fa5]{2,10}?)?(?:快递柜|丰巢柜|兔喜快递柜|柜))").matcher(message);
            if (matcher2.find()) {
                return matcher2.group(1);
            }
            Matcher matcher3 = Pattern.compile("(\\d+号柜)").matcher(message);
            if (matcher3.find()) {
                return matcher3.group(1);
            }
            Matcher matcher4 = Pattern.compile("(\\d+号丰巢柜)").matcher(message);
            if (matcher4.find()) {
                return matcher4.group(1);
            }
            Matcher matcher5 = Pattern.compile("(\\d+号格口)").matcher(message);
            if (matcher5.find()) {
                return matcher5.group(1);
            }
            Matcher matcher6 = Pattern.compile("（(\\d+)）号([\\u4e00-\\u9fa5]{2,10}?(?:快递柜|丰巢柜|兔喜快递柜))").matcher(message);
            if (matcher6.find()) {
                return matcher6.group(1) + "号" + matcher6.group(2);
            }
            Matcher matcher7 = Pattern.compile("(\\d+格口)").matcher(message);
            if (matcher7.find()) {
                return matcher7.group(1);
            }
            Matcher matcher8 = Pattern.compile("(\\d+号[^\\s,，]*?智能柜)").matcher(message);
            if (matcher8.find()) {
                return matcher8.group(1);
            }
            return null;
        } catch (Exception unused) {
            return null;
        }
    }

    public static void main(String[] args) {
        System.out.println(extractCode("【菜鸟驿站】您有3个包裹在合肥保利柏林之春小兵店，取件码为15-4-3407,16-4-3415,25-5-3509"));
        System.out.println(extractCode("申通快递】请凭124-6-5967到山东运联物流分拣分发驿站取件，地址：操场西门新青年旅馆门前"));
        System.out.println(extractCode("极兔速递】您的包裹已到海通园地下快递驿站，请19:00前凭28-644取件"));
        System.out.println(extractCode("【妈妈驿站】取货码24-K2-9，您有韵达快递包裹，已到元立大道268号华威纸业"));
        System.out.println(extractCode("【菜鸟驿站】取件码16-2-4216的邮政29341包裹到保利柏林之春东大门鸡鸣山路商铺s3-105，请21:00前取"));
        System.out.println(extractCode("极兔速递】您的包裹已到海通园地下快递驿站，请19:00前凭28-644,28-645取件"));
        System.out.println(extractCode("【丰巢】凭取件码92314338至马房光明超市2号丰巢柜取件。快递员及畅存规则"));
        System.out.println("短信1详细地址: " + extractDetailAddress("【熊猫快收】您的韵达包裹已到锦绣华城北门云柜2号113号格口，取件码26241629"));
        System.out.println("短信2详细地址: " + extractDetailAddress("【兔喜生活】您有包裹已到达灵山县陆屋镇金海二街中通1号柜兔喜快递柜，取件码为692139，如有疑问请联系952709"));
        System.out.println("短信3详细地址: " + extractDetailAddress("【丰巢】凭取件码92314338至马房光明超市2号丰巢柜取件"));
        System.out.println("短信4详细地址: " + extractDetailAddress("【快递柜】您的包裹在12号柜，取件码123456"));
        System.out.println("短信5详细地址: " + extractDetailAddress("您的包裹已到云柜3号"));
    }
}
