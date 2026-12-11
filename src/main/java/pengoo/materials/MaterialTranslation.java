package pengoo.materials;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaterialTranslation {
    private Long id;
    private Long materialId;
    private Long languageId;
    private String translation;
}
