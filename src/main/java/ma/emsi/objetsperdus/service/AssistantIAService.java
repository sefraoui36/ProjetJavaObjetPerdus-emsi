package ma.emsi.objetsperdus.service;

import ma.emsi.objetsperdus.model.ObjetTrouve;
import java.io.File;

public interface AssistantIAService {
    ObjetTrouve analyserPhoto(File photo) throws Exception;
}