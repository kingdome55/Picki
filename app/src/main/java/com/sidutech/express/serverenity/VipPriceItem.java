package com.sidutech.express.serverenity;

import java.math.BigDecimal;

/* JADX INFO: loaded from: classes2.dex */
public class VipPriceItem {
    private String billingCycle;
    private String discountText;
    private Integer id;
    private String planName;
    private BigDecimal price;

    public Integer getId() {
        return this.id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getPlanName() {
        return this.planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public BigDecimal getPrice() {
        return this.price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getDiscountText() {
        return this.discountText;
    }

    public String getBillingCycle() {
        return this.billingCycle;
    }

    public void setBillingCycle(String billingCycle) {
        this.billingCycle = billingCycle;
    }

    public void setDiscountText(String discountText) {
        this.discountText = discountText;
    }
}
