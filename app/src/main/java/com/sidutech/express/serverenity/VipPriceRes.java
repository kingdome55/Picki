package com.sidutech.express.serverenity;

import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class VipPriceRes extends BaseResponse {
    private String bizCode;
    private List<VipPriceItem> list;

    public String getBizCode() {
        return this.bizCode;
    }

    public void setBizCode(String bizCode) {
        this.bizCode = bizCode;
    }

    public List<VipPriceItem> getList() {
        return this.list;
    }

    public void setList(List<VipPriceItem> list) {
        this.list = list;
    }
}
