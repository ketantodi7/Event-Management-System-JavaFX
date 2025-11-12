/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.ems_final.Controllers;

import com.mycompany.ems_final.App;
import com.mycompany.ems_final.Utils.DBConnection;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 * FXML Controller class
 *
 * @author Ketan Pawan Todi
 */
public class Admin_analyticsController implements Initializable {

    @FXML
    private Label totalEventsLabel;
    @FXML
    private Label totalRegistrationsLabel;
    @FXML
    private Label thisMonthEventsLabel;
    @FXML
    private Label thisYearEventsLabel;
    @FXML
    private BarChart<String, Number> eventsBarChart;
    @FXML
    private Button AdminHomeBackButton;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        loadAnalytics();
        loadEventParticipationChart();
    }

    private void loadAnalytics() {
        try (Connection conn = DBConnection.getEMSConnection(); Statement stmt = conn.createStatement()) {

            ResultSet rs1 = stmt.executeQuery("SELECT COUNT(*) FROM event_registration");
            if (rs1.next()) {
                totalEventsLabel.setText(String.valueOf(rs1.getInt(1)));
            }

            ResultSet rs2 = stmt.executeQuery("SELECT COUNT(*) FROM student_event_registration");
            if (rs2.next()) {
                totalRegistrationsLabel.setText(String.valueOf(rs2.getInt(1)));
            }

            ResultSet rs3 = stmt.executeQuery("SELECT COUNT(*) FROM event_registration WHERE MONTH(event_start)=MONTH(CURDATE()) AND YEAR(event_start)=YEAR(CURDATE())");
            if (rs3.next()) {
                thisMonthEventsLabel.setText(String.valueOf(rs3.getInt(1)));
            }

            ResultSet rs4 = stmt.executeQuery("SELECT COUNT(*) FROM event_registration WHERE YEAR(event_start)=YEAR(CURDATE())");
            if (rs4.next()) {
                thisYearEventsLabel.setText(String.valueOf(rs4.getInt(1)));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadEventParticipationChart() {
        try (Connection conn = DBConnection.getEMSConnection(); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(
                    "SELECT e.name, COUNT(s.student_id) AS total "
                    + "FROM event_registration e LEFT JOIN student_event_registration s "
                    + "ON e.id = s.event_id GROUP BY e.name"
            );

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Participants per Event");

            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(rs.getString("name"), rs.getInt("total")));
            }

            eventsBarChart.getData().add(series);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void HandleAdminHomeBackButton(ActionEvent event) throws IOException {
        App.changeScene("Views/admin_home");
    }
}
