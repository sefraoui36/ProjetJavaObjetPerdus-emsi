package ma.emsi.objetsperdus.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ma.emsi.objetsperdus.util.SceneManager;

import java.time.LocalDate;
import ma.emsi.objetsperdus.service.AssistantIAImpl;
import java.text.Normalizer;
import java.util.Locale;

public class EtudiantController {

    @FXML private Button rechercheBouton;
    @FXML private Label rechercheMessage;

    // Barre de recherche & filtres
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filtreCategorie;

    // Tableau des objets trouvés
    @FXML private TableColumn<String, String> colDetails;
    @FXML private TableView<String> tableObjets;
    @FXML private Label statusLabel;

    // Formulaire de déclaration d'objet perdu
    @FXML private ComboBox<String> declCategorie;
    @FXML private TextField declCategorieAutre;
    @FXML private TextField declCouleur;
    @FXML private TextField declMarque;
    @FXML private TextField declLieu;
    @FXML private DatePicker declDate;
    @FXML private TextArea declDescription;
    @FXML private Label declMessageLabel;

    private final ObservableList<String> tousLesObjets = FXCollections.observableArrayList(
            "OBJ-0041 | CHARGEUR | Noir | Samsung | Salle B12 | Bac A | DISPONIBLE",
            "OBJ-0042 | ECOUTEURS | Blanc | Apple | Cafétéria | Bac A | DISPONIBLE",
            "OBJ-0043 | CLES | Gris | - | Amphi 1 | Casier B | DISPONIBLE",
            "OBJ-0044 | VETEMENT | Bleu | Zara | Bibliothèque | Bac C | EN_VERIFICATION",
            "OBJ-0045 | POCHETTE | Noir | Eastpak | Salle C04 | Casier B | DISPONIBLE"
    );

    @FXML
    public void initialize() {
        ObservableList<String> categories = FXCollections.observableArrayList(
                "TOUTES", "CHARGEUR", "ECOUTEURS", "VETEMENT", "POCHETTE", "CLES", "AUTRES"
        );
        filtreCategorie.setItems(categories);
        filtreCategorie.setValue("TOUTES");

        declCategorie.setItems(FXCollections.observableArrayList(
                "CHARGEUR", "ECOUTEURS", "VETEMENT", "POCHETTE", "CLES", "AUTRES"
        ));
        declDate.setValue(LocalDate.now());

        colDetails.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue()));
        tableObjets.setItems(FXCollections.observableArrayList(tousLesObjets));

        // Filtrage en temps réel
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filtrerObjets());
        filtreCategorie.valueProperty().addListener((obs, oldVal, newVal) -> filtrerObjets());

        // Afficher le champ "Précisez..." quand "AUTRES" est sélectionné
        declCategorie.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean estAutre = "AUTRES".equals(newVal);
            declCategorieAutre.setVisible(estAutre);
            declCategorieAutre.setManaged(estAutre);
            if (!estAutre) {
                declCategorieAutre.clear();
            }
        });
    }

    @FXML
    private void rechercherIA() {
        String phrase = searchField.getText().strip();
        if (phrase.isEmpty()) {
            rechercheMessage.setText("Écrivez une phrase dans la barre de recherche.");
            return;
        }
        String initiale = filtreCategorie.getValue();
        rechercheMessage.setText("Interprétation en cours…");
        TacheIA.lancer(rechercheBouton, () -> new AssistantIAImpl().interpreter(phrase), c -> {
            if (!phrase.equals(searchField.getText().strip()) || !initiale.equals(filtreCategorie.getValue())) {
                rechercheMessage.setText("Recherche modifiée, relancez l’interprétation.");
                return;
            }
            filtreCategorie.setValue(c.categorie().isEmpty() ? "TOUTES" : c.categorie());
            searchField.setText(String.join(" ", c.reference(), c.couleur(), c.marque(), c.lieu())
                    .strip().replaceAll(" +", " "));
            rechercheMessage.setText("Critères modifiables dans la barre de recherche.");
        }, () -> rechercheMessage.setText("IA indisponible ou phrase imprécise. Essayez des mots-clés."));
    }

    static String normaliser(String texte) {
        return Normalizer.normalize(texte.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
    }

    @FXML
    private void filtrerObjets() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String cat = filtreCategorie.getValue();

        ObservableList<String> filtres = FXCollections.observableArrayList();
        for (String obj : tousLesObjets) {
            boolean matchCat = "TOUTES".equals(cat) || obj.toUpperCase().contains("| " + cat + " |");
            String ligne = normaliser(obj);
            boolean matchText = java.util.Arrays.stream(normaliser(query).split("\\s+")).allMatch(ligne::contains);
            if (matchCat && matchText) {
                filtres.add(obj);
            }
        }
        tableObjets.setItems(filtres);
        statusLabel.setText(filtres.size() + " objet(s) trouvé(s)");
    }

    @FXML
    private void declarerObjetPerdu() {
        if (declCategorie.getValue() == null || declDescription.getText().isBlank()) {
            declMessageLabel.setStyle("-fx-text-fill: #c0392b;");
            declMessageLabel.setText("Veuillez choisir une catégorie et saisir une description.");
            return;
        }

        String categorieFinale = declCategorie.getValue();
        if ("AUTRES".equals(categorieFinale)) {
            if (declCategorieAutre.getText().isBlank()) {
                declMessageLabel.setStyle("-fx-text-fill: #c0392b;");
                declMessageLabel.setText("Veuillez préciser le nom de l'objet dans la case 'Autre'.");
                return;
            }
            categorieFinale = declCategorieAutre.getText().trim();
        }

        declMessageLabel.setStyle("-fx-text-fill: #27ae60;");
        declMessageLabel.setText("Déclaration enregistrée : " + categorieFinale
                + " (" + (declMarque.getText().isBlank() ? "marque non précisée" : declMarque.getText()) + ")");

        declCouleur.clear();
        declMarque.clear();
        declLieu.clear();
        declDescription.clear();
        declCategorieAutre.clear();
    }

    @FXML
    private void retourAccueil() {
        SceneManager.switchScene("/fxml/main_view.fxml", "Gestion des Objets Perdus - EMSI");
    }
}
