package pengoo.attempts;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

// otazka v pokuse (tabulka attempt_question).
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttemptQuestion {

    private Long id;
    private Long attemptId;
    private Long materialId;        // z ktoreho materialu je otazka
    private Integer questionNumber; // poradie otazky
    private String exerciseType;    // CHOICE, AUDIO, SENTENCE, MATCHING
    private String questionText;
    private String correctAnswer;
    private List<String> options;   // moznosti, v db ako JSONB
}
