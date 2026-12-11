package pengoo.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;
import pengoo.Factory;
import pengoo.Session;
import pengoo.attempts.Attempt;
import pengoo.attempts.AttemptQuestion;
import pengoo.exercises.ExerciseService;
import pengoo.lessons.Lesson;
import pengoo.topics.Topic;
import pengoo.ui.exercises.ExerciseController;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

// Controller pre Practice.fxml priebeh testu.
// Do exercisePane nacitava podla typu otazky Choice.fxml alebo Sentence.fxml.
public class PracticeController {

    @FXML
    private Button backButton;

    @FXML
    private Label lessonNameLabel;

    @FXML
    private Label questionNumberLabel;

    @FXML
    private ProgressBar practiceProgressBar;

    @FXML
    private StackPane exercisePane;

    @FXML
    private Label feedbackLabel;

    @FXML
    private Button answerButton;

    private final ExerciseService exerciseService = Factory.INSTANCE.getExerciseService();

    private Lesson lesson;
    private Topic topic;
    private List<AttemptQuestion> questions;
    private int currentIndex = 0;
    // true = na aktualnu otazku uz bolo odpovedane, tlacidlo teraz znamena "Ďalej"
    private boolean answered = false;
    // controller prave zobrazenej ulohy (Choice alebo Sentence)
    private ExerciseController currentExercise;

    @FXML
    void initialize() {
        answerButton.setOnAction(event -> onAnswerButton());
        backButton.setOnAction(event -> exitTest());
    }

    // vola LessonsController pri otvoreni testu
    public void setLesson(Lesson lesson, Topic topic) {
        this.lesson = lesson;
        this.topic = topic;
        lessonNameLabel.setText(lesson.getTitle());

        long userId = Session.getCurrentUser().getId();
        long languageId = Session.getCurrentUser().getPreferredLanguageId();
        questions = exerciseService.startTest(userId, lesson.getId(), languageId);

        if (questions.isEmpty()) {
            feedbackLabel.setText("Lekcia nemá materiály s prekladom, test sa nedá vytvoriť.");
            answerButton.setDisable(true);
            questionNumberLabel.setText("0 / 0");
            return;
        }
        showQuestion();
    }

    // nacita FXML ulohy podla typu otazky a zobrazi ju
    private void showQuestion() {
        AttemptQuestion question = questions.get(currentIndex);

        String fxmlName;
        if (question.getExerciseType().equals(ExerciseService.SENTENCE)) {
            fxmlName = "Sentence.fxml";
        } else {
            fxmlName = "Choice.fxml";
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/pengoo/ui/exercises/" + fxmlName));
            Parent exerciseRoot = loader.load();
            currentExercise = loader.getController();
            currentExercise.setQuestion(question);
            exercisePane.getChildren().setAll(exerciseRoot);
        } catch (IOException e) {
            throw new RuntimeException("Nepodarilo sa nacitat ulohu " + fxmlName, e);
        }

        exercisePane.setDisable(false);
        answered = false;
        feedbackLabel.setText("");
        answerButton.setText("Odpovedať");
        questionNumberLabel.setText((currentIndex + 1) + " / " + questions.size());
        practiceProgressBar.setProgress((double) currentIndex / questions.size());
    }

    // jedno tlacidlo dole: najprv "Odpovedať", po odpovedi "Ďalej" / "Dokončiť"
    private void onAnswerButton() {
        if (!answered) {
            checkAnswer();
        } else if (currentIndex < questions.size() - 1) {
            currentIndex++;
            showQuestion();
        } else {
            finishTest();
        }
    }

    private void checkAnswer() {
        String selected = currentExercise.getSelectedAnswer();
        if (selected == null) {
            feedbackLabel.setText("Najprv vyber odpoveď.");
            return;
        }

        AttemptQuestion question = questions.get(currentIndex);
        boolean correct = exerciseService.answer(question, selected);
        if (correct) {
            feedbackLabel.setText("✔ Správne!");
        } else {
            feedbackLabel.setText("✖ Nesprávne. Správna odpoveď: " + question.getCorrectAnswer());
        }

        // po odpovedi uz nedovolime zmenit vyber
        exercisePane.setDisable(true);
        answered = true;
        practiceProgressBar.setProgress((double) (currentIndex + 1) / questions.size());

        if (currentIndex == questions.size() - 1) {
            answerButton.setText("Dokončiť");
        } else {
            answerButton.setText("Ďalej");
        }
    }

    private void finishTest() {
        Attempt attempt = exerciseService.finishTest(questions.get(0).getAttemptId());

        Alert alert = new Alert(Alert.AlertType.INFORMATION,
                "Výsledok: " + attempt.getScore() + " / " + attempt.getTotalQuestions());
        alert.setTitle("Test dokončený");
        alert.setHeaderText(null);
        alert.showAndWait();

        ScreenSwitcher.switchTo(answerButton, "Results.fxml");
    }

    // pred odchodom z testu sa opytame, ci ho naozaj chce prerusit
    private void exitTest() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Naozaj chceš ukončiť test? Výsledok sa neuloží.");
        alert.setHeaderText(null);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            ScreenSwitcher.switchTo(backButton, "Lessons.fxml",
                    (LessonsController controller) -> controller.setTopic(topic));
        }
    }
}