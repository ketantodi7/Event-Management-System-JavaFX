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
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;

/**
 * FXML Controller class
 *
 * @author Ketan Pawan Todi
 */
public class Admin_homeController implements Initializable {

    private ObservableList<EventModel> eventData = FXCollections.observableArrayList();
    ;
    
    @FXML
    private TableColumn<EventModel, String> evtEnd;
    @FXML
    private TableView<EventModel> admin_Event_Table;
    @FXML
    private TableColumn<EventModel, String> evtName;
    @FXML
    private TableColumn<EventModel, String> evtDesc;
    @FXML
    private TableColumn<EventModel, String> evtFees;
    @FXML
    private TableColumn<EventModel, String> evtType;
    @FXML
    private TableColumn<EventModel, String> evtStart;
    @FXML
    private TableColumn<EventModel, Void> deleteEvent;
    @FXML
    private TableColumn<EventModel, Void> updateEvent;
    @FXML
    private Button addNewEvents;
    @FXML
    private Button showFeedback;
    @FXML
    private Button Admin_logout;
    @FXML
    private Button AnalyticsButton;
    @FXML
    private Button AllEventsButton;
    @FXML
    private Button OldEventsButton;
    @FXML
    private Button ThisMonthButton;
    @FXML
    private Label ShowAlertLabel;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        eventData.clear();
        evtName.setCellValueFactory(new PropertyValueFactory<>("name"));
        evtDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        evtFees.setCellValueFactory(new PropertyValueFactory<>("fees"));
        evtType.setCellValueFactory(new PropertyValueFactory<>("type"));
        evtStart.setCellValueFactory(new PropertyValueFactory<>("start"));
        evtEnd.setCellValueFactory(new PropertyValueFactory<>("end"));
        // TODO
//        EventModel eventModel = new EventModel(1, "Tech Talk", "AI Trends", "Free", "Workshop", "2025-01-15", "2025-01-15");
//        eventData.add(eventModel);

// -----------------------Add Update Button with Event Model in it-------------------------------------
        updateEvent.setCellFactory(col -> new TableCell<EventModel, Void>() {
            private final Button updateButton = new Button("Update");

            {
                updateButton.setOnAction(event -> {
                    EventModel selected = getTableView().getItems().get(getIndex());
                    UserSession EventDetails = UserSession.getInstance();
                    EventDetails.setUpdateEventDetails(selected);
                    try {
                        HandleEventsUpdates();
                    } catch (IOException ex) {
                        System.getLogger(Admin_homeController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : updateButton);
            }
        });

        //-------------------Add Delete Button with Event Model in it -----------------------------------------------
        deleteEvent.setCellFactory(col -> new TableCell<EventModel, Void>() {
            private final Button deleteButton = new Button("Delete");

            {
                deleteButton.setOnAction(event -> {
                    int selected = getTableView().getItems().get(getIndex()).getId();
                    String eventName = getTableView().getItems().get(getIndex()).getName();
                    Optional<ButtonType> result = ShowAlert.showConfirmation("Confirm Deletion", "Are you sure? You want to Delete: " + eventName);
                    if (result.isPresent() && result.get() == ButtonType.OK) {
                        HandleEventsDelete(selected);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteButton);
            }
        });

        admin_Event_Table.setItems(eventData);
        loadEventsFromDatabase("");
//        admin_Event_Table.getItems().add(new EventModel(1, "Tech Talk", "AI Trends", "Free", "Workshop", "2025-01-15", "2025-01-15"));
    }

    @FXML
    private void HandleAddEvents(ActionEvent event) throws IOException {
//        EventModel eventModel = new EventModel(1, "Tech Talk", "AI Trends", "Free", "Workshop", "2025-01-15", "2025-01-15");
//        eventData.add(eventModel);
        App.changeScene("Views/add_event");
    }

    @FXML
    private void handleShowFeedback(ActionEvent event) throws IOException {
        App.changeScene("Views/view_feedback_admin");
    }

    private void HandleEventsUpdates() throws IOException {
        App.changeScene("Views/update_event");
    }

    private void HandleEventsDelete(int eventId) {
        String deleteFeedbackQuery = "DELETE FROM feedback WHERE event_id = ?";
        String deleteStudentRegistrationQuery = "DELETE FROM student_event_registration WHERE event_id = ?";
        String deleteEventQuery = "DELETE FROM event_registration WHERE id = ?";

        try (Connection conn = DBConnection.getEMSConnection()) {
            conn.setAutoCommit(false); // start transaction

            try (
                    PreparedStatement feedbackStmt = conn.prepareStatement(deleteFeedbackQuery); PreparedStatement registrationStmt = conn.prepareStatement(deleteStudentRegistrationQuery); PreparedStatement eventStmt = conn.prepareStatement(deleteEventQuery)) {
                // Delete feedback first
                feedbackStmt.setInt(1, eventId);
                feedbackStmt.executeUpdate();

                // Delete student registrations next
                registrationStmt.setInt(1, eventId);
                registrationStmt.executeUpdate();

                // Finally delete the event itself
                eventStmt.setInt(1, eventId);
                int rowsDeleted = eventStmt.executeUpdate();

                if (rowsDeleted > 0) {
                    conn.commit();
                    ShowAlert.showAlert(javafx.scene.control.Alert.AlertType.INFORMATION,
                            "Deleted",
                            "Event and related data deleted successfully.");
                    System.out.println("Deleted event and related data for event ID: " + eventId);

                    eventData.clear();
                    loadEventsFromDatabase("");
                } else {
                    conn.rollback();
                    ShowAlert.showAlert(javafx.scene.control.Alert.AlertType.WARNING,
                            "Warning",
                            "No event found with this ID.");
                }

            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                ShowAlert.showAlert(javafx.scene.control.Alert.AlertType.ERROR,
                        "Error",
                        "Failed to delete event and related data.");
            } finally {
                conn.setAutoCommit(true);
                conn.close();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadEventsFromDatabase(String filter) {
        eventData.clear();
        String query = "SELECT * FROM event_registration ";
        if (filter != null && !filter.isEmpty()) {
            query += "WHERE " + filter + " ";
        } else {
            query += "WHERE event_end > NOW() " + filter + " ";
        }

        query += "ORDER BY event_start ASC";

        try (Connection conn = DBConnection.getEMSConnection(); Statement stmt = conn.createStatement();) {
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                EventModel event = new EventModel(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("fees"),
                        rs.getString("event_type"),
                        rs.getDate("event_start").toString(),
                        rs.getDate("event_end").toString()
                );
                eventData.add(event);
            }

            conn.close();

            admin_Event_Table.refresh();
            System.out.println("✅ Loaded events with filter: " + (filter.isEmpty() ? "All" : filter));

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void HandleAdminLogout(ActionEvent event) throws IOException, SQLException {
        Optional<ButtonType> result = ShowAlert.showConfirmation("Logout", "Are you sure you want to logout?");
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (DBConnection.getEMSConnection() != null) {
                DBConnection.getEMSConnection().close();
            }
            App.changeScene("Views/login");
        }
    }

    @FXML
    private void handleAnalyticsButton(ActionEvent event) throws IOException {
        App.changeScene("Views/admin_analytics");
    }

    @FXML
    private void HandleAllEventsButton(ActionEvent event) {
        loadEventsFromDatabase("");
        ShowAlertLabel.setText("");
    }

    @FXML
    private void HandleOldEventsButton(ActionEvent event) {
        loadEventsFromDatabase("event_end < NOW()");
        ShowAlertLabel.setText("Old Events");
//        ShowAlertLabel.setText("");
    }

    @FXML
    private void HandleThisMonthButton(ActionEvent event) {
        loadEventsFromDatabase("YEAR(event_start) = YEAR(NOW()) AND MONTH(event_start) = MONTH(NOW()) AND event_end > NOW()");
        ShowAlertLabel.setText("Events This Month");
//        ShowAlertLabel.setText("");
    }

}
