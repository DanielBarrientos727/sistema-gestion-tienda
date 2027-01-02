package co.sgt.view;

import co.sgt.config.Database;
import co.sgt.config.Services;
import java.nio.file.Path;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class App extends Application {
    private Scene scene;
    private Services services;

    @Override
    public void start(Stage stage) {
        Thread.currentThread().setUncaughtExceptionHandler((thread, error) -> Ui.error(error));
        try {
            String custom = System.getProperty("sgt.db");
            Path file = custom != null ? Path.of(custom)
                    : Path.of(System.getProperty("user.home"), ".sgt", "sgt.db");
            services = Services.create(new Database(file));
        } catch (RuntimeException e) {
            Ui.error(e);
            return;
        }
        scene = new Scene(new javafx.scene.layout.Pane(), 1200, 740);
        scene.getStylesheets().add(App.class.getResource("/co/sgt/styles.css").toExternalForm());
        showLogin();
        stage.setTitle("SGT — Sistema de Gestión para Tienda");
        stage.setMinWidth(980);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();
    }

    private void showLogin() {
        show(new LoginView(services, () -> show(new MainView(services, this::logout))));
    }

    private void logout() {
        services.session().close();
        showLogin();
    }

    private void show(Parent root) {
        scene.setRoot(root);
    }
}
