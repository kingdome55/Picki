package com.sidutech.express.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.sidutech.express.enmus.RuleOperationType;
import com.sidutech.express.enmus.RuleType;
import com.sidutech.express.serverenity.RuleReq;
import com.sidutech.express.serverenity.RuleRes;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* JADX INFO: loaded from: classes2.dex */
public class SharedPreferencesUtil {
    private static final String ADDRESS_RULE_LIST = "address_rule_list";
    private static final String ADDRESS_RULE_SET_KEY = "address_rule_key";
    private static final String COMPANY_RULE_LIST = "company_rule_list";
    private static final String COMPANY_RULE_SET_KEY = "company_rule_key";
    private static final String KEY_LAST_VIEW = "last_view";
    public static final String KEY_SHOW_SORT_BUTTON = "show_sort_button";
    private static final String PREFS_NAME = "AppPrefs";

    public static void saveLastView(Context context, String viewName) {
        context.getSharedPreferences(PREFS_NAME, 0).edit().putString(KEY_LAST_VIEW, viewName).apply();
    }

    public static String getLastView(Context context) {
        return context.getSharedPreferences(PREFS_NAME, 0).getString(KEY_LAST_VIEW, "grouped");
    }

    public static void saveAddressRule(Context context, String ruleName) {
        if (ruleName == null || ruleName.isEmpty()) {
            return;
        }
        SharedPreferences sharedPreferences = context.getSharedPreferences(ADDRESS_RULE_LIST, 0);
        HashSet hashSet = new HashSet(sharedPreferences.getStringSet(ADDRESS_RULE_SET_KEY, new HashSet()));
        hashSet.add(ruleName);
        sharedPreferences.edit().putStringSet(ADDRESS_RULE_SET_KEY, hashSet).apply();
        asyncSaveAddressRuleToRemote(context, ruleName);
    }

    public static Set<String> getAddressRules(Context context) {
        return context.getSharedPreferences(ADDRESS_RULE_LIST, 0).getStringSet(ADDRESS_RULE_SET_KEY, new HashSet());
    }

    public static boolean containsAddressRule(Context context, String ruleName) {
        return getAddressRules(context).contains(ruleName);
    }

    public static void removeAddressRule(Context context, String ruleName) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(ADDRESS_RULE_LIST, 0);
        Set<String> stringSet = sharedPreferences.getStringSet(ADDRESS_RULE_SET_KEY, new HashSet());
        if (stringSet.contains(ruleName)) {
            HashSet hashSet = new HashSet(stringSet);
            hashSet.remove(ruleName);
            sharedPreferences.edit().putStringSet(ADDRESS_RULE_SET_KEY, hashSet).apply();
        }
        asyncRemoveAddressRuleFromRemote(context, ruleName);
    }

    public static void saveCompanyRule(Context context, String ruleName) {
        if (ruleName == null || ruleName.isEmpty()) {
            return;
        }
        SharedPreferences sharedPreferences = context.getSharedPreferences(COMPANY_RULE_LIST, 0);
        HashSet hashSet = new HashSet(sharedPreferences.getStringSet(COMPANY_RULE_SET_KEY, new HashSet()));
        hashSet.add(ruleName);
        sharedPreferences.edit().putStringSet(COMPANY_RULE_SET_KEY, hashSet).apply();
        asyncSaveCompanyRuleToRemote(context, ruleName);
    }

    public static Set<String> getCompanyRules(Context context) {
        return context.getSharedPreferences(COMPANY_RULE_LIST, 0).getStringSet(COMPANY_RULE_SET_KEY, new HashSet());
    }

    public static boolean containsCompanyRule(Context context, String ruleName) {
        return getCompanyRules(context).contains(ruleName);
    }

    public static void removeCompanyRule(Context context, String ruleName) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(COMPANY_RULE_LIST, 0);
        Set<String> stringSet = sharedPreferences.getStringSet(COMPANY_RULE_SET_KEY, new HashSet());
        if (stringSet.contains(ruleName)) {
            HashSet hashSet = new HashSet(stringSet);
            hashSet.remove(ruleName);
            sharedPreferences.edit().putStringSet(COMPANY_RULE_SET_KEY, hashSet).apply();
        }
        asyncRemoveCompanyRuleFromRemote(context, ruleName);
    }

    private static void asyncSaveAddressRuleToRemote(Context context, final String ruleName) {
        String openId = UserIdUtil.getOpenId(context);
        if (StringUtils.isEmpty(openId)) {
            return;
        }
        RuleReq ruleReq = new RuleReq();
        ruleReq.setUserId(openId);
        ruleReq.setRuleType(RuleType.ADDRESS.getCode());
        ruleReq.setOperationCode(RuleOperationType.ADD.getCode());
        ruleReq.setRuleContent(ruleName);
        HttpUtils.asyncPost(URL.RULE_OPERATION, JsonUtil.toJson(ruleReq), new Callback() { // from class: com.sidutech.express.util.SharedPreferencesUtil.1
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                Log.e("SharedPreferencesUtil", "Failed to save address rule to remote: " + ruleName, e);
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    Log.i("SharedPreferencesUtil", "Address rule saved to remote: " + ruleName);
                } else {
                    Log.e("SharedPreferencesUtil", "Failed to save address rule to remote: " + response.code());
                }
            }
        });
    }

    private static void asyncRemoveAddressRuleFromRemote(Context context, final String ruleName) {
        String openId = UserIdUtil.getOpenId(context);
        RuleReq ruleReq = new RuleReq();
        ruleReq.setUserId(openId);
        ruleReq.setRuleType(RuleType.ADDRESS.getCode());
        ruleReq.setOperationCode(RuleOperationType.DELETE.getCode());
        ruleReq.setRuleContent(ruleName);
        HttpUtils.asyncPost(URL.RULE_OPERATION, JsonUtil.toJson(ruleReq), new Callback() { // from class: com.sidutech.express.util.SharedPreferencesUtil.2
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                Log.e("SharedPreferencesUtil", "Failed to remove address rule from remote: " + ruleName, e);
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    Log.i("SharedPreferencesUtil", "Address rule removed from remote: " + ruleName);
                } else {
                    Log.e("SharedPreferencesUtil", "Failed to remove address rule from remote: " + response.code());
                }
            }
        });
    }

    private static void asyncSaveCompanyRuleToRemote(Context context, final String ruleName) {
        String openId = UserIdUtil.getOpenId(context);
        if (StringUtils.isEmpty(openId)) {
            return;
        }
        RuleReq ruleReq = new RuleReq();
        ruleReq.setUserId(openId);
        ruleReq.setRuleType(RuleType.COMPANY.getCode());
        ruleReq.setOperationCode(RuleOperationType.ADD.getCode());
        ruleReq.setRuleContent(ruleName);
        HttpUtils.asyncPost(URL.RULE_OPERATION, JsonUtil.toJson(ruleReq), new Callback() { // from class: com.sidutech.express.util.SharedPreferencesUtil.3
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                Log.e("SharedPreferencesUtil", "Failed to save company rule to remote: " + ruleName, e);
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    Log.i("SharedPreferencesUtil", "Company rule saved to remote: " + ruleName);
                } else {
                    Log.e("SharedPreferencesUtil", "Failed to save company rule to remote: " + response.code());
                }
            }
        });
    }

    private static void asyncRemoveCompanyRuleFromRemote(Context context, final String ruleName) {
        String openId = UserIdUtil.getOpenId(context);
        RuleReq ruleReq = new RuleReq();
        ruleReq.setUserId(openId);
        ruleReq.setRuleType(RuleType.COMPANY.getCode());
        ruleReq.setOperationCode(RuleOperationType.DELETE.getCode());
        ruleReq.setRuleContent(ruleName);
        HttpUtils.asyncPost(URL.RULE_OPERATION, JsonUtil.toJson(ruleReq), new Callback() { // from class: com.sidutech.express.util.SharedPreferencesUtil.4
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                Log.e("SharedPreferencesUtil", "Failed to remove company rule from remote: " + ruleName, e);
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    Log.i("SharedPreferencesUtil", "Company rule removed from remote: " + ruleName);
                } else {
                    Log.e("SharedPreferencesUtil", "Failed to remove company rule from remote: " + response.code());
                }
            }
        });
    }

    public static void syncAddressRulesFromRemote(final Context context) {
        String openId = UserIdUtil.getOpenId(context);
        if (openId == null || openId.isEmpty()) {
            Log.e("SharedPreferencesUtil", "User ID is null, cannot sync rules");
            return;
        }
        RuleReq ruleReq = new RuleReq();
        ruleReq.setUserId(openId);
        ruleReq.setRuleType(RuleType.ADDRESS.getCode());
        ruleReq.setOperationCode(RuleOperationType.QUERY.getCode());
        HttpUtils.asyncPost(URL.RULE_OPERATION, JsonUtil.toJson(ruleReq), new Callback() { // from class: com.sidutech.express.util.SharedPreferencesUtil.5
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                Log.e("SharedPreferencesUtil", "Failed to sync address rules from remote", e);
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        RuleRes ruleRes = (RuleRes) JsonUtil.fromJson(response.body().string(), RuleRes.class);
                        if (ruleRes == null || !ruleRes.isSuccess() || ruleRes.getRuleSet() == null) {
                            return;
                        }
                        SharedPreferencesUtil.updateLocalAddressRules(context, ruleRes.getRuleSet());
                        Log.i("SharedPreferencesUtil", "Address rules synced from remote: " + ruleRes.getRuleSet().size());
                        return;
                    } catch (Exception e) {
                        Log.e("SharedPreferencesUtil", "Error parsing address rules response", e);
                        return;
                    }
                }
                Log.e("SharedPreferencesUtil", "Failed to sync address rules: " + response.code());
            }
        });
    }

    public static void syncCompanyRulesFromRemote(final Context context) {
        String openId = UserIdUtil.getOpenId(context);
        if (openId == null || openId.isEmpty()) {
            Log.e("SharedPreferencesUtil", "User ID is null, cannot sync rules");
            return;
        }
        RuleReq ruleReq = new RuleReq();
        ruleReq.setUserId(openId);
        ruleReq.setRuleType(RuleType.COMPANY.getCode());
        ruleReq.setOperationCode(RuleOperationType.QUERY.getCode());
        HttpUtils.asyncPost(URL.RULE_OPERATION, JsonUtil.toJson(ruleReq), new Callback() { // from class: com.sidutech.express.util.SharedPreferencesUtil.6
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                Log.e("SharedPreferencesUtil", "Failed to sync company rules from remote", e);
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        RuleRes ruleRes = (RuleRes) JsonUtil.fromJson(response.body().string(), RuleRes.class);
                        if (ruleRes == null || !ruleRes.isSuccess() || ruleRes.getRuleSet() == null) {
                            return;
                        }
                        SharedPreferencesUtil.updateLocalCompanyRules(context, ruleRes.getRuleSet());
                        Log.i("SharedPreferencesUtil", "Company rules synced from remote: " + ruleRes.getRuleSet().size());
                        return;
                    } catch (Exception e) {
                        Log.e("SharedPreferencesUtil", "Error parsing company rules response", e);
                        return;
                    }
                }
                Log.e("SharedPreferencesUtil", "Failed to sync company rules: " + response.code());
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void updateLocalAddressRules(Context context, Set<String> ruleSet) {
        context.getSharedPreferences(ADDRESS_RULE_LIST, 0).edit().putStringSet(ADDRESS_RULE_SET_KEY, ruleSet).apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void updateLocalCompanyRules(Context context, Set<String> ruleSet) {
        context.getSharedPreferences(COMPANY_RULE_LIST, 0).edit().putStringSet(COMPANY_RULE_SET_KEY, ruleSet).apply();
    }

    public static void syncAllRulesFromRemote(Context context) {
        syncAddressRulesFromRemote(context);
        syncCompanyRulesFromRemote(context);
    }

    public static boolean checkRuleLimitLocally(Context context, boolean isAddressRule) {
        if (UserInfoUtil.isValidVip(context)) {
            return true;
        }
        return (isAddressRule ? getAddressRules(context) : getCompanyRules(context)).size() < 2;
    }

    public static void setShowSortButton(Context context, boolean show) {
        context.getSharedPreferences("config", 0).edit().putBoolean(KEY_SHOW_SORT_BUTTON, show).apply();
    }

    public static boolean isShowSortButton(Context context) {
        return context.getSharedPreferences("config", 0).getBoolean(KEY_SHOW_SORT_BUTTON, true);
    }
}
