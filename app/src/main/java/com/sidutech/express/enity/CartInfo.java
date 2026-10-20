package com.sidutech.express.enity;

/* JADX INFO: loaded from: classes2.dex */
public class CartInfo {
    public int count;
    public int goodsId;
    public int id;

    public CartInfo() {
    }

    public CartInfo(int id, int goodsId, int count) {
        this.id = id;
        this.goodsId = goodsId;
        this.count = count;
    }
}
