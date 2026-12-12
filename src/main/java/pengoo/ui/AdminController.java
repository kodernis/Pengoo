package pengoo.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TabPane;
import pengoo.ui.admin.AdminLessonsController;
import pengoo.ui.admin.AdminMaterialsController;
import pengoo.ui.admin.AdminTopicsController;
import pengoo.ui.admin.AdminTranslationsController;
import pengoo.ui.admin.AdminUsersController;

// Controller pre Admin.fxml - obal admin panelu s 5 kartami.
// JavaFX vlozi controller kazdej karty do pola s menom <fx:id z fx:include> + "Controller".
public class AdminController {

    @FXML
    private Button backButton;

    @FXML
    private TabPane tabPane;

    @FXML
    private AdminUsersController usersTabController;

    @FXML
    private AdminTopicsController topicsTabController;

    @FXML
    private AdminLessonsController lessonsTabController;

    @FXML
    private AdminMaterialsController materialsTabController;

    @FXML
    private AdminTranslationsController translationsTabController;

    @FXML
    void initialize() {
        // pri prepnuti karty nacitame data znova (napr. nova tema sa hned objavi v karte Lekcie)
        tabPane.getSelectionModel().selectedIndexProperty().addListener(
                (observable, oldIndex, newIndex) -> reloadTab(newIndex.intValue()));
    }

    private void reloadTab(int index) {
        if (index == 0) {
            usersTabController.reload();
        } else if (index == 1) {
            topicsTabController.reload();
        } else if (index == 2) {
            lessonsTabController.reload();
        } else if (index == 3) {
            materialsTabController.reload();
        } else if (index == 4) {
            translationsTabController.reload();
        }
    }

    @FXML
    void goBack() {
        ScreenSwitcher.switchTo(backButton, "Profile.fxml");
    }
}
