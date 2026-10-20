package com.sidutech.express.serverenity;

import java.io.Serializable;

/* JADX INFO: loaded from: classes2.dex */
public class RuleReq implements Serializable {
    private String operationCode;
    private String ruleContent;
    private String ruleType;
    private String userId;

    public String getUserId() {
        return this.userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getRuleContent() {
        return this.ruleContent;
    }

    public void setRuleContent(String ruleContent) {
        this.ruleContent = ruleContent;
    }

    public String getOperationCode() {
        return this.operationCode;
    }

    public void setOperationCode(String operationCode) {
        this.operationCode = operationCode;
    }

    public String getRuleType() {
        return this.ruleType;
    }

    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }
}
