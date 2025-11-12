/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.ems_final.Controllers;

import com.mycompany.ems_final.App;
import com.mycompany.ems_final.Utils.DBConnection;
import com.mycompany.ems_final.Utils.ShowAlert;
import com.mycompany.ems_final.Utils.UserSession;
import com.mycompany.ems_final.models.UserModel;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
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
public class User_profileController implements Initializable {

    private int currentUserId;
    UserSession session;
    UserModel currentUser;

    @FXML
    private TextField userName;
    @FXML
    private TextField userEmail;
    @FXML
    private TextField userPhone;
    @FXML
    private Button HomeBackButton;
    @FXML
    private Button UpdateUserButton;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        session = UserSession.getInstance();
        currentUser = session.getCurrentUser();

        if (currentUser != null) {
            currentUserId = currentUser.getId();
            userName.setText(currentUser.getName());
            userEmail.setText(currentUser.getEmail());
            userPhone.setText(currentUser.getPhone());
        }
    }

    @FXML
    private void HandleHomeBackButton(ActionEvent event) throws IOException {
        App.changeScene("Views/home");
    }

    @FXML
    private void HandleUpdateUserButton(ActionEvent event) throws SQLException {
        String name = userName.getText().trim();
        String email = userEmail.getText().trim();
        String phone = userPhone.getText().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            ShowAlert.showAlert(Alert.AlertType.WARNING, "Missing Data", "Please fill all fields!");
            return;
        }

        String query = "UPDATE user SET name=?, email=?, phone=? WHERE id=?";

        try (Connection conn = DBConnection.getEMSConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, phone);
            stmt.setInt(4, currentUserId);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                // ✅ Update UserSession
                currentUser.setName(name);
                currentUser.setEmail(email);
                currentUser.setPhone(phone);
                session.setCurrentUser(currentUser);

                ShowAlert.showAlert(Alert.AlertType.INFORMATION, "Success", "User profile updated successfully!");

                // Redirect to home
                App.changeScene("Views/home");
            } else {
                ShowAlert.showAlert(Alert.AlertType.ERROR, "Error", "Failed to update user.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            ShowAlert.showAlert(Alert.AlertType.ERROR, "Database Error", "Could not update user. Please try again.");
        }
    }

}
