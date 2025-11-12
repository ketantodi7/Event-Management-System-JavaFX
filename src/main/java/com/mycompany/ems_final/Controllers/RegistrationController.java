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
public class RegistrationController implements Initializable {

    @FXML
    private Button registrationButton;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtPhone;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtPassword;
    @FXML
    private Button loginButton;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }

    @FXML
    private void HandleRegistration(ActionEvent event) {
        if (event.getSource() == registrationButton) {
            String name = txtName.getText().trim();
            String phone = txtPhone.getText().trim();
            String email = txtEmail.getText().trim();
            String password = txtPassword.getText().trim();

            // ✅ 1. Validation
            if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
                ShowAlert.showAlert(Alert.AlertType.WARNING, "Validation Error", "All fields are required!");
                return;
            }

            if (!email.contains("@")) {
                ShowAlert.showAlert(Alert.AlertType.WARNING, "Invalid Email", "Please enter a valid email address!");
                return;
            }

            // ✅ 2. Insert into DB
            try (Connection conn = DBConnection.getEMSConnection()) {
                String query = "INSERT INTO user (name, phone, email, password, role) VALUES (?, ?, ?, ?, 'user')";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, name);
                stmt.setString(2, phone);
                stmt.setString(3, email);
                stmt.setString(4, password);

                int rowsInserted = stmt.executeUpdate();

                if (rowsInserted > 0) {
                    ShowAlert.showAlert(Alert.AlertType.INFORMATION, "Success", "Registration successful!");
                    // ✅ 3. Redirect to login screen
                    App.changeScene("Views/login");
                } else {
                    ShowAlert.showAlert(Alert.AlertType.ERROR, "Error", "Registration failed. Please try again.");
                }

            } catch (SQLException | IOException e) {
                e.printStackTrace();
                ShowAlert.showAlert(Alert.AlertType.ERROR, "Database Error", "Could not register: " + e.getMessage());
            }
        }
    }

    @FXML
    private void HandleLogin(ActionEvent event) throws IOException {
        if (event.getSource() == loginButton) {
            App.changeScene("Views/login");
        }
    }
    

}
