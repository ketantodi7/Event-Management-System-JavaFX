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
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * FXML Controller class
 *
 * @author Ketan Pawan Todi
 */
public class Update_feedbackController implements Initializable {

    private int currentStudentId;
    private int currentEventId;

    @FXML
    private TextField upFeedbackTitle;
    @FXML
    private TextArea upFeedbackDesc;
    @FXML
    private Button UpdateFeedbackButton;
    @FXML
    private Button upHomeButton;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        UserSession currentSession = UserSession.getInstance();
        UserModel currentUser = currentSession.getCurrentUser();
        EventModel currentEvent = currentSession.getSelectedEvent();
        currentEventId = currentEvent.getId();
        currentStudentId = currentUser.getId();
        loadExistingFeedback();

    }

    private void loadExistingFeedback() {
        String query = "SELECT title, description FROM feedback WHERE student_id = ? AND event_id = ?";

        try (Connection conn = DBConnection.getEMSConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, currentStudentId);
            stmt.setInt(2, currentEventId);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                upFeedbackTitle.setText(rs.getString("title"));
                upFeedbackDesc.setText(rs.getString("description"));
            } else {
                ShowAlert.showAlert(Alert.AlertType.ERROR, "Error", "No existing feedback found for this event!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            ShowAlert.showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to fetch existing feedback.");
        }
    }

    @FXML
    private void HandleUpdateFeedbackButton(ActionEvent event) {

        String newTitle = upFeedbackTitle.getText().trim();
        String newDesc = upFeedbackDesc.getText().trim();

        if (newTitle.isEmpty() || newDesc.isEmpty()) {
            ShowAlert.showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill in both title and description.");
            return;
        }

        String updateQuery = "UPDATE feedback SET title = ?, description = ?, date = NOW() WHERE student_id = ? AND event_id = ?";

        try (Connection conn = DBConnection.getEMSConnection(); PreparedStatement stmt = conn.prepareStatement(updateQuery)) {

            stmt.setString(1, newTitle);
            stmt.setString(2, newDesc);
            stmt.setInt(3, currentStudentId);
            stmt.setInt(4, currentEventId);

            int rows = stmt.executeUpdate();

            if (rows > 0) {
                ShowAlert.showAlert(Alert.AlertType.INFORMATION, "Success", "Feedback updated successfully!");
                App.changeScene("Views/home");
            } else {
                ShowAlert.showAlert(Alert.AlertType.ERROR, "Error", "Failed to update feedback. Try again.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            ShowAlert.showAlert(Alert.AlertType.ERROR, "Database Error", "Error updating feedback.");
        }
    }

    @FXML
    private void HandleUpdateHomeButton(ActionEvent event) {
        try {
            App.changeScene("Views/home");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
