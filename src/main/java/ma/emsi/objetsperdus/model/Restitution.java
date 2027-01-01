package ma.emsi.objetsperdus.model;

import java.time.LocalDateTime;

public record Restitution(int id, int reclamationId, String typePiece, String numeroPiece, LocalDateTime date) {}