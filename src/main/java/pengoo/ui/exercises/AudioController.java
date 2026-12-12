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

// Controller pre exercises/Audio.fxml - pouzivatel vidi anglicke slovo
// a zo 4 nahravok vyberie tu, v ktorej zaznie toto slovo.
// Kazde tlacidlo si pamata cestu k svojej nahravke (userData) a po kliknuti ju prehra.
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

    // JavaFX Media (modul javafx-media) - prehravanie zvuku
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
                // cesta k nahravke, napr. "media/audio/apple.mp3"
                String audioPath = options.get(i);
                button.setUserData(audioPath);
                button.setOnAction(event -> play(audioPath));
                button.setVisible(true);
            } else {
                // ak je menej nahravok ako 4, zvysne tlacidla skryjeme
                button.setVisible(false);
            }
        }
    }

    // vrati cestu k vybratej nahravke, alebo null
    @Override
    public String getSelectedAnswer() {
        ToggleButton selected = (ToggleButton) answerGroup.getSelectedToggle();
        if (selected == null) {
            return null;
        }
        return (String) selected.getUserData();
    }

    // spravnu nahravku zafarbime na zeleno, vybratu nespravnu na cerveno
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

    // prehra nahravku; predchadzajucu najprv zastavi
    private void play(String audioPath) {
        dispose();
        try {
            Media media = new Media(Path.of(audioPath).toUri().toString());
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.play();
        } catch (MediaException e) {
            // subor sa neda prehrat - cvicenie pokracuje bez zvuku
            mediaPlayer = null;
        }
    }

    // pri odchode z cvicenia zastavime a uvolnime prehravac
    @Override
    public void dispose() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
    }
}