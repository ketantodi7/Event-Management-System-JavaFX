/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ems_final.Utils;

import java.sql.*;

/**
 *
 * @author Ketan Pawan Todi
 */
public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    private static Connection conn = null;
    private static Connection EMSconn = null;

    public static Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Database Connected");

        }
        return conn;
    }

    public static Connection getEMSConnection() throws SQLException {
        String emsURL = "jdbc:mysql://localhost:3306/ems";
        return EMSconn = DriverManager.getConnection(emsURL, USER, PASSWORD);
    }

    public static void setupDatabase() throws SQLException {
        try {
            System.out.println("Setting up database...");
            getConnection();
            Statement stmt = conn.createStatement();

            stmt.executeUpdate(CreateDatabase);
            System.out.println("Database 'ems' created or already exists.");

        } catch (SQLException e) {
            System.out.println("Error creating database: " + e.getMessage());
            return;
        }

        try {
            getEMSConnection();
            Statement stmt = EMSconn.createStatement();
            stmt.executeUpdate(UserTable);
            System.out.println("Table 'user' ready.");

            stmt.executeUpdate(EventTable);
            System.out.println("Table 'event_registration' ready.");

            stmt.executeUpdate(StudentEventRegistrationTable);
            System.out.println("Table 'student_event_registration' ready.");

            stmt.executeUpdate(FeedbackTable);
            System.out.println("Table 'feedback' ready.");
            
            addDefaultAdmin();

            System.out.println("\n All tables created successfully in 'ems' database.");
            conn.close();
            EMSconn.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
        private static void addDefaultAdmin() {
        try {
            String checkAdmin = "SELECT * FROM user WHERE role='admin' AND email='admin@gmail.com'";
            PreparedStatement ps = EMSconn.prepareStatement(checkAdmin);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) { // Admin does not exist
                String insertAdmin = "INSERT INTO user (name, phone, email, password, role) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement psInsert = EMSconn.prepareStatement(insertAdmin);
                psInsert.setString(1, "Admin");                // name
                psInsert.setString(2, "0000000000");           // phone
                psInsert.setString(3, "admin@gmail.com");    // email
                psInsert.setString(4, "admin");                // password
                psInsert.setString(5, "admin");                // role
                psInsert.executeUpdate();
                System.out.println("Default admin added: admin@example.com / admin");
            } else {
                System.out.println("Default admin already exists.");
            }
        } catch (SQLException e) {
            System.out.println("Error adding default admin: " + e.getMessage());
        }
    }

//    Models
    static String CreateDatabase = "CREATE DATABASE IF NOT EXISTS ems";

    static String UserTable = "CREATE TABLE IF NOT EXISTS user ("
            + "id INT AUTO_INCREMENT PRIMARY KEY,"
            + "name VARCHAR(45) NOT NULL,"
            + "phone VARCHAR(45) NOT NULL UNIQUE,"
            + "email VARCHAR(45) NOT NULL UNIQUE,"
            + "password VARCHAR(45) NOT NULL,"
            + "role VARCHAR(45) NOT NULL"
            + ");";

    static String EventTable = "CREATE TABLE IF NOT EXISTS event_registration ("
            + "id INT AUTO_INCREMENT PRIMARY KEY,"
            + "name VARCHAR(45) NOT NULL,"
            + "description VARCHAR(45) NOT NULL,"
            + "event_type VARCHAR(45) NOT NULL,"
            + "fees INT NOT NULL,"
            + "event_start DATETIME NOT NULL,"
            + "event_end DATETIME NOT NULL"
            + ");";

    static String StudentEventRegistrationTable = "CREATE TABLE IF NOT EXISTS student_event_registration ("
            + "id INT AUTO_INCREMENT PRIMARY KEY,"
            + "class VARCHAR(45) NOT NULL,"
            + "div_section VARCHAR(45) NOT NULL,"
            + "college VARCHAR(45) NOT NULL,"
            + "roll_no INT NOT NULL,"
            + "branch VARCHAR(45) NOT NULL,"
            + "student_id INT NOT NULL,"
            + "event_id INT NOT NULL,"
            + "FOREIGN KEY (student_id) REFERENCES user(id),"
            + "FOREIGN KEY (event_id) REFERENCES event_registration(id),"
            + "UNIQUE(student_id, event_id)"
            + ");";

    static String FeedbackTable = "CREATE TABLE IF NOT EXISTS feedback ("
            + "id INT AUTO_INCREMENT PRIMARY KEY,"
            + "student_id INT NOT NULL,"
            + "event_id INT NOT NULL,"
            + "title VARCHAR(100) NOT NULL,"
            + "description TEXT NOT NULL,"
            + "date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
            + "FOREIGN KEY (student_id) REFERENCES user(id),"
            + "FOREIGN KEY (event_id) REFERENCES event_registration(id),"
            + "UNIQUE (student_id, event_id)"
            + ");";
}
