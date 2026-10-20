package com.sidutech.express.serverenity;

/* JADX INFO: loaded from: classes2.dex */
public class FederationToken {
    private Long expiredTime;
    private String tmpSecretId;
    private String tmpSecretKey;
    private String token;

    public Long getExpiredTime() {
        return this.expiredTime;
    }

    public void setExpiredTime(Long expiredTime) {
        this.expiredTime = expiredTime;
    }

    public String getToken() {
        return this.token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTmpSecretKey() {
        return this.tmpSecretKey;
    }

    public void setTmpSecretKey(String tmpSecretKey) {
        this.tmpSecretKey = tmpSecretKey;
    }

    public String getTmpSecretId() {
        return this.tmpSecretId;
    }

    public void setTmpSecretId(String tmpSecretId) {
        this.tmpSecretId = tmpSecretId;
    }
}
