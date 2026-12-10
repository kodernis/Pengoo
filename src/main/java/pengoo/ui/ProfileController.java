package pengoo.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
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
    private ChoiceBox<String> themeBox;

    @FXML
    private Button logoutButton;

    private final UserService userService = Factory.INSTANCE.getUserService();

    // JavaFX zavola automaticky po nacitani FXML - naplnime obrazovku udajmi prihlaseneho pouzivatela
    @FXML
    void initialize() {
        User user = Session.getCurrentUser();
        usernameLabel.setText(user.getUsername());
        emailLabel.setText(user.getEmail());

        // jazyky z databazy, vyberieme ten, ktory ma pouzivatel ulozeny
        List<Language> languages = Factory.INSTANCE.getLanguageDao().getAll();
        languageBox.getItems().addAll(languages);
        for (Language language : languages) {
            if (language.getId().equals(user.getPreferredLanguageId())) {
                languageBox.setValue(language);
            }
        }

        // prepinanie temy doplnime spolu s CSS (light.css / dark.css)
        themeBox.getItems().addAll("Svetlý", "Tmavý");
        themeBox.setValue("Svetlý");
    }

    @FXML
    void changeUsername() {
        User user = Session.getCurrentUser();
        // TextInputDialog - jednoduche okno s jednym textovym polom
        TextInputDialog dialog = new TextInputDialog(user.getUsername());
        dialog.setTitle("Zmeniť meno");
        dialog.setHeaderText(null);
        dialog.setContentText("Nové meno:");

        // showAndWait vrati Optional - je prazdny, ak pouzivatel stlacil Cancel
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
        dialog.setTitle("Zmeniť e-mail");
        dialog.setHeaderText(null);
        dialog.setContentText("Nový e-mail:");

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
        dialog.setTitle("Zmeniť heslo");
        dialog.setHeaderText("Nové heslo (aspoň 6 znakov):");
        dialog.getDialogPane().setContent(passwordField);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                userService.changePassword(Session.getCurrentUser(), passwordField.getText());
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Heslo bolo zmenené.");
                alert.setHeaderText(null);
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
    }

    @FXML
    void goBack() {
        ScreenSwitcher.switchTo(backButton, "Topics.fxml");
    }

    @FXML
    void logout() {
        Session.setCurrentUser(null);
        ScreenSwitcher.switchTo(logoutButton, "Login.fxml");
    }

    // zobrazi chybove okno s textom
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}