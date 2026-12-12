package pengoo.ui.admin;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import pengoo.Factory;
import pengoo.admin.ContentService;
import pengoo.languages.Language;
import pengoo.materials.LearningMaterial;
import pengoo.materials.MaterialTranslation;

import java.util.List;

// Karta Preklady - material, jazyk a preklad. Jeden material moze mat viac prekladov aj v rovnakom jazyku.
public class AdminTranslationsController {

    @FXML
    private TableView<MaterialTranslation> translationsTable;

    @FXML
    private TableColumn<MaterialTranslation, String> materialColumn;

    @FXML
    private TableColumn<MaterialTranslation, String> languageColumn;

    @FXML
    private TableColumn<MaterialTranslation, String> translationColumn;

    @FXML
    private ComboBox<LearningMaterial> materialBox;

    @FXML
    private ComboBox<Language> languageBox;

    @FXML
    private TextField translationField;

    private final ContentService contentService = Factory.INSTANCE.getContentService();
    private List<LearningMaterial> materials;
    private List<Language> languages;

    @FXML
    void initialize() {
        materialColumn.setCellValueFactory(cell -> new SimpleStringProperty(materialText(cell.getValue().getMaterialId())));
        languageColumn.setCellValueFactory(cell -> new SimpleStringProperty(languageCode(cell.getValue().getLanguageId())));
        translationColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTranslation()));

        languages = Factory.INSTANCE.getLanguageDao().getAll();
        languageBox.getItems().setAll(languages);

        translationsTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldTranslation, newTranslation) -> showInForm(newTranslation));
        reload();
    }

    // materialy nacitame znova aj pre ComboBox - mohli pribudnut v karte Učebné materiály
    public void reload() {
        materials = contentService.getMaterials();
        materialBox.getItems().setAll(materials);
        translationsTable.getItems().setAll(contentService.getTranslations());
    }

    private String materialText(Long materialId) {
        for (LearningMaterial material : materials) {
            if (material.getId().equals(materialId)) {
                return material.getTextEn();
            }
        }
        return "";
    }

    // kod jazyka do tabulky, napr. "SK"
    private String languageCode(Long languageId) {
        for (Language language : languages) {
            if (language.getId().equals(languageId)) {
                return language.getCode().toUpperCase();
            }
        }
        return "";
    }

    private void showInForm(MaterialTranslation translation) {
        if (translation == null) {
            materialBox.setValue(null);
            languageBox.setValue(null);
            translationField.setText("");
            return;
        }
        for (LearningMaterial material : materials) {
            if (material.getId().equals(translation.getMaterialId())) {
                materialBox.setValue(material);
            }
        }
        for (Language language : languages) {
            if (language.getId().equals(translation.getLanguageId())) {
                languageBox.setValue(language);
            }
        }
        translationField.setText(translation.getTranslation());
    }

    // Pridať (id == null) aj Uložiť (id vybrateho prekladu) robia to iste - ulozia formular
    private void saveForm(Long id) {
        Long materialId = null;
        if (materialBox.getValue() != null) {
            materialId = materialBox.getValue().getId();
        }
        Long languageId = null;
        if (languageBox.getValue() != null) {
            languageId = languageBox.getValue().getId();
        }
        MaterialTranslation translation = new MaterialTranslation(id, materialId, languageId,
                translationField.getText().trim());
        try {
            contentService.saveTranslation(translation);
            reload();
        } catch (IllegalArgumentException e) {
            AdminDialogs.showError(translationsTable, e.getMessage());
        }
    }

    @FXML
    void add() {
        saveForm(null);
    }

    @FXML
    void save() {
        MaterialTranslation selected = AdminDialogs.getSelected(translationsTable);
        if (selected != null) {
            saveForm(selected.getId());
        }
    }

    @FXML
    void delete() {
        MaterialTranslation selected = AdminDialogs.getSelected(translationsTable);
        if (selected == null || !AdminDialogs.confirmDelete(translationsTable)) {
            return;
        }
        contentService.deleteTranslation(selected);
        reload();
    }

    @FXML
    void cancel() {
        translationsTable.getSelectionModel().clearSelection();
        showInForm(null);
    }
}
