# 🩸 Blood Bank Management System

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java"/>
  <img src="https://img.shields.io/badge/MySQL-8.0-blue?style=for-the-badge&logo=mysql"/>
  <img src="https://img.shields.io/badge/Swing-GUI-red?style=for-the-badge"/>
  <img src="https://img.shields.io/badge/JDBC-Database-green?style=for-the-badge"/>
</p>

A fully functional **Blood Bank Management System** desktop application built with **Java Swing** for the GUI and **MySQL** for the database, connected via **JDBC**.

---

## 📸 Features

| Module | Description |
|---|---|
| 📊 **Dashboard** | Live stats — total donors, donations, pending requests, stock overview |
| 👥 **Donor Management** | Add, Edit, Delete, Search donors with full CRUD |
| 🏦 **Blood Stock** | Real-time inventory for all 8 blood groups with color-coded status |
| 📋 **Blood Requests** | Submit patient requests, Approve/Reject with automatic stock deduction |
| 💉 **Donation Records** | Log donations — stock auto-updates, donor record updated |

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Java 17 |
| **GUI Framework** | Java Swing |
| **Database** | MySQL 8 |
| **DB Connector** | JDBC (mysql-connector-j) |
| **Architecture** | MVC — Model / DAO / UI layers |

---

## 📁 Project Structure

```
bloodbank-management-system/
├── database/
│   └── bloodbank.sql          ← MySQL schema + seed data
├── lib/
│   └── mysql-connector-j.jar  ← Add this manually (see setup)
├── src/com/bloodbank/
│   ├── db/
│   │   └── DBConnection.java  ← Set your MySQL password here
│   ├── model/
│   │   ├── Donor.java
│   │   ├── BloodStock.java
│   │   ├── BloodRequest.java
│   │   └── BloodDonation.java
│   ├── dao/
│   │   ├── DonorDAO.java
│   │   ├── BloodStockDAO.java
│   │   ├── BloodRequestDAO.java
│   │   └── BloodDonationDAO.java
│   └── ui/
│       ├── MainFrame.java      ← Entry point
│       ├── DashboardPanel.java
│       ├── DonorsPanel.java
│       ├── StockPanel.java
│       ├── RequestsPanel.java
│       └── DonationsPanel.java
└── run.bat                    ← Windows: double-click to compile & run
```

---

## ⚙️ Setup & Run

### Prerequisites
- Java 17 JDK → [Download](https://adoptium.net/temurin/releases/)
- MySQL 8 → [Download](https://dev.mysql.com/downloads/installer/)
- MySQL Connector/J → [Download](https://dev.mysql.com/downloads/connector/j/)

### Steps

**1. Clone the repository**
```bash
git clone https://github.com/YOUR_USERNAME/bloodbank-management-system.git
cd bloodbank-management-system
```

**2. Set up the database**
```sql
mysql -u root -p
source database/bloodbank.sql
```

**3. Add JDBC driver**
- Download `mysql-connector-j-8.x.jar` from the link above
- Rename it to `mysql-connector-j.jar`
- Place it in the `lib/` folder

**4. Set your MySQL password**

Open `src/com/bloodbank/db/DBConnection.java` and update:
```java
private static final String DB_PASSWORD = "your_password_here";
```

**5. Run the app**
```
Double-click run.bat
```
Or from terminal:
```bash
javac -cp "lib/mysql-connector-j.jar" -d out -sourcepath src src/com/bloodbank/ui/MainFrame.java
java -cp "out;lib/mysql-connector-j.jar" com.bloodbank.ui.MainFrame
```

---

## 🗄️ Database Schema

```sql
blood_groups    -- 8 blood types (A+, A-, B+, B-, O+, O-, AB+, AB-)
donors          -- donor personal and medical info
blood_stock     -- units available per blood group
blood_requests  -- patient blood requests with status
blood_donations -- donation history linked to donors
```

---

## 👤 Author

**Owais**  
📧 Feel free to connect on [LinkedIn](https://linkedin.com)

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).
