package pengoo.admin;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import pengoo.lessons.Lesson;
import pengoo.lessons.LessonDao;
import pengoo.materials.LearningMaterial;
import pengoo.materials.LearningMaterialDao;
import pengoo.materials.MaterialTranslation;
import pengoo.materials.MaterialTranslationDao;
import pengoo.topics.Topic;
import pengoo.topics.TopicDao;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

// logika admin panelu, kontrola udajov a volanie dao.
// chyba = IllegalArgumentException s klucom prekladu.
public class ContentService {

    private final TopicDao topicDao;
    private final LessonDao lessonDao;
    private final LearningMaterialDao materialDao;
    private final MaterialTranslationDao translationDao;

    public ContentService(TopicDao topicDao, LessonDao lessonDao,
                          LearningMaterialDao materialDao, MaterialTranslationDao translationDao) {
        this.topicDao = topicDao;
        this.lessonDao = lessonDao;
        this.materialDao = materialDao;
        this.translationDao = translationDao;
    }

    // temy

    public List<Topic> getTopics() {
        return topicDao.getAll();
    }

    // id null - nova tema, inak uprava.
    public void saveTopic(Topic topic) {
        if (isBlank(topic.getName())) {
            throw new IllegalArgumentException("admin.error.topicName");
        }
        try {
            if (topic.getId() == null) {
                topicDao.save(topic);
            } else {
                topicDao.update(topic);
            }
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("admin.error.topicDuplicate");
        }
    }

    // lekcie, materialy a preklady zmaze db sama (CASCADE).
    // ak lekcia ma testy, db mazanie nedovoli (RESTRICT).
    public void deleteTopic(Topic topic) {
        try {
            topicDao.delete(topic.getId());
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("admin.error.topicInUse");
        }
    }

    // lekcie

    public List<Lesson> getLessons() {
        return lessonDao.getAll();
    }

    public void saveLesson(Lesson lesson) {
        if (lesson.getTopicId() == null) {
            throw new IllegalArgumentException("admin.error.selectTopic");
        }
        if (isBlank(lesson.getTitle())) {
            throw new IllegalArgumentException("admin.error.lessonTitle");
        }
        checkPosition(lesson.getPosition());
        try {
            if (lesson.getId() == null) {
                lessonDao.save(lesson);
            } else {
                lessonDao.update(lesson);
            }
        } catch (DuplicateKeyException e) {
            // topic_id + position je UNIQUE.
            throw new IllegalArgumentException("admin.error.positionTaken");
        }
    }

    public void deleteLesson(Lesson lesson) {
        try {
            lessonDao.delete(lesson.getId());
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("admin.error.lessonInUse");
        }
    }

    // materialy

    public List<LearningMaterial> getMaterials() {
        return materialDao.getAll();
    }

    public void saveMaterial(LearningMaterial material) {
        if (material.getLessonId() == null) {
            throw new IllegalArgumentException("admin.error.selectLesson");
        }
        if (isBlank(material.getTextEn())) {
            throw new IllegalArgumentException("admin.error.materialText");
        }
        if (material.getMaterialType() == null) {
            throw new IllegalArgumentException("admin.error.materialType");
        }
        checkPosition(material.getPosition());
        try {
            if (material.getId() == null) {
                materialDao.save(material);
            } else {
                materialDao.update(material);
            }
        } catch (DuplicateKeyException e) {
            // lesson_id + position je UNIQUE.
            throw new IllegalArgumentException("admin.error.positionTaken");
        }
    }

    public void deleteMaterial(LearningMaterial material) {
        try {
            materialDao.delete(material.getId());
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("admin.error.materialInUse");
        }
    }

    // preklady

    public List<MaterialTranslation> getTranslations() {
        return translationDao.getAll();
    }

    public void saveTranslation(MaterialTranslation translation) {
        if (translation.getMaterialId() == null) {
            throw new IllegalArgumentException("admin.error.selectMaterial");
        }
        if (translation.getLanguageId() == null) {
            throw new IllegalArgumentException("validation.language");
        }
        if (isBlank(translation.getTranslation())) {
            throw new IllegalArgumentException("admin.error.translationText");
        }
        try {
            if (translation.getId() == null) {
                translationDao.save(translation);
            } else {
                translationDao.update(translation);
            }
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("admin.error.translationDuplicate");
        }
    }

    public void deleteTranslation(MaterialTranslation translation) {
        translationDao.delete(translation.getId());
    }

    // obrazky a audio

    // kopirovanie suboru do media/images alebo media/audio, vrati cestu pre db.
    public String copyMediaFile(File source, String folder) {
        try {
            Path targetFolder = Path.of("media", folder);
            Files.createDirectories(targetFolder);
            // cas v mene aby sa subory neprepisali.
            String fileName = System.currentTimeMillis() + "_" + source.getName();
            Files.copy(source.toPath(), targetFolder.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            return "media/" + folder + "/" + fileName;
        } catch (IOException e) {
            throw new IllegalArgumentException("admin.error.fileCopy");
        }
    }

    // pomocne metody

    private boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    private void checkPosition(Integer position) {
        if (position == null || position < 1) {
            throw new IllegalArgumentException("admin.error.position");
        }
    }
}
