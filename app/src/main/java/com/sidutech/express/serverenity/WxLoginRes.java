package com.sidutech.express.serverenity;

/* JADX INFO: loaded from: classes2.dex */
public class WxLoginRes extends BaseResponse {
    private String avatar;
    private String endDate;
    private String memberExt;
    private String nickname;
    private String openId;
    private String planType;
    private boolean travel;

    public String getPlanType() {
        return this.planType;
    }

    public void setPlanType(String planType) {
        this.planType = planType;
    }

    public String getMemberExt() {
        return this.memberExt;
    }

    public void setMemberExt(String memberExt) {
        this.memberExt = memberExt;
    }

    public boolean isTravel() {
        return this.travel;
    }

    public void setTravel(boolean travel) {
        this.travel = travel;
    }

    public String getEndDate() {
        return this.endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getNickname() {
        return this.nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatar() {
        return this.avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getOpenId() {
        return this.openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }
}
