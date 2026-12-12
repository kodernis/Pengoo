package pengoo.ui;

import pengoo.I18n;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.kordamp.ikonli.javafx.FontIcon;

import pengoo.Factory;
import pengoo.lessons.Lesson;
import pengoo.lessons.LessonDao;
import pengoo.topics.Topic;
import pengoo.Session;
import pengoo.lessons.UserLessonDao;

import pengoo.attempts.StatisticsService;
import java.util.Set;
import javafx.scene.paint.Color;


import java.util.List;

public class LessonsController {

    @FXML
    private Button backButton;
    @FXML
    private Button resultsButton;
    @FXML
    private Button profileButton;
    @FXML
    private Label topicNameLabel;
    @FXML
    private Label lessonsCountLabel;
    @FXML
    private TextField searchField;
    @FXML
    private VBox lessonsBox;

    private final LessonDao lessonDao = Factory.INSTANCE.getLessonDao();
    private final UserLessonDao userLessonDao = Factory.INSTANCE.getUserLessonDao();
    private final StatisticsService statisticsService = Factory.INSTANCE.getStatisticsService();
    private Set<Long> completedLessonIds = Set.of();

    private Topic topic;
    private List<Lesson> lessons = List.of();

    @FXML
    void initialize() {
        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> showLessons(newValue)
        );

        backButton.setOnAction(event ->
                ScreenSwitcher.switchTo(backButton, "Topics.fxml"));

        profileButton.setOnAction(event ->
                ScreenSwitcher.switchTo(profileButton, "Profile.fxml"));

        resultsButton.setOnAction(event ->
                ScreenSwitcher.switchTo(resultsButton, "Results.fxml"));
    }

    public void setTopic(Topic topic) {
        this.topic = topic;

        topicNameLabel.setText(topic.getName());
        lessons = lessonDao.getByTopicId(topic.getId());

        long userId = Session.getCurrentUser().getId();
        completedLessonIds = statisticsService.getCompletedLessonIds(userId);

        lessonsCountLabel.setText(I18n.get("lessons.count") + " " + lessons.size());

        showLessons("");
    }

    private void showLessons(String search) {
        lessonsBox.getChildren().clear();

        for (Lesson lesson : lessons) {
            if (lesson.getTitle().toLowerCase().contains(search.toLowerCase())) {
                lessonsBox.getChildren().add(createLessonRow(lesson));
            }
        }
    }

    private HBox createLessonRow(Lesson lesson) {
        long userId = Session.getCurrentUser().getId();
        boolean studied = userLessonDao.isStudied(userId, lesson.getId());

        HBox row = new HBox(20);

        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(20));
        row.setMinHeight(80);
        row.getStyleClass().add("lesson-row");

        Label positionLabel = new Label(lesson.getPosition() + ".");
        positionLabel.setFont(Font.font(16));

        Label titleLabel = new Label(lesson.getTitle());
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button testButton = new Button(I18n.get("lessons.test"));
        testButton.setPrefWidth(80);
        testButton.setPrefHeight(32);
        testButton.setDisable(!studied);
        testButton.setOnAction(event ->
                ScreenSwitcher.switchTo(
                        testButton,
                        "Practice.fxml",
                        (PracticeController controller) ->
                                controller.setLesson(lesson, topic)
                ));

        Button learnButton;

        if (studied) {
            learnButton = new Button(I18n.get("lessons.repeat"));
        } else {
            learnButton = new Button(I18n.get("lessons.study"));
        }
        learnButton.setPrefWidth(120);
        learnButton.setPrefHeight(32);

        learnButton.setOnAction(event ->
                ScreenSwitcher.switchTo(
                        learnButton,
                        "Learning.fxml",
                        (LearningController controller) ->
                                controller.setLesson(lesson,topic)
                ));

        FontIcon statusIcon = new FontIcon();

        // lekcia je dokoncena, ak pouzivatel dokoncil test.
        if (completedLessonIds.contains(lesson.getId())) {
            statusIcon.setIconLiteral("fas-check-circle");
            statusIcon.setIconColor(Color.GREEN);
        } else {
            statusIcon.setIconLiteral("far-circle");
        }

        statusIcon.setIconSize(22);

        row.getChildren().addAll(
                positionLabel,
                titleLabel,
                spacer,
                testButton,
                learnButton,
                statusIcon
        );

        return row;
    }
}