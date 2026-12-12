package pengoo.ui.admin;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import pengoo.Factory;
import pengoo.I18n;
import pengoo.Session;
import pengoo.languages.Language;
import pengoo.users.User;
import pengoo.users.UserService;

import java.util.List;

// Karta Používatelia - pridanie, uprava, mazanie pouzivatelov a zmena roly.
public class AdminUsersController {

    @FXML
    private TableView<User> usersTable;

    @FXML
    private TableColumn<User, Long> idColumn;

    @FXML
    private TableColumn<User, String> usernameColumn;

    @FXML
    private TableColumn<User, String> emailColumn;

    @FXML
    private TableColumn<User, String> adminColumn;

    @FXML
    private TextField usernameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ComboBox<Language> languageBox;

    @FXML
    private CheckBox adminCheckBox;

    private final UserService userService = Factory.INSTANCE.getUserService();
    private List<Language> languages;

    @FXML
    void initialize() {
        // setCellValueFactory - aka hodnota sa zobrazi v stlpci pre jeden riadok (cell.getValue())
        // kliknutim na hlavicku stlpca sa tabulka zoradi A-Z / Z-A (TableView to robi sam)
        idColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getId()));
        usernameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getUsername()));
        emailColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));
        adminColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(I18n.get(cell.getValue().isAdmin() ? "common.yes" : "common.no")));

        languages = Factory.INSTANCE.getLanguageDao().getAll();
        languageBox.getItems().setAll(languages);

        usersTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldUser, newUser) -> showInForm(newUser));
        reload();
    }

    public void reload() {
        usersTable.getItems().setAll(userService.getAllUsers());
    }

    private void showInForm(User user) {
        passwordField.setText("");
        if (user == null) {
            usernameField.setText("");
            emailField.setText("");
            languageBox.setValue(null);
            adminCheckBox.setSelected(false);
            return;
        }
        usernameField.setText(user.getUsername());
        emailField.setText(user.getEmail());
        adminCheckBox.setSelected(user.isAdmin());
        for (Language language : languages) {
            if (language.getId().equals(user.getPreferredLanguageId())) {
                languageBox.setValue(language);
            }
        }
    }

    @FXML
    void add() {
        try {
            userService.createUser(usernameField.getText(), emailField.getText(), passwordField.getText(),
                    languageBox.getValue(), adminCheckBox.isSelected());
            reload();
        } catch (IllegalArgumentException e) {
            AdminDialogs.showError(usersTable, e.getMessage());
        }
    }

    @FXML
    void save() {
        User selected = AdminDialogs.getSelected(usersTable);
        if (selected == null) {
            return;
        }
        try {
            // prazdne heslo = heslo sa nemeni
            userService.updateUser(selected, usernameField.getText(), emailField.getText(), passwordField.getText(),
                    languageBox.getValue(), adminCheckBox.isSelected(), Session.getCurrentUser());
        } catch (IllegalArgumentException e) {
            AdminDialogs.showError(usersTable, e.getMessage());
        }
        // aj po chybe nacitame tabulku znova, aby ukazovala udaje z databazy
        reload();
    }

    @FXML
    void delete() {
        User selected = AdminDialogs.getSelected(usersTable);
        if (selected == null || !AdminDialogs.confirmDelete(usersTable)) {
            return;
        }
        try {
            userService.deleteUser(selected, Session.getCurrentUser());
            reload();
        } catch (IllegalArgumentException e) {
            AdminDialogs.showError(usersTable, e.getMessage());
        }
    }

    // Zrušiť - zrusi vyber a vycisti formular
    @FXML
    void cancel() {
        usersTable.getSelectionModel().clearSelection();
        showInForm(null);
    }
}
