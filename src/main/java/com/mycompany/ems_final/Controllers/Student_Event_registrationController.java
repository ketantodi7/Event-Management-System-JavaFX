/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.ems_final.Controllers;

import com.mycompany.ems_final.App;
import com.mycompany.ems_final.Utils.DBConnection;
import com.mycompany.ems_final.Utils.ShowAlert;
import com.mycompany.ems_final.Utils.UserSession;
import com.mycompany.ems_final.models.EventModel;
import com.mycompany.ems_final.models.UserModel;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

/**
 * FXML Controller class
 *
 * @author Ketan Pawan Todi
 */
public class Student_Event_registrationController implements Initializable {

    private int currentEventId;
    private int currentStudentId;

    @FXML
    private TextField student_name;
    @FXML
    private TextField student_email;
    @FXML
    private TextField student_phone_number;
    @FXML
    private TextField student_class;
    @FXML
    private TextField student_div;
    @FXML
    private TextField student_college;
    @FXML
    private TextField student_rollNo;
    @FXML
    private TextField student_branch;
    @FXML
    private TextField student_eventName;
    @FXML
    private Button studentRegisterButton;
    @FXML
    private Button UserHomeButton;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        EventModel currentEvent = UserSession.getInstance().getSelectedEvent();
        UserModel currentUser = UserSession.getInstance().getCurrentUser();
        student_name.setText(currentUser.getName());
        student_email.setText(currentUser.getEmail());
        student_phone_number.setText(currentUser.getPhone());
        student_eventName.setText(currentEvent.getType());
        currentEventId = currentEvent.getId();
        currentStudentId = currentUser.getId();
    }

    @FXML
    private void HandleStudentEventRegisteration(ActionEvent event) {

        String studentClass = student_class.getText().trim();
        String div = student_div.getText().trim();
        String college = student_college.getText().trim();
        String branch = student_branch.getText().trim();
        String rollNoStr = student_rollNo.getText().trim();

        // Validation
        if (studentClass.isEmpty() || div.isEmpty() || college.isEmpty() || branch.isEmpty() || rollNoStr.isEmpty()) {
            ShowAlert.showAlert(Alert.AlertType.WARNING, "Validation Error", "All fields are required!");
            return;
        }

        int rollNo;
        try {
            rollNo = Integer.parseInt(rollNoStr);
        } catch (NumberFormatException e) {
            ShowAlert.showAlert(Alert.AlertType.ERROR, "Validation Error", "Roll number must be a valid integer!");
            return;
        }

        String query = "INSERT INTO student_event_registration "
                + "( class, div_section, college, roll_no, branch, student_id, event_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getEMSConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, studentClass);
            stmt.setString(2, div);
            stmt.setString(3, college);
            stmt.setInt(4, rollNo); // integer field
            stmt.setString(5, branch);
            stmt.setInt(6, currentStudentId); // from UserSession
            stmt.setInt(7, currentEventId);   // from selected event

            int rowsInserted = stmt.executeUpdate();
            if (rowsInserted > 0) {
                ShowAlert.showAlert(Alert.AlertType.INFORMATION, "Success", "You have registered for the event successfully!");
                App.changeScene("Views/home"); // go back to home
            }

        } catch (Exception e) {
            e.printStackTrace();
            ShowAlert.showAlert(Alert.AlertType.ERROR, "Database Error", "Could not register for the event.\n" + e.getMessage());
        }
    }

    @FXML
    private void HandleUserHomeButton(ActionEvent event) throws IOException {
        App.changeScene("Views/home");
    }

}
