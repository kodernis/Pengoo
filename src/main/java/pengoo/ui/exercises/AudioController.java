package pengoo.ui.exercises;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import pengoo.attempts.AttemptQuestion;

import java.nio.file.Path;
import java.util.List;

// controller pre audio cvicenie.
// slovo + 4 nahravky, vyberie spravnu.
// cesta k nahravke je v userData tlacidla.
public class AudioController implements ExerciseController {

    @FXML
    private Label wordLabel;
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

    // prehravac (javafx-media).
    private MediaPlayer mediaPlayer;

    private List<ToggleButton> getButtons() {
        return List.of(answerButton1, answerButton2, answerButton3, answerButton4);
    }

    @Override
    public void setQuestion(AttemptQuestion question) {
        wordLabel.setText(question.getQuestionText());
        answerGroup.selectToggle(null);

        List<ToggleButton> buttons = getButtons();
        List<String> options = question.getOptions();
        for (int i = 0; i < buttons.size(); i++) {
            ToggleButton button = buttons.get(i);
            button.setStyle("");
            if (i < options.size()) {
                // cesta k nahravke.
                String audioPath = options.get(i);
                button.setUserData(audioPath);
                button.setOnAction(event -> play(audioPath));
                button.setVisible(true);
            } else {
                // ak je menej ako 4, skryjeme tlacidla.
                button.setVisible(false);
            }
        }
    }

    // vybrata nahravka alebo null.
    @Override
    public String getSelectedAnswer() {
        ToggleButton selected = (ToggleButton) answerGroup.getSelectedToggle();
        if (selected == null) {
            return null;
        }
        return (String) selected.getUserData();
    }

    // spravna zelena, nespravna cervena.
    @Override
    public void showResult(String correctAnswer) {
        for (ToggleButton button : getButtons()) {
            if (correctAnswer.equals(button.getUserData())) {
                button.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
            } else if (button.isSelected()) {
                button.setStyle("-fx-background-color: #E53935; -fx-text-fill: white;");
            }
        }
    }

    // prehratie nahravky, stara sa zastavi.
    private void play(String audioPath) {
        dispose();
        try {
            Media media = new Media(Path.of(audioPath).toUri().toString());
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.play();
        } catch (MediaException e) {
            // ak sa neda prehrat, ideme dalej bez zvuku.
            mediaPlayer = null;
        }
    }

    // zastavenie prehravaca pri odchode.
    @Override
    public void dispose() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
    }
}