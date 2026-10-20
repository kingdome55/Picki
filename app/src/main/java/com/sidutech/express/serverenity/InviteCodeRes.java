package com.sidutech.express.serverenity;

/* JADX INFO: loaded from: classes2.dex */
public class InviteCodeRes extends BaseResponse {
    private String downLoadUrl;
    private String inviteCode;

    public String getInviteCode() {
        return this.inviteCode;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }

    public String getDownLoadUrl() {
        return this.downLoadUrl;
    }

    public void setDownLoadUrl(String downLoadUrl) {
        this.downLoadUrl = downLoadUrl;
    }
}
