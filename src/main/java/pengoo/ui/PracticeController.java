package pengoo.ui;

import pengoo.I18n;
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
import pengoo.ui.exercises.MatchingController;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;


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

    // otazky, na ktore pouzivatel odpovedal nespravne.
    private final List<AttemptQuestion> wrongQuestions = new ArrayList<>();

    // pocet spravne zodpovedanych otazok.
    private int correctCount = 0;

    // povodny pocet otazok na vypocet celkoveho progresu.
    private int initialQuestionCount = 0;

    private ExerciseController currentExercise;

    // MATCHING ma na jednej obrazovke viac otazok naraz, preto ma vlastny controller a skupinu otazok
    private MatchingController currentMatching;
    private List<AttemptQuestion> matchingGroup;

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

        initialQuestionCount = questions.size();
        correctCount = 0;
        wrongQuestions.clear();

        if (questions.isEmpty()) {
            feedbackLabel.setText(
                    I18n.get("practice.noQuestions")
            );
            questionNumberLabel.setText(I18n.get("practice.remaining") + " 0");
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
        currentExercise = null;
        currentMatching = null;

        AttemptQuestion question = questions.get(currentIndex);
        String type = question.getExerciseType();

        try {
            if (type.equals(ExerciseType.MATCHING.name())) {
                FXMLLoader loader = loadExercise("Matching.fxml");
                matchingGroup = getMatchingGroup();
                currentMatching = loader.getController();
                currentMatching.setQuestions(matchingGroup);
            } else {
                FXMLLoader loader = loadExercise(getFxmlName(type));
                currentExercise = loader.getController();
                currentExercise.setQuestion(question);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        exercisePane.setDisable(false);

        answered = false;
        feedbackLabel.setText("");
        answerButton.setText(I18n.get("practice.answer"));

        updateProgress();
    }

    // nacita FXML cvicenia do exercisePane a vrati loader (z neho ziskame controller)
    private FXMLLoader loadExercise(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/pengoo/ui/exercises/" + fxml),
                I18n.getBundle()
        );
        Parent exerciseRoot = loader.load();
        exercisePane.getChildren().setAll(exerciseRoot);
        return loader;
    }

    // FXML pre cvicenia s jednou otazkou na obrazovke
    private String getFxmlName(String type) {
        if (type.equals(ExerciseType.SENTENCE.name())) {
            return "Sentence.fxml";
        }
        if (type.equals(ExerciseType.CHOICE.name())) {
            return "Choice.fxml";
        }
        if (type.equals(ExerciseType.AUDIO.name())) {
            return "Audio.fxml";
        }
        throw new IllegalStateException("Nepodporovany typ cvicenia: " + type);
    }

    // jedno MATCHING cvicenie = po sebe iduce otazky typu MATCHING s rovnakymi moznostami (najviac 4)
    private List<AttemptQuestion> getMatchingGroup() {
        List<AttemptQuestion> group = new ArrayList<>();
        List<String> options = questions.get(currentIndex).getOptions();
        for (int i = currentIndex; i < questions.size() && group.size() < 4; i++) {
            AttemptQuestion question = questions.get(i);
            if (!question.getExerciseType().equals(ExerciseType.MATCHING.name())
                    || !question.getOptions().equals(options)) {
                break;
            }
            group.add(question);
        }
        return group;
    }

    // kontrola odpovede alebo prechod na dalsiu otazku.
    private void onAnswerButton() {

        if (!answered) {
            checkAnswer();
        } else if (currentIndex < questions.size() - 1) {
            currentIndex++;
            showQuestion();
        } else if (!wrongQuestions.isEmpty()) {
            nextRound();
        } else {
            finishTest();
        }
    }

    // spustenie dalsieho kola iba s nespravnymi otazkami.
    private void nextRound() {

        questions = practiceService.repeatQuestions(wrongQuestions);

        // vycistime zoznam pre nespravne odpovede z noveho kola.
        wrongQuestions.clear();
        currentIndex = 0;

        showQuestion();
    }

    // aktualizacia progresu a poctu zostavajucich otazok.
    private void updateProgress() {
        questionNumberLabel.setText(
                I18n.get("practice.remaining") + " " + (initialQuestionCount - correctCount)
        );
        practiceProgressBar.setProgress((double) correctCount / initialQuestionCount);
    }

    // kontrola a ulozenie odpovede.
    private void checkAnswer() {

        if (currentMatching != null) {
            checkMatching();
            return;
        }

        String selectedAnswer = currentExercise.getSelectedAnswer();

        if (selectedAnswer == null) {
            feedbackLabel.setText(I18n.get("practice.selectAnswer"));
            return;
        }

        AttemptQuestion question = questions.get(currentIndex);
        boolean correct = practiceService.answer(question, selectedAnswer);

        //ukazeme sparvnu odpoved
        currentExercise.showResult(question.getCorrectAnswer());


        // nespravne otazky si odlozime na dalsie kolo a napiseme text
        if (correct) {
            correctCount++;
            feedbackLabel.setText(I18n.get("practice.correct"));
        } else {
            wrongQuestions.add(question);
            if (question.getExerciseType().equals(ExerciseType.AUDIO.name())) {
                // spravna odpoved je cesta k suboru - nevypisujeme ju, spravnu nahravku ukaze zelena farba
                feedbackLabel.setText(I18n.get("practice.wrong"));
            } else {
                feedbackLabel.setText(
                        I18n.get("practice.incorrect") + " " + question.getCorrectAnswer()
                );
            }
        }

        afterAnswer();
    }

    // kontrola MATCHING - kazda dvojica je samostatna otazka a ulozi sa ako samostatna odpoved
    private void checkMatching() {
        List<String> answers = currentMatching.getAnswers();
        if (answers == null) {
            feedbackLabel.setText(I18n.get("exercise.matching.selectAll"));
            return;
        }

        int correctPairs = 0;
        for (int i = 0; i < matchingGroup.size(); i++) {
            AttemptQuestion question = matchingGroup.get(i);
            if (practiceService.answer(question, answers.get(i))) {
                correctCount++;
                correctPairs++;
            } else {
                wrongQuestions.add(question);
            }
        }
        currentMatching.showResults();
        feedbackLabel.setText(I18n.get("practice.correctPairs") + " " + correctPairs + " / " + matchingGroup.size());

        // preskocime ostatne otazky tejto skupiny - uz su zodpovedane
        currentIndex += matchingGroup.size() - 1;
        afterAnswer();
    }

    // spolocne po kazdej odpovedi: zakazat zmenu odpovede, progres, text tlacidla
    private void afterAnswer() {
        exercisePane.setDisable(true);
        answered = true;

        updateProgress();

        if (correctCount == initialQuestionCount) {
            answerButton.setText(I18n.get("common.finish"));
        } else {
            answerButton.setText(I18n.get("common.next"));
        }
    }

    // ukoncenie testu a zobrazenie vysledkov.
    private void finishTest() {
        disposeExercise();

        long attemptId = questions.get(0).getAttemptId();
        Attempt attempt = practiceService.finishTest(attemptId);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(I18n.get("practice.completed"));
        alert.setHeaderText(null);

        alert.setContentText(
                I18n.get("practice.result") + " " + attempt.getScore()
                        + " / " + attempt.getTotalQuestions()
        );

        ((Button) alert.getDialogPane().lookupButton(ButtonType.OK))
                .setText(I18n.get("common.ok"));
        ScreenSwitcher.styleDialog(backButton, alert);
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
                I18n.get("practice.exitConfirmation")
        );
        alert.setTitle(I18n.get("practice.exitTitle"));
        alert.setHeaderText(null);
        ((Button) alert.getDialogPane().lookupButton(ButtonType.OK))
                .setText(I18n.get("common.ok"));
        ((Button) alert.getDialogPane().lookupButton(ButtonType.CANCEL))
                .setText(I18n.get("common.cancel"));
        ScreenSwitcher.styleDialog(backButton, alert);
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