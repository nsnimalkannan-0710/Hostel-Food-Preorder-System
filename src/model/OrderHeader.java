package model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class OrderHeader {
    private int orderId;
    private int studentId;
    private int menuId;
    private Timestamp orderTime;
    private List<OrderItem> items = new ArrayList<>();

    public OrderHeader() {}

    public OrderHeader(int studentId, int menuId) {
        this.studentId = studentId;
        this.menuId = menuId;
    }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getMenuId() { return menuId; }
    public void setMenuId(int menuId) { this.menuId = menuId; }

    public Timestamp getOrderTime() { return orderTime; }
    public void setOrderTime(Timestamp orderTime) { this.orderTime = orderTime; }

    public List<OrderItem> getItems() { return items; }
    public void addItem(OrderItem item) { items.add(item); }
}
