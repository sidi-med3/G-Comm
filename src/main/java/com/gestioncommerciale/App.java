package com.gestioncommerciale;

import com.gestioncommerciale.dao.DatabaseInitializer;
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

    @Override
    public void start(Stage stage) throws IOException {
         DatabaseInitializer.initialize();

        // Charger la page login
        FXMLLoader loader = new FXMLLoader(
            App.class.getResource("fxml/login.fxml")
        );
        Scene scene = new Scene(loader.load(), 800, 600);
        scene.getStylesheets().add(
            App.class.getResource("css/style.css").toExternalForm()
        );

        stage.setTitle("Gestion Commerciale — Login");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
    }

   

    public static void main(String[] args) {
        launch();
    }

}