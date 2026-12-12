package pengoo.ui.admin;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import pengoo.Factory;
import pengoo.admin.ContentService;
import pengoo.lessons.Lesson;
import pengoo.topics.Topic;

import java.util.List;

// Karta Lekcie - tema, nazov a pozicia lekcie.
public class AdminLessonsController {

    @FXML
    private TableView<Lesson> lessonsTable;

    @FXML
    private TableColumn<Lesson, String> topicColumn;

    @FXML
    private TableColumn<Lesson, Integer> positionColumn;

    @FXML
    private TableColumn<Lesson, String> titleColumn;

    @FXML
    private ComboBox<Topic> topicBox;

    @FXML
    private TextField titleField;

    @FXML
    private TextField positionField;

    private final ContentService contentService = Factory.INSTANCE.getContentService();
    private List<Topic> topics;

    @FXML
    void initialize() {
        topicColumn.setCellValueFactory(cell -> new SimpleStringProperty(topicName(cell.getValue().getTopicId())));
        positionColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getPosition()));
        titleColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTitle()));

        lessonsTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldLesson, newLesson) -> showInForm(newLesson));
        reload();
    }

    // temy nacitame znova aj pre ComboBox - mohli pribudnut v karte Témy
    public void reload() {
        topics = contentService.getTopics();
        topicBox.getItems().setAll(topics);
        lessonsTable.getItems().setAll(contentService.getLessons());
    }

    private String topicName(Long topicId) {
        for (Topic topic : topics) {
            if (topic.getId().equals(topicId)) {
                return topic.getName();
            }
        }
        return "";
    }

    private void showInForm(Lesson lesson) {
        if (lesson == null) {
            topicBox.setValue(null);
            titleField.setText("");
            positionField.setText("");
            return;
        }
        titleField.setText(lesson.getTitle());
        positionField.setText(String.valueOf(lesson.getPosition()));
        for (Topic topic : topics) {
            if (topic.getId().equals(lesson.getTopicId())) {
                topicBox.setValue(topic);
            }
        }
    }

    // Pridať (id == null) aj Uložiť (id vybratej lekcie) robia to iste - ulozia formular
    private void saveForm(Long id) {
        Long topicId = null;
        if (topicBox.getValue() != null) {
            topicId = topicBox.getValue().getId();
        }
        Lesson lesson = new Lesson(id, topicId, titleField.getText().trim(),
                AdminDialogs.parseNumber(positionField.getText()));
        try {
            contentService.saveLesson(lesson);
            reload();
        } catch (IllegalArgumentException e) {
            AdminDialogs.showError(lessonsTable, e.getMessage());
        }
    }

    @FXML
    void add() {
        saveForm(null);
    }

    @FXML
    void save() {
        Lesson selected = AdminDialogs.getSelected(lessonsTable);
        if (selected != null) {
            saveForm(selected.getId());
        }
    }

    @FXML
    void delete() {
        Lesson selected = AdminDialogs.getSelected(lessonsTable);
        if (selected == null || !AdminDialogs.confirmDelete(lessonsTable)) {
            return;
        }
        try {
            contentService.deleteLesson(selected);
            reload();
        } catch (IllegalArgumentException e) {
            AdminDialogs.showError(lessonsTable, e.getMessage());
        }
    }

    @FXML
    void cancel() {
        lessonsTable.getSelectionModel().clearSelection();
        showInForm(null);
    }
}
