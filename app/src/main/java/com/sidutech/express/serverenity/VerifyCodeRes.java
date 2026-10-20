package com.sidutech.express.serverenity;

/* JADX INFO: loaded from: classes2.dex */
public class VerifyCodeRes extends BaseResponse {
    private long customerId;
    private long plotCode;
    private long userId;

    public long getPlotCode() {
        return this.plotCode;
    }

    public long getUserId() {
        return this.userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getCustomerId() {
        return this.customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public void setPlotCode(long plotCode) {
        this.plotCode = plotCode;
    }
}
