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
import pengoo.exercises.PracticeService;
import pengoo.exercises.ExerciseType;
import pengoo.lessons.Lesson;
import pengoo.topics.Topic;
import pengoo.ui.exercises.ExerciseController;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

// controller pre priebeh testu.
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

    private final PracticeService practiceService =
            Factory.INSTANCE.getPracticeService();

    private Lesson lesson;
    private Topic topic;

    private List<AttemptQuestion> questions;
    private int currentIndex = 0;
    private boolean answered = false;

    private ExerciseController currentExercise;

    @FXML
    void initialize() {
        answerButton.setOnAction(event -> onAnswerButton());
        backButton.setOnAction(event -> exitTest());
    }

    // spustenie testu vybranej lekcie.
    public void setLesson(Lesson lesson, Topic topic) {

        this.lesson = lesson;
        this.topic = topic;

        currentIndex = 0;
        answered = false;

        lessonNameLabel.setText(lesson.getTitle());

        long userId = Session.getCurrentUser().getId();
        long languageId = Session.getCurrentUser()
                .getPreferredLanguageId();

        questions = practiceService.startTest(
                userId,
                lesson.getId(),
                languageId
        );

        if (questions.isEmpty()) {
            feedbackLabel.setText(
                    "Pre túto lekciu sa nedá vytvoriť test."
            );
            questionNumberLabel.setText("0 / 0");
            practiceProgressBar.setProgress(0);
            answerButton.setDisable(true);
            return;
        }

        answerButton.setDisable(false);
        showQuestion();
    }

    // nacitanie cvicenia podla typu otazky.
    private void showQuestion() {
        disposeExercise();

        AttemptQuestion question = questions.get(currentIndex);
        String fxml;

        if (question.getExerciseType().equals(
                ExerciseType.SENTENCE.name())) {
            fxml = "Sentence.fxml";
        } else if (question.getExerciseType().equals(
                ExerciseType.CHOICE.name())) {
            fxml = "Choice.fxml";
        } else {
            throw new IllegalStateException(
                    "Nepodporovany typ cvicenia: "
                            + question.getExerciseType()
            );
        }
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/pengoo/ui/exercises/" + fxml
                    )
            );

            Parent exerciseRoot = loader.load();
            currentExercise = loader.getController();
            currentExercise.setQuestion(question);
            exercisePane.getChildren().setAll(exerciseRoot);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        exercisePane.setDisable(false);

        answered = false;
        feedbackLabel.setText("");
        answerButton.setText("Odpovedať");

        questionNumberLabel.setText((currentIndex + 1) + " / " + questions.size());

        practiceProgressBar.setProgress(
                (double) currentIndex / questions.size()
        );
    }

    // kontrola odpovede alebo prechod na dalsiu otazku.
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

    // kontrola a ulozenie odpovede.
    private void checkAnswer() {

        String selectedAnswer = currentExercise.getSelectedAnswer();

        if (selectedAnswer == null) {
            feedbackLabel.setText("Najprv vyber odpoveď.");
            return;
        }

        AttemptQuestion question = questions.get(currentIndex);
        boolean correct = practiceService.answer(question, selectedAnswer);

        //ukazem sparvnu odpoved
        currentExercise.showResult(question.getCorrectAnswer());

        if (correct) {
            feedbackLabel.setText("Správne!");
        } else {
            feedbackLabel.setText(
                    "Nesprávne. Správna odpoveď: "
                            + question.getCorrectAnswer()
            );
        }

        exercisePane.setDisable(true);
        answered = true;

        practiceProgressBar.setProgress((double) (currentIndex + 1) / questions.size());

        if (currentIndex == questions.size() - 1) {
            answerButton.setText("Dokončiť");
        } else {
            answerButton.setText("Ďalej");
        }
    }

    // ukoncenie testu a zobrazenie vysledkov.
    private void finishTest() {
        disposeExercise();

        long attemptId = questions.get(0).getAttemptId();
        Attempt attempt = practiceService.finishTest(attemptId);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Test dokončený");
        alert.setHeaderText(null);

        alert.setContentText(
                "Výsledok: " + attempt.getScore()
                        + " / " + attempt.getTotalQuestions()
        );

        alert.showAndWait();

        ScreenSwitcher.switchTo(
                answerButton,
                "Results.fxml"
        );
    }

    // prerusenie nedokonceneho testu.
    private void exitTest() {

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Naozaj chceš ukončiť test? "
                        + "Test nebude označený ako dokončený."
        );
        alert.setHeaderText(null);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            disposeExercise();
            ScreenSwitcher.switchTo(
                    backButton,
                    "Lessons.fxml",
                    (LessonsController controller) ->
                            controller.setTopic(topic)
            );
        }
    }
    // Uvolnenie prostriedkov pred opustenim aktualneho cvicenia.
    private void disposeExercise() {
        if (currentExercise != null) {
            currentExercise.dispose();
        }
    }
}