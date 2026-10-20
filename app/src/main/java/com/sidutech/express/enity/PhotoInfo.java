package com.sidutech.express.enity;

/* JADX INFO: loaded from: classes2.dex */
public class PhotoInfo {
    private String createTime;
    private String displayName;
    private String filePath;
    private long folderId;
    private long id;

    public String getCreateTime() {
        return this.createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public long getId() {
        return this.id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFilePath() {
        return this.filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public long getFolderId() {
        return this.folderId;
    }

    public void setFolderId(long folderId) {
        this.folderId = folderId;
    }
}
