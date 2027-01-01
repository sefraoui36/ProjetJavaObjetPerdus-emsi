package ma.emsi.objetsperdus.service;

import ma.emsi.objetsperdus.dao.*;
import ma.emsi.objetsperdus.exception.BusinessException;
import ma.emsi.objetsperdus.model.Reclamation;
import java.sql.SQLException;
import java.time.LocalDate;

public class RestitutionService {
    private final ReclamationDAO reclamations = new ReclamationDAO();
    private final RestitutionDAO dao = new RestitutionDAO();
    private final ObjetTrouveDAO objets = new ObjetTrouveDAO();

    /** Enregistre la remise et retourne le texte du reçu. */
    public String restituer(int reclamationId, String typePiece, String numero)
            throws BusinessException, SQLException {
        Reclamation r = reclamations.findById(reclamationId);
        if (r == null || !"VALIDEE".equals(r.statut()))
            throw new BusinessException("La réclamation doit d'abord être validée.");
        if (!"CIN".equals(typePiece) && !"APOGEE".equals(typePiece))
            throw new BusinessException("Pièce acceptée : CIN ou APOGEE.");
        if (numero == null || numero.isBlank())
            throw new BusinessException("Le numéro de la pièce est obligatoire.");
        var objet = objets.findById(r.objetTrouveId());
        if ("RESTITUE".equals(objet.getStatut()))
            throw new BusinessException("Objet déjà restitué.");
        dao.insert(reclamationId, typePiece, numero.trim());
        objets.updateStatut(objet.getId(), "RESTITUE");
        objets.ajouterHistorique(objet.getId(), "Objet restitué");
        return "REÇU DE RESTITUTION\nObjet : " + objet.getReference() + "\n" + typePiece + " : "
                + numero.trim() + "\nDate : " + LocalDate.now();
    }
}