package model;

public class Student {
    private int studentId;
    private String name;
    private String roomNo;
    private double messBalance;

    public Student() {}

    public Student(int studentId, String name, String roomNo, double messBalance) {
        this.studentId = studentId;
        this.name = name;
        this.roomNo = roomNo;
        this.messBalance = messBalance;
    }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRoomNo() { return roomNo; }
    public void setRoomNo(String roomNo) { this.roomNo = roomNo; }

    public double getMessBalance() { return messBalance; }
    public void setMessBalance(double messBalance) { this.messBalance = messBalance; }

    @Override
    public String toString() {
        return studentId + " - " + name + " (" + roomNo + ")";
    }
}
