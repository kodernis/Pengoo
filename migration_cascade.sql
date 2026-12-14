-- pridanie ON DELETE do starej databazy (data ostanu).
-- nova databaza to ma uz v init.sql.
--
-- spustenie:
--   docker cp migration_cascade.sql pengoo-postgres:/migration_cascade.sql
--   docker exec pengoo-postgres psql -U pengoo -d pengoo -f /migration_cascade.sql
--
-- CASCADE - zmaze aj riadky ktore odkazuju.
-- RESTRICT - neda sa zmazat kym nan nieco odkazuje (historia testov).
-- mena obmedzeni su predvolene: <tabulka>_<stlpec>_fkey.
-- vsetko v jednej transakcii.

BEGIN;

ALTER TABLE users
    DROP CONSTRAINT IF EXISTS users_preferred_language_id_fkey,
    ADD CONSTRAINT users_preferred_language_id_fkey
        FOREIGN KEY (preferred_language_id) REFERENCES language(id) ON DELETE RESTRICT;

ALTER TABLE lesson
    DROP CONSTRAINT IF EXISTS lesson_topic_id_fkey,
    ADD CONSTRAINT lesson_topic_id_fkey
        FOREIGN KEY (topic_id) REFERENCES topic(id) ON DELETE CASCADE;

ALTER TABLE user_lesson
    DROP CONSTRAINT IF EXISTS user_lesson_user_id_fkey,
    ADD CONSTRAINT user_lesson_user_id_fkey
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    DROP CONSTRAINT IF EXISTS user_lesson_lesson_id_fkey,
    ADD CONSTRAINT user_lesson_lesson_id_fkey
        FOREIGN KEY (lesson_id) REFERENCES lesson(id) ON DELETE CASCADE;

ALTER TABLE learning_material
    DROP CONSTRAINT IF EXISTS learning_material_lesson_id_fkey,
    ADD CONSTRAINT learning_material_lesson_id_fkey
        FOREIGN KEY (lesson_id) REFERENCES lesson(id) ON DELETE CASCADE;

ALTER TABLE material_translation
    DROP CONSTRAINT IF EXISTS material_translation_material_id_fkey,
    ADD CONSTRAINT material_translation_material_id_fkey
        FOREIGN KEY (material_id) REFERENCES learning_material(id) ON DELETE CASCADE,
    DROP CONSTRAINT IF EXISTS material_translation_language_id_fkey,
    ADD CONSTRAINT material_translation_language_id_fkey
        FOREIGN KEY (language_id) REFERENCES language(id) ON DELETE RESTRICT;

ALTER TABLE attempt
    DROP CONSTRAINT IF EXISTS attempt_user_id_fkey,
    ADD CONSTRAINT attempt_user_id_fkey
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    DROP CONSTRAINT IF EXISTS attempt_lesson_id_fkey,
    ADD CONSTRAINT attempt_lesson_id_fkey
        FOREIGN KEY (lesson_id) REFERENCES lesson(id) ON DELETE RESTRICT;

ALTER TABLE attempt_question
    DROP CONSTRAINT IF EXISTS attempt_question_attempt_id_fkey,
    ADD CONSTRAINT attempt_question_attempt_id_fkey
        FOREIGN KEY (attempt_id) REFERENCES attempt(id) ON DELETE CASCADE,
    DROP CONSTRAINT IF EXISTS attempt_question_material_id_fkey,
    ADD CONSTRAINT attempt_question_material_id_fkey
        FOREIGN KEY (material_id) REFERENCES learning_material(id) ON DELETE RESTRICT;

ALTER TABLE attempt_answer
    DROP CONSTRAINT IF EXISTS attempt_answer_attempt_question_id_fkey,
    ADD CONSTRAINT attempt_answer_attempt_question_id_fkey
        FOREIGN KEY (attempt_question_id) REFERENCES attempt_question(id) ON DELETE CASCADE;

COMMIT;
