package com.sidutech.express.enity;

/* JADX INFO: loaded from: classes2.dex */
public class CarAddInfo {
    private String carNo;
    private String endTime;
    private int id;
    private String maskCarno;
    private String maskPhone;
    private String name;
    private String phone;
    private String plotCode;
    private String startTime;

    public String getStartTime() {
        return this.startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return this.endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getMaskCarno() {
        return this.maskCarno;
    }

    public void setMaskCarno(String maskCarno) {
        this.maskCarno = maskCarno;
    }

    public String getMaskPhone() {
        return this.maskPhone;
    }

    public void setMaskPhone(String maskPhone) {
        this.maskPhone = maskPhone;
    }

    public int getId() {
        return this.id;
    }

    public String getPlotCode() {
        return this.plotCode;
    }

    public void setPlotCode(String plotCode) {
        this.plotCode = plotCode;
    }

    public void setId(int id) {
        this.id = id;
    }

    public CarAddInfo() {
    }

    public CarAddInfo(String name, String phone, String carNo) {
        this.name = name;
        this.phone = phone;
        this.carNo = carNo;
    }

    public CarAddInfo(String name, String phone, String carNo, String plotCode) {
        this.name = name;
        this.phone = phone;
        this.carNo = carNo;
        this.plotCode = plotCode;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return this.phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCarNo() {
        return this.carNo;
    }

    public void setCarNo(String carNo) {
        this.carNo = carNo;
    }
}
