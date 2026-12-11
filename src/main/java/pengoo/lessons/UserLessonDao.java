package pengoo.lessons;

public interface UserLessonDao {
    boolean isStudied(long userId, long lessonId); //vrati z db ci pouzivatel uz ma tento lesson hotovy
    void markStudied(long userId, long lessonId); //zapisuje do db ak pozuvatel uz ma tento lesson hotovy
}
