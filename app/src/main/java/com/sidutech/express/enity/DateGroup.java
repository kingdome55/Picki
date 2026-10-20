package com.sidutech.express.enity;

import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class DateGroup {
    private String date;
    private boolean dateSelected;
    private boolean expanded;
    private boolean expandedByUser;
    private List<ExpressItem> expressItems;

    public DateGroup(String date, List<ExpressItem> expressItems) {
        this.expanded = true;
        new ArrayList();
        this.date = date;
        this.expressItems = expressItems;
        this.expanded = true;
    }

    public boolean isExpandedByUser() {
        return this.expandedByUser;
    }

    public void setExpandedByUser(boolean expandedByUser) {
        this.expandedByUser = expandedByUser;
    }

    public String getDate() {
        return this.date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public boolean isExpanded() {
        return this.expanded;
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
    }

    public boolean isDateSelected() {
        return this.dateSelected;
    }

    public void setDateSelected(boolean dateSelected) {
        this.dateSelected = dateSelected;
    }

    public List<ExpressItem> getExpressItems() {
        return this.expressItems;
    }

    public void setExpressItems(List<ExpressItem> expressItems) {
        this.expressItems = expressItems;
    }
}
