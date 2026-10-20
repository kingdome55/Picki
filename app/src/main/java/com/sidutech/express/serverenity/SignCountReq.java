package com.sidutech.express.serverenity;

/* JADX INFO: loaded from: classes2.dex */
public class SignCountReq {
    private String bizId;
    private Long signedCount;
    private String userId;

    public String getUserId() {
        return this.userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getBizId() {
        return this.bizId;
    }

    public void setBizId(String bizId) {
        this.bizId = bizId;
    }

    public Long getSignedCount() {
        return this.signedCount;
    }

    public void setSignedCount(Long signedCount) {
        this.signedCount = signedCount;
    }
}
