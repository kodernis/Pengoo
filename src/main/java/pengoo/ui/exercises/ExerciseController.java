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

    // Uvolnenie prostriedkov pri opusteni cvicenia.
    // Pouziva sa hlavne na zastavenie a uvolnenie prehravaca audia.
    // Ostatne cvicenia nemusia tuto metodu implementovat.
    default void dispose(){}
}