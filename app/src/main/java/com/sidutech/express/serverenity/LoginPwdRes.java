package com.sidutech.express.serverenity;

/* JADX INFO: loaded from: classes2.dex */
public class LoginPwdRes extends BaseResponse {
    private long plotCode;
    private long userId;

    public long getUserId() {
        return this.userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getPlotCode() {
        return this.plotCode;
    }

    public void setPlotCode(long plotCode) {
        this.plotCode = plotCode;
    }
}
