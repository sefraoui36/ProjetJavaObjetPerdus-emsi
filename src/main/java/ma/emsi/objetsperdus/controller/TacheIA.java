package ma.emsi.objetsperdus.controller;

import javafx.concurrent.Task;
import javafx.scene.control.Button;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

final class TacheIA {
    static <T> void lancer(Button bouton, Callable<T> appel, Consumer<T> succes, Runnable secours) {
        Task<T> tache = new Task<>() {
            @Override protected T call() throws Exception { return appel.call(); }
        };
        bouton.setDisable(true);
        tache.setOnSucceeded(event -> {
            bouton.setDisable(false);
            succes.accept(tache.getValue());
        });
        tache.setOnFailed(event -> {
            bouton.setDisable(false);
            secours.run();
        });
        Thread fil = new Thread(tache, "gemini");
        fil.setDaemon(true);
        fil.start();
    }
}
