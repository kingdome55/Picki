package com.sidutech.express.serverenity;

/* JADX INFO: loaded from: classes2.dex */
public class BaseResponse {
    private String code;
    private String msg;
    private boolean success;

    public String getCode() {
        return this.code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMsg() {
        return this.msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public boolean isSuccess() {
        return this.success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}
