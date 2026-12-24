package ma.emsi.objetsperdus.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import ma.emsi.objetsperdus.model.ObjetTrouve;
import ma.emsi.objetsperdus.service.ObjetTrouveService;
import ma.emsi.objetsperdus.util.SceneManager;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class AgentController {

    // Formulaire Objet Trouvé
    @FXML private ComboBox<String> objCategorie;
    @FXML private TextField objCategorieAutre;
    @FXML private TextField objCouleur;
    @FXML private TextField objMarque;
    @FXML private TextField objLieu;
    @FXML private DatePicker objDate;
    @FXML private ComboBox<String> objBac;
    @FXML private TextField objBacAutre;
    @FXML private TextArea objDescription;
    @FXML private CheckBox depotGroupeCheck;
    @FXML private Label agentMessageLabel;

    // Nouveaux champs IA
    @FXML private TextField objPhotoPath;
    @FXML private Label iaMessageLabel;

    // Recherche rapide par fin de référence
    @FXML private TextField refSearchField;
    @FXML private TableView<String> tableInventaire;
    @FXML private TableColumn<String, String> colInventaire;

    // Passation de poste (Journal du jour)
    @FXML private ListView<String> journalList;

    // Réclamations & Checklist anti-erreur
    @FXML private ListView<String> reclamationsList;
    @FXML private CheckBox checkCouleur;
    @FXML private CheckBox checkMarque;
    @FXML private CheckBox checkSigne;
    @FXML private Label reclamationMessageLabel;

    // Top 3 Matching
    @FXML private ListView<String> top3MatchingList;

    private String dernierLieu = "";
    private LocalDate derniereDate = LocalDate.now();

    private final ObservableList<String> inventaire = FXCollections.observableArrayList();
    private final ObservableList<String> journalDuJour = FXCollections.observableArrayList(
            "[08:30] Ouverture de poste — chargement de l'inventaire."
    );
    private final ObservableList<String> reclamations = FXCollections.observableArrayList(
            "REC-01 | OBJ-0044 (Vêtement bleu) | Par: Ali Benali | Justif: Veste Zara bleue taille M avec badge",
            "REC-02 | OBJ-0041 (Chargeur noir) | Par: Sara Idrissi | Justif: Chargeur Samsung 45W avec scotch rouge"
    );
    private final ObservableList<String> top3Matching = FXCollections.observableArrayList(
            "1. 92% — OBJ-0041 (Chargeur Samsung noir, Salle B12) ↔ Déclaration: Chargeur Samsung perdu hier B12",
            "2. 81% — OBJ-0042 (Écouteurs Apple blancs, Cafétéria) ↔ Déclaration: AirPods blancs perdus pause midi",
            "3. 64% — OBJ-0045 (Pochette Eastpak noire, Salle C04) ↔ Déclaration: Trousse noire perdue étage 2"
    );

    @FXML
    public void initialize() {
        objCategorie.setItems(FXCollections.observableArrayList(
                "CHARGEUR", "ECOUTEURS", "VETEMENT", "POCHETTE", "CLES", "AUTRES"
        ));
        objBac.setItems(FXCollections.observableArrayList(
                "Bac A - Électronique", "Casier B - Documents/Clés", "Bac C - Vêtements", "Bac D - Autres"
        ));
        objDate.setValue(LocalDate.now());

        colInventaire.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()));
        tableInventaire.setItems(inventaire);
        journalList.setItems(journalDuJour);

        // Charger les vrais objets depuis la base de données
        chargerInventaire();

        refSearchField.textProperty().addListener((obs, oldVal, newVal) -> rechercherParRef());

        objCategorie.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean estAutre = "AUTRES".equals(newVal);
            objCategorieAutre.setVisible(estAutre);
            objCategorieAutre.setManaged(estAutre);
            if (!estAutre) objCategorieAutre.clear();
        });

        objBac.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean estAutre = "Bac D - Autres".equals(newVal);
            objBacAutre.setVisible(estAutre);
            objBacAutre.setManaged(estAutre);
            if (!estAutre) objBacAutre.clear();
        });

        reclamationsList.setItems(reclamations);
        top3MatchingList.setItems(top3Matching);
    }

    // --- Charger l'inventaire depuis la base ---
    private void chargerInventaire() {
        try {
            ObjetTrouveService service = new ObjetTrouveService();
            inventaire.clear();
            for (ObjetTrouve o : service.listerTous()) {
                inventaire.add(o.getReference() + " | " + o.getCategorie() + " | "
                        + (o.getCouleur() == null || o.getCouleur().isBlank() ? "-" : o.getCouleur()) + " | "
                        + (o.getMarque() == null || o.getMarque().isBlank() ? "-" : o.getMarque()) + " | "
                        + (o.getLieu() == null || o.getLieu().isBlank() ? "-" : o.getLieu()) + " | "
                        + o.getStatut());
            }
            tableInventaire.setItems(FXCollections.observableArrayList(inventaire));
        } catch (Exception e) {
            if (agentMessageLabel != null) {
                agentMessageLabel.setStyle("-fx-text-fill: #c0392b;");
                agentMessageLabel.setText("Erreur chargement : " + e.getMessage());
            }
        }
    }

    // --- Analyser la photo avec l'IA ---
    @FXML
    private void analyserPhoto() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.jpg", "*.png", "*.jpeg")
        );
        File photo = chooser.showOpenDialog(null);
        if (photo == null) return;

        try {
            ObjetTrouveService service = new ObjetTrouveService();
            ObjetTrouve obj = service.preRemplirParIA(photo);

            if (obj.getCategorie() != null && !obj.getCategorie().isBlank()) {
                objCategorie.setValue(obj.getCategorie());
            }
            objCouleur.setText(obj.getCouleur());
            objMarque.setText(obj.getMarque());
            objDescription.setText(obj.getDescription());
            if (objPhotoPath != null) objPhotoPath.setText(photo.getAbsolutePath());

            if (obj.getDescription() != null && obj.getDescription().contains("IA indisponible")) {
                if (iaMessageLabel != null) {
                    iaMessageLabel.setStyle("-fx-text-fill: #d35400;");
                    iaMessageLabel.setText("IA indisponible : saisie manuelle requise.");
                }
            } else {
                if (iaMessageLabel != null) {
                    iaMessageLabel.setStyle("-fx-text-fill: #27ae60;");
                    iaMessageLabel.setText("Photo analysée : champs pré-remplis (modifiables).");
                }
            }
        } catch (Exception e) {
            if (iaMessageLabel != null) {
                iaMessageLabel.setStyle("-fx-text-fill: #c0392b;");
                iaMessageLabel.setText("Erreur IA : " + e.getMessage());
            }
        }
    }

    // --- Presets rapides ---
    @FXML private void presetChargeur() {
        objCategorie.setValue("CHARGEUR");
        objBac.setValue("Bac A - Électronique");
        objDescription.setText("Chargeur PC/téléphone standard");
    }

    @FXML private void presetEcouteurs() {
        objCategorie.setValue("ECOUTEURS");
        objBac.setValue("Bac A - Électronique");
        objDescription.setText("Écouteurs sans fil / boîtier");
    }

    @FXML private void presetCles() {
        objCategorie.setValue("CLES");
        objBac.setValue("Casier B - Documents/Clés");
        objDescription.setText("Trousseau de clés");
    }

    @FXML private void presetGourde() {
        objCategorie.setValue("AUTRES");
        objBac.setValue("Bac D - Autres");
        objDescription.setText("Gourde / bouteille réutilisable");
    }

    // --- Enregistrement Objet Trouvé (vrai insert en base) ---
    @FXML
    private void enregistrerObjet() {
        if (objCategorie.getValue() == null || objBac.getValue() == null) {
            agentMessageLabel.setStyle("-fx-text-fill: #c0392b;");
            agentMessageLabel.setText("Veuillez sélectionner une catégorie et un bac de rangement.");
            return;
        }

        String categorieFinale = objCategorie.getValue();
        if ("AUTRES".equals(categorieFinale)) {
            if (objCategorieAutre.getText().isBlank()) {
                agentMessageLabel.setStyle("-fx-text-fill: #c0392b;");
                agentMessageLabel.setText("Veuillez préciser le nom de l'objet dans la case 'Autre'.");
                return;
            }
            categorieFinale = objCategorieAutre.getText().trim();
        }

        String bacFinal = objBac.getValue();
        if ("Bac D - Autres".equals(bacFinal) && !objBacAutre.getText().isBlank()) {
            bacFinal = objBacAutre.getText().trim();
        }

        ObjetTrouve obj = new ObjetTrouve();
        obj.setCategorie(categorieFinale);
        obj.setCouleur(objCouleur.getText().trim());
        obj.setMarque(objMarque.getText().trim());
        obj.setLieu(objLieu.getText().trim());
        obj.setDescription(objDescription.getText().trim());
        obj.setPhotoPath(objPhotoPath != null ? objPhotoPath.getText() : "");
        obj.setDateDepot(objDate.getValue() != null
                ? objDate.getValue().atStartOfDay()
                : LocalDateTime.now());
        obj.setStatut("DISPONIBLE");

        try {
            ObjetTrouveService service = new ObjetTrouveService();
            service.enregistrerObjet(obj);

            chargerInventaire();
            journalDuJour.add(0, "[Nouveau] " + obj.getReference() + " enregistré (" + categorieFinale + " → " + bacFinal + ")");

            agentMessageLabel.setStyle("-fx-text-fill: #27ae60;");
            agentMessageLabel.setText("Enregistré : " + obj.getReference() + " rangé dans " + bacFinal);

            if (depotGroupeCheck.isSelected()) {
                dernierLieu = objLieu.getText();
                derniereDate = objDate.getValue();
                objCouleur.clear();
                objMarque.clear();
                objDescription.clear();
                objCategorieAutre.clear();
                objBacAutre.clear();
                if (objPhotoPath != null) objPhotoPath.clear();
                objLieu.setText(dernierLieu);
                objDate.setValue(derniereDate);
            } else {
                objCouleur.clear();
                objMarque.clear();
                objLieu.clear();
                objDescription.clear();
                objCategorieAutre.clear();
                objBacAutre.clear();
                if (objPhotoPath != null) objPhotoPath.clear();
                objDate.setValue(LocalDate.now());
            }
        } catch (Exception e) {
            agentMessageLabel.setStyle("-fx-text-fill: #c0392b;");
            agentMessageLabel.setText("Erreur enregistrement : " + e.getMessage());
        }
    }

    // --- Recherche rapide par fin de référence ---
    @FXML
    private void rechercherParRef() {
        String q = refSearchField.getText() == null ? "" : refSearchField.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            tableInventaire.setItems(FXCollections.observableArrayList(inventaire));
            return;
        }
        ObservableList<String> res = FXCollections.observableArrayList();
        for (String item : inventaire) {
            if (item.toLowerCase().contains(q)) {
                res.add(item);
            }
        }
        tableInventaire.setItems(res);
    }

    // --- Réclamations & Validation ---
    @FXML
    private void validerReclamation() {
        String selected = reclamationsList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            reclamationMessageLabel.setStyle("-fx-text-fill: #c0392b;");
            reclamationMessageLabel.setText("Sélectionnez d'abord une réclamation.");
            return;
        }
        if (!checkCouleur.isSelected() || !checkMarque.isSelected() || !checkSigne.isSelected()) {
            reclamationMessageLabel.setStyle("-fx-text-fill: #d35400;");
            reclamationMessageLabel.setText("Cochez les 3 points de la checklist anti-erreur avant de valider.");
            return;
        }
        reclamations.remove(selected);
        journalDuJour.add(0, "[Restitué] " + selected.split("\\|")[0].trim() + " validée et remise.");
        reclamationMessageLabel.setStyle("-fx-text-fill: #27ae60;");
        reclamationMessageLabel.setText("Réclamation validée et restitution enregistrée.");
        checkCouleur.setSelected(false);
        checkMarque.setSelected(false);
        checkSigne.setSelected(false);
    }

    @FXML
    private void refuserReclamation() {
        String selected = reclamationsList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            reclamationMessageLabel.setStyle("-fx-text-fill: #c0392b;");
            reclamationMessageLabel.setText("Sélectionnez d'abord une réclamation.");
            return;
        }
        reclamations.remove(selected);
        journalDuJour.add(0, "[Refusé] " + selected.split("\\|")[0].trim() + " refusée — objet remis en DISPONIBLE.");
        reclamationMessageLabel.setStyle("-fx-text-fill: #7f8c8d;");
        reclamationMessageLabel.setText("Réclamation refusée. L'objet redevient DISPONIBLE.");
    }

    @FXML
    private void retourAccueil() {
        SceneManager.switchScene("/fxml/main_view.fxml", "Gestion des Objets Perdus - EMSI");
    }
}