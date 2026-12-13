package pengoo.materials;


import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LearningMaterial {
    private Long id;
    private Long lessonId;
    private String textEn;
    private MaterialType materialType;
    private String transcription;
    private String level;
    private String imageUrl;
    private String audioUrl;
    private Integer position;

    // pre ComboBox v admin paneli.
    @Override
    public String toString() {
        return textEn;
    }
}
