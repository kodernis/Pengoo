package pengoo.lessons;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Lesson {
   private Long id;
   private Long topicId;
   private String title;
   private Integer position;

   // ComboBox v admin paneli zobrazuje text z toString()
   @Override
   public String toString() {
      return title;
   }
}
