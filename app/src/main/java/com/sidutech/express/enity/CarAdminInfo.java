package com.sidutech.express.enity;

/* JADX INFO: loaded from: classes2.dex */
public class CarAdminInfo {
    private int id;
    private String name;
    private String phone;
    private String plotCode;

    public CarAdminInfo() {
    }

    public CarAdminInfo(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public CarAdminInfo(int id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    public CarAdminInfo(String name, String phone, String plotCode) {
        this.name = name;
        this.phone = phone;
        this.plotCode = plotCode;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getPlotCode() {
        return this.plotCode;
    }

    public void setPlotCode(String plotCode) {
        this.plotCode = plotCode;
    }
}
