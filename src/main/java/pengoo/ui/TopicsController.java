package pengoo.ui;

import pengoo.I18n;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import pengoo.Factory;
import pengoo.topics.Topic;

import pengoo.Session;
import pengoo.attempts.StatisticsService;
import pengoo.lessons.Lesson;
import pengoo.lessons.LessonDao;
import java.util.Set;


import pengoo.topics.TopicDao;
import javafx.scene.layout.VBox;
import javafx.scene.control.TextField;

import java.util.List;

// Controller pre Topics.fxml hlavne menu s temami.
public class TopicsController {

    private final TopicDao topicDao = Factory.INSTANCE.getTopicDao();
    private final LessonDao lessonDao = Factory.INSTANCE.getLessonDao();
    private final StatisticsService statisticsService = Factory.INSTANCE.getStatisticsService();

    private List<Topic> topics;
    private List<Lesson> lessons;
    private Set<Long> completedLessonIds;

    private void showTopics(String search){
        topicsBox.getChildren().clear();

        for(Topic topic : topics){
            if(topic.getName().toLowerCase().contains(search.toLowerCase())){
                topicsBox.getChildren().add(createTopicRow(topic));
            }
        }
    }

    @FXML
    void initialize() {
        topics = topicDao.getAll();
        lessons = lessonDao.getAll();

        long userId = Session.getCurrentUser().getId();
        completedLessonIds = statisticsService.getCompletedLessonIds(userId);

        showTopics("");

        searchField.textProperty().addListener(
                ((observable, oldValue, newValue) ->
                        showTopics(newValue))
        );
    }

    @FXML
    private Button profileButton;
    @FXML
    private Button resultsButton;
    @FXML
    private VBox topicsBox;
    @FXML
    private TextField searchField;

    @FXML
    void openProfile() {
        ScreenSwitcher.switchTo(profileButton, "Profile.fxml");
    }

    @FXML
    void openResults() {
        ScreenSwitcher.switchTo(resultsButton, "Results.fxml");
    }




    private HBox createTopicRow(Topic topic) {
        HBox row = new HBox(20);

        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(20));
        row.setMinHeight(80);
        row.getStyleClass().add("topic-row");

        Label nameLabel = new Label(topic.getName());
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button startButton = new Button(I18n.get("topics.start"));
        startButton.setPrefWidth(120);
        startButton.setPrefHeight(32);

        startButton.setOnAction(event ->
                ScreenSwitcher.switchTo(
                        startButton,
                        "Lessons.fxml",
                        (LessonsController controller) -> controller.setTopic(topic)
                )
        );

        Label progressLabel = new Label(calculateProgress(topic) + "%");
        progressLabel.setPrefWidth(65);
        progressLabel.setAlignment(Pos.CENTER_RIGHT);

        row.getChildren().addAll(
                nameLabel,
                spacer,
                startButton,
                progressLabel
        );

        return row;
    }

    // vypocet percenta dokoncenych lekcii v teme.
    private int calculateProgress(Topic topic) {
        int total = 0;
        int completed = 0;

        for (Lesson lesson : lessons) {

            if (lesson.getTopicId().equals(topic.getId())) {
                total++;

                if (completedLessonIds.contains(lesson.getId())) {
                    completed++;
                }
            }
        }

        // ak tema nema ziadne lekcie.
        if (total == 0) {
            return 0;
        }

        return (int) Math.round(100.0 * completed / total);
    }
}