package pengoo.lessons;

import java.util.List;

public interface LessonDao {

    List<Lesson> getAll();
    Lesson getById(long id);
    List<Lesson> getByTopicId(long topicId); //podla foreign key(temy) vrati lekcie


    //Pre admina
    Lesson save(Lesson lesson);
    void update(Lesson lesson);
    void delete(long id);
}
