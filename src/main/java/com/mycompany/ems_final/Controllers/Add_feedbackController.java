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
public class Add_feedbackController implements Initializable {

    private int currentStudentId;
    private int currentEventId;

    @FXML
    private TextField FeedbackTitle;
    @FXML
    private TextArea FeedbackDesc;
    @FXML
    private Button FeedbackButton;
    @FXML
    private Button HomeButton;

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

    }

    @FXML
    private void HandleHomeButton(ActionEvent event) throws IOException {
        App.changeScene("Views/home");
    }

    @FXML
    private void HandleAddFeedbackButton(ActionEvent event) {
        String title = FeedbackTitle.getText().trim();
        String description = FeedbackDesc.getText().trim();

        // ✅ Validation
        if (title.isEmpty() || description.isEmpty()) {
            ShowAlert.showAlert(Alert.AlertType.WARNING, "Validation Error", "Please fill in all fields!");
            return;
        }

        // ✅ SQL Query — insert or update if already exists
        String query = "INSERT INTO feedback (student_id, event_id, title, description) "
                + "VALUES (?, ?, ?, ?); ";
        try (Connection conn = DBConnection.getEMSConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, currentStudentId);
            stmt.setInt(2, currentEventId);
            stmt.setString(3, title);
            stmt.setString(4, description);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ShowAlert.showAlert(Alert.AlertType.INFORMATION, "Success", "Feedback saved successfully!");
                App.changeScene("Views/home");
            }

        } catch (Exception e) {
            e.printStackTrace();
            ShowAlert.showAlert(Alert.AlertType.ERROR, "Error", "Something went wrong while saving feedback!");
        }
    }

}
