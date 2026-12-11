package pengoo.attempts;

import pengoo.lessons.Lesson;
import pengoo.lessons.LessonDao;
import pengoo.topics.Topic;
import pengoo.topics.TopicDao;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// StatisticsService pocita statistiku pouzivatela z jeho pokusov o testy.
// Lekcia je dokoncena, ak ma pouzivatel z nej aspon jeden dokonceny test.
// Tema je dokoncena, ak su dokoncene vsetky jej lekcie.
public class StatisticsService {

    private final AttemptDao attemptDao;
    private final LessonDao lessonDao;
    private final TopicDao topicDao;

    public StatisticsService(AttemptDao attemptDao, LessonDao lessonDao, TopicDao topicDao) {
        this.attemptDao = attemptDao;
        this.lessonDao = lessonDao;
        this.topicDao = topicDao;
    }

    // iba dokoncene pokusy (nedokonceny test nema finishedAt), najnovsie ako prve
    public List<Attempt> getFinishedAttempts(long userId) {
        List<Attempt> finished = new ArrayList<>();
        for (Attempt attempt : attemptDao.getByUserId(userId)) {
            if (attempt.getFinishedAt() != null) {
                finished.add(attempt);
            }
        }
        return finished;
    }

    // id vsetkych lekcii, z ktorych ma pouzivatel dokonceny test
    // Set - kazde id je v nom iba raz, aj ked test z lekcie robil viackrat
    public Set<Long> getCompletedLessonIds(long userId) {
        Set<Long> lessonIds = new HashSet<>();
        for (Attempt attempt : getFinishedAttempts(userId)) {
            lessonIds.add(attempt.getLessonId());
        }
        return lessonIds;
    }

    public int countCompletedLessons(long userId) {
        return getCompletedLessonIds(userId).size();
    }

    public int countAllLessons() {
        return lessonDao.getAll().size();
    }

    public int countCompletedTopics(long userId) {
        Set<Long> completedLessonIds = getCompletedLessonIds(userId);
        int count = 0;
        for (Topic topic : topicDao.getAll()) {
            List<Lesson> lessons = lessonDao.getByTopicId(topic.getId());
            if (lessons.isEmpty()) {
                continue;
            }
            boolean allCompleted = true;
            for (Lesson lesson : lessons) {
                if (!completedLessonIds.contains(lesson.getId())) {
                    allCompleted = false;
                }
            }
            if (allCompleted) {
                count++;
            }
        }
        return count;
    }

    public int countAllTopics() {
        return topicDao.getAll().size();
    }
}