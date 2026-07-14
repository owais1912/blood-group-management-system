package com.bloodbank.model;

import java.sql.Date;
import java.sql.Timestamp;

public class Donor {
    private int id;
    private String name;
    private int age;
    private String gender;
    private int bloodGroupId;
    private String bloodGroupName;
    private String phone;
    private String email;
    private String address;
    private Date lastDonationDate;
    private Timestamp createdAt;

    public Donor() {}

    public int getId()                                  { return id; }
    public void setId(int id)                           { this.id = id; }
    public String getName()                             { return name; }
    public void setName(String name)                    { this.name = name; }
    public int getAge()                                 { return age; }
    public void setAge(int age)                         { this.age = age; }
    public String getGender()                           { return gender; }
    public void setGender(String gender)                { this.gender = gender; }
    public int getBloodGroupId()                        { return bloodGroupId; }
    public void setBloodGroupId(int bloodGroupId)       { this.bloodGroupId = bloodGroupId; }
    public String getBloodGroupName()                   { return bloodGroupName; }
    public void setBloodGroupName(String bloodGroupName){ this.bloodGroupName = bloodGroupName; }
    public String getPhone()                            { return phone; }
    public void setPhone(String phone)                  { this.phone = phone; }
    public String getEmail()                            { return email; }
    public void setEmail(String email)                  { this.email = email; }
    public String getAddress()                          { return address; }
    public void setAddress(String address)              { this.address = address; }
    public Date getLastDonationDate()                   { return lastDonationDate; }
    public void setLastDonationDate(Date d)             { this.lastDonationDate = d; }
    public Timestamp getCreatedAt()                     { return createdAt; }
    public void setCreatedAt(Timestamp createdAt)       { this.createdAt = createdAt; }

    @Override
    public String toString() { return name + " (" + bloodGroupName + ")"; }
}
