package pengoo;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import pengoo.admin.ContentService;
import pengoo.attempts.AttemptAnswerDao;
import pengoo.attempts.AttemptDao;
import pengoo.attempts.AttemptQuestionDao;
import pengoo.attempts.PostgresAttemptAnswerDao;
import pengoo.attempts.PostgresAttemptDao;
import pengoo.attempts.PostgresAttemptQuestionDao;
import pengoo.attempts.StatisticsService;
import pengoo.exercises.ExerciseService;

import pengoo.languages.LanguageDao;
import pengoo.languages.PostgresLanguageDao;

import pengoo.materials.*;
import pengoo.topics.PostgresTopicDao;
import pengoo.topics.TopicDao;


import pengoo.lessons.LessonDao;
import pengoo.lessons.PostgresLessonDao;

import pengoo.lessons.UserLessonDao;
import pengoo.lessons.PostgresUserLessonDao;

import pengoo.exercises.PracticeService;

import pengoo.users.PostgresUserDao;
import pengoo.users.UserDao;
import pengoo.users.UserService;

import java.util.TimeZone;

// Factory jedno miesto, kde sa vytvaraju objekty pre celu aplikaciu (navrhovy vzor Factory).
// enum s jednou hodnotou INSTANCE zaruci, ze Factory existuje iba raz (singleton).
// Kazdy objekt sa vytvori az pri prvom pouziti a potom sa uz iba vracia ten isty.
public enum Factory {
    INSTANCE;

    private JdbcTemplate jdbcTemplate;
    private LanguageDao languageDao;
    private UserDao userDao;
    private UserService userService;
    private TopicDao topicDao;
    private LessonDao lessonDao;
    private AttemptDao attemptDao;
    private LearningMaterialDao learningMaterialDao;
    private MaterialTranslationDao materialTranslationDao;
    private AttemptQuestionDao attemptQuestionDao;
    private AttemptAnswerDao attemptAnswerDao;
    private StatisticsService statisticsService;
    private UserLessonDao userLessonDao;
    private ExerciseService exerciseService;
    private PracticeService practiceService;
    private ContentService contentService;


    // Windows hlasi staru casovu zonu "Europe/Kiev", ktoru novsi PostgreSQL nepozna.
    // Preto ju zmenime na nove meno "Europe/Kyiv". Volame aj z testov.
    public static void fixTimeZone() {
        if (TimeZone.getDefault().getID().equals("Europe/Kiev")) {
            TimeZone.setDefault(TimeZone.getTimeZone("Europe/Kyiv"));
        }
    }

    public JdbcTemplate getJdbcTemplate() {
        if (jdbcTemplate == null) {
            fixTimeZone();
            // HikariCP (https://github.com/brettwooldridge/HikariCP) connection pool,
            // drzi otvorene spojenia s databazou a pouziva ich opakovane.
            // Udaje musia sediet s docker-compose.yaml.
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:postgresql://localhost:5432/pengoo");
            config.setUsername("pengoo");
            config.setPassword("pengoo");
            jdbcTemplate = new JdbcTemplate(new HikariDataSource(config));
        }
        return jdbcTemplate;
    }

    public LanguageDao getLanguageDao() {
        if (languageDao == null) {
            languageDao = new PostgresLanguageDao(getJdbcTemplate());
        }
        return languageDao;
    }

    public UserDao getUserDao() {
        if (userDao == null) {
            userDao = new PostgresUserDao(getJdbcTemplate());
        }
        return userDao;
    }

    public UserService getUserService() {
        if (userService == null) {
            userService = new UserService(getUserDao());
        }
        return userService;
    }

    //topic
    public TopicDao getTopicDao(){
        if(topicDao == null){
            topicDao = new PostgresTopicDao(getJdbcTemplate());
        }
        return topicDao;
    }

    //lesson
    public LessonDao getLessonDao(){
        if(lessonDao == null){
            lessonDao = new PostgresLessonDao(getJdbcTemplate());
        }
        return lessonDao;
    }

    //learning_material
    public LearningMaterialDao getLearningMaterialDao(){
        if(learningMaterialDao == null){
            learningMaterialDao = new PostgresLearningMaterialDao(getJdbcTemplate());
        }

        return learningMaterialDao;
    }

    //material_translation
    public MaterialTranslationDao getMaterialTranslationDao(){
        if(materialTranslationDao == null){
            materialTranslationDao = new PostgresMaterialTranslationDao(getJdbcTemplate());
        }

        return materialTranslationDao;
    }

    //user_lesson
    public UserLessonDao getUserLessonDao(){
        if(userLessonDao == null){
            userLessonDao = new PostgresUserLessonDao(getJdbcTemplate());
        }

        return userLessonDao;
    }

    //attempt
    public AttemptDao getAttemptDao() {
        if (attemptDao == null) {
            attemptDao = new PostgresAttemptDao(getJdbcTemplate());
        }
        return attemptDao;
    }

    public AttemptQuestionDao getAttemptQuestionDao() {
        if (attemptQuestionDao == null) {
            attemptQuestionDao = new PostgresAttemptQuestionDao(getJdbcTemplate());
        }
        return attemptQuestionDao;
    }

    public AttemptAnswerDao getAttemptAnswerDao() {
        if (attemptAnswerDao == null) {
            attemptAnswerDao = new PostgresAttemptAnswerDao(getJdbcTemplate());
        }
        return attemptAnswerDao;
    }

    public StatisticsService getStatisticsService() {
        if (statisticsService == null) {
            statisticsService = new StatisticsService(getAttemptDao(), getLessonDao(), getTopicDao());
        }
        return statisticsService;
    }

    public ExerciseService getExerciseService() {
        if (exerciseService == null) {
            exerciseService = new ExerciseService(getLearningMaterialDao(),
                    getMaterialTranslationDao()
            );
        }
        return exerciseService;
    }

    public PracticeService getPracticeService() {
        if (practiceService == null) {
            practiceService = new PracticeService(getExerciseService(), getAttemptDao(),
                    getAttemptQuestionDao(),
                    getAttemptAnswerDao()
            );
        }
        return practiceService;
    }

    public ContentService getContentService() {
        if (contentService == null) {
            contentService = new ContentService(getTopicDao(), getLessonDao(),
                    getLearningMaterialDao(), getMaterialTranslationDao());
        }
        return contentService;
    }
}
