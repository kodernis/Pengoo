package pengoo.ui.admin;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import pengoo.Factory;
import pengoo.admin.ContentService;
import pengoo.lessons.Lesson;
import pengoo.materials.LearningMaterial;
import pengoo.materials.MaterialType;

import java.io.File;
import java.util.List;

// Karta Učebné materiály - lekcia, anglicky text, typ, transkripcia, uroven, pozicia, obrazok a audio.
public class AdminMaterialsController {

    @FXML
    private TableView<LearningMaterial> materialsTable;

    @FXML
    private TableColumn<LearningMaterial, String> lessonColumn;

    @FXML
    private TableColumn<LearningMaterial, Integer> positionColumn;

    @FXML
    private TableColumn<LearningMaterial, String> textColumn;

    @FXML
    private TableColumn<LearningMaterial, String> typeColumn;

    @FXML
    private ComboBox<Lesson> lessonBox;

    @FXML
    private TextField textEnField;

    @FXML
    private ComboBox<MaterialType> typeBox;

    @FXML
    private TextField transcriptionField;

    @FXML
    private TextField levelField;

    @FXML
    private TextField positionField;

    @FXML
    private Label imagePathLabel;

    @FXML
    private Label audioPathLabel;

    private final ContentService contentService = Factory.INSTANCE.getContentService();
    private List<Lesson> lessons;
    // cesty k obrazku a audiu vo formulari - do databazy sa ulozia az tlacidlom Pridať / Uložiť
    private String imageUrl;
    private String audioUrl;

    @FXML
    void initialize() {
        lessonColumn.setCellValueFactory(cell -> new SimpleStringProperty(lessonTitle(cell.getValue().getLessonId())));
        positionColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getPosition()));
        textColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTextEn()));
        typeColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMaterialType().name()));

        typeBox.getItems().setAll(MaterialType.values());
        materialsTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldMaterial, newMaterial) -> showInForm(newMaterial));
        reload();
    }

    public void reload() {
        lessons = contentService.getLessons();
        lessonBox.getItems().setAll(lessons);
        materialsTable.getItems().setAll(contentService.getMaterials());
    }

    private String lessonTitle(Long lessonId) {
        for (Lesson lesson : lessons) {
            if (lesson.getId().equals(lessonId)) {
                return lesson.getTitle();
            }
        }
        return "";
    }

    private void showInForm(LearningMaterial material) {
        if (material == null) {
            lessonBox.setValue(null);
            textEnField.setText("");
            typeBox.setValue(MaterialType.WORD);
            transcriptionField.setText("");
            levelField.setText("");
            positionField.setText("");
            imageUrl = null;
            audioUrl = null;
        } else {
            for (Lesson lesson : lessons) {
                if (lesson.getId().equals(material.getLessonId())) {
                    lessonBox.setValue(lesson);
                }
            }
            textEnField.setText(material.getTextEn());
            typeBox.setValue(material.getMaterialType());
            transcriptionField.setText(material.getTranscription());
            levelField.setText(material.getLevel());
            positionField.setText(String.valueOf(material.getPosition()));
            imageUrl = material.getImageUrl();
            audioUrl = material.getAudioUrl();
        }
        showFilePaths();
    }

    private void showFilePaths() {
        imagePathLabel.setText(imageUrl == null ? "-" : imageUrl);
        audioPathLabel.setText(audioUrl == null ? "-" : audioUrl);
    }

    // Pridať (id == null) aj Uložiť (id vybrateho materialu) robia to iste - ulozia formular
    private void saveForm(Long id) {
        Long lessonId = null;
        if (lessonBox.getValue() != null) {
            lessonId = lessonBox.getValue().getId();
        }
        LearningMaterial material = new LearningMaterial(id, lessonId, textEnField.getText().trim(),
                typeBox.getValue(), emptyToNull(transcriptionField.getText()), emptyToNull(levelField.getText()),
                imageUrl, audioUrl, AdminDialogs.parseNumber(positionField.getText()));
        try {
            contentService.saveMaterial(material);
            reload();
        } catch (IllegalArgumentException e) {
            AdminDialogs.showError(materialsTable, e.getMessage());
        }
    }

    // prazdne pole sa ulozi do databazy ako NULL
    private String emptyToNull(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return text.trim();
    }

    @FXML
    void add() {
        saveForm(null);
    }

    @FXML
    void save() {
        LearningMaterial selected = AdminDialogs.getSelected(materialsTable);
        if (selected != null) {
            saveForm(selected.getId());
        }
    }

    @FXML
    void delete() {
        LearningMaterial selected = AdminDialogs.getSelected(materialsTable);
        if (selected == null || !AdminDialogs.confirmDelete(materialsTable)) {
            return;
        }
        try {
            contentService.deleteMaterial(selected);
            reload();
        } catch (IllegalArgumentException e) {
            AdminDialogs.showError(materialsTable, e.getMessage());
        }
    }

    @FXML
    void cancel() {
        materialsTable.getSelectionModel().clearSelection();
        showInForm(null);
    }

    // ===== Obrazok a audio =====

    @FXML
    void chooseImage() {
        File file = chooseFile("*.png", "*.jpg", "*.jpeg", "*.gif");
        if (file != null) {
            imageUrl = copyFile(file, "images", imageUrl);
            showFilePaths();
        }
    }

    @FXML
    void chooseAudio() {
        File file = chooseFile("*.mp3", "*.wav", "*.m4a");
        if (file != null) {
            audioUrl = copyFile(file, "audio", audioUrl);
            showFilePaths();
        }
    }

    @FXML
    void removeImage() {
        imageUrl = null;
        showFilePaths();
    }

    @FXML
    void removeAudio() {
        audioUrl = null;
        showFilePaths();
    }

    // FileChooser - systemove okno na vyber suboru s povolenymi priponami
    private File chooseFile(String... extensions) {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(String.join(", ", extensions), extensions));
        return chooser.showOpenDialog(materialsTable.getScene().getWindow());
    }

    // skopiruje subor do media/<folder>; pri chybe ukaze hlasku a ponecha povodnu cestu
    private String copyFile(File file, String folder, String oldPath) {
        try {
            return contentService.copyMediaFile(file, folder);
        } catch (IllegalArgumentException e) {
            AdminDialogs.showError(materialsTable, e.getMessage());
            return oldPath;
        }
    }
}
