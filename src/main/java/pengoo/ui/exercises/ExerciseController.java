package pengoo.ui.exercises;

import pengoo.attempts.AttemptQuestion;

// spolocne rozhranie pre cvicenia.
// PracticeController nemusi vediet typ cvicenia.
public interface ExerciseController {

    // zobrazenie otazky.
    void setQuestion(AttemptQuestion question);

    // vybrata odpoved alebo null.
    String getSelectedAnswer();

    void showResult(String correctAnswer); //vizualne ukazuje result odpovede (green, red)

    // pri odchode z cvicenia, hlavne pre audio prehravac.
    // ostatne cvicenia ju nemusia mat.
    default void dispose(){}
}