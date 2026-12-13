package pengoo.ui;

import pengoo.I18n;
import javafx.fxml.FXML;
import javafx.util.StringConverter;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextInputDialog;
import pengoo.Factory;
import pengoo.Session;
import pengoo.languages.Language;
import pengoo.users.User;
import pengoo.users.UserService;

import java.util.List;
import java.util.Optional;

// Controller pre Profile.fxml udaje o ucte a nastavenia.
public class ProfileController {

    @FXML
    private Button backButton;

    @FXML
    private Label usernameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private ComboBox<Language> languageBox;

    @FXML
    private ComboBox<String> themeBox;

    @FXML
    private Button logoutButton;

    @FXML
    private Button adminButton;

    private final UserService userService = Factory.INSTANCE.getUserService();
    private static boolean darkMode = false;

    // JavaFX zavola automaticky po nacitani FXML - naplnime obrazovku udajmi prihlaseneho pouzivatela
    @FXML
    void initialize() {
        User user = Session.getCurrentUser();
        usernameLabel.setText(user.getUsername());
        emailLabel.setText(user.getEmail());

        // jazyky z databazy, vyberieme ten, ktory ma pouzivatel ulozeny
        List<Language> languages = Factory.INSTANCE.getLanguageDao().getAll();
        languageBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Language language) {
                if (language == null) return "";
                return switch (language.getCode()) {
                    case "sk" -> I18n.get("language.sk");
                    case "uk" -> I18n.get("language.uk");
                    default -> language.getName();
                };
            }

            @Override
            public Language fromString(String text) {
                // ComboBox nie je editovatelny.
                return null;
            }
        });
        languageBox.getItems().addAll(languages);
        for (Language language : languages) {
            if (language.getId().equals(user.getPreferredLanguageId())) {
                languageBox.setValue(language);
            }
        }

        // Nastavenie aktualnej temy
        themeBox.getItems().addAll(I18n.get("profile.theme.light"), I18n.get("profile.theme.dark"));
        themeBox.getSelectionModel().select(darkMode ? 1 : 0);

        // tlacidlo Admin panel vidi iba administrator
        adminButton.setVisible(user.isAdmin());
        adminButton.setManaged(user.isAdmin());
    }

    @FXML
    void changeUsername() {
        User user = Session.getCurrentUser();
        // TextInputDialog - jednoduche okno s jednym textovym polom
        TextInputDialog dialog = new TextInputDialog(user.getUsername());
        dialog.setTitle(I18n.get("profile.changeUsername"));
        dialog.setHeaderText(null);
        dialog.setContentText(I18n.get("profile.newUsername") + ":");

        // showAndWait vrati Optional - je prazdny, ak pouzivatel stlacil Cancel
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.OK))
                .setText(I18n.get("common.ok"));
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL))
                .setText(I18n.get("common.cancel"));
        ScreenSwitcher.styleDialog(backButton, dialog);
        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                userService.changeUsername(user, result.get());
                usernameLabel.setText(user.getUsername());
            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        }
    }

    @FXML
    void changeEmail() {
        User user = Session.getCurrentUser();
        TextInputDialog dialog = new TextInputDialog(user.getEmail());
        dialog.setTitle(I18n.get("profile.changeEmail"));
        dialog.setHeaderText(null);
        dialog.setContentText(I18n.get("profile.newEmail") + ":");

        ((Button) dialog.getDialogPane().lookupButton(ButtonType.OK))
                .setText(I18n.get("common.ok"));
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL))
                .setText(I18n.get("common.cancel"));
        ScreenSwitcher.styleDialog(backButton, dialog);
        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                userService.changeEmail(user, result.get());
                emailLabel.setText(user.getEmail());
            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        }
    }

    @FXML
    void changePassword() {
        // vlastne okno s PasswordField, aby nove heslo nebolo vidiet
        PasswordField passwordField = new PasswordField();
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(I18n.get("profile.changePassword"));
        dialog.setHeaderText(I18n.get("profile.passwordPrompt"));
        dialog.getDialogPane().setContent(passwordField);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ((Button) dialog.getDialogPane().lookupButton(ButtonType.OK))
                .setText(I18n.get("common.ok"));
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL))
                .setText(I18n.get("common.cancel"));
        ScreenSwitcher.styleDialog(backButton, dialog);
        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                userService.changePassword(Session.getCurrentUser(), passwordField.getText());
                Alert alert = new Alert(Alert.AlertType.INFORMATION, I18n.get("profile.passwordChanged"));
                alert.setTitle(I18n.get("common.information"));
                alert.setHeaderText(null);
                ((Button) alert.getDialogPane().lookupButton(ButtonType.OK))
                        .setText(I18n.get("common.ok"));
                ScreenSwitcher.styleDialog(backButton, alert);
                alert.showAndWait();
            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        }
    }

    // vola sa pri vybere jazyka v languageBox
    @FXML
    void changeLanguage() {
        Language language = languageBox.getValue();
        User user = Session.getCurrentUser();
        // ak sa jazyk nezmenil (napr. pri otvoreni obrazovky), nic neukladame
        if (language == null || language.getId().equals(user.getPreferredLanguageId())) {
            return;
        }
        userService.changeLanguage(user, language);
        I18n.setLanguage(language.getCode());
        // Nacitanie profilu s novymi prekladmi bez restartu aplikacie.
        ScreenSwitcher.switchTo(languageBox, "Profile.fxml");
    }

    // Prepnutie temy bez restartu aplikacie.
    @FXML
    void changeTheme() {
        if (themeBox.getScene() == null) {
            return;
        }
        String darkCss = getClass().getResource("/css/dark.css").toExternalForm();
        darkMode = themeBox.getSelectionModel().getSelectedIndex() == 1;
        if (darkMode) {
            if (!themeBox.getScene().getStylesheets().contains(darkCss)) {
                themeBox.getScene().getStylesheets().add(darkCss);
            }
        } else {
            themeBox.getScene().getStylesheets().remove(darkCss);
        }
    }

    @FXML
    void goBack() {
        ScreenSwitcher.switchTo(backButton, "Topics.fxml");
    }

    @FXML
    void openAdmin() {
        ScreenSwitcher.switchTo(adminButton, "Admin.fxml");
    }

    @FXML
    void logout() {
        userService.logout();
        Session.setCurrentUser(null);
        I18n.resetLanguage();
        ScreenSwitcher.switchTo(logoutButton, "Login.fxml");
    }

    // zobrazi chybove okno s textom
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, I18n.get(message));
        alert.setTitle(I18n.get("common.error"));
        alert.setHeaderText(null);
        ((Button) alert.getDialogPane().lookupButton(ButtonType.OK))
                .setText(I18n.get("common.ok"));
        ScreenSwitcher.styleDialog(backButton, alert);
        alert.showAndWait();
    }
}