package com.mycompany.ems_final;

import com.mycompany.ems_final.Utils.DBConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        scene = new Scene(loadFXML("Views/login"));
        primaryStage.setScene(scene);
        primaryStage.setTitle("Event Management System");
        primaryStage.setResizable(true);
        primaryStage.sizeToScene(); // 🔹 Adjust window size to fit login.fxml
        primaryStage.show();
    }

    static void setRoot(String fxml) throws IOException {
//        scene.setRoot(loadFXML(fxml));
        primaryStage.getScene().setRoot(loadFXML(fxml));

        // Automatically adjust window size to fit new scene
        primaryStage.sizeToScene();

    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void changeScene(String fxmlLocation) throws IOException {
        setRoot(fxmlLocation);
    }

    public static void main(String[] args) {
        try {
            DBConnection.setupDatabase();  // your method that ensures tables/connection
            System.out.println("Database setup complete.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Database setup failed!");
        }
        launch();
    }

}
