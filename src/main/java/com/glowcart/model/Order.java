package com.glowcart.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** A customer order. */
public class Order {

    private int orderId;
    private int userId;
    private String customerName;
    private String email;
    private String phone;
    private String deliveryAddress;
    private BigDecimal totalAmount;
    private String paymentMethod;
    private String status;
    private Timestamp orderDate;
    private int itemCount;
    private List<OrderItem> items;

    /** The normal steps of an order. "Cancelled" is separate because it can happen at more than one step. */
    public static final List<String> STEPS = Arrays.asList("Pending", "Confirmed", "Shipped", "Delivered");

    /** Position of the current status in STEPS (0 to 3), or -1 for a cancelled order. */
    public int getStepNumber() {
        return STEPS.indexOf(status);
    }

    /** A customer can cancel only before the order is shipped. */
    public boolean isCancellableByCustomer() {
        return status.equals("Pending") || status.equals("Confirmed");
    }

    /** Statuses the admin can choose next. Delivered and Cancelled are final, so their list is empty. */
    public List<String> getNextStatuses() {
        List<String> next = new ArrayList<>();
        if (!status.equals("Delivered") && !status.equals("Cancelled")) {
            next.addAll(STEPS.subList(getStepNumber() + 1, STEPS.size()));
            next.add("Cancelled");
        }
        return next;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Timestamp orderDate) {
        this.orderDate = orderDate;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
}
