package pengoo.attempts;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Entita Attempt - jeden pokus o test z lekcie (tabulka attempt).
// Lombok (https://projectlombok.org) vygeneruje gettery, settery a konstruktory.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Attempt {

    private Long id;
    private Long userId;
    private Long lessonId;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;   // null, kym test nie je dokonceny
    private Integer score;              // pocet spravnych odpovedi, null kym test nie je dokonceny
    private Integer totalQuestions;
}
