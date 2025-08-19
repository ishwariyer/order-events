package com.example.orders.domain;

import java.math.BigDecimal;

public class Item {
    private String itemId;
    private int qty;
    private BigDecimal price; // optional, not used for logic

    public Item() {}

    public Item(String itemId, int qty) {
        this.itemId = itemId;
        this.qty = qty;
    }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    @Override
    public String toString() {
        return "Item{itemId='" + itemId + '\'' + ", qty=" + qty + '}';
    }
}
