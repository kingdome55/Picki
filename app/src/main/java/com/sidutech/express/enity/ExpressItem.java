package com.sidutech.express.enity;

import java.io.Serializable;
import java.util.Date;

/* JADX INFO: loaded from: classes2.dex */
public class ExpressItem implements Serializable {
    private static final long serialVersionUID = 1;
    private String address;
    private String company;
    private Date date;
    private String detailAddress;
    private long id;
    private String pickupCode;
    private String rawSms;
    private boolean received;
    private Date receivedDate;
    private boolean selected;

    public String getDetailAddress() {
        return this.detailAddress;
    }

    public void setDetailAddress(String detailAddress) {
        this.detailAddress = detailAddress;
    }

    public boolean isSelected() {
        return this.selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public String getRawSms() {
        return this.rawSms;
    }

    public Date getReceivedDate() {
        Date date = this.receivedDate;
        return date != null ? date : new Date(0L);
    }

    public void setReceivedDate(Date receivedDate) {
        this.receivedDate = receivedDate;
    }

    public void setRawSms(String rawSms) {
        this.rawSms = rawSms;
    }

    public ExpressItem() {
    }

    public ExpressItem(String address, String pickupCode, String company) {
        this.address = address;
        this.pickupCode = pickupCode;
        this.company = company;
        this.date = new Date();
    }

    public long getId() {
        return this.id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Date getDate() {
        return this.date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getAddress() {
        return this.address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPickupCode() {
        return this.pickupCode;
    }

    public void setPickupCode(String pickupCode) {
        this.pickupCode = pickupCode;
    }

    public String getCompany() {
        return this.company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public boolean isReceived() {
        return this.received;
    }

    public void setReceived(boolean received) {
        this.received = received;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ExpressItem expressItem = (ExpressItem) o;
        return this.pickupCode.equals(expressItem.pickupCode) && this.date.equals(expressItem.date);
    }
}
