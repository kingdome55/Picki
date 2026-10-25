package com.sidutech.express.util;

import com.sidutech.express.BuildConfig;

/* JADX INFO: loaded from: classes2.dex */
public class URL {
    /**
     * 后端根域名来自 BuildConfig.API_HOST（见 app/build.gradle 的 buildConfigField）。
     * 迁移自有后端时只改 build.gradle 一行，本文件无需改动。
     */
    public static String web = BuildConfig.API_HOST;
    public static String FEEDBACK = web + "/vip/api/feedback";
    public static String WECHAT_LOGIN = web + "/vip/api/wechat/login";
    public static String GET_PRICE_LIST = web + "/vip/api/price/rename";
    public static String CREATE_ORDER = web + "/vip/api/pay/createOrder";
    public static String CLOSE_USER = web + "/vip/user/closeAccount";
    public static String STS = web + "/vip/sts/getTempKeys";
    public static String GET_ACCOUNT = web + "/vip/user/getAccount";
    public static String GET_INVITE_CODE = web + "/vip/user/getInviteCode";
    public static String VALIDATE_INVITE_CODE = web + "/vip/user/validateInviteCode";
    public static String GET_INVITE_COUNT = web + "/vip/user/getInviteCount";
    public static String RULE_OPERATION = web + "/vip/rule/operation";
    public static String BIZ_COUNT = web + "/vip/rule/bizcount";
    public static String SAVE_MARK_TIME = web + "/marktime/saveInfo";
    public static String GET_MARK_TIME = web + "/marktime/getMarkInfo";
    public static String DO_MARK = web + "/marktime/domark";
    public static String SIGN_COUNT = web + "/vip/rule/signcount";
    public static String CHECK_VERSION = web + "/vip/api/app/version";
}
