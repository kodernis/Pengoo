package pengoo.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;

// Controller pre Results.fxml vysledky testov.
// Zatial iba navigacia spat, vysledky z databazy pridu spolu s Attempt.
public class ResultsController {

    @FXML
    private Button backButton;

    @FXML
    void goBack() {
        ScreenSwitcher.switchTo(backButton, "Topics.fxml");
    }
}