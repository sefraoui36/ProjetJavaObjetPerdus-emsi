package ma.emsi.objetsperdus.model;

import java.time.LocalDateTime;

public class ObjetTrouve {
    private int id;
    private String reference;
    private String categorie;
    private String couleur;
    private String marque;
    private String description;
    private String photoPath;
    private String lieu;
    private LocalDateTime dateDepot;
    private String statut;

    public ObjetTrouve() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    public String getCouleur() { return couleur; }
    public void setCouleur(String couleur) { this.couleur = couleur; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    public String getLieu() { return lieu; }
    public void setLieu(String lieu) { this.lieu = lieu; }
    public LocalDateTime getDateDepot() { return dateDepot; }
    public void setDateDepot(LocalDateTime dateDepot) { this.dateDepot = dateDepot; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
