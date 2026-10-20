package com.sidutech.express.serverenity;

import java.io.Serializable;
import java.util.Date;

/* JADX INFO: loaded from: classes2.dex */
public class Admin implements Serializable {
    private static final long serialVersionUID = 1;
    private Byte accountStatus;
    private Byte accountType;
    private Date createTime;
    private String ext;
    private Integer id;
    private String maskName;
    private String maskPhone;
    private Date modifyTime;
    private String name;
    private String phone;
    private Long plotCode;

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

    public Integer getId() {
        return this.id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMaskName() {
        return this.maskName;
    }

    public void setMaskName(String maskName) {
        this.maskName = maskName;
    }

    public String getMaskPhone() {
        return this.maskPhone;
    }

    public void setMaskPhone(String maskPhone) {
        this.maskPhone = maskPhone;
    }

    public Long getPlotCode() {
        return this.plotCode;
    }

    public void setPlotCode(Long plotCode) {
        this.plotCode = plotCode;
    }

    public Byte getAccountStatus() {
        return this.accountStatus;
    }

    public void setAccountStatus(Byte accountStatus) {
        this.accountStatus = accountStatus;
    }

    public Byte getAccountType() {
        return this.accountType;
    }

    public void setAccountType(Byte accountType) {
        this.accountType = accountType;
    }

    public String getExt() {
        return this.ext;
    }

    public void setExt(String ext) {
        this.ext = ext;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getModifyTime() {
        return this.modifyTime;
    }

    public void setModifyTime(Date modifyTime) {
        this.modifyTime = modifyTime;
    }

    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null || getClass() != that.getClass()) {
            return false;
        }
        Admin admin = (Admin) that;
        if (getId() != null ? getId().equals(admin.getId()) : admin.getId() == null) {
            if (getMaskName() != null ? getMaskName().equals(admin.getMaskName()) : admin.getMaskName() == null) {
                if (getMaskPhone() != null ? getMaskPhone().equals(admin.getMaskPhone()) : admin.getMaskPhone() == null) {
                    if (getPlotCode() != null ? getPlotCode().equals(admin.getPlotCode()) : admin.getPlotCode() == null) {
                        if (getAccountStatus() != null ? getAccountStatus().equals(admin.getAccountStatus()) : admin.getAccountStatus() == null) {
                            if (getAccountType() != null ? getAccountType().equals(admin.getAccountType()) : admin.getAccountType() == null) {
                                if (getExt() != null ? getExt().equals(admin.getExt()) : admin.getExt() == null) {
                                    if (getCreateTime() != null ? getCreateTime().equals(admin.getCreateTime()) : admin.getCreateTime() == null) {
                                        if (getModifyTime() == null) {
                                            if (admin.getModifyTime() == null) {
                                                return true;
                                            }
                                        } else if (getModifyTime().equals(admin.getModifyTime())) {
                                            return true;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    public int hashCode() {
        return (((((((((((((((((getId() == null ? 0 : getId().hashCode()) + 31) * 31) + (getMaskName() == null ? 0 : getMaskName().hashCode())) * 31) + (getMaskPhone() == null ? 0 : getMaskPhone().hashCode())) * 31) + (getPlotCode() == null ? 0 : getPlotCode().hashCode())) * 31) + (getAccountStatus() == null ? 0 : getAccountStatus().hashCode())) * 31) + (getAccountType() == null ? 0 : getAccountType().hashCode())) * 31) + (getExt() == null ? 0 : getExt().hashCode())) * 31) + (getCreateTime() == null ? 0 : getCreateTime().hashCode())) * 31) + (getModifyTime() != null ? getModifyTime().hashCode() : 0);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [Hash = ");
        sb.append(hashCode());
        sb.append(", id=").append(this.id);
        sb.append(", cusName=").append(this.maskName);
        sb.append(", phone=").append(this.maskPhone);
        sb.append(", plotCode=").append(this.plotCode);
        sb.append(", accountStatus=").append(this.accountStatus);
        sb.append(", accountType=").append(this.accountType);
        sb.append(", ext=").append(this.ext);
        sb.append(", createTime=").append(this.createTime);
        sb.append(", modifyTime=").append(this.modifyTime);
        sb.append(", serialVersionUID=1]");
        return sb.toString();
    }
}
