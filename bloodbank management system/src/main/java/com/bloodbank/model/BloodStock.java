package com.bloodbank.model;

import java.sql.Timestamp;

public class BloodStock {
    private int id;
    private int bloodGroupId;
    private String bloodGroupName;
    private int unitsAvailable;
    private Timestamp lastUpdated;

    public BloodStock() {}

    public BloodStock(int id, int bloodGroupId, String bloodGroupName,
                      int unitsAvailable, Timestamp lastUpdated) {
        this.id = id;
        this.bloodGroupId = bloodGroupId;
        this.bloodGroupName = bloodGroupName;
        this.unitsAvailable = unitsAvailable;
        this.lastUpdated = lastUpdated;
    }

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public int getBloodGroupId()              { return bloodGroupId; }
    public void setBloodGroupId(int v)        { this.bloodGroupId = v; }

    public String getBloodGroupName()         { return bloodGroupName; }
    public void setBloodGroupName(String v)   { this.bloodGroupName = v; }

    public int getUnitsAvailable()            { return unitsAvailable; }
    public void setUnitsAvailable(int v)      { this.unitsAvailable = v; }

    public Timestamp getLastUpdated()         { return lastUpdated; }
    public void setLastUpdated(Timestamp v)   { this.lastUpdated = v; }
}
