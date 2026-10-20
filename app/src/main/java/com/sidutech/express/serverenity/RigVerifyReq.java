package com.sidutech.express.serverenity;

import com.sidutech.express.util.JsonUtil;
import java.io.Serializable;

/* JADX INFO: loaded from: classes2.dex */
public class RigVerifyReq implements Serializable {
    private static final long serialVersionUID = 1;
    private String appCode;
    private String bizCode;
    private String msgCode;
    private String phone;
    private String pwd;

    public String getPwd() {
        return this.pwd;
    }

    public void setPwd(String pwd) {
        this.pwd = pwd;
    }

    public String getPhone() {
        return this.phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getMsgCode() {
        return this.msgCode;
    }

    public void setMsgCode(String msgCode) {
        this.msgCode = msgCode;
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

    public static void main(String[] args) {
        RigVerifyReq rigVerifyReq = new RigVerifyReq();
        rigVerifyReq.setAppCode("mini");
        System.out.println(JsonUtil.toJson(rigVerifyReq));
    }
}
