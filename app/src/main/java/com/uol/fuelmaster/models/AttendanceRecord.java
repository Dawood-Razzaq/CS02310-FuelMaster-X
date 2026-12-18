package com.uol.fuelmaster.models;

// Lab 1 & 2: OOP Model for AttendanceRecord data
public class AttendanceRecord {
    private String uid;
    private String employeeName;
    private String role;
    private String day;
    private String date;
    private String dateKey;
    private String checkInTime;
    private String status;
    private long timestamp;

    public AttendanceRecord() {
        // Empty constructor for Firebase
    }

    public AttendanceRecord(String uid, String employeeName, String role, String day, String date,
                            String dateKey, String checkInTime, String status, long timestamp) {
        this.uid = uid;
        this.employeeName = employeeName;
        this.role = role;
        this.day = day;
        this.date = date;
        this.dateKey = dateKey;
        this.checkInTime = checkInTime;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getDateKey() { return dateKey; }
    public void setDateKey(String dateKey) { this.dateKey = dateKey; }

    public String getCheckInTime() { return checkInTime; }
    public void setCheckInTime(String checkInTime) { this.checkInTime = checkInTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
