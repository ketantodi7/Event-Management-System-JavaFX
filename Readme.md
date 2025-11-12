
# 🎯 Event Management System (JavaFX + MySQL)

## 📘 Overview
The **Event Management System** is a desktop application built using **Core Java**, **JavaFX (Scene Builder)**, and **MySQL**.  
It provides both **Admin** and **User** panels with a **common login interface** — access is role-based, meaning:
- If the entered credentials belong to the **Admin**, the **Admin Dashboard** opens.
- If they belong to a **User**, the **User Dashboard** opens.

The application automatically creates the database and its tables when valid MySQL credentials are provided, ensuring easy setup and zero manual SQL configuration.

---

## 🧩 Features

### 👨‍💼 Admin Panel
- Add, view, and manage events  
- View analytics of event data  
- Read user feedback  
- Sort and filter events by:
  - **Old Events**
  - **This Month’s Events**
  - **All Events**

> **Default Admin Credentials**  
> 📧 **Email:** `admin@gmail.com`  
> 🔐 **Password:** `admin`  

> Note: Admin registration is disabled — only the default admin exists by default.

---

### 👤 User Panel
- Register for available events  
- View, edit, or update registered event details  
- Submit feedback for attended events  
- Sort events by:
  - **This Week’s Events**
  - **This Month’s Events**
  - **All Events**
- Update user profile information

---

## ⚙️ Installation & Setup

### 🧠 Prerequisites
Ensure the following are installed on your system:
- **Java JDK 25** or later  
- **MySQL Server**  
- **Scene Builder** (for FXML UI editing)  
- **IDE**: IntelliJ IDEA / Eclipse / NetBeans  

---

### 🚀 Steps to Run the Project

1. **Clone or Download** this repository:
   ```bash
   git clone https://github.com/ketantodi7/Event-Management-System-JavaFX.git
   ```

2. **Open the project in your preferred IDE.**

3. **Update MySQL credentials**
In the file where the database configuration is defined (e.g., DBConnection.java), update:
```bash 
String username = "your_mysql_username";
String password = "your_mysql_password";
```

4. **Once you run the application:**

- The system will automatically create the database and tables

- A default admin user will be added

5. **Run the project from:**
```bash
Source Packages -> com.mycompany.ems_final -> App.java
```

6. Login credentials:

- Admin Login: admin@gmail.com / admin

- User Login: Create a new account through the user registration page

### 🗃️ Database Information

**The database and all required tables are automatically created at startup.**

- A default admin record is inserted automatically.

- Optionally, a sample SQL schema is available under:

```bash
/database/ems.sql
```
### 🧭 Folder Structure
```bash
ems_final_newLayout/
│
├── Source Packages/
│ ├── <default package>/
│ ├── com.mycompany.ems_final/ # Main package (App entry, DB connection)
│ ├── com.mycompany.ems_final.Controllers/ # Controllers (FXML controllers and logic)
│ ├── com.mycompany.ems_final.Utils/ # Utility classes (DB setup, validation, helpers)
│ └── com.mycompany.ems_final.models/ # Model classes (User, Event, Feedback, etc.)
│
├── Test Packages/ # Unit testing (if any)
│
├── Other Sources/
│ └── src/main/resources/
│ ├── com.mycompany.ems_final.Images/ # Images used in UI
│ ├── com.mycompany.ems_final.Views/ # FXML files (UI screens)
│ └── com.mycompany.ems_final.css/ # Stylesheets for UI
│
├── Dependencies/ # External JARs (JavaFX, MySQL connector, etc.)
│
├── Java Dependencies/ # JavaFX SDK, JDK, etc.
│
└── Project Files/ # IDE project metadata files
```