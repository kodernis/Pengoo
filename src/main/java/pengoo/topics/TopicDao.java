package pengoo.topics;

import java.util.List;

public interface TopicDao {
    List<Topic> getAll();
    Topic getById(long id);


    //pre admina
    Topic save(Topic topic);
    void update(Topic topic);
    void delete(long id);
}
