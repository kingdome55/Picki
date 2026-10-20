package com.sidutech.express.serverenity;

import java.io.Serializable;

/* JADX INFO: loaded from: classes2.dex */
public class LoginPwdReq implements Serializable {
    private String appCode;
    private String phone;
    private String pwd;

    public String getPhone() {
        return this.phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPwd() {
        return this.pwd;
    }

    public void setPwd(String pwd) {
        this.pwd = pwd;
    }

    public String getAppCode() {
        return this.appCode;
    }

    public void setAppCode(String appCode) {
        this.appCode = appCode;
    }
}
