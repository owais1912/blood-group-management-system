package com.bloodbank.model;

import java.sql.Date;
import java.sql.Timestamp;

public class BloodDonation {
    private int id;
    private int donorId;
    private String donorName;
    private int bloodGroupId;
    private String bloodGroupName;
    private int unitsDonated;
    private Date donationDate;
    private Timestamp createdAt;

    public BloodDonation() {}

    public BloodDonation(int id, int donorId, String donorName, int bloodGroupId,
                         String bloodGroupName, int unitsDonated,
                         Date donationDate, Timestamp createdAt) {
        this.id = id;
        this.donorId = donorId;
        this.donorName = donorName;
        this.bloodGroupId = bloodGroupId;
        this.bloodGroupName = bloodGroupName;
        this.unitsDonated = unitsDonated;
        this.donationDate = donationDate;
        this.createdAt = createdAt;
    }

    public int getId()                         { return id; }
    public void setId(int id)                  { this.id = id; }

    public int getDonorId()                    { return donorId; }
    public void setDonorId(int v)              { this.donorId = v; }

    public String getDonorName()               { return donorName; }
    public void setDonorName(String v)         { this.donorName = v; }

    public int getBloodGroupId()               { return bloodGroupId; }
    public void setBloodGroupId(int v)         { this.bloodGroupId = v; }

    public String getBloodGroupName()          { return bloodGroupName; }
    public void setBloodGroupName(String v)    { this.bloodGroupName = v; }

    public int getUnitsDonated()               { return unitsDonated; }
    public void setUnitsDonated(int v)         { this.unitsDonated = v; }

    public Date getDonationDate()              { return donationDate; }
    public void setDonationDate(Date v)        { this.donationDate = v; }

    public Timestamp getCreatedAt()            { return createdAt; }
    public void setCreatedAt(Timestamp v)      { this.createdAt = v; }
}
