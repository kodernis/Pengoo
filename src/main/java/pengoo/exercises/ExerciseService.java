package pengoo.exercises;

import pengoo.attempts.AttemptQuestion;
import pengoo.materials.LearningMaterial;
import pengoo.materials.LearningMaterialDao;
import pengoo.materials.MaterialTranslation;
import pengoo.materials.MaterialTranslationDao;
import pengoo.materials.MaterialType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


import java.nio.file.Files;
import java.nio.file.Path;


// Generovanie cviceni z ucebnych materialov.
public class ExerciseService {
    
    private final LearningMaterialDao materialDao;
    private final MaterialTranslationDao translationDao;

    public ExerciseService(LearningMaterialDao materialDao,
                           MaterialTranslationDao translationDao) {
        this.materialDao = materialDao;
        this.translationDao = translationDao;
    }

    // Porovnanie textov bez rozdielu velkych pismen a okrajovych medzier.
    private boolean containsText(List<String> texts, String text) {
        for (String value : texts) {
            if (value.strip().equalsIgnoreCase(text.strip())) {
                return true;
            }
        }
        return false;
    }

    private List<String> getTranslations(LearningMaterial material, long languageId) {
        List<MaterialTranslation> translations =
                translationDao.getByMaterialAndLanguage(material.getId(), languageId);

        List<String> texts = new ArrayList<>();
        for (MaterialTranslation translation : translations) {
            String text = translation.getTranslation();
            if (text != null && !text.isBlank() && !containsText(texts, text)) {
                texts.add(text.strip());
            }
        }
        return texts;
    }

    private List<String> getWrongTranslations(
            LearningMaterial material,
            List<LearningMaterial> candidates,
            List<String> correctTranslations,
            long languageId) {

        List<String> wrongTranslations = new ArrayList<>();

        for (LearningMaterial candidate : candidates) {
            if (candidate.getId().equals(material.getId())
                    || candidate.getMaterialType() != material.getMaterialType()
                    || candidate.getTextEn().strip().equalsIgnoreCase(material.getTextEn().strip())) {
                continue;
            }

            for (String translation : getTranslations(candidate, languageId)) {
                if (!containsText(correctTranslations, translation)
                        && !containsText(wrongTranslations, translation)) {
                    wrongTranslations.add(translation);
                }
            }
        }
        return wrongTranslations;
    }

    // Pridame iba tolko moznosti z inych lekcii, kolko este chyba.
    private void addMissingOptions(List<String> wrongAnswers, List<String> candidates) {
        List<String> shuffled = new ArrayList<>(candidates);
        Collections.shuffle(shuffled);

        for (String candidate : shuffled) {
            if (wrongAnswers.size() >= 3) {
                break;
            }
            if (!containsText(wrongAnswers, candidate)) {
                wrongAnswers.add(candidate);
            }
        }
    }

    private List<String> createOptions(String correct, List<String> wrongAnswers) {
        List<String> wrong = new ArrayList<>();
        for (String candidate : wrongAnswers) {
            if (!candidate.strip().equalsIgnoreCase(correct.strip())
                    && !containsText(wrong, candidate)) {
                wrong.add(candidate);
            }
        }

        if (wrong.size() < 3) {
            return List.of();
        }

        Collections.shuffle(wrong);
        List<String> options = new ArrayList<>();
        options.add(correct);

        for (int i = 0; i < 3; i++) {
            options.add(wrong.get(i));
        }
        Collections.shuffle(options);
        return options;
    }

    // CHOICE: anglicky text -> preklad.
    private AttemptQuestion createChoiceQuestion(
            LearningMaterial material,
            List<LearningMaterial> materials,
            List<LearningMaterial> allMaterials,
            long languageId) {

        List<String> correctTranslations = getTranslations(material, languageId);
        if (correctTranslations.isEmpty() || material.getTextEn().isBlank()) {
            return null;
        }

        Collections.shuffle(correctTranslations);
        String correct = correctTranslations.get(0);

        // Rovnaky anglicky text moze byt aj v inej lekcii.
        for (LearningMaterial other : allMaterials) {
            if (!other.getId().equals(material.getId())
                    && other.getTextEn().strip().equalsIgnoreCase(material.getTextEn().strip())) {
                for (String translation : getTranslations(other, languageId)) {
                    if (!containsText(correctTranslations, translation)) {
                        correctTranslations.add(translation);
                    }
                }
            }
        }

        List<String> wrongTranslations = getWrongTranslations(
                material, materials, correctTranslations, languageId);

        if (wrongTranslations.size() < 3) {
            addMissingOptions(wrongTranslations, getWrongTranslations(
                    material, allMaterials, correctTranslations, languageId));
        }

        List<String> options = createOptions(correct, wrongTranslations);
        if (options.isEmpty()) {
            return null;
        }

        return new AttemptQuestion(null, null, material.getId(), null,
                ExerciseType.CHOICE.name(), material.getTextEn(), correct, options);
    }

    private List<String> getWrongEnglish(
            LearningMaterial material,
            List<LearningMaterial> candidates,
            List<String> correctEnglish) {

        List<String> wrongEnglish = new ArrayList<>();
        for (LearningMaterial candidate : candidates) {
            if (candidate.getId().equals(material.getId())
                    || candidate.getMaterialType() != material.getMaterialType()) {
                continue;
            }

            String text = candidate.getTextEn().strip();
            if (!text.isBlank() && !containsText(correctEnglish, text)
                    && !containsText(wrongEnglish, text)) {
                wrongEnglish.add(text);
            }
        }
        return wrongEnglish;
    }

    // CHOICE: preklad -> anglicky text.
    private AttemptQuestion createReverseChoiceQuestion(
            LearningMaterial material,
            List<LearningMaterial> materials,
            List<LearningMaterial> allMaterials,
            long languageId) {

        List<String> translations = getTranslations(material, languageId);
        if (translations.isEmpty() || material.getTextEn().isBlank()) {
            return null;
        }
        Collections.shuffle(translations);
        String questionText = translations.get(0);
        String correct = material.getTextEn();

        // Vylucime aj ine anglicke texty s rovnakym spravnym prekladom.
        List<String> correctEnglish = new ArrayList<>();
        correctEnglish.add(correct);
        for (LearningMaterial candidate : allMaterials) {
            if (containsText(getTranslations(candidate, languageId), questionText)
                    && !containsText(correctEnglish, candidate.getTextEn())) {
                correctEnglish.add(candidate.getTextEn());
            }
        }

        List<String> wrongEnglish = getWrongEnglish(material, materials, correctEnglish);
        if (wrongEnglish.size() < 3) {
            addMissingOptions(wrongEnglish, getWrongEnglish(material, allMaterials, correctEnglish));
        }

        List<String> options = createOptions(correct, wrongEnglish);
        if (options.isEmpty()) {
            return null;
        }

        return new AttemptQuestion(null, null, material.getId(), null,
                ExerciseType.CHOICE.name(), questionText, correct, options);
    }

    // SENTENCE: doplnenie povodneho slova do vety.
    private AttemptQuestion createSentenceQuestion(
            LearningMaterial sentence,
            List<LearningMaterial> materials,
            List<LearningMaterial> allMaterials) {

        String text = sentence.getTextEn();
        for (LearningMaterial word : materials) {
            if (word.getMaterialType() != MaterialType.WORD || word.getTextEn().isBlank()) {
                continue;
            }

            // Hladame cele slovo, nie jeho cast (car != carrot).
            Pattern pattern = Pattern.compile(
                    "\\b" + Pattern.quote(word.getTextEn().strip()) + "\\b",
                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
            Matcher matcher = pattern.matcher(text);
            if (!matcher.find()) {
                continue;
            }

            String correct = matcher.group();
            String gapText = text.substring(0, matcher.start()) + "_____"
                    + text.substring(matcher.end());

            List<String> correctWords = List.of(correct);
            List<String> wrongWords = getWrongEnglish(word, materials, correctWords);
            if (wrongWords.size() < 3) {
                addMissingOptions(wrongWords, getWrongEnglish(word, allMaterials, correctWords));
            }
            List<String> options = createOptions(correct, wrongWords);
            if (options.isEmpty()) {
                continue;
            }

            return new AttemptQuestion(null, null, sentence.getId(), null,
                    ExerciseType.SENTENCE.name(), gapText, correct, options);
        }
        return null;
    }

    public List<AttemptQuestion> generateQuestions(long lessonId, long languageId) {

        List<LearningMaterial> materials = new ArrayList<>(materialDao.getByLessonId(lessonId));
        List<AttemptQuestion> questions = new ArrayList<>();

        if (materials.isEmpty()) {
            return questions;
        }

        List<LearningMaterial> allMaterials = materialDao.getAll();
        Collections.shuffle(materials);

        // Cvicenia ukladame do skupin, aby sa otazky
        // typu miesani nerozdelili.
        List<List<AttemptQuestion>> exercises = new ArrayList<>();

        for (LearningMaterial material : materials) {

            AttemptQuestion question = null;

            if (material.getMaterialType() == MaterialType.SENTENCE) {
                question = createSentenceQuestion(
                        material, materials, allMaterials
                );
            }

            // Ak sa cvicenie neda vytvorit, pouzijeme CHOICE.
            if (question == null) {
                if (ThreadLocalRandom.current().nextBoolean()) {
                    question = createChoiceQuestion(
                            material, materials, allMaterials, languageId
                    );
                    if (question == null) {
                        question = createReverseChoiceQuestion(
                                material, materials, allMaterials, languageId
                        );
                    }

                } else {
                    question = createReverseChoiceQuestion(
                            material, materials, allMaterials, languageId
                    );
                    if (question == null) {
                        question = createChoiceQuestion(
                                material, materials, allMaterials, languageId
                        );
                    }
                }
            }

            if (question != null) {
                exercises.add(List.of(question));
            }
        }

        // Docasne vypnute, kym nebudu hotove controllery.
        boolean enableNewExercises = false;
        if (enableNewExercises) {
            // Vytvorenie jedneho AUDIO cvicenia.
            for (LearningMaterial material : materials) {
                if (material.getMaterialType() != MaterialType.WORD) {
                    continue;
                }
                AttemptQuestion audioQuestion = createAudioQuestion(
                        material, materials, allMaterials
                );
                if (audioQuestion != null) {
                    exercises.add(List.of(audioQuestion));
                    break;
                }
            }
            // MATCHING obsahuje styri otazky v jednej skupine.
            List<AttemptQuestion> matchingQuestions =
                    createMatchingQuestions(materials, languageId);

            if (!matchingQuestions.isEmpty()) {
                exercises.add(matchingQuestions);
            }
        }
        // Zamiesame cele cvicenia, nie jednotlive otazky.
        Collections.shuffle(exercises);
        // Skupiny spojime do jedneho zoznamu otazok.
        for (List<AttemptQuestion> exercise : exercises) {
            questions.addAll(exercise);
        }

        return questions;
    }

    private boolean hasAudio(LearningMaterial material) {

        String audio = material.getAudioUrl();

        return audio != null
                && !audio.isBlank()
                && Files.isRegularFile(Path.of(audio));
    }

    private List<String> getWrongAudio(
            LearningMaterial material,
            List<LearningMaterial> candidates) {

        List<String> wrongAudio = new ArrayList<>();

        for (LearningMaterial candidate : candidates) {

            if (candidate.getId().equals(material.getId())
                    || candidate.getMaterialType() != material.getMaterialType()
                    || candidate.getTextEn().strip().equalsIgnoreCase(
                    material.getTextEn().strip())) {
                continue;
            }

            if (!hasAudio(candidate)) {
                continue;
            }

            String audio = candidate.getAudioUrl();

            if (!audio.equals(material.getAudioUrl())
                    && !wrongAudio.contains(audio)) {

                wrongAudio.add(audio);
            }
        }

        return wrongAudio;
    }

    private AttemptQuestion createAudioQuestion(
            LearningMaterial material,
            List<LearningMaterial> materials,
            List<LearningMaterial> allMaterials) {

        if (!hasAudio(material)) {
            return null;
        }

        String correct = material.getAudioUrl();

        List<String> wrongAudio = getWrongAudio(material, materials);

        if (wrongAudio.size() < 3) {
            addMissingOptions(
                    wrongAudio,
                    getWrongAudio(material, allMaterials)
            );
        }

        List<String> options = createOptions(correct, wrongAudio);

        if (options.isEmpty()) {
            return null;
        }

        return new AttemptQuestion(
                null,
                null,
                material.getId(),
                null,
                ExerciseType.AUDIO.name(),
                material.getTextEn(),
                correct,
                options
        );
    }

    // MATCHING: vytvorenie styroch dvojic slov a prekladov.
    private List<AttemptQuestion> createMatchingQuestions(
            List<LearningMaterial> materials,
            long languageId) {

        List<LearningMaterial> candidates = new ArrayList<>(materials);
        Collections.shuffle(candidates);

        List<AttemptQuestion> questions = new ArrayList<>();

        List<String> usedWords = new ArrayList<>();
        List<String> usedTranslations = new ArrayList<>();
        List<String> options = new ArrayList<>();

        for (LearningMaterial material : candidates) {

            if (material.getMaterialType() != MaterialType.WORD) {
                continue;
            }

            String word = material.getTextEn().strip();

            if (word.isBlank() || containsText(usedWords, word)) {
                continue;
            }

            List<String> translations = getTranslations(material, languageId);

            if (translations.isEmpty()) {
                continue;
            }

            boolean duplicate = false;

            for (String translation : translations) {
                if (containsText(usedTranslations, translation)) {
                    duplicate = true;
                    break;
                }
            }

            if (duplicate) {
                continue;
            }

            Collections.shuffle(translations);
            String correct = translations.get(0);

            usedWords.add(word);
            usedTranslations.addAll(translations);
            options.add(correct);

            questions.add(new AttemptQuestion(
                    null,
                    null,
                    material.getId(),
                    null,
                    ExerciseType.MATCHING.name(),
                    word,
                    correct,
                    null
            ));

            if (questions.size() == 4) {
                break;
            }
        }

        if (questions.size() < 4) {
            return List.of();
        }

        Collections.shuffle(options);

        for (AttemptQuestion question : questions) {
            question.setOptions(new ArrayList<>(options));
        }

        return questions;
    }
}
