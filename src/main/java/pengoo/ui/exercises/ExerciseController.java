package pengoo.ui.exercises;

import pengoo.attempts.AttemptQuestion;

// Spolocne rozhranie pre vsetky typy uloh (Choice, Sentence...).
// PracticeController vdaka nemu nemusi vediet, aky typ ulohy prave zobrazuje.
public interface ExerciseController {

    // zobrazi otazku
    void setQuestion(AttemptQuestion question);

    // vrati odpoved, ktoru pouzivatel vybral, alebo null
    String getSelectedAnswer();

    void showResult(String correctAnswer); //vizualne ukazuje result odpovede (green, red)

    // Uvolnenie prostriedkov pri opusteni cvicenia.
    // Pouziva sa hlavne na zastavenie a uvolnenie prehravaca audia.
    // Ostatne cvicenia nemusia tuto metodu implementovat.
    default void dispose(){}
}