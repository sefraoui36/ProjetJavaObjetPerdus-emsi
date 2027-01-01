package ma.emsi.objetsperdus.service;

import ma.emsi.objetsperdus.dao.*;
import ma.emsi.objetsperdus.exception.BusinessException;
import ma.emsi.objetsperdus.model.*;
import java.sql.SQLException;

public class ReclamationService {
    private static final int MAX_EN_ATTENTE = 2;
    private final ReclamationDAO dao = new ReclamationDAO();
    private final ObjetTrouveDAO objets = new ObjetTrouveDAO();

    public void reclamer(int objetId, int etudiantId, String justification) throws BusinessException, SQLException {
        if (justification == null || justification.isBlank())
            throw new BusinessException("La justification est obligatoire.");
        ObjetTrouve o = objets.findById(objetId);
        if (o == null || !"DISPONIBLE".equals(o.getStatut()))
            throw new BusinessException("Cet objet n'est pas disponible.");
        if (dao.compterEnAttente(etudiantId) >= MAX_EN_ATTENTE)
            throw new BusinessException("Trop de réclamations en attente.");
        dao.insert(objetId, etudiantId, justification);
        objets.updateStatut(objetId, "EN_VERIFICATION");
        objets.ajouterHistorique(objetId, "Réclamation déposée");
    }

    public void valider(int id) throws BusinessException, SQLException {
        Reclamation r = enAttente(id);
        dao.updateStatut(id, "VALIDEE");
        objets.ajouterHistorique(r.objetTrouveId(), "Réclamation validée");
    }

    public void refuser(int id) throws BusinessException, SQLException {
        Reclamation r = enAttente(id);
        dao.updateStatut(id, "REFUSEE");
        objets.updateStatut(r.objetTrouveId(), "DISPONIBLE");
        objets.ajouterHistorique(r.objetTrouveId(), "Réclamation refusée");
    }

    private Reclamation enAttente(int id) throws BusinessException, SQLException {
        Reclamation r = dao.findById(id);
        if (r == null || !"EN_ATTENTE".equals(r.statut()))
            throw new BusinessException("Réclamation introuvable ou déjà traitée.");
        return r;
    }
}