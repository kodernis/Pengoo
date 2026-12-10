package pengoo.topics;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class Topic {
    private Long id;
    private String name;
    private String description;
}
