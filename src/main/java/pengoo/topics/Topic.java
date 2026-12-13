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

    // pre ComboBox v admin paneli.
    @Override
    public String toString() {
        return name;
    }
}
