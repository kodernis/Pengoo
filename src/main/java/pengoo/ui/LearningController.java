package pengoo.ui;

import pengoo.I18n;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaException;

import pengoo.Factory;
import pengoo.Session;
import pengoo.lessons.Lesson;
import pengoo.lessons.UserLessonDao;
import pengoo.topics.Topic;
import pengoo.materials.LearningMaterial;
import pengoo.materials.LearningMaterialDao;
import pengoo.materials.MaterialTranslation;
import pengoo.materials.MaterialTranslationDao;
import pengoo.materials.MaterialType;

import java.nio.file.Path;
import java.nio.file.Files;

import java.util.List;

public class LearningController {

    @FXML
    private Button backButton;
    @FXML
    private Button previousButton;
    @FXML
    private Button nextButton;
    @FXML
    private Button audioButton;

    @FXML
    private Label lessonNameLabel;
    @FXML
    private Label positionLabel;
    @FXML
    private Label materialTypeLabel;
    @FXML
    private Label levelLabel;
    @FXML
    private Label wordLabel;
    @FXML
    private Label transcriptionLabel;
    @FXML
    private Label translationLabel;


    @FXML
    private ProgressBar learningProgressBar;
    @FXML
    private ImageView materialImage;
    @FXML
    private VBox examplesBox;


    private final LearningMaterialDao materialDao = Factory.INSTANCE.getLearningMaterialDao();
    private final MaterialTranslationDao translationDao = Factory.INSTANCE.getMaterialTranslationDao();
    private final UserLessonDao userLessonDao = Factory.INSTANCE.getUserLessonDao();

    private Lesson lesson;
    private Topic topic;

    /*
    material je v liste a currentIndex ukazuje aky material teraz sa zobrazuje
    cize na buttony dame currentIndex-- predchadzajucy currentIndex++ nastupny
    */
    private List<LearningMaterial> materials = List.of();
    private int currentIndex = 0;
    private MediaPlayer mediaPlayer;


    public void initialize(){
        previousButton.setOnAction(event -> previousMaterial());
        nextButton.setOnAction(event -> nextMaterial());

        backButton.setOnAction(event -> {
            stopAudio();

            ScreenSwitcher.switchTo(
                    backButton,
                    "Lessons.fxml",
                    (LessonsController controller) ->
                            controller.setTopic(topic)
            );
        });

        audioButton.setOnAction(event -> playAudio());
    }

    public void setLesson(Lesson lesson, Topic topic){
        this.lesson = lesson;
        this.topic = topic;

        lessonNameLabel.setText(lesson.getTitle());
        materials = materialDao.getByLessonId(lesson.getId());
        currentIndex = 0;

        if (materials.isEmpty()) {
            showEmptyLesson();
            return;
        }

        showMaterial();
    }

    private void showMaterial(){
        stopAudio();
        setNodeVisible(materialTypeLabel, true);
        setNodeVisible(translationLabel, true);
        setNodeVisible(examplesBox, false);
        LearningMaterial material = materials.get(currentIndex);
        audioButton.setDisable(false);
        materialTypeLabel.setText(
                switch (material.getMaterialType()){
                    case WORD -> I18n.get("learning.word");
                    case PHRASE -> I18n.get("learning.phrase");
                    case SENTENCE -> I18n.get("learning.sentence");
                }
        );

        wordLabel.setText(material.getTextEn());
        transcriptionLabel.setText(material.getTranscription());
        levelLabel.setText(material.getLevel());
        showTranslation(material);
        showImage(material);

        setNodeVisible(transcriptionLabel, hasText(material.getTranscription()));
        setNodeVisible(levelLabel, hasText(material.getLevel()));
        setNodeVisible(audioButton, hasText(material.getAudioUrl()));

        positionLabel.setText(
                (currentIndex + 1) + " / " + materials.size()
        );

        //progress bar berie od 0.0 do 1.0 preto pretypujeme
        learningProgressBar.setProgress(
                (double)(currentIndex+1)/materials.size());

        previousButton.setDisable(currentIndex == 0);
        nextButton.setDisable(false);

        if (currentIndex == materials.size() - 1) {
            nextButton.setText(I18n.get("common.finish"));
        } else {
            nextButton.setText(I18n.get("common.next"));
        }
    }


    private void showTranslation(LearningMaterial material){
        long languageId = Session.getCurrentUser().getPreferredLanguageId();

        List<MaterialTranslation> translations =
                translationDao.getByMaterialAndLanguage(material.getId(), languageId);

        if(translations.isEmpty()){
            translationLabel.setText(I18n.get("learning.noTranslation"));
            return;
        }

        //Ak bude to WORD budeme pisat v jeden riadok cez "," ak ostatne to kazda pod sebou
        String separator; //oddelovac medzi material

        if(material.getMaterialType() == MaterialType.WORD){
            separator = ", ";
        } else {
            separator = "\n";
        }

        String text = "";

        for(MaterialTranslation translation : translations){
            if(!text.isEmpty()){
                text += separator;
            }
            text += translation.getTranslation();
        }

        translationLabel.setText(text);
    }

    private void showImage(LearningMaterial material) {
        materialImage.setImage(null);
        setNodeVisible(materialImage, false);

        if (!hasText(material.getImageUrl())) {
            return;
        }

        Path path = Path.of(material.getImageUrl());

        if (!Files.isRegularFile(path)) {
            return;
        }

        Image image = new Image(path.toUri().toString());

        if (image.isError()) {
            return;
        }

        materialImage.setImage(image);
        setNodeVisible(materialImage, true);
    }


    private void previousMaterial(){
        if(currentIndex > 0){
            currentIndex--;
            showMaterial();
        }
    }

    private void nextMaterial() {
        if (materials.isEmpty()) {
            return;
        }

        if (currentIndex < materials.size() - 1) {
            currentIndex++;
            showMaterial();
        } else {
            finishLearning();
        }
    }


    /*
        Node je univerzalny element, potrebujem ho lebo dopredu nevieme aky bude a aky nie
        nie vsetky materialy budu mat photo, transcription a td
        pouzivame SetVisible a SetManaged() na skrytie nepotrebnych prvkov v ucebnom materiale.
     */
    private void setNodeVisible(Node node, boolean visible){
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private boolean hasText(String text){
        return text != null && !text.isBlank();
    }


    //Pre prehravac
    private void playAudio() {
        stopAudio();

        if (materials.isEmpty()) {
            return;
        }

        LearningMaterial material = materials.get(currentIndex);

        if (!hasText(material.getAudioUrl())) {
            return;
        }

        Path path = Path.of(material.getAudioUrl());

        if (!Files.isRegularFile(path)) {
            return;
        }

        try {
            Media media = new Media(path.toUri().toString());
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.play();

        } catch (MediaException e) {
            stopAudio();
            audioButton.setDisable(true);
        }
    }

    private void stopAudio() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
    }


    private void showEmptyLesson() {
        stopAudio();

        wordLabel.setText(I18n.get("learning.noMaterials"));
        positionLabel.setText("0 / 0");
        learningProgressBar.setProgress(0);

        setNodeVisible(materialTypeLabel, false);
        setNodeVisible(levelLabel, false);
        setNodeVisible(transcriptionLabel, false);
        setNodeVisible(translationLabel, false);
        setNodeVisible(materialImage, false);
        setNodeVisible(audioButton, false);
        setNodeVisible(examplesBox, false);

        previousButton.setDisable(true);
        nextButton.setDisable(true);
    }

// ulozenie dokoncenia ucenia a navrat na zoznam lekcii.
    private void finishLearning() {
        stopAudio();

        long userId = Session.getCurrentUser().getId();
        userLessonDao.markStudied(userId, lesson.getId());

        ScreenSwitcher.switchTo(
                nextButton,
                "Lessons.fxml",
                (LessonsController controller) ->
                        controller.setTopic(topic)
        );
    }
}
