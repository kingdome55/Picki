package com.sidutech.express.serverenity;

/* JADX INFO: loaded from: classes2.dex */
public class InviteCountRes extends BaseResponse {
    private boolean achieve;
    private int count;

    public int getCount() {
        return this.count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public boolean isAchieve() {
        return this.achieve;
    }

    public void setAchieve(boolean achieve) {
        this.achieve = achieve;
    }
}
