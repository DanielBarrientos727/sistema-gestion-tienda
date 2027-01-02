package co.sgt;

import co.sgt.view.App;
import javafx.application.Application;

/** Punto de entrada separado para poder ejecutar desde el classpath. */
public final class Launcher {
    private Launcher() { }

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
