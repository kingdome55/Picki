package com.sidutech.express.serverenity;

/* JADX INFO: loaded from: classes2.dex */
public class TravelRecord {
    private String carNo;
    private int id;
    private Long inTime;
    private String maskCarNo;
    private String maskPhone;
    private String phone;

    public String getCarNo() {
        return this.carNo;
    }

    public void setCarNo(String carNo) {
        this.carNo = carNo;
    }

    public String getPhone() {
        return this.phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getMaskCarNo() {
        return this.maskCarNo;
    }

    public void setMaskCarNo(String maskCarNo) {
        this.maskCarNo = maskCarNo;
    }

    public String getMaskPhone() {
        return this.maskPhone;
    }

    public void setMaskPhone(String maskPhone) {
        this.maskPhone = maskPhone;
    }

    public Long getInTime() {
        return this.inTime;
    }

    public void setInTime(Long inTime) {
        this.inTime = inTime;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
