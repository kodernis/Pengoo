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

    // ComboBox v admin paneli zobrazuje text z toString()
    @Override
    public String toString() {
        return textEn;
    }
}
