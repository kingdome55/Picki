package com.sidutech.express.enity;

import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AddressGroup {
    private String address;
    private List<ExpressItem> items;
    private int sortMode = 1;
    private boolean selected = false;

    public int getSortMode() {
        return this.sortMode;
    }

    public void setSortMode(int sortMode) {
        this.sortMode = sortMode;
    }

    public AddressGroup(String address, List<ExpressItem> items) {
        this.address = address;
        this.items = items;
    }

    public String getAddress() {
        return this.address;
    }

    public List<ExpressItem> getItems() {
        return this.items;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public boolean isSelected() {
        return this.selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public int getUnreceivedCount() {
        Iterator<ExpressItem> it = this.items.iterator();
        int i = 0;
        while (it.hasNext()) {
            if (!it.next().isReceived()) {
                i++;
            }
        }
        return i;
    }
}
