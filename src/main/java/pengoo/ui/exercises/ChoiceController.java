package pengoo.ui.exercises;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import pengoo.attempts.AttemptQuestion;

import java.util.List;

// Controller pre exercises/Choice.fxml - vyber spravny preklad zo 4 moznosti.
public class ChoiceController implements ExerciseController {

    @FXML
    private Label instructionLabel;

    @FXML
    private Label materialLabel;

    // ToggleGroup - z tlacidiel v skupine moze byt vybrate iba jedno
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

    @Override
    public void setQuestion(AttemptQuestion question) {
        instructionLabel.setText("Vyber správny preklad");
        materialLabel.setText(question.getQuestionText());

        List<ToggleButton> buttons = List.of(answerButton1, answerButton2, answerButton3, answerButton4);
        List<String> options = question.getOptions();
        for (int i = 0; i < buttons.size(); i++) {
            ToggleButton button = buttons.get(i);
            if (i < options.size()) {
                button.setText(options.get(i));
                button.setVisible(true);
            } else {
                // ak je menej moznosti ako 4, zvysne tlacidla skryjeme
                button.setVisible(false);
            }
        }
    }

    @Override
    public String getSelectedAnswer() {
        ToggleButton selected = (ToggleButton) answerGroup.getSelectedToggle();
        if (selected == null) {
            return null;
        }
        return selected.getText();
    }
}