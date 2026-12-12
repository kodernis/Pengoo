package pengoo.ui.admin;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableView;
import pengoo.I18n;
import pengoo.ui.ScreenSwitcher;

import java.util.Optional;

// Spolocne pomocne metody pre vsetky karty admin panelu (texty cez I18n).
public class AdminDialogs {

    // key = kluc prekladu, napr. "admin.error.topicName"
    public static void showError(Node node, String key) {
        Alert alert = new Alert(Alert.AlertType.ERROR, I18n.get(key));
        alert.setTitle(I18n.get("common.error"));
        alert.setHeaderText(null);
        ((Button) alert.getDialogPane().lookupButton(ButtonType.OK)).setText(I18n.get("common.ok"));
        ScreenSwitcher.styleDialog(node, alert);
        alert.showAndWait();
    }

    // vrati true, ak pouzivatel potvrdil vymazanie
    public static boolean confirmDelete(Node node) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, I18n.get("admin.confirmDelete"));
        alert.setTitle(I18n.get("common.delete"));
        alert.setHeaderText(null);
        ((Button) alert.getDialogPane().lookupButton(ButtonType.OK)).setText(I18n.get("common.ok"));
        ((Button) alert.getDialogPane().lookupButton(ButtonType.CANCEL)).setText(I18n.get("common.cancel"));
        ScreenSwitcher.styleDialog(node, alert);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    // vrati vybraty riadok tabulky; ak nie je nic vybrate, ukaze chybu a vrati null
    // <T> - funguje pre tabulku s hocijakym typom (Topic, Lesson...)
    public static <T> T getSelected(TableView<T> table) {
        T selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError(table, "admin.error.selectRow");
        }
        return selected;
    }

    // cislo z textoveho pola (pozicia), alebo null ak to nie je cislo
    public static Integer parseNumber(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
