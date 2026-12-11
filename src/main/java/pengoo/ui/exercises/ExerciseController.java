package pengoo.ui.exercises;

import pengoo.attempts.AttemptQuestion;

// Spolocne rozhranie pre vsetky typy uloh (Choice, Sentence...).
// PracticeController vdaka nemu nemusi vediet, aky typ ulohy prave zobrazuje.
public interface ExerciseController {

    // zobrazi otazku
    void setQuestion(AttemptQuestion question);

    // vrati odpoved, ktoru pouzivatel vybral, alebo null
    String getSelectedAnswer();
}