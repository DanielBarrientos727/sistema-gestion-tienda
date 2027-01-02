package co.sgt.view;

import co.sgt.service.AppException;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Componentes compartidos por las pantallas. */
final class Ui {
    private Ui() { }

    static Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    static Button button(String text, String style, Runnable action) {
        Button button = new Button(text);
        if (style != null) {
            button.getStyleClass().add(style);
        }
        button.setMinWidth(Region.USE_PREF_SIZE);
        button.setOnAction(e -> run(action));
        return button;
    }

    static void run(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            error(e);
        }
    }

    static void error(Throwable e) {
        if (!(e instanceof AppException)) {
            e.printStackTrace();
        }
        alert(Alert.AlertType.ERROR, e instanceof AppException ? e.getMessage()
                : "Ocurrió un error inesperado. Revisa la terminal.");
    }

    static void info(String message) {
        alert(Alert.AlertType.INFORMATION, message);
    }

    static boolean confirm(String message) {
        return alert(Alert.AlertType.CONFIRMATION, message) == ButtonType.OK;
    }

    private static ButtonType alert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message);
        alert.setTitle("SGT");
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.CANCEL);
    }

    static HBox row(Node... nodes) {
        HBox box = new HBox(10, nodes);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    static Region spacer() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }

    static VBox page(String title, Node... content) {
        VBox box = new VBox(16, label(title, "title"));
        box.getChildren().addAll(content);
        box.getStyleClass().add("page");
        return box;
    }

    static <T> TableView<T> table(String emptyMessage) {
        TableView<T> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label(emptyMessage));
        VBox.setVgrow(table, Priority.ALWAYS);
        return table;
    }

    static <T> void column(TableView<T> table, String title, double width, Function<T, Object> value) {
        TableColumn<T, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(value.apply(cell.getValue())));
        column.setPrefWidth(width);
        table.getColumns().add(column);
    }

    static <T> T selected(TableView<T> table) {
        T item = table.getSelectionModel().getSelectedItem();
        if (item == null) {
            throw new AppException("Selecciona primero una fila de la tabla.");
        }
        return item;
    }

    /** Formulario modal que permanece abierto si la operación falla. */
    static void form(String title, Runnable save, Object... labelsAndFields) {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        for (int i = 0; i < labelsAndFields.length; i += 2) {
            Node field = (Node) labelsAndFields[i + 1];
            if (field instanceof Region region) {
                region.setPrefWidth(280);
            }
            grid.addRow(i / 2, new Label((String) labelsAndFields[i]), field);
        }
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.getDialogPane().setContent(grid);
        ButtonType saveType = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, cancel);
        dialog.getDialogPane().lookupButton(saveType).addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            try {
                save.run();
            } catch (RuntimeException e) {
                event.consume();
                error(e);
            }
        });
        dialog.showAndWait();
    }
}
