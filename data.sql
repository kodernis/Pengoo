-- obsah aplikacie: 6 tem, kazda 2 lekcie (6 slov, frazy, 2 vety, preklady sk/uk, zvuky).
-- vo vete je iba jedno slovo z lekcie, aby sentence cvicenie malo jednu spravnu odpoved.
-- zvuky v media/audio su z flite (http://www.festvox.org/flite/).
-- pri novej databaze sa spusti sam po init.sql (docker-compose.yaml).
-- rucne sa da spustit aj znova, zmaze stare temy a historiu testov, pouzivatelia ostanu:
-- docker cp data.sql pengoo-postgres:/data.sql
-- docker exec pengoo-postgres psql -U pengoo -d pengoo -f /data.sql

BEGIN;

-- najprv zmazeme stary obsah (poradie podla foreign key)
DELETE FROM attempt_answer;
DELETE FROM attempt_question;
DELETE FROM attempt;
DELETE FROM user_lesson;
DELETE FROM material_translation;
DELETE FROM learning_material;
DELETE FROM lesson;
DELETE FROM topic;

-- ===== Základy =====
INSERT INTO topic (name, description) VALUES ('Základy', 'Pozdravy, zdvorilosť a čísla');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Základy'), 'Pozdravy', 1);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
((SELECT id FROM lesson WHERE title = 'Pozdravy'), 'hello', 'WORD', '/həˈləʊ/', 'A1', 'media/audio/hello.mp3', 1),
((SELECT id FROM lesson WHERE title = 'Pozdravy'), 'goodbye', 'WORD', '/ɡʊdˈbaɪ/', 'A1', 'media/audio/goodbye.mp3', 2),
((SELECT id FROM lesson WHERE title = 'Pozdravy'), 'please', 'WORD', '/pliːz/', 'A1', 'media/audio/please.mp3', 3),
((SELECT id FROM lesson WHERE title = 'Pozdravy'), 'sorry', 'WORD', '/ˈsɒr.i/', 'A1', 'media/audio/sorry.mp3', 4),
((SELECT id FROM lesson WHERE title = 'Pozdravy'), 'yes', 'WORD', '/jes/', 'A1', 'media/audio/yes.mp3', 5),
((SELECT id FROM lesson WHERE title = 'Pozdravy'), 'no', 'WORD', '/nəʊ/', 'A1', 'media/audio/no.mp3', 6),
((SELECT id FROM lesson WHERE title = 'Pozdravy'), 'Good morning!', 'PHRASE', NULL, 'A1', 'media/audio/good_morning.mp3', 7),
((SELECT id FROM lesson WHERE title = 'Pozdravy'), 'How are you?', 'PHRASE', NULL, 'A1', 'media/audio/how_are_you.mp3', 8),
((SELECT id FROM lesson WHERE title = 'Pozdravy'), 'Thank you.', 'PHRASE', NULL, 'A1', 'media/audio/thank_you.mp3', 9),
((SELECT id FROM lesson WHERE title = 'Pozdravy'), 'Say sorry when you make a mistake.', 'SENTENCE', NULL, 'A1', 'media/audio/say_sorry_when_you_make_a_mistake.mp3', 10),
((SELECT id FROM lesson WHERE title = 'Pozdravy'), 'Say please when you ask for something.', 'SENTENCE', NULL, 'A1', 'media/audio/say_please_when_you_ask_for_something.mp3', 11);

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'sk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('hello', 'ahoj'),
    ('goodbye', 'dovidenia'),
    ('please', 'prosím'),
    ('sorry', 'prepáč'),
    ('yes', 'áno'),
    ('no', 'nie'),
    ('Good morning!', 'Dobré ráno!'),
    ('How are you?', 'Ako sa máš?'),
    ('Thank you.', 'Ďakujem.'),
    ('Say sorry when you make a mistake.', 'Povedz prepáč, keď urobíš chybu.'),
    ('Say please when you ask for something.', 'Povedz prosím, keď o niečo žiadaš.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Pozdravy');

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'uk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('hello', 'привіт'),
    ('goodbye', 'до побачення'),
    ('please', 'будь ласка'),
    ('sorry', 'вибач'),
    ('yes', 'так'),
    ('no', 'ні'),
    ('Good morning!', 'Доброго ранку!'),
    ('How are you?', 'Як справи?'),
    ('Thank you.', 'Дякую.'),
    ('Say sorry when you make a mistake.', 'Скажи «вибач», коли помиляєшся.'),
    ('Say please when you ask for something.', 'Скажи «будь ласка», коли щось просиш.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Pozdravy');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Základy'), 'Čísla', 2);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
((SELECT id FROM lesson WHERE title = 'Čísla'), 'one', 'WORD', '/wʌn/', 'A1', 'media/audio/one.mp3', 1),
((SELECT id FROM lesson WHERE title = 'Čísla'), 'two', 'WORD', '/tuː/', 'A1', 'media/audio/two.mp3', 2),
((SELECT id FROM lesson WHERE title = 'Čísla'), 'three', 'WORD', '/θriː/', 'A1', 'media/audio/three.mp3', 3),
((SELECT id FROM lesson WHERE title = 'Čísla'), 'five', 'WORD', '/faɪv/', 'A1', 'media/audio/five.mp3', 4),
((SELECT id FROM lesson WHERE title = 'Čísla'), 'seven', 'WORD', '/ˈsev.ən/', 'A1', 'media/audio/seven.mp3', 5),
((SELECT id FROM lesson WHERE title = 'Čísla'), 'ten', 'WORD', '/ten/', 'A1', 'media/audio/ten.mp3', 6),
((SELECT id FROM lesson WHERE title = 'Čísla'), 'How old are you?', 'PHRASE', NULL, 'A1', 'media/audio/how_old_are_you.mp3', 7),
((SELECT id FROM lesson WHERE title = 'Čísla'), 'I am ten years old.', 'PHRASE', NULL, 'A1', 'media/audio/i_am_ten_years_old.mp3', 8),
((SELECT id FROM lesson WHERE title = 'Čísla'), 'A week has seven days.', 'SENTENCE', NULL, 'A1', 'media/audio/a_week_has_seven_days.mp3', 9),
((SELECT id FROM lesson WHERE title = 'Čísla'), 'People have two eyes.', 'SENTENCE', NULL, 'A1', 'media/audio/people_have_two_eyes.mp3', 10);

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'sk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('one', 'jeden'),
    ('two', 'dva'),
    ('three', 'tri'),
    ('five', 'päť'),
    ('seven', 'sedem'),
    ('ten', 'desať'),
    ('How old are you?', 'Koľko máš rokov?'),
    ('I am ten years old.', 'Mám desať rokov.'),
    ('A week has seven days.', 'Týždeň má sedem dní.'),
    ('People have two eyes.', 'Ľudia majú dve oči.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Čísla');

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'uk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('one', 'один'),
    ('two', 'два'),
    ('three', 'три'),
    ('five', 'п''ять'),
    ('seven', 'сім'),
    ('ten', 'десять'),
    ('How old are you?', 'Скільки тобі років?'),
    ('I am ten years old.', 'Мені десять років.'),
    ('A week has seven days.', 'У тижні сім днів.'),
    ('People have two eyes.', 'У людей два ока.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Čísla');

-- ===== Rodina a domov =====
INSERT INTO topic (name, description) VALUES ('Rodina a domov', 'Členovia rodiny a veci v dome');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Rodina a domov'), 'Rodina', 1);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
((SELECT id FROM lesson WHERE title = 'Rodina'), 'mother', 'WORD', '/ˈmʌð.ər/', 'A1', 'media/audio/mother.mp3', 1),
((SELECT id FROM lesson WHERE title = 'Rodina'), 'father', 'WORD', '/ˈfɑː.ðər/', 'A1', 'media/audio/father.mp3', 2),
((SELECT id FROM lesson WHERE title = 'Rodina'), 'sister', 'WORD', '/ˈsɪs.tər/', 'A1', 'media/audio/sister.mp3', 3),
((SELECT id FROM lesson WHERE title = 'Rodina'), 'brother', 'WORD', '/ˈbrʌð.ər/', 'A1', 'media/audio/brother.mp3', 4),
((SELECT id FROM lesson WHERE title = 'Rodina'), 'baby', 'WORD', '/ˈbeɪ.bi/', 'A1', 'media/audio/baby.mp3', 5),
((SELECT id FROM lesson WHERE title = 'Rodina'), 'grandmother', 'WORD', '/ˈɡræn.mʌð.ər/', 'A1', 'media/audio/grandmother.mp3', 6),
((SELECT id FROM lesson WHERE title = 'Rodina'), 'This is my family.', 'PHRASE', NULL, 'A1', 'media/audio/this_is_my_family.mp3', 7),
((SELECT id FROM lesson WHERE title = 'Rodina'), 'I love you.', 'PHRASE', NULL, 'A1', 'media/audio/i_love_you.mp3', 8),
((SELECT id FROM lesson WHERE title = 'Rodina'), 'The baby drinks milk from a bottle.', 'SENTENCE', NULL, 'A1', 'media/audio/the_baby_drinks_milk_from_a_bottle.mp3', 9),
((SELECT id FROM lesson WHERE title = 'Rodina'), 'My grandmother is my mom''s mom.', 'SENTENCE', NULL, 'A1', 'media/audio/my_grandmother_is_my_mom_s_mom.mp3', 10);

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'sk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('mother', 'mama'),
    ('father', 'otec'),
    ('sister', 'sestra'),
    ('brother', 'brat'),
    ('baby', 'bábätko'),
    ('grandmother', 'stará mama'),
    ('This is my family.', 'Toto je moja rodina.'),
    ('I love you.', 'Ľúbim ťa.'),
    ('The baby drinks milk from a bottle.', 'Bábätko pije mlieko z fľašky.'),
    ('My grandmother is my mom''s mom.', 'Moja stará mama je mamina mama.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Rodina');

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'uk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('mother', 'мама'),
    ('father', 'батько'),
    ('sister', 'сестра'),
    ('brother', 'брат'),
    ('baby', 'немовля'),
    ('grandmother', 'бабуся'),
    ('This is my family.', 'Це моя родина.'),
    ('I love you.', 'Я тебе люблю.'),
    ('The baby drinks milk from a bottle.', 'Немовля п''є молоко з пляшечки.'),
    ('My grandmother is my mom''s mom.', 'Моя бабуся — мамина мама.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Rodina');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Rodina a domov'), 'Domov', 2);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
((SELECT id FROM lesson WHERE title = 'Domov'), 'house', 'WORD', '/haʊs/', 'A1', 'media/audio/house.mp3', 1),
((SELECT id FROM lesson WHERE title = 'Domov'), 'kitchen', 'WORD', '/ˈkɪtʃ.ɪn/', 'A1', 'media/audio/kitchen.mp3', 2),
((SELECT id FROM lesson WHERE title = 'Domov'), 'bed', 'WORD', '/bed/', 'A1', 'media/audio/bed.mp3', 3),
((SELECT id FROM lesson WHERE title = 'Domov'), 'window', 'WORD', '/ˈwɪn.dəʊ/', 'A1', 'media/audio/window.mp3', 4),
((SELECT id FROM lesson WHERE title = 'Domov'), 'door', 'WORD', '/dɔːr/', 'A1', 'media/audio/door.mp3', 5),
((SELECT id FROM lesson WHERE title = 'Domov'), 'table', 'WORD', '/ˈteɪ.bəl/', 'A1', 'media/audio/table.mp3', 6),
((SELECT id FROM lesson WHERE title = 'Domov'), 'Come in!', 'PHRASE', NULL, 'A1', 'media/audio/come_in.mp3', 7),
((SELECT id FROM lesson WHERE title = 'Domov'), 'Welcome home!', 'PHRASE', NULL, 'A1', 'media/audio/welcome_home.mp3', 8),
((SELECT id FROM lesson WHERE title = 'Domov'), 'Knock on the door before you come in.', 'SENTENCE', NULL, 'A1', 'media/audio/knock_on_the_door_before_you_come_in.mp3', 9),
((SELECT id FROM lesson WHERE title = 'Domov'), 'Put the plates on the table.', 'SENTENCE', NULL, 'A1', 'media/audio/put_the_plates_on_the_table.mp3', 10);

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'sk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('house', 'dom'),
    ('kitchen', 'kuchyňa'),
    ('bed', 'posteľ'),
    ('window', 'okno'),
    ('door', 'dvere'),
    ('table', 'stôl'),
    ('Come in!', 'Poď ďalej!'),
    ('Welcome home!', 'Vitaj doma!'),
    ('Knock on the door before you come in.', 'Zaklop na dvere, skôr ako vojdeš.'),
    ('Put the plates on the table.', 'Polož taniere na stôl.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Domov');

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'uk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('house', 'будинок'),
    ('kitchen', 'кухня'),
    ('bed', 'ліжко'),
    ('window', 'вікно'),
    ('door', 'двері'),
    ('table', 'стіл'),
    ('Come in!', 'Заходь!'),
    ('Welcome home!', 'Ласкаво просимо додому!'),
    ('Knock on the door before you come in.', 'Постукай у двері, перш ніж увійти.'),
    ('Put the plates on the table.', 'Постав тарілки на стіл.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Domov');

-- ===== Jedlo a nápoje =====
INSERT INTO topic (name, description) VALUES ('Jedlo a nápoje', 'Ovocie, raňajky a nápoje');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Jedlo a nápoje'), 'Ovocie', 1);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'apple', 'WORD', '/ˈæp.əl/', 'A1', 'media/audio/apple.mp3', 1),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'banana', 'WORD', '/bəˈnɑː.nə/', 'A1', 'media/audio/banana.mp3', 2),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'orange', 'WORD', '/ˈɒr.ɪndʒ/', 'A1', 'media/audio/orange.mp3', 3),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'grapes', 'WORD', '/ɡreɪps/', 'A1', 'media/audio/grapes.mp3', 4),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'lemon', 'WORD', '/ˈlem.ən/', 'A1', 'media/audio/lemon.mp3', 5),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'strawberry', 'WORD', '/ˈstrɔː.bər.i/', 'A1', 'media/audio/strawberry.mp3', 6),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'I am hungry.', 'PHRASE', NULL, 'A1', 'media/audio/i_am_hungry.mp3', 7),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'Enjoy your meal!', 'PHRASE', NULL, 'A1', 'media/audio/enjoy_your_meal.mp3', 8),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'An apple a day keeps the doctor away.', 'SENTENCE', NULL, 'A1', 'media/audio/an_apple_a_day_keeps_the_doctor_away.mp3', 9),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'A lemon tastes very sour.', 'SENTENCE', NULL, 'A1', 'media/audio/a_lemon_tastes_very_sour.mp3', 10);

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'sk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('apple', 'jablko'),
    ('banana', 'banán'),
    ('orange', 'pomaranč'),
    ('grapes', 'hrozno'),
    ('lemon', 'citrón'),
    ('strawberry', 'jahoda'),
    ('I am hungry.', 'Som hladný.'),
    ('Enjoy your meal!', 'Dobrú chuť!'),
    ('An apple a day keeps the doctor away.', 'Jedno jablko denne a lekára nepotrebuješ.'),
    ('A lemon tastes very sour.', 'Citrón je veľmi kyslý.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Ovocie');

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'uk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('apple', 'яблуко'),
    ('banana', 'банан'),
    ('orange', 'апельсин'),
    ('grapes', 'виноград'),
    ('lemon', 'лимон'),
    ('strawberry', 'полуниця'),
    ('I am hungry.', 'Я голодний.'),
    ('Enjoy your meal!', 'Смачного!'),
    ('An apple a day keeps the doctor away.', 'Одне яблуко на день — і лікар не потрібен.'),
    ('A lemon tastes very sour.', 'Лимон дуже кислий.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Ovocie');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Jedlo a nápoje'), 'Raňajky', 2);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
((SELECT id FROM lesson WHERE title = 'Raňajky'), 'water', 'WORD', '/ˈwɔː.tər/', 'A1', 'media/audio/water.mp3', 1),
((SELECT id FROM lesson WHERE title = 'Raňajky'), 'milk', 'WORD', '/mɪlk/', 'A1', 'media/audio/milk.mp3', 2),
((SELECT id FROM lesson WHERE title = 'Raňajky'), 'coffee', 'WORD', '/ˈkɒf.i/', 'A1', 'media/audio/coffee.mp3', 3),
((SELECT id FROM lesson WHERE title = 'Raňajky'), 'tea', 'WORD', '/tiː/', 'A1', 'media/audio/tea.mp3', 4),
((SELECT id FROM lesson WHERE title = 'Raňajky'), 'bread', 'WORD', '/bred/', 'A1', 'media/audio/bread.mp3', 5),
((SELECT id FROM lesson WHERE title = 'Raňajky'), 'egg', 'WORD', '/eɡ/', 'A1', 'media/audio/egg.mp3', 6),
((SELECT id FROM lesson WHERE title = 'Raňajky'), 'I am thirsty.', 'PHRASE', NULL, 'A1', 'media/audio/i_am_thirsty.mp3', 7),
((SELECT id FROM lesson WHERE title = 'Raňajky'), 'Can I have some water, please?', 'PHRASE', NULL, 'A1', 'media/audio/can_i_have_some_water_please.mp3', 8),
((SELECT id FROM lesson WHERE title = 'Raňajky'), 'Cows give us milk.', 'SENTENCE', NULL, 'A1', 'media/audio/cows_give_us_milk.mp3', 9),
((SELECT id FROM lesson WHERE title = 'Raňajky'), 'A chicken lays an egg every day.', 'SENTENCE', NULL, 'A1', 'media/audio/a_chicken_lays_an_egg_every_day.mp3', 10);

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'sk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('water', 'voda'),
    ('milk', 'mlieko'),
    ('coffee', 'káva'),
    ('tea', 'čaj'),
    ('bread', 'chlieb'),
    ('egg', 'vajíčko'),
    ('I am thirsty.', 'Som smädný.'),
    ('Can I have some water, please?', 'Môžem dostať vodu, prosím?'),
    ('Cows give us milk.', 'Kravy nám dávajú mlieko.'),
    ('A chicken lays an egg every day.', 'Sliepka každý deň znesie vajíčko.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Raňajky');

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'uk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('water', 'вода'),
    ('milk', 'молоко'),
    ('coffee', 'кава'),
    ('tea', 'чай'),
    ('bread', 'хліб'),
    ('egg', 'яйце'),
    ('I am thirsty.', 'Я хочу пити.'),
    ('Can I have some water, please?', 'Можна мені води, будь ласка?'),
    ('Cows give us milk.', 'Корови дають нам молоко.'),
    ('A chicken lays an egg every day.', 'Курка щодня несе яйце.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Raňajky');

-- ===== Zvieratá =====
INSERT INTO topic (name, description) VALUES ('Zvieratá', 'Domáce a divé zvieratá');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Zvieratá'), 'Domáce zvieratá', 1);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'dog', 'WORD', '/dɒɡ/', 'A1', 'media/audio/dog.mp3', 1),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'cat', 'WORD', '/kæt/', 'A1', 'media/audio/cat.mp3', 2),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'horse', 'WORD', '/hɔːs/', 'A1', 'media/audio/horse.mp3', 3),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'cow', 'WORD', '/kaʊ/', 'A1', 'media/audio/cow.mp3', 4),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'rabbit', 'WORD', '/ˈræb.ɪt/', 'A1', 'media/audio/rabbit.mp3', 5),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'chicken', 'WORD', '/ˈtʃɪk.ɪn/', 'A1', 'media/audio/chicken.mp3', 6),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'I have a pet.', 'PHRASE', NULL, 'A1', 'media/audio/i_have_a_pet.mp3', 7),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'What a cute animal!', 'PHRASE', NULL, 'A1', 'media/audio/what_a_cute_animal.mp3', 8),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'The dog says woof.', 'SENTENCE', NULL, 'A1', 'media/audio/the_dog_says_woof.mp3', 9),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'The cat says meow.', 'SENTENCE', NULL, 'A1', 'media/audio/the_cat_says_meow.mp3', 10);

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'sk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('dog', 'pes'),
    ('cat', 'mačka'),
    ('horse', 'kôň'),
    ('cow', 'krava'),
    ('rabbit', 'králik'),
    ('chicken', 'sliepka'),
    ('I have a pet.', 'Mám domáce zvieratko.'),
    ('What a cute animal!', 'Aké milé zvieratko!'),
    ('The dog says woof.', 'Pes robí hav.'),
    ('The cat says meow.', 'Mačka robí mňau.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Domáce zvieratá');

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'uk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('dog', 'собака'),
    ('cat', 'кіт'),
    ('horse', 'кінь'),
    ('cow', 'корова'),
    ('rabbit', 'кролик'),
    ('chicken', 'курка'),
    ('I have a pet.', 'У мене є домашня тваринка.'),
    ('What a cute animal!', 'Яка мила тваринка!'),
    ('The dog says woof.', 'Собака каже гав.'),
    ('The cat says meow.', 'Кіт каже няв.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Domáce zvieratá');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Zvieratá'), 'Divé zvieratá', 2);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
((SELECT id FROM lesson WHERE title = 'Divé zvieratá'), 'lion', 'WORD', '/ˈlaɪ.ən/', 'A1', 'media/audio/lion.mp3', 1),
((SELECT id FROM lesson WHERE title = 'Divé zvieratá'), 'bear', 'WORD', '/beər/', 'A1', 'media/audio/bear.mp3', 2),
((SELECT id FROM lesson WHERE title = 'Divé zvieratá'), 'monkey', 'WORD', '/ˈmʌŋ.ki/', 'A1', 'media/audio/monkey.mp3', 3),
((SELECT id FROM lesson WHERE title = 'Divé zvieratá'), 'elephant', 'WORD', '/ˈel.ɪ.fənt/', 'A1', 'media/audio/elephant.mp3', 4),
((SELECT id FROM lesson WHERE title = 'Divé zvieratá'), 'snake', 'WORD', '/sneɪk/', 'A1', 'media/audio/snake.mp3', 5),
((SELECT id FROM lesson WHERE title = 'Divé zvieratá'), 'bird', 'WORD', '/bɜːd/', 'A1', 'media/audio/bird.mp3', 6),
((SELECT id FROM lesson WHERE title = 'Divé zvieratá'), 'Look at that!', 'PHRASE', NULL, 'A1', 'media/audio/look_at_that.mp3', 7),
((SELECT id FROM lesson WHERE title = 'Divé zvieratá'), 'Be careful!', 'PHRASE', NULL, 'A1', 'media/audio/be_careful.mp3', 8),
((SELECT id FROM lesson WHERE title = 'Divé zvieratá'), 'The elephant has a very long nose.', 'SENTENCE', NULL, 'A1', 'media/audio/the_elephant_has_a_very_long_nose.mp3', 9),
((SELECT id FROM lesson WHERE title = 'Divé zvieratá'), 'A bird can fly in the sky.', 'SENTENCE', NULL, 'A1', 'media/audio/a_bird_can_fly_in_the_sky.mp3', 10);

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'sk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('lion', 'lev'),
    ('bear', 'medveď'),
    ('monkey', 'opica'),
    ('elephant', 'slon'),
    ('snake', 'had'),
    ('bird', 'vták'),
    ('Look at that!', 'Pozri sa na to!'),
    ('Be careful!', 'Daj pozor!'),
    ('The elephant has a very long nose.', 'Slon má veľmi dlhý nos.'),
    ('A bird can fly in the sky.', 'Vták vie lietať po oblohe.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Divé zvieratá');

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'uk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('lion', 'лев'),
    ('bear', 'ведмідь'),
    ('monkey', 'мавпа'),
    ('elephant', 'слон'),
    ('snake', 'змія'),
    ('bird', 'птах'),
    ('Look at that!', 'Подивись на це!'),
    ('Be careful!', 'Будь обережний!'),
    ('The elephant has a very long nose.', 'Слон має дуже довгий ніс.'),
    ('A bird can fly in the sky.', 'Птах може літати в небі.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Divé zvieratá');

-- ===== Farby a oblečenie =====
INSERT INTO topic (name, description) VALUES ('Farby a oblečenie', 'Farby a čo nosíme');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Farby a oblečenie'), 'Farby', 1);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
((SELECT id FROM lesson WHERE title = 'Farby'), 'red', 'WORD', '/red/', 'A1', 'media/audio/red.mp3', 1),
((SELECT id FROM lesson WHERE title = 'Farby'), 'blue', 'WORD', '/bluː/', 'A1', 'media/audio/blue.mp3', 2),
((SELECT id FROM lesson WHERE title = 'Farby'), 'green', 'WORD', '/ɡriːn/', 'A1', 'media/audio/green.mp3', 3),
((SELECT id FROM lesson WHERE title = 'Farby'), 'yellow', 'WORD', '/ˈjel.əʊ/', 'A1', 'media/audio/yellow.mp3', 4),
((SELECT id FROM lesson WHERE title = 'Farby'), 'black', 'WORD', '/blæk/', 'A1', 'media/audio/black.mp3', 5),
((SELECT id FROM lesson WHERE title = 'Farby'), 'white', 'WORD', '/waɪt/', 'A1', 'media/audio/white.mp3', 6),
((SELECT id FROM lesson WHERE title = 'Farby'), 'What color is it?', 'PHRASE', NULL, 'A1', 'media/audio/what_color_is_it.mp3', 7),
((SELECT id FROM lesson WHERE title = 'Farby'), 'I like this color.', 'PHRASE', NULL, 'A1', 'media/audio/i_like_this_color.mp3', 8),
((SELECT id FROM lesson WHERE title = 'Farby'), 'The grass is green.', 'SENTENCE', NULL, 'A1', 'media/audio/the_grass_is_green.mp3', 9),
((SELECT id FROM lesson WHERE title = 'Farby'), 'Snow is white.', 'SENTENCE', NULL, 'A1', 'media/audio/snow_is_white.mp3', 10);

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'sk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('red', 'červený'),
    ('blue', 'modrý'),
    ('green', 'zelený'),
    ('yellow', 'žltý'),
    ('black', 'čierny'),
    ('white', 'biely'),
    ('What color is it?', 'Akú to má farbu?'),
    ('I like this color.', 'Páči sa mi táto farba.'),
    ('The grass is green.', 'Tráva je zelená.'),
    ('Snow is white.', 'Sneh je biely.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Farby');

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'uk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('red', 'червоний'),
    ('blue', 'синій'),
    ('green', 'зелений'),
    ('yellow', 'жовтий'),
    ('black', 'чорний'),
    ('white', 'білий'),
    ('What color is it?', 'Якого це кольору?'),
    ('I like this color.', 'Мені подобається цей колір.'),
    ('The grass is green.', 'Трава зелена.'),
    ('Snow is white.', 'Сніг білий.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Farby');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Farby a oblečenie'), 'Oblečenie', 2);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
((SELECT id FROM lesson WHERE title = 'Oblečenie'), 'shirt', 'WORD', '/ʃɜːt/', 'A1', 'media/audio/shirt.mp3', 1),
((SELECT id FROM lesson WHERE title = 'Oblečenie'), 'shoes', 'WORD', '/ʃuːz/', 'A1', 'media/audio/shoes.mp3', 2),
((SELECT id FROM lesson WHERE title = 'Oblečenie'), 'hat', 'WORD', '/hæt/', 'A1', 'media/audio/hat.mp3', 3),
((SELECT id FROM lesson WHERE title = 'Oblečenie'), 'coat', 'WORD', '/kəʊt/', 'A1', 'media/audio/coat.mp3', 4),
((SELECT id FROM lesson WHERE title = 'Oblečenie'), 'dress', 'WORD', '/dres/', 'A1', 'media/audio/dress.mp3', 5),
((SELECT id FROM lesson WHERE title = 'Oblečenie'), 'socks', 'WORD', '/sɒks/', 'A1', 'media/audio/socks.mp3', 6),
((SELECT id FROM lesson WHERE title = 'Oblečenie'), 'How much is it?', 'PHRASE', NULL, 'A1', 'media/audio/how_much_is_it.mp3', 7),
((SELECT id FROM lesson WHERE title = 'Oblečenie'), 'It looks nice on you.', 'PHRASE', NULL, 'A1', 'media/audio/it_looks_nice_on_you.mp3', 8),
((SELECT id FROM lesson WHERE title = 'Oblečenie'), 'I wear a hat on my head.', 'SENTENCE', NULL, 'A1', 'media/audio/i_wear_a_hat_on_my_head.mp3', 9),
((SELECT id FROM lesson WHERE title = 'Oblečenie'), 'It is cold outside, so I put on a warm coat.', 'SENTENCE', NULL, 'A1', 'media/audio/it_is_cold_outside_so_i_put_on_a_warm_co.mp3', 10);

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'sk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('shirt', 'košeľa'),
    ('shoes', 'topánky'),
    ('hat', 'klobúk'),
    ('coat', 'kabát'),
    ('dress', 'šaty'),
    ('socks', 'ponožky'),
    ('How much is it?', 'Koľko to stojí?'),
    ('It looks nice on you.', 'Pristane ti to.'),
    ('I wear a hat on my head.', 'Na hlave nosím klobúk.'),
    ('It is cold outside, so I put on a warm coat.', 'Vonku je zima, tak si oblečiem teplý kabát.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Oblečenie');

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'uk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('shirt', 'сорочка'),
    ('shoes', 'черевики'),
    ('hat', 'капелюх'),
    ('coat', 'пальто'),
    ('dress', 'сукня'),
    ('socks', 'шкарпетки'),
    ('How much is it?', 'Скільки це коштує?'),
    ('It looks nice on you.', 'Тобі це личить.'),
    ('I wear a hat on my head.', 'Я ношу капелюх на голові.'),
    ('It is cold outside, so I put on a warm coat.', 'Надворі холодно, тому я вдягаю тепле пальто.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Oblečenie');

-- ===== Mesto a cestovanie =====
INSERT INTO topic (name, description) VALUES ('Mesto a cestovanie', 'Miesta v meste a doprava');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Mesto a cestovanie'), 'V meste', 1);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
((SELECT id FROM lesson WHERE title = 'V meste'), 'street', 'WORD', '/striːt/', 'A1', 'media/audio/street.mp3', 1),
((SELECT id FROM lesson WHERE title = 'V meste'), 'park', 'WORD', '/pɑːk/', 'A1', 'media/audio/park.mp3', 2),
((SELECT id FROM lesson WHERE title = 'V meste'), 'shop', 'WORD', '/ʃɒp/', 'A1', 'media/audio/shop.mp3', 3),
((SELECT id FROM lesson WHERE title = 'V meste'), 'hospital', 'WORD', '/ˈhɒs.pɪ.təl/', 'A1', 'media/audio/hospital.mp3', 4),
((SELECT id FROM lesson WHERE title = 'V meste'), 'bank', 'WORD', '/bæŋk/', 'A1', 'media/audio/bank.mp3', 5),
((SELECT id FROM lesson WHERE title = 'V meste'), 'library', 'WORD', '/ˈlaɪ.brər.i/', 'A1', 'media/audio/library.mp3', 6),
((SELECT id FROM lesson WHERE title = 'V meste'), 'Where is the station?', 'PHRASE', NULL, 'A1', 'media/audio/where_is_the_station.mp3', 7),
((SELECT id FROM lesson WHERE title = 'V meste'), 'Turn left.', 'PHRASE', NULL, 'A1', 'media/audio/turn_left.mp3', 8),
((SELECT id FROM lesson WHERE title = 'V meste'), 'Doctors work in a hospital.', 'SENTENCE', NULL, 'A1', 'media/audio/doctors_work_in_a_hospital.mp3', 9),
((SELECT id FROM lesson WHERE title = 'V meste'), 'You can borrow books from the library.', 'SENTENCE', NULL, 'A1', 'media/audio/you_can_borrow_books_from_the_library.mp3', 10);

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'sk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('street', 'ulica'),
    ('park', 'park'),
    ('shop', 'obchod'),
    ('hospital', 'nemocnica'),
    ('bank', 'banka'),
    ('library', 'knižnica'),
    ('Where is the station?', 'Kde je stanica?'),
    ('Turn left.', 'Odboč doľava.'),
    ('Doctors work in a hospital.', 'Lekári pracujú v nemocnici.'),
    ('You can borrow books from the library.', 'Knihy si môžeš požičať v knižnici.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'V meste');

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'uk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('street', 'вулиця'),
    ('park', 'парк'),
    ('shop', 'магазин'),
    ('hospital', 'лікарня'),
    ('bank', 'банк'),
    ('library', 'бібліотека'),
    ('Where is the station?', 'Де вокзал?'),
    ('Turn left.', 'Поверни ліворуч.'),
    ('Doctors work in a hospital.', 'Лікарі працюють у лікарні.'),
    ('You can borrow books from the library.', 'У бібліотеці можна позичити книжки.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'V meste');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Mesto a cestovanie'), 'Doprava', 2);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
((SELECT id FROM lesson WHERE title = 'Doprava'), 'car', 'WORD', '/kɑːr/', 'A1', 'media/audio/car.mp3', 1),
((SELECT id FROM lesson WHERE title = 'Doprava'), 'bus', 'WORD', '/bʌs/', 'A1', 'media/audio/bus.mp3', 2),
((SELECT id FROM lesson WHERE title = 'Doprava'), 'train', 'WORD', '/treɪn/', 'A1', 'media/audio/train.mp3', 3),
((SELECT id FROM lesson WHERE title = 'Doprava'), 'plane', 'WORD', '/pleɪn/', 'A1', 'media/audio/plane.mp3', 4),
((SELECT id FROM lesson WHERE title = 'Doprava'), 'bike', 'WORD', '/baɪk/', 'A1', 'media/audio/bike.mp3', 5),
((SELECT id FROM lesson WHERE title = 'Doprava'), 'ship', 'WORD', '/ʃɪp/', 'A1', 'media/audio/ship.mp3', 6),
((SELECT id FROM lesson WHERE title = 'Doprava'), 'I need a ticket.', 'PHRASE', NULL, 'A1', 'media/audio/i_need_a_ticket.mp3', 7),
((SELECT id FROM lesson WHERE title = 'Doprava'), 'Have a nice trip!', 'PHRASE', NULL, 'A1', 'media/audio/have_a_nice_trip.mp3', 8),
((SELECT id FROM lesson WHERE title = 'Doprava'), 'A plane flies high in the sky.', 'SENTENCE', NULL, 'A1', 'media/audio/a_plane_flies_high_in_the_sky.mp3', 9),
((SELECT id FROM lesson WHERE title = 'Doprava'), 'A ship sails across the sea.', 'SENTENCE', NULL, 'A1', 'media/audio/a_ship_sails_across_the_sea.mp3', 10);

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'sk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('car', 'auto'),
    ('bus', 'autobus'),
    ('train', 'vlak'),
    ('plane', 'lietadlo'),
    ('bike', 'bicykel'),
    ('ship', 'loď'),
    ('I need a ticket.', 'Potrebujem lístok.'),
    ('Have a nice trip!', 'Šťastnú cestu!'),
    ('A plane flies high in the sky.', 'Lietadlo letí vysoko na oblohe.'),
    ('A ship sails across the sea.', 'Loď sa plaví po mori.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Doprava');

INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'uk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('car', 'машина'),
    ('bus', 'автобус'),
    ('train', 'поїзд'),
    ('plane', 'літак'),
    ('bike', 'велосипед'),
    ('ship', 'корабель'),
    ('I need a ticket.', 'Мені потрібен квиток.'),
    ('Have a nice trip!', 'Щасливої дороги!'),
    ('A plane flies high in the sky.', 'Літак летить високо в небі.'),
    ('A ship sails across the sea.', 'Корабель пливе морем.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Doprava');

COMMIT;
