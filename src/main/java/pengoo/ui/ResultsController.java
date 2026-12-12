package pengoo.ui;

import pengoo.I18n;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.kordamp.ikonli.javafx.FontIcon;
import pengoo.Factory;
import pengoo.Session;
import pengoo.attempts.Attempt;
import pengoo.attempts.StatisticsService;
import pengoo.lessons.Lesson;
import pengoo.topics.Topic;

import java.time.format.DateTimeFormatter;
import java.util.List;

// Controller pre Results.fxml - statistika a historia testov s filtrom podla temy.
public class ResultsController {

    private final String allTopics = I18n.get("results.allTopics");

    @FXML
    private Button backButton;

    @FXML
    private Label completedTopicsLabel;

    @FXML
    private Label completedLessonsLabel;

    @FXML
    private Label completedTestsLabel;

    @FXML
    private ComboBox<String> topicFilterBox;

    @FXML
    private VBox attemptsBox;

    private final StatisticsService statisticsService = Factory.INSTANCE.getStatisticsService();
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private List<Attempt> attempts;
    private List<Lesson> lessons;
    private List<Topic> topics;

    @FXML
    void initialize() {
        long userId = Session.getCurrentUser().getId();

        // nacitame vsetko raz, potom uz iba filtrujeme v pamati
        attempts = statisticsService.getFinishedAttempts(userId);
        lessons = Factory.INSTANCE.getLessonDao().getAll();
        topics = Factory.INSTANCE.getTopicDao().getAll();

        // statistika hore
        completedTopicsLabel.setText(statisticsService.countCompletedTopics(userId)
                + " / " + statisticsService.countAllTopics());
        completedLessonsLabel.setText(statisticsService.countCompletedLessons(userId)
                + " / " + statisticsService.countAllLessons());
        completedTestsLabel.setText(String.valueOf(attempts.size()));

        // filter: "Všetky témy" + nazvy vsetkych tem
        topicFilterBox.getItems().add(allTopics);
        for (Topic topic : topics) {
            topicFilterBox.getItems().add(topic.getName());
        }
        topicFilterBox.setValue(allTopics);
        // pri zmene filtra znova vykreslime zoznam
        topicFilterBox.setOnAction(event -> showAttempts());

        showAttempts();
    }

    // vykresli historiu testov podla vybratej temy vo filtri
    private void showAttempts() {
        attemptsBox.getChildren().clear();
        String selectedTopic = topicFilterBox.getValue();

        for (Attempt attempt : attempts) {
            Lesson lesson = findLesson(attempt.getLessonId());
            Topic topic = findTopic(lesson.getTopicId());
            if (selectedTopic.equals(allTopics) || selectedTopic.equals(topic.getName())) {
                attemptsBox.getChildren().add(createAttemptRow(attempt, lesson, topic));
            }
        }

        if (attemptsBox.getChildren().isEmpty()) {
            attemptsBox.getChildren().add(new Label(I18n.get("results.noAttempts")));
        }
    }

    // jeden riadok historie: lekcia, tema a datum, pocet chyb, ikona
    private HBox createAttemptRow(Attempt attempt, Lesson lesson, Topic topic) {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(15, 20, 15, 20));
        row.setMinHeight(80);
        row.getStyleClass().add("attempt-row");

        Label lessonLabel = new Label(lesson.getTitle());
        lessonLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        Label infoLabel = new Label(topic.getName() + " - " + attempt.getFinishedAt().format(dateFormat));
        infoLabel.setFont(Font.font(14));
        VBox textBox = new VBox(5, lessonLabel, infoLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        int mistakes = attempt.getTotalQuestions() - attempt.getScore();
        Label mistakesLabel = new Label(I18n.get("results.errors") + " " + mistakes);
        mistakesLabel.setFont(Font.font(16));

        // Ikonli (https://kordamp.org/ikonli/) - ikona podla toho, ci bol test bez chyby
        FontIcon icon = new FontIcon();
        if (mistakes == 0) {
            icon.setIconLiteral("fas-check-circle");
            icon.getStyleClass().add("status-success");
        } else {
            icon.setIconLiteral("fas-times-circle");
            icon.getStyleClass().add("status-error");
        }
        icon.setIconSize(22);

        row.getChildren().addAll(textBox, spacer, mistakesLabel, icon);
        return row;
    }

    private Lesson findLesson(long lessonId) {
        for (Lesson lesson : lessons) {
            if (lesson.getId() == lessonId) {
                return lesson;
            }
        }
        return null;
    }

    private Topic findTopic(long topicId) {
        for (Topic topic : topics) {
            if (topic.getId() == topicId) {
                return topic;
            }
        }
        return null;
    }

    @FXML
    void goBack() {
        ScreenSwitcher.switchTo(backButton, "Topics.fxml");
    }
}