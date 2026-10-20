package com.sidutech.express.enity;

import java.util.Date;

/* JADX INFO: loaded from: classes2.dex */
public class PunchRecord {
    private String emergencyEmail;
    private long id;
    private String personName;
    private Date punchTime;

    public PunchRecord() {
    }

    public PunchRecord(String personName, Date punchTime, String emergencyEmail) {
        this.personName = personName;
        this.punchTime = punchTime;
        this.emergencyEmail = emergencyEmail;
    }

    public long getId() {
        return this.id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getPersonName() {
        return this.personName;
    }

    public void setPersonName(String personName) {
        this.personName = personName;
    }

    public Date getPunchTime() {
        return this.punchTime;
    }

    public void setPunchTime(Date punchTime) {
        this.punchTime = punchTime;
    }

    public String getEmergencyEmail() {
        return this.emergencyEmail;
    }

    public void setEmergencyEmail(String emergencyEmail) {
        this.emergencyEmail = emergencyEmail;
    }
}
