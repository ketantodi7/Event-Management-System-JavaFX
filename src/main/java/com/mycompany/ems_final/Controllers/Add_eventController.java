/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.ems_final.Controllers;

import com.mycompany.ems_final.App;
import com.mycompany.ems_final.Utils.DBConnection;
import com.mycompany.ems_final.Utils.ShowAlert;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

/**
 * FXML Controller class
 *
 * @author Ketan Pawan Todi
 */
public class Add_eventController implements Initializable {

    @FXML
    private TextField EventName;
    @FXML
    private DatePicker EventEnd;
    @FXML
    private DatePicker EventStart;
    @FXML
    private TextField EventType;
    @FXML
    private TextField EventFees;
    @FXML
    private TextField EventDesc;
    @FXML
    private Button HomeButton;
    @FXML
    private Button AddEventButton;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
          EventStart.setDayCellFactory(picker -> new DateCell() {
        @Override
        public void updateItem(LocalDate date, boolean empty) {
            super.updateItem(date, empty);
            if (date.isBefore(LocalDate.now())) {
                setDisable(true);
                setStyle("-fx-background-color: #cccccc;");
            }
        }
    });

    // Disallow end date before today or before start date
    EventEnd.setDayCellFactory(picker -> new DateCell() {
        @Override
        public void updateItem(LocalDate date, boolean empty) {
            super.updateItem(date, empty);
            if (date.isBefore(EventStart.getValue() != null ? EventStart.getValue() : LocalDate.now())) {
                setDisable(true);
                setStyle("-fx-background-color: #cccccc;");
            }
        }
    });
    }

    @FXML
    private void handleAdminHomeBackButton(ActionEvent event) throws IOException {
        App.changeScene("Views/admin_home");
    }

    @FXML
    private void handleAddEventButton(ActionEvent event) {
        if (event.getSource() == AddEventButton) {
            String name = EventName.getText().trim();
            String desc = EventDesc.getText().trim();
            String fees = EventFees.getText().trim();
            String type = EventType.getText().trim();
            LocalDate start = EventStart.getValue();
            LocalDate end = EventEnd.getValue();

            if (name.isEmpty() || desc.isEmpty() || fees.isEmpty() || type.isEmpty() || start == null || end == null) {
                ShowAlert.showAlert(Alert.AlertType.WARNING, "Validation Error", "All fields are required!");
                return;
            }

            // Database Function to Add Events
            try (Connection conn = DBConnection.getEMSConnection()) {
                String query = "INSERT INTO event_registration (name, description, fees, event_type, event_start, event_end) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, name);
                stmt.setString(2, desc);
                stmt.setString(3, fees);
                stmt.setString(4, type);
                stmt.setDate(5, java.sql.Date.valueOf(start));
                stmt.setDate(6, java.sql.Date.valueOf(end));

                int rowsInserted = stmt.executeUpdate();

                if (rowsInserted > 0) {
                    ShowAlert.showAlert(Alert.AlertType.INFORMATION, "Success", "Event Added successfully!");
                    // ✅ 3. Redirect to login screen
                    App.changeScene("Views/admin_home");
                } else {
                    ShowAlert.showAlert(Alert.AlertType.ERROR, "Error", "Adding Event failed. Please try again.");
                }

            } catch (SQLException | IOException e) {
                e.printStackTrace();
                ShowAlert.showAlert(Alert.AlertType.ERROR, "Database Error", "Could not add event: " + e.getMessage());
            }

        }

    }

}
