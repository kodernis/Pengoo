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

    // tlacidla dame do jedneho zoznamu, aby sme s nimi
    // mohli pracovat v cykle a nemuseli opakovat rovnaky kod.
    private List<ToggleButton> getButtons(){
        return List.of(
                answerButton1,
                answerButton2,
                answerButton3,
                answerButton4
        );
    }


    // nastavenie otazky a moznosti odpovedi.
    @Override
    public void setQuestion(AttemptQuestion question) {

        instructionLabel.setText("Vyber správny preklad");
        materialLabel.setText(question.getQuestionText());

        answerGroup.selectToggle(null); // zrusime predchadzajuci vyber odpovede.

        List<ToggleButton> buttons = getButtons();
        List<String> options = question.getOptions();

        for (int i = 0; i < buttons.size(); i++) {
            buttons.get(i).setText(options.get(i));
            buttons.get(i).setStyle("");
        }
    }

    // Vrati text vybranej odpovede.
    // Ak pouzivatel nic nevybral, vrati null.
    @Override
    public String getSelectedAnswer() {

        ToggleButton selected =
                (ToggleButton) answerGroup.getSelectedToggle();
        if (selected == null) {
            return null;
        }

        return selected.getText();
    }


    // spravnu odpoved zafarbime na zeleno
    // a vybranu nespravnu odpoved na cerveno.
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