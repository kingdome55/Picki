package com.sidutech.express.enity;

/* JADX INFO: loaded from: classes2.dex */
public class LoginInfo {
    public int id;
    public String password;
    public String phone;
    public boolean remember;

    public LoginInfo() {
        this.remember = false;
    }

    public LoginInfo(String phone, String password, boolean remember) {
        this.phone = phone;
        this.password = password;
        this.remember = remember;
    }

    public String toString() {
        return "LoginInfo{id=" + this.id + ", phone='" + this.phone + "', password='" + this.password + "', remember=" + this.remember + '}';
    }
}
