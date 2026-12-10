package pengoo.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;

// Controller pre Topics.fxml hlavne menu s temami.
// Zatial iba navigacia, nacitanie tem z databazy pride neskor.
public class TopicsController {

    @FXML
    private Button profileButton;

    @FXML
    private Button resultsButton;

    @FXML
    void openProfile() {
        ScreenSwitcher.switchTo(profileButton, "Profile.fxml");
    }

    @FXML
    void openResults() {
        ScreenSwitcher.switchTo(resultsButton, "Results.fxml");
    }
}