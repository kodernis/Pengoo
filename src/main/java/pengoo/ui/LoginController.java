package pengoo.ui;

import pengoo.I18n;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import pengoo.Factory;
import pengoo.Session;
import pengoo.users.User;
import pengoo.languages.Language;
import pengoo.rest.RestClientException;

// controller pre login.
public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button loginButton;

    // prihlasenie.
    @FXML
    void login() {
        try {
            User user = Factory.INSTANCE.getUserService().login(emailField.getText(), passwordField.getText());
            // po prihlaseni jazyk z profilu.
            Language language = Factory.INSTANCE.getLanguageDao().getById(user.getPreferredLanguageId());
            Session.setCurrentUser(user);
            if (language != null) {
                I18n.setLanguage(language.getCode());
            } else {
                I18n.resetLanguage();
            }
            ScreenSwitcher.switchTo(loginButton, "Topics.fxml");
        } catch (IllegalArgumentException e) {
            errorLabel.setText(I18n.get(e.getMessage()));
        } catch (RestClientException e) {
            // server nebezi alebo neodpoveda.
            errorLabel.setText(I18n.get("error.server"));
        }
    }

    // prechod na registraciu.
    @FXML
    void openRegister() {
        ScreenSwitcher.switchTo(loginButton, "Register.fxml");
    }
}