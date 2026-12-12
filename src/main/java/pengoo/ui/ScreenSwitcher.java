package pengoo.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Dialog;
import java.util.function.Consumer;

import pengoo.I18n;

import java.io.IOException;

// ScreenSwitcher prepina obrazovky v jednom okne.
// Nacita FXML a vymeni obsah aktualnej sceny, okno zostane to iste.
public class ScreenSwitcher {

    // Dialog ma vlastnu scenu, preto prevezme aktualne CSS.
    public static void styleDialog(Node node, Dialog<?> dialog) {
        dialog.getDialogPane().getStylesheets().setAll(node.getScene().getStylesheets());
    }


    // node = hociktory prvok z aktualnej obrazovky (napr. tlacidlo), cez neho najdeme scenu
    // fxmlName = nazov suboru v resources/pengoo/ui, napr. "Topics.fxml"
    public static void switchTo(Node node, String fxmlName) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ScreenSwitcher.class.getResource("/pengoo/ui/" + fxmlName),
                    I18n.getBundle()
            );
            Parent root = loader.load();
            node.getScene().setRoot(root);
        } catch (IOException e) {
            throw new RuntimeException("Nepodarilo sa otvoriť obrazovku " + fxmlName, e);
        }
    }

    // Prepnutie obrazovky s nastavenim controllera.
    public static <T> void switchTo(Node node, String fxmlName, Consumer<T> configure) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ScreenSwitcher.class.getResource("/pengoo/ui/" + fxmlName),
                    I18n.getBundle()
            );
            Parent root = loader.load();
            T controller = loader.getController();
            configure.accept(controller);
            node.getScene().setRoot(root);
        } catch (IOException e) {
            throw new RuntimeException("Nepodarilo sa otvoriť obrazovku " + fxmlName, e);
        }
    }
}