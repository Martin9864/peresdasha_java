package org.example.model;

import java.time.LocalDateTime;

public class Order {
    private long id;
    private String customerName;
    private long partId;
    private int quantity;
    private OrderStatus status;
    private LocalDateTime createdAt;

    public Order() {}

    public Order(String customerName, long partId, int quantity, OrderStatus status) {
        this.customerName = customerName;
        this.partId = partId;
        this.quantity = quantity;
        this.status = status;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public long getPartId() { return partId; }
    public void setPartId(long partId) { this.partId = partId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", customerName='" + customerName + '\'' +
                ", partId=" + partId +
                ", quantity=" + quantity +
                ", status=" + status +
                ", createdAt=" + createdAt +
                '}';
    }
}