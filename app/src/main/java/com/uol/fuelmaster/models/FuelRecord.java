package com.uol.fuelmaster.models;

// Lab 1 & 2: OOP Model for FuelRecord data
public class FuelRecord {
    private String recordId;
    private String fuelType;
    private double liters;
    private double ratePerLiter;
    private long amountPkr;
    private String employeeName;
    private String date;
    private String dateKey;
    private String status;
    private String notes;
    private String createdBy;
    private long timestamp;

    public FuelRecord() {
        // Empty constructor required for Firebase
    }

    public FuelRecord(String recordId, String fuelType, double liters, double ratePerLiter, long amountPkr,
                      String employeeName, String date, String dateKey, String status, String notes, String createdBy, long timestamp) {
        this.recordId = recordId;
        this.fuelType = fuelType;
        this.liters = liters;
        this.ratePerLiter = ratePerLiter;
        this.amountPkr = amountPkr;
        this.employeeName = employeeName;
        this.date = date;
        this.dateKey = dateKey;
        this.status = status;
        this.notes = notes;
        this.createdBy = createdBy;
        this.timestamp = timestamp;
    }

    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }

    public double getLiters() { return liters; }
    public void setLiters(double liters) { this.liters = liters; }

    public double getRatePerLiter() { return ratePerLiter; }
    public void setRatePerLiter(double ratePerLiter) { this.ratePerLiter = ratePerLiter; }

    public long getAmountPkr() { return amountPkr; }
    public void setAmountPkr(long amountPkr) { this.amountPkr = amountPkr; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getDateKey() { return dateKey; }
    public void setDateKey(String dateKey) { this.dateKey = dateKey; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
