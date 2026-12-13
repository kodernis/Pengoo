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


//REST
import com.fasterxml.jackson.databind.ObjectMapper;
import pengoo.rest.RestOperations;
import pengoo.topics.RestTopicDao;
import pengoo.languages.RestLanguageDao;
import pengoo.lessons.RestLessonDao;
import pengoo.lessons.RestUserLessonDao;
import pengoo.attempts.RestAttemptDao;
import pengoo.attempts.RestAttemptQuestionDao;
import pengoo.attempts.RestAttemptAnswerDao;
import java.net.URI;
import java.net.http.HttpClient;
import pengoo.users.RestUserDao;

import java.util.TimeZone;

// Factory jedno miesto, kde sa vytvaraju objekty pre celu aplikaciu (navrhovy vzor Factory).
// enum s jednou hodnotou INSTANCE zaruci, ze Factory existuje iba raz (singleton).
// Kazdy objekt sa vytvori az pri prvom pouziti a potom sa uz iba vracia ten isty.
public enum Factory {
    INSTANCE;

    public enum DaoType {
        POSTGRESQL,
        REST
    }

    private DaoType daoType = DaoType.POSTGRESQL;
    private RestOperations restOperations;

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



    // Nastavenie typu DAO pred vytvorenim DAO a services.
    public void setDaoType(DaoType daoType) {
        this.daoType = daoType;
    }

    // Ziskanie aktualneho typu DAO.
    public DaoType getDaoType() {
        return daoType;
    }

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


    //vytvorenie REST klienta
    public RestOperations getRestOperations(){
        if(restOperations == null){
            restOperations = new RestOperations(new ObjectMapper().findAndRegisterModules(),
                    URI.create("http://127.0.0.1:8080"),
                    HttpClient.newHttpClient());
        }

        return restOperations;
    }

    public LanguageDao getLanguageDao() {
        if (languageDao == null) {
            switch (daoType){
                case POSTGRESQL:
                    languageDao = new PostgresLanguageDao(getJdbcTemplate());
                    break;
                case REST:
                    languageDao = new RestLanguageDao(getRestOperations());
                    break;
            }
        }
        return languageDao;
    }

    //userDao
    public UserDao getUserDao() {
        if (userDao == null) {
            switch (daoType) {
                case POSTGRESQL:
                    userDao = new PostgresUserDao(getJdbcTemplate());
                    break;

                case REST:
                    userDao = new RestUserDao(getRestOperations());
                    break;
            }
        }

        return userDao;
    }
    public UserService getUserService() {
        if (userService == null) {
            userService = new UserService(getUserDao());
        }
        return userService;
    }

    //topic memory + rest
    public TopicDao getTopicDao(){
        if(topicDao == null){
            switch (daoType){
                case POSTGRESQL:
                    topicDao = new PostgresTopicDao(getJdbcTemplate());
                    break;

                case REST:
                    topicDao = new RestTopicDao(getRestOperations());
                    break;
            }
        }
        return topicDao;
    }

    //lesson
    public LessonDao getLessonDao() {
        if (lessonDao == null) {
            switch (daoType) {
                case POSTGRESQL:
                    lessonDao = new PostgresLessonDao(getJdbcTemplate());
                    break;

                case REST:
                    lessonDao = new RestLessonDao(getRestOperations());
                    break;
            }
        }
        return lessonDao;
    }

    //learning_material
    public LearningMaterialDao getLearningMaterialDao() {
        if (learningMaterialDao == null) {
            switch (daoType) {
                case POSTGRESQL:
                    learningMaterialDao = new PostgresLearningMaterialDao(getJdbcTemplate());
                    break;

                case REST:
                    learningMaterialDao = new RestLearningMaterialDao(getRestOperations());
                    break;
            }
        }

        return learningMaterialDao;
    }

    //material_translation
    public MaterialTranslationDao getMaterialTranslationDao() {
        if (materialTranslationDao == null) {
            switch (daoType) {
                case POSTGRESQL:
                    materialTranslationDao = new PostgresMaterialTranslationDao(getJdbcTemplate());
                    break;

                case REST:
                    materialTranslationDao = new RestMaterialTranslationDao(getRestOperations());
                    break;
            }
        }

        return materialTranslationDao;
    }

    //user_lesson
    public UserLessonDao getUserLessonDao() {
        if (userLessonDao == null) {
            switch (daoType) {
                case POSTGRESQL:
                    userLessonDao = new PostgresUserLessonDao(getJdbcTemplate());
                    break;

                case REST:
                    userLessonDao = new RestUserLessonDao(getRestOperations());
                    break;
            }
        }

        return userLessonDao;
    }

    //attempt
    public AttemptDao getAttemptDao() {
        if (attemptDao == null) {
            switch (daoType) {
                case POSTGRESQL:
                    attemptDao = new PostgresAttemptDao(getJdbcTemplate());
                    break;

                case REST:
                    attemptDao = new RestAttemptDao(getRestOperations());
                    break;
            }
        }

        return attemptDao;
    }

    //attempt question
    public AttemptQuestionDao getAttemptQuestionDao() {
        if (attemptQuestionDao == null) {
            switch (daoType) {
                case POSTGRESQL:
                    attemptQuestionDao = new PostgresAttemptQuestionDao(getJdbcTemplate());
                    break;

                case REST:
                    attemptQuestionDao = new RestAttemptQuestionDao(getRestOperations());
                    break;
            }
        }

        return attemptQuestionDao;
    }
    //attempt answer
    public AttemptAnswerDao getAttemptAnswerDao() {
        if (attemptAnswerDao == null) {
            switch (daoType) {
                case POSTGRESQL:
                    attemptAnswerDao = new PostgresAttemptAnswerDao(getJdbcTemplate());
                    break;

                case REST:
                    attemptAnswerDao = new RestAttemptAnswerDao(getRestOperations());
                    break;
            }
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
