package pengoo.materials;

import java.util.List;

public interface LearningMaterialDao {

    List<LearningMaterial> getAll();
    LearningMaterial getById(long id);
    List<LearningMaterial> getByLessonId(long lessonId); //podla foreign key(lesson) vrati materialy

    //Pre admina
    LearningMaterial save(LearningMaterial material);
    void update(LearningMaterial material);
    void delete(long id);
}
