package ma.emsi.objetsperdus.controller;

import javafx.fxml.FXML;
import ma.emsi.objetsperdus.util.SceneManager;

public class MainController {

    @FXML
    private void ouvrirEspaceEtudiant() {
        System.out.println(">>> Clic sur Espace Étudiant détecté !");
        SceneManager.switchScene("/fxml/etudiant_view.fxml", "Espace Étudiant - Objets Perdus EMSI");
    }

    @FXML
    private void ouvrirEspaceAgent() {
        SceneManager.switchScene("/fxml/agent_view.fxml", "Espace Agent - Objets Perdus EMSI");
    }

    @FXML
    private void retourAccueil() {
        SceneManager.switchScene("/fxml/main_view.fxml", "Gestion des Objets Perdus - EMSI");
    }

}
