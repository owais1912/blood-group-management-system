package com.bloodbank.model;

import java.sql.Date;
import java.sql.Timestamp;

public class BloodRequest {
    private int id;
    private String patientName;
    private int bloodGroupId;
    private String bloodGroupName;
    private int unitsRequired;
    private String hospitalName;
    private String contactNumber;
    private Date requestDate;
    private String status;          // Pending | Approved | Rejected
    private Timestamp createdAt;

    public BloodRequest() {}

    public BloodRequest(int id, String patientName, int bloodGroupId, String bloodGroupName,
                        int unitsRequired, String hospitalName, String contactNumber,
                        Date requestDate, String status, Timestamp createdAt) {
        this.id = id;
        this.patientName = patientName;
        this.bloodGroupId = bloodGroupId;
        this.bloodGroupName = bloodGroupName;
        this.unitsRequired = unitsRequired;
        this.hospitalName = hospitalName;
        this.contactNumber = contactNumber;
        this.requestDate = requestDate;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public String getPatientName()              { return patientName; }
    public void setPatientName(String v)        { this.patientName = v; }

    public int getBloodGroupId()                { return bloodGroupId; }
    public void setBloodGroupId(int v)          { this.bloodGroupId = v; }

    public String getBloodGroupName()           { return bloodGroupName; }
    public void setBloodGroupName(String v)     { this.bloodGroupName = v; }

    public int getUnitsRequired()               { return unitsRequired; }
    public void setUnitsRequired(int v)         { this.unitsRequired = v; }

    public String getHospitalName()             { return hospitalName; }
    public void setHospitalName(String v)       { this.hospitalName = v; }

    public String getContactNumber()            { return contactNumber; }
    public void setContactNumber(String v)      { this.contactNumber = v; }

    public Date getRequestDate()                { return requestDate; }
    public void setRequestDate(Date v)          { this.requestDate = v; }

    public String getStatus()                   { return status; }
    public void setStatus(String v)             { this.status = v; }

    public Timestamp getCreatedAt()             { return createdAt; }
    public void setCreatedAt(Timestamp v)       { this.createdAt = v; }
}
