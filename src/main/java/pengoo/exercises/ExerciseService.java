package pengoo.exercises;

import pengoo.attempts.Attempt;
import pengoo.attempts.AttemptAnswer;
import pengoo.attempts.AttemptAnswerDao;
import pengoo.attempts.AttemptDao;
import pengoo.attempts.AttemptQuestion;
import pengoo.attempts.AttemptQuestionDao;
import pengoo.materials.LearningMaterial;
import pengoo.materials.LearningMaterialDao;
import pengoo.materials.MaterialTranslation;
import pengoo.materials.MaterialTranslationDao;
import pengoo.materials.MaterialType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ExerciseService biznis logika testu: vytvori pokus, vygeneruje otazky,
// skontroluje odpovede a na konci spocita skore.
// Otazky a odpovede uklada do databazy (Attempt, AttemptQuestion, AttemptAnswer).
public class ExerciseService {

    public static final String CHOICE = "CHOICE";
    public static final String SENTENCE = "SENTENCE";

    // maximalny pocet otazok v jednom teste
    public static final int MAX_QUESTIONS = 10;

    private final LearningMaterialDao materialDao;
    private final MaterialTranslationDao translationDao;
    private final AttemptDao attemptDao;
    private final AttemptQuestionDao questionDao;
    private final AttemptAnswerDao answerDao;

    public ExerciseService(LearningMaterialDao materialDao, MaterialTranslationDao translationDao,
                           AttemptDao attemptDao, AttemptQuestionDao questionDao, AttemptAnswerDao answerDao) {
        this.materialDao = materialDao;
        this.translationDao = translationDao;
        this.attemptDao = attemptDao;
        this.questionDao = questionDao;
        this.answerDao = answerDao;
    }

    // zacne novy test z lekcie: ulozi pokus a jeho otazky, vrati zoznam otazok
    public List<AttemptQuestion> startTest(long userId, long lessonId, long languageId) {
        List<LearningMaterial> materials = materialDao.getByLessonId(lessonId);
        // nahodne poradie materialov, aby kazdy test bol trochu iny
        Collections.shuffle(materials);

        // vsetky slova z lekcie - pouzijeme ich v ulohe SENTENCE
        List<LearningMaterial> words = new ArrayList<>();
        for (LearningMaterial material : materials) {
            if (material.getMaterialType() == MaterialType.WORD) {
                words.add(material);
            }
        }

        // vsetky preklady z lekcie - z nich vyberame nespravne moznosti
        List<String> allTranslations = new ArrayList<>();
        for (LearningMaterial material : materials) {
            String translation = findTranslation(material, languageId);
            if (translation != null) {
                allTranslations.add(translation);
            }
        }

        List<AttemptQuestion> questions = new ArrayList<>();
        for (LearningMaterial material : materials) {
            if (questions.size() == MAX_QUESTIONS) {
                break;
            }
            AttemptQuestion question = null;
            if (material.getMaterialType() == MaterialType.SENTENCE) {
                question = createSentenceQuestion(material, words);
            }
            // ak sa nepodarilo vytvorit SENTENCE (alebo je to slovo / fraza), vytvorime CHOICE
            if (question == null) {
                question = createChoiceQuestion(material, languageId, allTranslations);
            }
            if (question != null) {
                question.setQuestionNumber(questions.size() + 1);
                questions.add(question);
            }
        }

        if (questions.isEmpty()) {
            return questions;
        }

        Attempt attempt = new Attempt(null, userId, lessonId, LocalDateTime.now(), null, null, questions.size());
        attemptDao.save(attempt);
        for (AttemptQuestion question : questions) {
            question.setAttemptId(attempt.getId());
            questionDao.save(question);
        }
        return questions;
    }

    // ulozi odpoved pouzivatela a vrati, ci bola spravna
    public boolean answer(AttemptQuestion question, String submittedAnswer) {
        boolean correct = question.getCorrectAnswer().equals(submittedAnswer);
        answerDao.save(new AttemptAnswer(null, question.getId(), submittedAnswer, correct, LocalDateTime.now()));
        return correct;
    }

    // ukonci test: spocita spravne odpovede a ulozi skore
    public Attempt finishTest(long attemptId) {
        int score = 0;
        for (AttemptAnswer answer : answerDao.getByAttemptId(attemptId)) {
            if (answer.isCorrect()) {
                score++;
            }
        }
        Attempt attempt = attemptDao.getById(attemptId);
        attempt.setScore(score);
        attempt.setFinishedAt(LocalDateTime.now());
        attemptDao.update(attempt);
        return attempt;
    }

    // CHOICE: ukazeme anglicky text, pouzivatel vyberie spravny preklad zo 4 moznosti
    private AttemptQuestion createChoiceQuestion(LearningMaterial material, long languageId,
                                                 List<String> allTranslations) {
        String correct = findTranslation(material, languageId);
        if (correct == null) {
            return null;
        }
        List<String> options = createOptions(correct, allTranslations);
        return new AttemptQuestion(null, null, material.getId(), null, CHOICE,
                material.getTextEn(), correct, options);
    }

    // SENTENCE: vo vete nahradime jedno slovo z lekcie ciarou, pouzivatel vyberie chybajuce slovo
    private AttemptQuestion createSentenceQuestion(LearningMaterial sentence, List<LearningMaterial> words) {
        String text = sentence.getTextEn();
        for (LearningMaterial word : words) {
            int index = text.toLowerCase().indexOf(word.getTextEn().toLowerCase());
            if (index >= 0) {
                String gapText = text.substring(0, index) + "_____"
                        + text.substring(index + word.getTextEn().length());

                List<String> allWords = new ArrayList<>();
                for (LearningMaterial other : words) {
                    allWords.add(other.getTextEn());
                }
                List<String> options = createOptions(word.getTextEn(), allWords);
                return new AttemptQuestion(null, null, sentence.getId(), null, SENTENCE,
                        gapText, word.getTextEn(), options);
            }
        }
        // ziadne slovo z lekcie sa vo vete nenachadza
        return null;
    }

    // spravna odpoved + najviac 3 ine nahodne moznosti, vsetko v nahodnom poradi
    private List<String> createOptions(String correct, List<String> candidates) {
        List<String> wrong = new ArrayList<>();
        for (String candidate : candidates) {
            if (!candidate.equals(correct) && !wrong.contains(candidate)) {
                wrong.add(candidate);
            }
        }
        Collections.shuffle(wrong);

        List<String> options = new ArrayList<>();
        options.add(correct);
        for (int i = 0; i < wrong.size() && i < 3; i++) {
            options.add(wrong.get(i));
        }
        Collections.shuffle(options);
        return options;
    }

    // prvy preklad materialu v jazyku pouzivatela, alebo null
    private String findTranslation(LearningMaterial material, long languageId) {
        List<MaterialTranslation> translations =
                translationDao.getByMaterialAndLanguage(material.getId(), languageId);
        if (translations.isEmpty()) {
            return null;
        }
        return translations.get(0).getTranslation();
    }
}