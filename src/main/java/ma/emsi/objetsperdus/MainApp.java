package ma.emsi.objetsperdus;

import javafx.application.Application;
import javafx.stage.Stage;
import ma.emsi.objetsperdus.util.SceneManager;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneManager.setStage(primaryStage);
        SceneManager.switchScene("/fxml/main_view.fxml", "Gestion des Objets Perdus - EMSI");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
