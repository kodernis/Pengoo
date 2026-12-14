package pengoo.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Dialog;
import java.util.function.Consumer;

import pengoo.I18n;

import java.io.IOException;

// prepinanie obrazoviek v jednom okne.
// nacita fxml a vymeni obsah sceny.
public class ScreenSwitcher {

    // dialog ma vlastnu scenu, dame mu css.
    public static void styleDialog(Node node, Dialog<?> dialog) {
        dialog.getDialogPane().getStylesheets().setAll(node.getScene().getStylesheets());
    }


    // node - prvok z obrazovky, cez neho najdeme scenu.
    // fxmlName - napr. Topics.fxml.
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

    // prepnutie obrazovky + nastavenie controllera.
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