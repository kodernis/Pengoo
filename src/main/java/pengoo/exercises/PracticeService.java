package pengoo.exercises;

import pengoo.attempts.Attempt;
import pengoo.attempts.AttemptDao;
import pengoo.attempts.AttemptQuestion;
import pengoo.attempts.AttemptQuestionDao;
import pengoo.attempts.AttemptAnswer;
import pengoo.attempts.AttemptAnswerDao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

// Spracovanie priebehu testu a jeho vysledkov.
public class PracticeService {

    private final ExerciseService exerciseService;
    private final AttemptDao attemptDao;
    private final AttemptQuestionDao questionDao;
    private final AttemptAnswerDao answerDao;

    public PracticeService(ExerciseService exerciseService,
                           AttemptDao attemptDao,
                           AttemptQuestionDao questionDao,
                           AttemptAnswerDao answerDao) {
        this.exerciseService = exerciseService;
        this.attemptDao = attemptDao;
        this.questionDao = questionDao;
        this.answerDao = answerDao;
    }

    public List<AttemptQuestion> startTest(long userId, long lessonId, long languageId) {
        List<AttemptQuestion> questions =
                exerciseService.generateQuestions(lessonId, languageId);

        if (questions.isEmpty()) {
            return questions;
        }

        Attempt attempt = new Attempt(null, userId, lessonId,
                LocalDateTime.now(), null, null, questions.size());
        attemptDao.save(attempt);

        for (int i = 0; i < questions.size(); i++) {
            AttemptQuestion question = questions.get(i);
            question.setQuestionNumber(i + 1);
            question.setAttemptId(attempt.getId());
            questionDao.save(question);
        }

        return questions;
    }

    public boolean answer(AttemptQuestion question, String submittedAnswer) {
        boolean correct = question.getCorrectAnswer().equals(submittedAnswer);
        answerDao.save(new AttemptAnswer(null, question.getId(), submittedAnswer,
                correct, LocalDateTime.now()));
        return correct;
    }

    //vytvaranie dalsieho kola z nespranve zodpovedanych otazok
    public List<AttemptQuestion> repeatQuestions(List<AttemptQuestion> wrongQuestions) {

        List<AttemptQuestion> repeatedQuestions = new ArrayList<>();

        if (wrongQuestions.isEmpty()) {
            return repeatedQuestions;
        }

        long attemptId = wrongQuestions.get(0).getAttemptId();

        // najdeme posledne cislo otazky v tomto pokuse.
        int questionNumber = 0;

        for (AttemptQuestion question : questionDao.getByAttemptId(attemptId)) {
            if (question.getQuestionNumber() > questionNumber) {
                questionNumber = question.getQuestionNumber();
            }
        }

        List<AttemptQuestion> shuffled = new ArrayList<>(wrongQuestions);
        Collections.shuffle(shuffled);

        for (AttemptQuestion question : shuffled) {

            List<String> options = new ArrayList<>(question.getOptions());
            Collections.shuffle(options);

            // vytvorime novu otazku, aby sme zachovali
            // povodnu odpoved a historiu pokusu.
            AttemptQuestion repeated = new AttemptQuestion(
                    null,
                    attemptId,
                    question.getMaterialId(),
                    ++questionNumber,
                    question.getExerciseType(),
                    question.getQuestionText(),
                    question.getCorrectAnswer(),
                    options
            );

            questionDao.save(repeated);
            repeatedQuestions.add(repeated);
        }

        return repeatedQuestions;
    }

    public Attempt finishTest(long attemptId) {
        List<AttemptAnswer> answers = answerDao.getByAttemptId(attemptId);
        int score = 0;

        for (AttemptAnswer answer : answers) {
            if (answer.isCorrect()) {
                score++;
            }
        }

        Attempt attempt = attemptDao.getById(attemptId);
        attempt.setScore(score);
        attempt.setTotalQuestions(answers.size());
        attempt.setFinishedAt(LocalDateTime.now());
        attemptDao.update(attempt);
        return attempt;
    }
}
