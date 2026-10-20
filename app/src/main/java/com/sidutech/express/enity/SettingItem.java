package com.sidutech.express.enity;

/* JADX INFO: loaded from: classes2.dex */
public class SettingItem {
    private final String title;
    private final ItemType type;

    public enum ItemType {
        LOGIN,
        MEMBERSHIP,
        FEEDBACK,
        ABOUT,
        SETTING
    }

    public SettingItem(ItemType type, String title) {
        this.type = type;
        this.title = title;
    }

    public ItemType getType() {
        return this.type;
    }

    public String getTitle() {
        return this.title;
    }
}
