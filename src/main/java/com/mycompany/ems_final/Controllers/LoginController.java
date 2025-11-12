/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.ems_final.Controllers;

import com.mycompany.ems_final.App;
import com.mycompany.ems_final.Utils.DBConnection;
import com.mycompany.ems_final.Utils.UserSession;
import com.mycompany.ems_final.models.UserModel;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * FXML Controller class
 *
 * @author Ketan Pawan Todi
 */
public class LoginController implements Initializable {

    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtPassword;
    @FXML
    private Button LoginButton;
    @FXML
    private Button RegisterButton;
    @FXML
    private Label statusLabel;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }

    @FXML
    private void HandleUserLogin(ActionEvent event) throws IOException, SQLException {
        if(event.getSource() == LoginButton){
            String email = txtEmail.getText();
            String pass = txtPassword.getText();

        try (Connection conn = DBConnection.getEMSConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT * FROM user WHERE email = ? AND password = ?");
            stmt.setString(1, email);
            stmt.setString(2, pass);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                statusLabel.setText("Login successful!");
                UserModel userModel = new UserModel(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("role")
                );
                    if (userModel.getRole().equalsIgnoreCase("admin")) {
                        App.changeScene("Views/admin_home");
                    } else {
                        UserSession.getInstance().setCurrentUser(userModel);
                        App.changeScene("Views/home");
                    }
                } else {
                    statusLabel.setText("Invalid username or password.");
                }

            }catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setText("Database error occurred.");
        }
        }
        }

        @FXML
        private void HandleRegisterButton
        (ActionEvent event) throws IOException {
            if (event.getSource() == RegisterButton) {
                App.changeScene("Views/registration");
            }
        }
    }
