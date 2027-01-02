package co.sgt.view;

import co.sgt.config.Services;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

final class LoginView extends HBox {
    LoginView(Services services, Runnable onSuccess) {
        VBox brand = new VBox(6, Ui.label("SGT", "brand-big"),
                Ui.label("Sistema de Gestión para Tienda", "brand-sub"));
        brand.getStyleClass().add("login-brand");
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.setPrefWidth(460);

        TextField username = new TextField();
        username.setId("username");
        username.setPromptText("Usuario");
        PasswordField password = new PasswordField();
        password.setId("password");
        password.setPromptText("Contraseña");
        Button enter = Ui.button("Iniciar sesión", "primary", () -> {
            services.users().login(username.getText(), password.getText());
            onSuccess.run();
        });
        enter.setId("enter");
        enter.setDefaultButton(true);
        enter.setMaxWidth(Double.MAX_VALUE);

        VBox form = new VBox(10, Ui.label("Entrar a la tienda", "title"),
                new Label("Usuario"), username, new Label("Contraseña"), password, enter);
        form.setMaxSize(340, Region.USE_PREF_SIZE);
        StackPane right = new StackPane(form);
        HBox.setHgrow(right, Priority.ALWAYS);
        getChildren().addAll(brand, right);
    }
}
