package ma.emsi.objetsperdus.model;

public record Reclamation(int id, int objetTrouveId, int etudiantId, String justification, String statut) {}