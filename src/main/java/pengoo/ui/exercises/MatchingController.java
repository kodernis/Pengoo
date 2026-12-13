package pengoo.ui.exercises;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import pengoo.I18n;
import pengoo.attempts.AttemptQuestion;

import java.util.ArrayList;
import java.util.List;

// controller pre matching, vlavo slova vpravo preklady.
// klik na slovo a potom na preklad = dvojica.
// jedno cvicenie = max 4 otazky.
public class MatchingController {

    @FXML
    private Button wordButton1;
    @FXML
    private Button wordButton2;
    @FXML
    private Button wordButton3;
    @FXML
    private Button wordButton4;
    @FXML
    private Button translationButton1;
    @FXML
    private Button translationButton2;
    @FXML
    private Button translationButton3;
    @FXML
    private Button translationButton4;
    @FXML
    private Label pairsCountLabel;

    private static final String SELECTED_STYLE = "-fx-background-color: #90CAF9;";
    private static final String PAIRED_STYLE = "-fx-background-color: #CFD8DC;";
    private static final String CORRECT_STYLE = "-fx-background-color: #4CAF50; -fx-text-fill: white;";
    private static final String WRONG_STYLE = "-fx-background-color: #E53935; -fx-text-fill: white;";

    private List<AttemptQuestion> questions;
    // preklad priradeny k slovu i, null = nic.
    private final List<String> answers = new ArrayList<>();
    // vybrate slovo, -1 = ziadne.
    private int selectedWordIndex = -1;

    private List<Button> getWordButtons() {
        return List.of(wordButton1, wordButton2, wordButton3, wordButton4);
    }

    private List<Button> getTranslationButtons() {
        return List.of(translationButton1, translationButton2, translationButton3, translationButton4);
    }

    @FXML
    void initialize() {
        // poradove cislo tlacidla.
        for (int i = 0; i < 4; i++) {
            int index = i;
            getWordButtons().get(i).setOnAction(event -> clickWord(index));
            getTranslationButtons().get(i).setOnAction(event -> clickTranslation(index));
        }
    }

    // vsetky otazky maju rovnake moznosti.
    public void setQuestions(List<AttemptQuestion> questions) {
        this.questions = questions;
        answers.clear();
        selectedWordIndex = -1;

        List<String> translations = questions.get(0).getOptions();
        for (int i = 0; i < 4; i++) {
            Button wordButton = getWordButtons().get(i);
            if (i < questions.size()) {
                wordButton.setText(questions.get(i).getQuestionText());
                wordButton.setVisible(true);
                answers.add(null);
            } else {
                wordButton.setVisible(false);
            }

            Button translationButton = getTranslationButtons().get(i);
            if (i < translations.size()) {
                translationButton.setText(translations.get(i));
                translationButton.setVisible(true);
            } else {
                translationButton.setVisible(false);
            }
        }
        refreshButtons();
    }

    private void clickWord(int index) {
        if (answers.get(index) != null) {
            // druhy klik zrusi dvojicu.
            answers.set(index, null);
            selectedWordIndex = -1;
        } else {
            selectedWordIndex = index;
        }
        refreshButtons();
    }

    private void clickTranslation(int index) {
        String translation = getTranslationButtons().get(index).getText();
        if (selectedWordIndex == -1 || answers.contains(translation)) {
            return;
        }
        answers.set(selectedWordIndex, translation);
        selectedWordIndex = -1;
        refreshButtons();
    }

    // farby tlacidiel a pocet dvojic.
    private void refreshButtons() {
        int pairs = 0;
        for (int i = 0; i < answers.size(); i++) {
            Button wordButton = getWordButtons().get(i);
            if (answers.get(i) != null) {
                wordButton.setStyle(PAIRED_STYLE);
                pairs++;
            } else if (i == selectedWordIndex) {
                wordButton.setStyle(SELECTED_STYLE);
            } else {
                wordButton.setStyle("");
            }
        }
        for (Button translationButton : getTranslationButtons()) {
            if (answers.contains(translationButton.getText())) {
                translationButton.setStyle(PAIRED_STYLE);
            } else {
                translationButton.setStyle("");
            }
        }
        pairsCountLabel.setText(I18n.get("exercise.matching.pairs") + " " + pairs + " / " + answers.size());
    }

    // priradene preklady alebo null ak nie su vsetky.
    public List<String> getAnswers() {
        if (answers.contains(null)) {
            return null;
        }
        return new ArrayList<>(answers);
    }

    // spravne zelena, nespravne cervena.
    public void showResults() {
        for (int i = 0; i < answers.size(); i++) {
            boolean correct = answers.get(i).equals(questions.get(i).getCorrectAnswer());
            String style = correct ? CORRECT_STYLE : WRONG_STYLE;
            getWordButtons().get(i).setStyle(style);
            for (Button translationButton : getTranslationButtons()) {
                if (translationButton.getText().equals(answers.get(i))) {
                    translationButton.setStyle(style);
                }
            }
        }
    }
}