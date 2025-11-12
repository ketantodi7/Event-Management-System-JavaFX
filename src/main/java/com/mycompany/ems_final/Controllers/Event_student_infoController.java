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
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * FXML Controller class
 *
 * @author Ketan Pawan Todi
 */
public class Event_student_infoController implements Initializable {

    private int currentStudentId;
    private int currentEventId;

    private ObservableList<EventModel> eventData = FXCollections.observableArrayList();

    @FXML
    private TableColumn<EventModel, String> event_name;
    @FXML
    private TableColumn<EventModel, String> event_desc;
    @FXML
    private TableColumn<EventModel, String> event_type;
    @FXML
    private TableColumn<EventModel, String> event_fees;
    @FXML
    private TableColumn<EventModel, String> event_start;
    @FXML
    private TableColumn<EventModel, String> event_end;
    @FXML
    private TextField upStudent_name;
    @FXML
    private TextField upStudent_email;
    @FXML
    private TextField upStudent_phone_number;
    @FXML
    private TextField upStudent_class;
    @FXML
    private TextField upStudent_div;
    @FXML
    private TextField student_college;
    @FXML
    private TextField upStudent_rollNo;
    @FXML
    private TextField upStudent_branch;
    @FXML
    private Button UpUserHomeButton;
    @FXML
    private Button studentUpdateButton;
    @FXML
    private TextField upStudent_eventType;
    @FXML
    private TableView<EventModel> event_Table;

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

        event_name.setCellValueFactory(new PropertyValueFactory<>("name"));
        event_desc.setCellValueFactory(new PropertyValueFactory<>("description"));
        event_type.setCellValueFactory(new PropertyValueFactory<>("type"));
        event_fees.setCellValueFactory(new PropertyValueFactory<>("fees"));
        event_start.setCellValueFactory(new PropertyValueFactory<>("start"));
        event_end.setCellValueFactory(new PropertyValueFactory<>("end"));

        eventData.add(currentEvent);
        event_Table.setItems(eventData);

        upStudent_name.setText(currentUser.getName());
        upStudent_email.setText(currentUser.getEmail());
        upStudent_phone_number.setText(currentUser.getPhone());
        upStudent_eventType.setText(currentEvent.getType());

        fetchRegistrationData();
        if (currentEvent.getEnd().compareTo(java.time.LocalDateTime.now().toString()) < 0) {
            disableAllInputFields();
        }

    }

    private void disableAllInputFields() {
        upStudent_name.setDisable(true);
        upStudent_email.setDisable(true);
        upStudent_phone_number.setDisable(true);
        upStudent_class.setDisable(true);
        upStudent_div.setDisable(true);
        student_college.setDisable(true);
        upStudent_rollNo.setDisable(true);
        upStudent_branch.setDisable(true);
        upStudent_eventType.setDisable(true);
        studentUpdateButton.setDisable(true);
    }

    @FXML
    private void HandleUserHomeUpdateButton(ActionEvent event) throws IOException {
        App.changeScene("Views/home");
    }

    private void fetchRegistrationData() {
        String query = "SELECT * FROM student_event_registration WHERE student_id = ? AND event_id = ?";
        try (Connection conn = DBConnection.getEMSConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, currentStudentId);
            stmt.setInt(2, currentEventId);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                upStudent_class.setText(rs.getString("class"));
                upStudent_div.setText(rs.getString("div_section"));
                student_college.setText(rs.getString("college"));
                upStudent_rollNo.setText(String.valueOf(rs.getInt("roll_no")));
                upStudent_branch.setText(rs.getString("branch"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            ShowAlert.showAlert(Alert.AlertType.ERROR, "Error", "Failed to load registration data.");
        }
    }

    @FXML
    private void HandleUpdateStudentEvent(ActionEvent event) {
        String query = "UPDATE student_event_registration SET "
                + "class=?, div_section=?, college=?, roll_no=?, branch=? "
                + "WHERE student_id=? AND event_id=?";

        try (Connection conn = DBConnection.getEMSConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, upStudent_class.getText());
            stmt.setString(2, upStudent_div.getText());
            stmt.setString(3, student_college.getText());
            stmt.setInt(4, Integer.parseInt(upStudent_rollNo.getText()));
            stmt.setString(5, upStudent_branch.getText());
            stmt.setInt(6, currentStudentId);
            stmt.setInt(7, currentEventId);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                ShowAlert.showAlert(Alert.AlertType.INFORMATION, "Success", "Student event info updated successfully!");
                App.changeScene("Views/home");
            } else {
                ShowAlert.showAlert(Alert.AlertType.WARNING, "Warning", "No data found to update!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            ShowAlert.showAlert(Alert.AlertType.ERROR, "Error", "Failed to update registration details.");
        }
    }

}
