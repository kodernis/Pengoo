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

   // pre ComboBox v admin paneli.
   @Override
   public String toString() {
      return title;
   }
}
