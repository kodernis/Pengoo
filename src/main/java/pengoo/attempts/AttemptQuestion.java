package pengoo.attempts;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

// Entita AttemptQuestion - jedna vygenerovana otazka v pokuse (tabulka attempt_question).
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttemptQuestion {

    private Long id;
    private Long attemptId;
    private Long materialId;        // z ktoreho slova / frazy / vety je otazka
    private Integer questionNumber; // poradie otazky v teste: 1, 2, 3...
    private String exerciseType;    // CHOICE, AUDIO, SENTENCE, MATCHING
    private String questionText;
    private String correctAnswer;
    private List<String> options;   // moznosti odpovede, v databaze ulozene ako JSON (stlpec JSONB)
}
