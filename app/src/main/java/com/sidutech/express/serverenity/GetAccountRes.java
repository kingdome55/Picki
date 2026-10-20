package com.sidutech.express.serverenity;

/* JADX INFO: loaded from: classes2.dex */
public class GetAccountRes extends BaseResponse {
    private String endDate;
    private String ext;
    private String planType;

    public String getExt() {
        return this.ext;
    }

    public void setExt(String ext) {
        this.ext = ext;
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
}
