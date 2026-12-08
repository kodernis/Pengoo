package pengoo.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import pengoo.Factory;
import pengoo.languages.Language;

// Controller pre Register.fxml vytvorenie noveho uctu.
public class RegisterController {

    @FXML
    private TextField usernameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField repeatPasswordField;

    @FXML
    private ComboBox<Language> languageBox;

    @FXML
    private Label errorLabel;

    @FXML
    private Button registerButton;

    // initialize() JavaFX zavola automaticky hned po nacitani FXML
    @FXML
    void initialize() {
        // jazyky nacitame z databazy (tabulka language)
        languageBox.getItems().addAll(Factory.INSTANCE.getLanguageDao().getAll());
    }

    // vola sa po kliknuti na "Registrovať sa" (onAction="#register")
    @FXML
    void register() {
        try {
            Factory.INSTANCE.getUserService().register(
                    usernameField.getText(),
                    emailField.getText(),
                    passwordField.getText(),
                    repeatPasswordField.getText(),
                    languageBox.getValue());
            // po uspesnej registracii sa vratime na prihlasenie
            ScreenSwitcher.switchTo(registerButton, "Login.fxml");
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    // vola sa po kliknuti na "Už mám účet" (onAction="#openLogin")
    @FXML
    void openLogin() {
        ScreenSwitcher.switchTo(registerButton, "Login.fxml");
    }
}