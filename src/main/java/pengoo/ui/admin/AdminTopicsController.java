package pengoo.ui.admin;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import pengoo.Factory;
import pengoo.admin.ContentService;
import pengoo.topics.Topic;

// Karta Témy - nazov a popis temy.
public class AdminTopicsController {

    @FXML
    private TableView<Topic> topicsTable;

    @FXML
    private TableColumn<Topic, Long> idColumn;

    @FXML
    private TableColumn<Topic, String> nameColumn;

    @FXML
    private TableColumn<Topic, String> descriptionColumn;

    @FXML
    private TextField nameField;

    @FXML
    private TextArea descriptionArea;

    private final ContentService contentService = Factory.INSTANCE.getContentService();

    @FXML
    void initialize() {
        idColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getId()));
        nameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
        descriptionColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDescription()));

        topicsTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldTopic, newTopic) -> showInForm(newTopic));
        reload();
    }

    public void reload() {
        topicsTable.getItems().setAll(contentService.getTopics());
    }

    private void showInForm(Topic topic) {
        if (topic == null) {
            nameField.setText("");
            descriptionArea.setText("");
        } else {
            nameField.setText(topic.getName());
            descriptionArea.setText(topic.getDescription());
        }
    }

    // Pridať (id == null) aj Uložiť (id vybratej temy) robia to iste - ulozia formular
    private void saveForm(Long id) {
        Topic topic = new Topic(id, nameField.getText().trim(), descriptionArea.getText().trim());
        try {
            contentService.saveTopic(topic);
            reload();
        } catch (IllegalArgumentException e) {
            AdminDialogs.showError(topicsTable, e.getMessage());
        }
    }

    @FXML
    void add() {
        saveForm(null);
    }

    @FXML
    void save() {
        Topic selected = AdminDialogs.getSelected(topicsTable);
        if (selected != null) {
            saveForm(selected.getId());
        }
    }

    @FXML
    void delete() {
        Topic selected = AdminDialogs.getSelected(topicsTable);
        if (selected == null || !AdminDialogs.confirmDelete(topicsTable)) {
            return;
        }
        try {
            contentService.deleteTopic(selected);
            reload();
        } catch (IllegalArgumentException e) {
            AdminDialogs.showError(topicsTable, e.getMessage());
        }
    }

    @FXML
    void cancel() {
        topicsTable.getSelectionModel().clearSelection();
        showInForm(null);
    }
}
