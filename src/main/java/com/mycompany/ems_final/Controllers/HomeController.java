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

/**
 * FXML Controller class
 *
 * @author Ketan Pawan Todi
 */
public class HomeController implements Initializable {

    private ObservableList<EventModel> events = FXCollections.observableArrayList();
    private int studentId = UserSession.getInstance().getCurrentUser().getId();

    @FXML
    private TableColumn<EventModel, String> Event_Name;
    @FXML
    private TableColumn<EventModel, String> Event_Description;
    @FXML
    private TableColumn<EventModel, String> Event_Fees;
    @FXML
    private TableColumn<EventModel, String> Event_Type;
    @FXML
    private TableColumn<EventModel, String> Event_Start;
    @FXML
    private TableColumn<EventModel, String> Event_End;
    @FXML
    private TableColumn<EventModel, Void> EventRegisterButton;
    @FXML
    private Button UserProfileButton;
    @FXML
    private TableView<EventModel> EventsTable;
    @FXML
    private TableColumn<EventModel, Void> EventFeedbackButton;
    @FXML
    private TableColumn<EventModel, Void> EventInfoButton;
    @FXML
    private Label UserNameTitle;
    @FXML
    private Button logoutButton;
    @FXML
    private Button SortByMonthButton;
    @FXML
    private Button SortByWeekButton;
    @FXML
    private Button OldEventsButton;
    @FXML
    private Button ResetButton;
    @FXML
    private Label EventTitleLabel;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        UserNameTitle.setText("Hello " + UserSession.getInstance().getCurrentUser().getName());
        events.clear();
        Event_Name.setCellValueFactory(new PropertyValueFactory<>("name"));
        Event_Description.setCellValueFactory(new PropertyValueFactory<>("description"));
        Event_Fees.setCellValueFactory(new PropertyValueFactory<>("fees"));
        Event_Type.setCellValueFactory(new PropertyValueFactory<>("type"));
        Event_Start.setCellValueFactory(new PropertyValueFactory<>("start"));
        Event_End.setCellValueFactory(new PropertyValueFactory<>("end"));

        //-------------------Add Delete Button with Event Model in it -----------------------------------------------
        EventRegisterButton.setCellFactory(col -> new TableCell<EventModel, Void>() {
            private final Button EventRegisterButton = new Button("Register");
            private final Button EventDeRegisterButton = new Button("Unregister");

            {
                EventRegisterButton.setOnAction(event -> {
                    EventModel RegisterSelected = getTableView().getItems().get(getIndex());
//                    String eventName = getTableView().getItems().get(getIndex()).getName();
                    UserSession.getInstance().setSelectedEvent(RegisterSelected);
                    try {
                        HandleEventRegistration();
                    } catch (IOException ex) {
                        System.getLogger(HomeController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    }
                });
            }

            {
                EventDeRegisterButton.setOnAction(event -> {
                    EventModel deRegisterSelected = getTableView().getItems().get(getIndex());
                    String eventName = getTableView().getItems().get(getIndex()).getName();
                    Optional<ButtonType> result = ShowAlert.showConfirmation("Confirm Deletion", "you really want to unregister from " + eventName);
                    if (result.isPresent() && result.get() == ButtonType.OK) {
                        HandleUnRegisterEvent(deRegisterSelected);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }

                EventModel setRegistrationButton = getTableView().getItems().get(getIndex());

                boolean isPastEvent = false;
                try {
                    java.time.LocalDate eventEnd = java.time.LocalDate.parse(setRegistrationButton.getEnd());
                    isPastEvent = eventEnd.isBefore(java.time.LocalDate.now());

                } catch (Exception e) {
                    e.printStackTrace();
                }

                if (isPastEvent) {
                    // Past event → disable both buttons
                    Button disabledBtn = new Button("Closed");
                    disabledBtn.setDisable(true);
                    setGraphic(disabledBtn);
                } else if (setRegistrationButton.isRegistered()) {
                    EventDeRegisterButton.setText("UnRegister");
//                    EventRegisterButton.setDisable(true);
                    setGraphic(EventDeRegisterButton);
                } else {
                    EventRegisterButton.setText("Register");
//                    EventRegisterButton.setDisable(false);
                    setGraphic(EventRegisterButton);
                }
            }

        });

        //FeedbackButton
        EventFeedbackButton.setCellFactory(col -> new TableCell<EventModel, Void>() {
            private final Button feedbackBtn = new Button("Feedback");
            private final Button updateFeedbackBtn = new Button("UpdateFeedback");

            {
                feedbackBtn.setOnAction(event -> {
                    EventModel selectedEvent = getTableView().getItems().get(getIndex());
                    UserSession.getInstance().setSelectedEvent(selectedEvent);
                    try {
                        App.changeScene("Views/add_feedback");
                    } catch (IOException ex) {
                        System.getLogger(HomeController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    }
                });
            }

            {
                updateFeedbackBtn.setOnAction(event -> {
                    EventModel selectedEvent = getTableView().getItems().get(getIndex());
                    UserSession.getInstance().setSelectedEvent(selectedEvent);
                    try {
                        App.changeScene("Views/update_feedback");
                    } catch (IOException ex) {
                        System.getLogger(HomeController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    }
//            try {
//                // Open Feedback Form
//                App.changeScene("Views/student_feedback_form"); 
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }

                EventModel event = getTableView().getItems().get(getIndex());
                if (event.isRegistered()) {
                    // check if feedback exists for this student and event
                    boolean hasFeedback = checkFeedbackExists(event.getId());
                    if (hasFeedback) {
                        updateFeedbackBtn.setText("Update Feedback");
                        updateFeedbackBtn.setDisable(false);
                        setGraphic(updateFeedbackBtn);
                    } else {
                        feedbackBtn.setText("Give Feedback");
                        feedbackBtn.setDisable(false);
                        setGraphic(feedbackBtn);
                    }
                } else {
                    feedbackBtn.setText("Please Register");
                    feedbackBtn.setDisable(true); // can't give feedback if not registered
                    setGraphic(feedbackBtn);
                }
            }
        });

        // Info Button
        EventInfoButton.setCellFactory(col -> new TableCell<EventModel, Void>() {
            private final Button informationBtn = new Button("Information");

            {
                informationBtn.setOnAction(event -> {
                    EventModel selectedEvent = getTableView().getItems().get(getIndex());
                    UserSession.getInstance().setSelectedEvent(selectedEvent);
                    try {
                        App.changeScene("Views/event_student_info");
                    } catch (IOException ex) {
                        System.getLogger(HomeController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }

                EventModel event = getTableView().getItems().get(getIndex());
                if (event.isRegistered()) {
                    // check if student registration of the event exists for this student and event
                    informationBtn.setText("More Info");
                    informationBtn.setDisable(false);
                    setGraphic(informationBtn);
                } else {
                    informationBtn.setText("No Info");
                    informationBtn.setDisable(true); // can't give feedback if not registered
                    setGraphic(informationBtn);
                }
            }
        });

        EventsTable.setItems(events);

        fetchEvents("");

    }

    @FXML
    private void HandleUserProfile(ActionEvent event) throws IOException {
        App.changeScene("Views/user_profile");
    }

    private void HandleEventRegistration() throws IOException {
        App.changeScene("Views/student_event_registration");

    }

    private void HandleUnRegisterEvent(EventModel deRegisterSelectedEvent) {
        String deleteRegistrationQuery = "DELETE FROM student_event_registration WHERE student_id = ? AND event_id = ?";
        String deleteFeedbackQuery = "DELETE FROM feedback WHERE student_id = ? AND event_id = ?";

        try (Connection conn = DBConnection.getEMSConnection()) {
            // Turn off auto-commit so we can handle both deletions atomically
            conn.setAutoCommit(false);

            // 1️⃣ Delete from student_event_registration
            try (PreparedStatement stmt1 = conn.prepareStatement(deleteRegistrationQuery)) {
                stmt1.setInt(1, studentId);
                stmt1.setInt(2, deRegisterSelectedEvent.getId());
                int rowsDeleted = stmt1.executeUpdate();

                if (rowsDeleted > 0) {
                    System.out.println("✅ Successfully unregistered from event ID: " + deRegisterSelectedEvent.getName());

                    // 2️⃣ Now delete feedback (if any exists)
                    try (PreparedStatement stmt2 = conn.prepareStatement(deleteFeedbackQuery)) {
                        stmt2.setInt(1, studentId);
                        stmt2.setInt(2, deRegisterSelectedEvent.getId());
                        int feedbackDeleted = stmt2.executeUpdate();

                        if (feedbackDeleted > 0) {
                            System.out.println("🗑️ Deleted feedback for this event as well.");
                        } else {
                            System.out.println("ℹ️ No feedback found for this event.");
                        }
                    }

                    // ✅ Commit both deletions
                    conn.commit();

                    // 3️⃣ Update the UI state
                    for (EventModel event : events) {
                        if (event.getId() == deRegisterSelectedEvent.getId()) {
                            event.setRegistered(false);
                            break;
                        }
                    }
                    EventsTable.refresh();
                } else {
                    System.out.println("⚠️ No registration found for this student in the event.");
                }

            } catch (Exception ex) {
                conn.rollback(); // Rollback in case of error
                ex.printStackTrace();
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean checkFeedbackExists(int eventId) {
        String query = "SELECT id FROM feedback WHERE student_id = ? AND event_id = ?";
        try (Connection conn = DBConnection.getEMSConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, studentId);
            stmt.setInt(2, eventId);

            ResultSet rs = stmt.executeQuery();
            return rs.next(); // if there’s a row, feedback exists

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private void fetchEvents(String Filterquery) {
//        int studentId = UserSession.getInstance().getCurrentUser().getId();
        events.clear();
        String query
                = "SELECT e.*, "
                + "       CASE "
                + "           WHEN s.student_id IS NOT NULL THEN 1 "
                + "           ELSE 0 "
                + "       END AS is_registered "
                + "FROM event_registration e "
                + "LEFT JOIN student_event_registration s "
                + "ON e.id = s.event_id AND s.student_id = ? "
                + "WHERE e.event_end >= NOW()";

        if (Filterquery != null && !Filterquery.isEmpty()) {
            query += " AND " + Filterquery + " ";
        }

        // Always sort by start date ascending
        query += "ORDER BY e.event_start ASC";

        try (Connection conn = DBConnection.getEMSConnection(); PreparedStatement stmt = conn.prepareStatement(query);) {

            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                EventModel newEvent = new EventModel(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("fees"),
                        rs.getString("event_type"),
                        rs.getDate("event_start").toString(),
                        rs.getDate("event_end").toString()
                );

                newEvent.setRegistered(rs.getInt("is_registered") == 1);
                System.out.println("working");
                events.add(newEvent);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @FXML
    private void HandleLogoutButton(ActionEvent event) throws IOException, SQLException {
        Optional<ButtonType> result = ShowAlert.showConfirmation("Logout", "Are you sure you want to logout?");
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (DBConnection.getEMSConnection() != null) {
                DBConnection.getEMSConnection().close();
            }
            App.changeScene("Views/login");
        }
    }

    @FXML
    private void HandleSortByMonthButton(ActionEvent event) {
        String monthFilter = "YEAR(e.event_start) = YEAR(NOW()) AND MONTH(e.event_start) = MONTH(NOW())";
        fetchEvents(monthFilter);
        EventTitleLabel.setText("Events This Months!");
    }

    @FXML
    private void HandleSortByWeekButton(ActionEvent event) {
        String weekFilter = "YEARWEEK(e.event_start, 1) = YEARWEEK(NOW(), 1)";
        fetchEvents(weekFilter);
        EventTitleLabel.setText("Events This Week!");

    }

    @FXML
    private void HandleOldEventsButton(ActionEvent event) {
        events.clear();

        String query
                = "SELECT e.*, "
                + "       CASE WHEN s.student_id IS NOT NULL THEN 1 ELSE 0 END AS is_registered "
                + "FROM event_registration e "
                + "LEFT JOIN student_event_registration s "
                + "       ON e.id = s.event_id AND s.student_id = ? "
                + "WHERE e.event_end < NOW() "
                + "ORDER BY e.event_start ASC";

        try (Connection conn = DBConnection.getEMSConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                EventModel newEvent = new EventModel(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("fees"),
                        rs.getString("event_type"),
                        rs.getDate("event_start").toString(),
                        rs.getDate("event_end").toString()
                );

                newEvent.setRegistered(rs.getInt("is_registered") == 1);
                events.add(newEvent);
            }

            EventsTable.refresh();
            EventTitleLabel.setText("Old Events!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void HandleResetButton(ActionEvent event) {
        fetchEvents("");
        EventTitleLabel.setText("Available Events");

    }
}
