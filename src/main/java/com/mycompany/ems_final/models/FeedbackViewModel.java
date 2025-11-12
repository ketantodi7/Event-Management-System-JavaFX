/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ems_final.models;

/**
 *
 * @author Ketan Pawan Todi
 */
public class FeedbackViewModel {
        private String studentName;
        private String studentEmail;
        private String studentPhone;
        private String eventName;
        private String college;
        private String title;
        private String description;
        private String date;

        public FeedbackViewModel(String studentName, String studentEmail, String studentPhone,
                                 String eventName, String college, String title, String description, String date) {
            this.studentName = studentName;
            this.studentEmail = studentEmail;
            this.studentPhone = studentPhone;
            this.eventName = eventName;
            this.college = college;
            this.title = title;
            this.description = description;
            this.date = date;
        }

        // Getters for PropertyValueFactory
        public String getStudentName() { return studentName; }
        public String getStudentEmail() { return studentEmail; }
        public String getStudentPhone() { return studentPhone; }
        public String getEventName() { return eventName; }
        public String getCollege() { return college; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getDate() { return date; }
    
}
