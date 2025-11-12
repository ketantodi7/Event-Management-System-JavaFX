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
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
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
public class Update_eventController implements Initializable {

    private int updateid;

    @FXML
    private TextField updateEventName;
    @FXML
    private TextField updateEventType;
    @FXML
    private TextField updateEventFees;
    @FXML
    private TextField updateEventDesc;
    @FXML
    private Button HomeButtonUpdate;
    @FXML
    private Button UpdateEventButton;
    @FXML
    private DatePicker updateEventStart;
    @FXML
    private DatePicker updateEventEnd;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
//        UserSession EventDetails = UserSession.getInstance().getUpdateEventDetails();
        EventModel EventDetails = UserSession.getInstance().getUpdateEventDetails();
        updateid = EventDetails.getId();
        updateEventName.setText(EventDetails.getName());
        updateEventDesc.setText(EventDetails.getDescription());
        updateEventFees.setText(EventDetails.getFees());
        updateEventType.setText(EventDetails.getType());
        updateEventStart.setValue(LocalDate.parse(EventDetails.getStart()));
        updateEventEnd.setValue(LocalDate.parse(EventDetails.getEnd()));

        updateEventStart.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date.isBefore(LocalDate.parse(EventDetails.getStart()))) {
                    setDisable(true);
                    setStyle("-fx-background-color: #cccccc;");
                }
            }
        });

        // Disallow end date before today or before start date
        updateEventEnd.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date.isBefore(updateEventStart.getValue() != null ? updateEventStart.getValue() : LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #cccccc;");
                }
            }
        });
    }

    @FXML
    private void handleUpdateAdminHomeBackButton(ActionEvent event) throws IOException {
        App.changeScene("Views/admin_home");
    }

    @FXML
    private void handleUpdateEventButton(ActionEvent event) throws SQLException {
        try (Connection conn = DBConnection.getEMSConnection()) {
            String query = "UPDATE event_registration SET name = ?, description = ?, fees = ?, event_type = ?, event_start = ?, event_end = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, updateEventName.getText().trim());
            stmt.setString(2, updateEventDesc.getText().trim());
            stmt.setString(3, updateEventFees.getText().trim());
            stmt.setString(4, updateEventType.getText().trim());
            stmt.setDate(5, java.sql.Date.valueOf(updateEventStart.getValue()));
            stmt.setDate(6, java.sql.Date.valueOf(updateEventEnd.getValue()));
            stmt.setInt(7, updateid);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                ShowAlert.showAlert(Alert.AlertType.INFORMATION, "Success", "Event updated successfully!");
                App.changeScene("Views/admin_home"); // go back after update
            }

        } catch (IOException e) {
            e.printStackTrace();
            ShowAlert.showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

}
