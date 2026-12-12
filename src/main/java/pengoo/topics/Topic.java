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

    // ComboBox v admin paneli zobrazuje text z toString()
    @Override
    public String toString() {
        return name;
    }
}
