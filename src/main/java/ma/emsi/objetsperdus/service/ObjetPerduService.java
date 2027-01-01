package ma.emsi.objetsperdus.service;

import ma.emsi.objetsperdus.dao.ObjetPerduDAO;
import ma.emsi.objetsperdus.exception.BusinessException;
import ma.emsi.objetsperdus.model.ObjetPerdu;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ObjetPerduService {
    private final ObjetPerduDAO dao = new ObjetPerduDAO();

    public void declarer(ObjetPerdu o) throws BusinessException, SQLException {
        if (o.categorie == null || o.categorie.isBlank())
            throw new BusinessException("La catégorie est obligatoire.");
        if (o.datePerte == null || o.datePerte.isAfter(LocalDate.now()))
            throw new BusinessException("Date de perte invalide.");
        dao.insert(o);
    }
    public List<ObjetPerdu> listerTous() throws SQLException {
        return dao.findAll();
    }
}