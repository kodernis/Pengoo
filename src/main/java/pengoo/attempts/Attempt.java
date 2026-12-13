package pengoo.attempts;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// pokus o test z lekcie (tabulka attempt).
// Lombok (https://projectlombok.org) - gettery, settery, konstruktory.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Attempt {

    private Long id;
    private Long userId;
    private Long lessonId;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;   // null ak test nie je hotovy
    private Integer score;              // pocet spravnych, null ak nie je hotovy
    private Integer totalQuestions;
}
