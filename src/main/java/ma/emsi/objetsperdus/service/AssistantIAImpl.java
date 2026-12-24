package ma.emsi.objetsperdus.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ma.emsi.objetsperdus.model.ObjetTrouve;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.Base64;

public class AssistantIAImpl implements AssistantIAService {

    private static final String API_KEY = "TA_CLE_API_ICI";
    private static final String API_URL =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + API_KEY;

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public ObjetTrouve analyserPhoto(File photo) throws Exception {
        try {
            String base64Image = Base64.getEncoder().encodeToString(Files.readAllBytes(photo.toPath()));

            String prompt = """
                Analyse cette image d'objet trouvé. Retourne STRICTEMENT un JSON avec les clés:
                "categorie", "couleur", "marque", "description".
                Catégories possibles: ELECTRONIQUE, VETEMENT, DOCUMENT, CLE, ACCESSOIRE, AUTRE.
                Sois concis.
                """;

            String jsonBody = """
                {
                  "contents": [{
                    "parts": [
                      {"text": "%s"},
                      {"inline_data": {"mime_type": "image/jpeg", "data": "%s"}}
                    ]
                  }]
                }
                """.formatted(prompt, base64Image);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            JsonNode root = mapper.readTree(response.body());
            String text = root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
            text = text.replace("```json", "").replace("```", "").trim();
            JsonNode ia = mapper.readTree(text);

            ObjetTrouve obj = new ObjetTrouve();
            obj.setCategorie(ia.path("categorie").asText("AUTRE"));
            obj.setCouleur(ia.path("couleur").asText(""));
            obj.setMarque(ia.path("marque").asText(""));
            obj.setDescription(ia.path("description").asText(""));
            obj.setPhotoPath(photo.getAbsolutePath());
            obj.setDateDepot(LocalDateTime.now());
            obj.setStatut("DISPONIBLE");
            return obj;

        } catch (Exception e) {
            ObjetTrouve secours = new ObjetTrouve();
            secours.setPhotoPath(photo.getAbsolutePath());
            secours.setDateDepot(LocalDateTime.now());
            secours.setStatut("DISPONIBLE");
            secours.setDescription("IA indisponible - saisie manuelle requise");
            return secours;
        }
    }
}
