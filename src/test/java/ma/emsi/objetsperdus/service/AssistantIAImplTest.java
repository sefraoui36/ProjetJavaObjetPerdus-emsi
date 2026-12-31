package ma.emsi.objetsperdus.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.*;
import java.io.*;
import java.net.*;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.*;
import static org.junit.Assert.*;

public class AssistantIAImplTest {
    private final ObjectMapper json = new ObjectMapper();
    private HttpServer serveur;
    private AssistantIAImpl ia;
    private URI url;
    private volatile String reponse = "{}";
    private volatile String requete;
    private volatile int code = 200;
    private volatile int attente;

    @Before public void ouvrir() throws Exception {
        serveur = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        serveur.createContext("/", e -> {
            try (e) {
                requete = new String(e.getRequestBody().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                if (attente > 0) Thread.sleep(attente);
                byte[] bytes = reponse.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                e.sendResponseHeaders(code, bytes.length);
                e.getResponseBody().write(bytes);
            } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        });
        serveur.start();
        url = URI.create("http://127.0.0.1:" + serveur.getAddress().getPort());
        ia = new AssistantIAImpl(url, "test", Duration.ofSeconds(3));
    }

    @After public void fermer() { serveur.stop(0); }

    private void simuler(Object donnees) throws IOException {
        var part = Map.of("text", json.writeValueAsString(donnees));
        var candidat = Map.of("finishReason", "STOP", "content", Map.of("parts", List.of(part)));
        reponse = json.writeValueAsString(Map.of("candidates", List.of(candidat)));
    }

    @Test public void photo() throws Exception {
        simuler(Map.of("categorie","CLES","couleur","gris","marque","","description","Deux clés"));
        File photo = File.createTempFile("objet", ".png");
        try {
            javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(2,2,1), "png", photo);
            var o = ia.analyserPhoto(photo);
            assertEquals("CLES", o.getCategorie());
            assertEquals("Deux clés", o.getDescription());
            assertEquals("image/png", json.readTree(requete).at("/contents/0/parts/1/inlineData/mimeType").asText());
        } finally { java.nio.file.Files.deleteIfExists(photo.toPath()); }
    }

    @Test public void recherche() throws Exception {
        simuler(Map.of("categorie","CHARGEUR","marque","Samsung","lieu","B12","reference","","couleur","noir"));
        assertEquals("B12", ia.interpreter("chargeur noir Samsung en B12").lieu());
    }

    @Test public void verification() throws Exception {
        simuler(Map.of("questions", List.of("Quelle taille ?", "Quelle marque ?", "Quel signe distinctif ?")));
        assertEquals(3, ia.questions("Vêtement").size());
    }

    @Test public void cleAbsente() {
        assertThrows(IOException.class, () -> new AssistantIAImpl(url, "", Duration.ofSeconds(1)).questions("Clés"));
        assertNull(requete);
    }

    @Test public void quota() {
        code = 429;
        assertThrows(IOException.class, () -> ia.questions("Clés"));
    }

    @Test public void incomplet() {
        assertThrows(IOException.class, () -> ia.interpreter("clés"));
    }

    @Test public void jsonInvalide() {
        reponse = "invalide";
        assertThrows(IOException.class, () -> ia.questions("Clés"));
    }

    @Test public void delaiDepasse() {
        attente = 400;
        var court = new AssistantIAImpl(url, "test", Duration.ofMillis(100));
        assertThrows(HttpTimeoutException.class, () -> court.questions("Clés"));
    }
}
