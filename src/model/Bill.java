package model;

public class Bill {
    private int billId;
    private int studentId;
    private String month; // YYYY-MM
    private double totalAmount;

    public Bill() {}

    public Bill(int studentId, String month, double totalAmount) {
        this.studentId = studentId;
        this.month = month;
        this.totalAmount = totalAmount;
    }

    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
}
