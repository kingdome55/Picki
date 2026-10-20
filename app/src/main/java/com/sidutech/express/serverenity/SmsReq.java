package com.sidutech.express.serverenity;

import java.io.Serializable;

/* JADX INFO: loaded from: classes2.dex */
public class SmsReq implements Serializable {
    private static final long serialVersionUID = 1;
    private String appCode;
    private String bizCode;
    private String phone;

    public String getPhone() {
        return this.phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getBizCode() {
        return this.bizCode;
    }

    public void setBizCode(String bizCode) {
        this.bizCode = bizCode;
    }

    public String getAppCode() {
        return this.appCode;
    }

    public void setAppCode(String appCode) {
        this.appCode = appCode;
    }
}
