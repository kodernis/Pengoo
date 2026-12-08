package pengoo.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import pengoo.Factory;
import pengoo.Session;
import pengoo.users.User;

// Controller pre Login.fxml prihlasenie pouzivatela.
// Polia s @FXML JavaFX automaticky prepoji s prvkami, ktore maju rovnake fx:id.
public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button loginButton;

    // vola sa po kliknuti na "Prihlásiť sa" (onAction="#login")
    @FXML
    void login() {
        try {
            User user = Factory.INSTANCE.getUserService().login(emailField.getText(), passwordField.getText());
            Session.setCurrentUser(user);
            ScreenSwitcher.switchTo(loginButton, "Topics.fxml");
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    // vola sa po kliknuti na "Vytvoriť účet" (onAction="#openRegister")
    @FXML
    void openRegister() {
        ScreenSwitcher.switchTo(loginButton, "Register.fxml");
    }
}