/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.ems_final.Controllers;

import com.mycompany.ems_final.App;
import com.mycompany.ems_final.Utils.DBConnection;
import com.mycompany.ems_final.models.EventModel;
import com.mycompany.ems_final.models.FeedbackViewModel;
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
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * FXML Controller class
 *
 * @author Ketan Pawan Todi
 */
public class View_feedback_adminController implements Initializable {

    private ObservableList<FeedbackViewModel> feedbackList = FXCollections.observableArrayList();

    @FXML
    private TableColumn<UserModel, String> studentName;
    @FXML
    private TableColumn<UserModel, String> studentEmail;
    @FXML
    private TableColumn<UserModel, String> studentPhone;
    @FXML
    private TableColumn<EventModel, String> EventName;
    @FXML
    private TableColumn<FeedbackViewModel, String> CollegeName;
    @FXML
    private TableColumn<FeedbackViewModel, String> FeedbackTitle;
    @FXML
    private TableColumn<FeedbackViewModel, String> FeedbackDesc;
    @FXML
    private TableColumn<FeedbackViewModel, String> FeedbackDate;
    @FXML
    private TableView<FeedbackViewModel> FeedbackTable;
    @FXML
    private Button HomePageBackButton;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        studentName.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        studentEmail.setCellValueFactory(new PropertyValueFactory<>("studentEmail"));
        studentPhone.setCellValueFactory(new PropertyValueFactory<>("studentPhone"));
        EventName.setCellValueFactory(new PropertyValueFactory<>("eventName"));
        CollegeName.setCellValueFactory(new PropertyValueFactory<>("college"));
        FeedbackTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        FeedbackDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        FeedbackDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        FeedbackTable.setItems(feedbackList);
        fetchFeedbacks();

    }

    private void fetchFeedbacks() {
        feedbackList.clear();
        String query = "SELECT "
                + "f.id AS feedback_id,"
                + "u.name AS student_name,"
                + "u.email AS student_email,"
                + "u.phone AS student_phone,"
                + "e.name AS event_name,"
                + "ser.college AS college,"
                + "f.title AS feedback_title,"
                + "f.description AS feedback_description,"
                + "f.date AS feedback_date "
                + "FROM feedback f "
                + "JOIN user u ON f.student_id = u.id "
                + "JOIN event_registration e ON f.event_id = e.id "
                + "LEFT JOIN student_event_registration ser "
                + "ON f.student_id = ser.student_id AND f.event_id = ser.event_id "
                + "ORDER BY f.date DESC;";

        try (Connection conn = DBConnection.getEMSConnection(); PreparedStatement stmt = conn.prepareStatement(query); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                FeedbackViewModel fb = new FeedbackViewModel(
                        rs.getString("student_name"),
                        rs.getString("student_email"),
                        rs.getString("student_phone"),
                        rs.getString("event_name"),
                        rs.getString("college"),
                        rs.getString("feedback_title"),
                        rs.getString("feedback_description"),
                        rs.getString("feedback_date")
                );
                feedbackList.add(fb);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @FXML
    private void HandlleHomePageBackButton(ActionEvent event) throws IOException {
        App.changeScene("Views/admin_home");
    }
}
