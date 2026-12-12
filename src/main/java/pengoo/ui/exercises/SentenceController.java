package pengoo.ui.exercises;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import pengoo.attempts.AttemptQuestion;

import java.util.List;

// Controller pre exercises/Sentence.fxml doplnenie chybajuceho slova do vety.
public class SentenceController implements ExerciseController {

    @FXML
    private Label instructionLabel;
    @FXML
    private Label sentenceLabel;
    @FXML
    private ToggleGroup answerGroup;
    @FXML
    private ToggleButton answerButton1;
    @FXML
    private ToggleButton answerButton2;
    @FXML
    private ToggleButton answerButton3;
    @FXML
    private ToggleButton answerButton4;


    private List<ToggleButton> getButtons(){
        return List.of(
                answerButton1,
                answerButton2,
                answerButton3,
                answerButton4
        );
    }

    @Override
    public void setQuestion(AttemptQuestion question) {

        instructionLabel.setText("Doplň chýbajúce slovo");
        sentenceLabel.setText(question.getQuestionText());

        answerGroup.selectToggle(null);

        List<ToggleButton> buttons = getButtons();
        List<String> options = question.getOptions();

        for (int i = 0; i < buttons.size(); i++) {
            buttons.get(i).setText(options.get(i));
            buttons.get(i).setStyle("");
        }
    }

    @Override
    public String getSelectedAnswer() {

        ToggleButton selected =
                (ToggleButton) answerGroup.getSelectedToggle();
        if (selected == null) {
            return null;
        }

        return selected.getText();
    }

    @Override
    public void showResult(String correctAnswer) {

        for (ToggleButton button : getButtons()) {
            if (button.getText().equals(correctAnswer)) {
                button.setStyle(
                        "-fx-background-color: #4CAF50;"
                                + "-fx-text-fill: white;"
                );
            } else if (button.isSelected()) {
                button.setStyle(
                        "-fx-background-color: #E53935;"
                                + "-fx-text-fill: white;"
                );
            }
        }
    }
}