package ma.emsi.objetsperdus.service;

import ma.emsi.objetsperdus.model.ObjetTrouve;
import java.io.File;
import java.util.List;

public interface AssistantIAService {
    record Criteres(String categorie, String couleur, String marque, String lieu, String reference) {}

    ObjetTrouve analyserPhoto(File photo) throws Exception;
    Criteres interpreter(String phrase) throws Exception;
    List<String> questions(String fiche) throws Exception;
}
