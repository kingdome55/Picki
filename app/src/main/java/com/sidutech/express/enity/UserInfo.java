package com.sidutech.express.enity;

/* JADX INFO: loaded from: classes2.dex */
public class UserInfo {
    private String avatarUrl;
    private String endDate;
    private boolean isLoggedIn;
    private String memberExt;
    private String nickname;
    private String openId;
    private String planType;

    public String getOpenId() {
        return this.openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }

    public String getNickname() {
        return this.nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatarUrl() {
        return this.avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getEndDate() {
        return this.endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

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

    public boolean isLoggedIn() {
        return this.isLoggedIn;
    }

    public void setLoggedIn(boolean loggedIn) {
        this.isLoggedIn = loggedIn;
    }
}
