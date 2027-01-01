package ma.emsi.objetsperdus.service;

import ma.emsi.objetsperdus.dao.ObjetTrouveDAO;
import ma.emsi.objetsperdus.exception.BusinessException;
import ma.emsi.objetsperdus.model.ObjetTrouve;
import ma.emsi.objetsperdus.util.ReferenceGenerator;

import java.io.File;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class ObjetTrouveService {

    private final ObjetTrouveDAO dao = new ObjetTrouveDAO();
    private final AssistantIAService iaService;

    // Constructeur avec injection
    public ObjetTrouveService(AssistantIAService iaService) {
        this.iaService = iaService;
    }

    // Constructeur par défaut (utilisé par AgentController)
    public ObjetTrouveService() {
        this(new AssistantIAImpl());
    }

    public String genererReference() throws SQLException {
        List<ObjetTrouve> all = dao.findAll();
        int max = 0;
        for (ObjetTrouve o : all) {
            try {
                max = Math.max(max, Integer.parseInt(o.getReference().substring(4)));
            } catch (Exception ignored) {}
        }
        return ReferenceGenerator.format(max + 1);
    }

    public ObjetTrouve enregistrerObjet(ObjetTrouve obj) throws BusinessException, SQLException {
        if (obj.getCategorie() == null || obj.getCategorie().isBlank())
            throw new BusinessException("La catégorie est obligatoire.");
        if (obj.getPhotoPath() == null || obj.getPhotoPath().isBlank())
            throw new BusinessException("La photo est obligatoire.");

        if (obj.getReference() == null) obj.setReference(genererReference());
        if (obj.getStatut() == null) obj.setStatut("DISPONIBLE");
        if (obj.getDateDepot() == null) obj.setDateDepot(LocalDateTime.now());

        dao.insert(obj);
        return obj;
    }

    public List<ObjetTrouve> listerTous() throws SQLException {
        return dao.findAll();
    }

    public ObjetTrouve preRemplirParIA(File photo) throws Exception {
        return iaService.analyserPhoto(photo);
    }

    public List<ObjetTrouve> rechercher(String categorie, String lieu, java.time.LocalDate date) throws SQLException {
        return dao.rechercher(categorie, lieu, date);
    }

    public List<String> historique(int objetId) throws SQLException {
        return dao.historique(objetId);
    }
}