package pengoo.attempts;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Entita AttemptAnswer - odpoved pouzivatela na jednu otazku (tabulka attempt_answer).
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttemptAnswer {

    private Long id;
    private Long attemptQuestionId;
    private String submittedAnswer;
    private boolean correct;
    private LocalDateTime answeredAt;
}
