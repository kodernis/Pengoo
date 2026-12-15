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

-- ===== Basics =====
INSERT INTO topic (name, description) VALUES ('Basics', 'Greetings, politeness and numbers');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Basics'), 'Greetings', 1);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Greetings'), 'hello', 'WORD', '/həˈləʊ/', 'A1', 'media/audio/hello.mp3', 1),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Greetings'), 'goodbye', 'WORD', '/ɡʊdˈbaɪ/', 'A1', 'media/audio/goodbye.mp3', 2),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Greetings'), 'please', 'WORD', '/pliːz/', 'A1', 'media/audio/please.mp3', 3),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Greetings'), 'sorry', 'WORD', '/ˈsɒr.i/', 'A1', 'media/audio/sorry.mp3', 4),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Greetings'), 'yes', 'WORD', '/jes/', 'A1', 'media/audio/yes.mp3', 5),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Greetings'), 'no', 'WORD', '/nəʊ/', 'A1', 'media/audio/no.mp3', 6),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Greetings'), 'Good morning!', 'PHRASE', NULL, 'A1', 'media/audio/good_morning.mp3', 7),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Greetings'), 'How are you?', 'PHRASE', NULL, 'A1', 'media/audio/how_are_you.mp3', 8),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Greetings'), 'Thank you.', 'PHRASE', NULL, 'A1', 'media/audio/thank_you.mp3', 9),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Greetings'), 'Say sorry when you make a mistake.', 'SENTENCE', NULL, 'A1', 'media/audio/say_sorry_when_you_make_a_mistake.mp3', 10),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Greetings'), 'Say please when you ask for something.', 'SENTENCE', NULL, 'A1', 'media/audio/say_please_when_you_ask_for_something.mp3', 11);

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Greetings');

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Greetings');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Basics'), 'Numbers', 2);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Numbers'), 'one', 'WORD', '/wʌn/', 'A1', 'media/audio/one.mp3', 1),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Numbers'), 'two', 'WORD', '/tuː/', 'A1', 'media/audio/two.mp3', 2),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Numbers'), 'three', 'WORD', '/θriː/', 'A1', 'media/audio/three.mp3', 3),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Numbers'), 'five', 'WORD', '/faɪv/', 'A1', 'media/audio/five.mp3', 4),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Numbers'), 'seven', 'WORD', '/ˈsev.ən/', 'A1', 'media/audio/seven.mp3', 5),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Numbers'), 'ten', 'WORD', '/ten/', 'A1', 'media/audio/ten.mp3', 6),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Numbers'), 'How old are you?', 'PHRASE', NULL, 'A1', 'media/audio/how_old_are_you.mp3', 7),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Numbers'), 'I am ten years old.', 'PHRASE', NULL, 'A1', 'media/audio/i_am_ten_years_old.mp3', 8),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Numbers'), 'A week has seven days.', 'SENTENCE', NULL, 'A1', 'media/audio/a_week_has_seven_days.mp3', 9),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Numbers'), 'People have two eyes.', 'SENTENCE', NULL, 'A1', 'media/audio/people_have_two_eyes.mp3', 10);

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Numbers');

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Numbers');

-- ===== Family and Home =====
INSERT INTO topic (name, description) VALUES ('Family and Home', 'Family members and household objects');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Family and Home'), 'Family', 1);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Family'), 'mother', 'WORD', '/ˈmʌð.ər/', 'A1', 'media/audio/mother.mp3', 1),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Family'), 'father', 'WORD', '/ˈfɑː.ðər/', 'A1', 'media/audio/father.mp3', 2),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Family'), 'sister', 'WORD', '/ˈsɪs.tər/', 'A1', 'media/audio/sister.mp3', 3),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Family'), 'brother', 'WORD', '/ˈbrʌð.ər/', 'A1', 'media/audio/brother.mp3', 4),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Family'), 'baby', 'WORD', '/ˈbeɪ.bi/', 'A1', 'media/audio/baby.mp3', 5),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Family'), 'grandmother', 'WORD', '/ˈɡræn.mʌð.ər/', 'A1', 'media/audio/grandmother.mp3', 6),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Family'), 'This is my family.', 'PHRASE', NULL, 'A1', 'media/audio/this_is_my_family.mp3', 7),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Family'), 'I love you.', 'PHRASE', NULL, 'A1', 'media/audio/i_love_you.mp3', 8),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Family'), 'The baby drinks milk from a bottle.', 'SENTENCE', NULL, 'A1', 'media/audio/the_baby_drinks_milk_from_a_bottle.mp3', 9),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Family'), 'My grandmother is my mom''s mom.', 'SENTENCE', NULL, 'A1', 'media/audio/my_grandmother_is_my_mom_s_mom.mp3', 10);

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Family');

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Family');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Family and Home'), 'Home', 2);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Home'), 'house', 'WORD', '/haʊs/', 'A1', 'media/audio/house.mp3', 1),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Home'), 'kitchen', 'WORD', '/ˈkɪtʃ.ɪn/', 'A1', 'media/audio/kitchen.mp3', 2),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Home'), 'bed', 'WORD', '/bed/', 'A1', 'media/audio/bed.mp3', 3),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Home'), 'window', 'WORD', '/ˈwɪn.dəʊ/', 'A1', 'media/audio/window.mp3', 4),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Home'), 'door', 'WORD', '/dɔːr/', 'A1', 'media/audio/door.mp3', 5),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Home'), 'table', 'WORD', '/ˈteɪ.bəl/', 'A1', 'media/audio/table.mp3', 6),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Home'), 'Come in!', 'PHRASE', NULL, 'A1', 'media/audio/come_in.mp3', 7),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Home'), 'Welcome home!', 'PHRASE', NULL, 'A1', 'media/audio/welcome_home.mp3', 8),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Home'), 'Knock on the door before you come in.', 'SENTENCE', NULL, 'A1', 'media/audio/knock_on_the_door_before_you_come_in.mp3', 9),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Home'), 'Put the plates on the table.', 'SENTENCE', NULL, 'A1', 'media/audio/put_the_plates_on_the_table.mp3', 10);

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Home');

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Home');

-- ===== Food and Drinks =====
INSERT INTO topic (name, description) VALUES ('Food and Drinks', 'Fruit, breakfast and drinks');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Food and Drinks'), 'Fruit', 1);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Fruit'), 'apple', 'WORD', '/ˈæp.əl/', 'A1', 'media/audio/apple.mp3', 1),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Fruit'), 'banana', 'WORD', '/bəˈnɑː.nə/', 'A1', 'media/audio/banana.mp3', 2),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Fruit'), 'orange', 'WORD', '/ˈɒr.ɪndʒ/', 'A1', 'media/audio/orange.mp3', 3),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Fruit'), 'grapes', 'WORD', '/ɡreɪps/', 'A1', 'media/audio/grapes.mp3', 4),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Fruit'), 'lemon', 'WORD', '/ˈlem.ən/', 'A1', 'media/audio/lemon.mp3', 5),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Fruit'), 'strawberry', 'WORD', '/ˈstrɔː.bər.i/', 'A1', 'media/audio/strawberry.mp3', 6),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Fruit'), 'I am hungry.', 'PHRASE', NULL, 'A1', 'media/audio/i_am_hungry.mp3', 7),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Fruit'), 'Enjoy your meal!', 'PHRASE', NULL, 'A1', 'media/audio/enjoy_your_meal.mp3', 8),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Fruit'), 'An apple a day keeps the doctor away.', 'SENTENCE', NULL, 'A1', 'media/audio/an_apple_a_day_keeps_the_doctor_away.mp3', 9),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Fruit'), 'A lemon tastes very sour.', 'SENTENCE', NULL, 'A1', 'media/audio/a_lemon_tastes_very_sour.mp3', 10);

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Fruit');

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Fruit');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Food and Drinks'), 'Breakfast', 2);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Breakfast'), 'water', 'WORD', '/ˈwɔː.tər/', 'A1', 'media/audio/water.mp3', 1),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Breakfast'), 'milk', 'WORD', '/mɪlk/', 'A1', 'media/audio/milk.mp3', 2),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Breakfast'), 'coffee', 'WORD', '/ˈkɒf.i/', 'A1', 'media/audio/coffee.mp3', 3),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Breakfast'), 'tea', 'WORD', '/tiː/', 'A1', 'media/audio/tea.mp3', 4),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Breakfast'), 'bread', 'WORD', '/bred/', 'A1', 'media/audio/bread.mp3', 5),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Breakfast'), 'egg', 'WORD', '/eɡ/', 'A1', 'media/audio/egg.mp3', 6),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Breakfast'), 'I am thirsty.', 'PHRASE', NULL, 'A1', 'media/audio/i_am_thirsty.mp3', 7),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Breakfast'), 'Can I have some water, please?', 'PHRASE', NULL, 'A1', 'media/audio/can_i_have_some_water_please.mp3', 8),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Breakfast'), 'Cows give us milk.', 'SENTENCE', NULL, 'A1', 'media/audio/cows_give_us_milk.mp3', 9),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Breakfast'), 'A chicken lays an egg every day.', 'SENTENCE', NULL, 'A1', 'media/audio/a_chicken_lays_an_egg_every_day.mp3', 10);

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Breakfast');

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Breakfast');

-- ===== Animals =====
INSERT INTO topic (name, description) VALUES ('Animals', 'Domestic and wild animals');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Animals'), 'Domestic Animals', 1);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Domestic Animals'), 'dog', 'WORD', '/dɒɡ/', 'A1', 'media/audio/dog.mp3', 1),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Domestic Animals'), 'cat', 'WORD', '/kæt/', 'A1', 'media/audio/cat.mp3', 2),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Domestic Animals'), 'horse', 'WORD', '/hɔːs/', 'A1', 'media/audio/horse.mp3', 3),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Domestic Animals'), 'cow', 'WORD', '/kaʊ/', 'A1', 'media/audio/cow.mp3', 4),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Domestic Animals'), 'rabbit', 'WORD', '/ˈræb.ɪt/', 'A1', 'media/audio/rabbit.mp3', 5),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Domestic Animals'), 'chicken', 'WORD', '/ˈtʃɪk.ɪn/', 'A1', 'media/audio/chicken.mp3', 6),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Domestic Animals'), 'I have a pet.', 'PHRASE', NULL, 'A1', 'media/audio/i_have_a_pet.mp3', 7),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Domestic Animals'), 'What a cute animal!', 'PHRASE', NULL, 'A1', 'media/audio/what_a_cute_animal.mp3', 8),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Domestic Animals'), 'The dog says woof.', 'SENTENCE', NULL, 'A1', 'media/audio/the_dog_says_woof.mp3', 9),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Domestic Animals'), 'The cat says meow.', 'SENTENCE', NULL, 'A1', 'media/audio/the_cat_says_meow.mp3', 10);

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Domestic Animals');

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Domestic Animals');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Animals'), 'Wild Animals', 2);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Wild Animals'), 'lion', 'WORD', '/ˈlaɪ.ən/', 'A1', 'media/audio/lion.mp3', 1),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Wild Animals'), 'bear', 'WORD', '/beər/', 'A1', 'media/audio/bear.mp3', 2),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Wild Animals'), 'monkey', 'WORD', '/ˈmʌŋ.ki/', 'A1', 'media/audio/monkey.mp3', 3),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Wild Animals'), 'elephant', 'WORD', '/ˈel.ɪ.fənt/', 'A1', 'media/audio/elephant.mp3', 4),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Wild Animals'), 'snake', 'WORD', '/sneɪk/', 'A1', 'media/audio/snake.mp3', 5),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Wild Animals'), 'bird', 'WORD', '/bɜːd/', 'A1', 'media/audio/bird.mp3', 6),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Wild Animals'), 'Look at that!', 'PHRASE', NULL, 'A1', 'media/audio/look_at_that.mp3', 7),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Wild Animals'), 'Be careful!', 'PHRASE', NULL, 'A1', 'media/audio/be_careful.mp3', 8),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Wild Animals'), 'The elephant has a very long nose.', 'SENTENCE', NULL, 'A1', 'media/audio/the_elephant_has_a_very_long_nose.mp3', 9),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Wild Animals'), 'A bird can fly in the sky.', 'SENTENCE', NULL, 'A1', 'media/audio/a_bird_can_fly_in_the_sky.mp3', 10);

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Wild Animals');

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Wild Animals');

-- ===== Colors and Clothing =====
INSERT INTO topic (name, description) VALUES ('Colors and Clothing', 'Colors and what we wear');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Colors and Clothing'), 'Colors', 1);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Colors'), 'red', 'WORD', '/red/', 'A1', 'media/audio/red.mp3', 1),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Colors'), 'blue', 'WORD', '/bluː/', 'A1', 'media/audio/blue.mp3', 2),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Colors'), 'green', 'WORD', '/ɡriːn/', 'A1', 'media/audio/green.mp3', 3),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Colors'), 'yellow', 'WORD', '/ˈjel.əʊ/', 'A1', 'media/audio/yellow.mp3', 4),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Colors'), 'black', 'WORD', '/blæk/', 'A1', 'media/audio/black.mp3', 5),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Colors'), 'white', 'WORD', '/waɪt/', 'A1', 'media/audio/white.mp3', 6),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Colors'), 'What color is it?', 'PHRASE', NULL, 'A1', 'media/audio/what_color_is_it.mp3', 7),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Colors'), 'I like this color.', 'PHRASE', NULL, 'A1', 'media/audio/i_like_this_color.mp3', 8),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Colors'), 'The grass is green.', 'SENTENCE', NULL, 'A1', 'media/audio/the_grass_is_green.mp3', 9),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Colors'), 'Snow is white.', 'SENTENCE', NULL, 'A1', 'media/audio/snow_is_white.mp3', 10);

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Colors');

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Colors');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Colors and Clothing'), 'Clothing', 2);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Clothing'), 'shirt', 'WORD', '/ʃɜːt/', 'A1', 'media/audio/shirt.mp3', 1),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Clothing'), 'shoes', 'WORD', '/ʃuːz/', 'A1', 'media/audio/shoes.mp3', 2),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Clothing'), 'hat', 'WORD', '/hæt/', 'A1', 'media/audio/hat.mp3', 3),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Clothing'), 'coat', 'WORD', '/kəʊt/', 'A1', 'media/audio/coat.mp3', 4),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Clothing'), 'dress', 'WORD', '/dres/', 'A1', 'media/audio/dress.mp3', 5),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Clothing'), 'socks', 'WORD', '/sɒks/', 'A1', 'media/audio/socks.mp3', 6),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Clothing'), 'How much is it?', 'PHRASE', NULL, 'A1', 'media/audio/how_much_is_it.mp3', 7),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Clothing'), 'It looks nice on you.', 'PHRASE', NULL, 'A1', 'media/audio/it_looks_nice_on_you.mp3', 8),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Clothing'), 'I wear a hat on my head.', 'SENTENCE', NULL, 'A1', 'media/audio/i_wear_a_hat_on_my_head.mp3', 9),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Clothing'), 'It is cold outside, so I put on a warm coat.', 'SENTENCE', NULL, 'A1', 'media/audio/it_is_cold_outside_so_i_put_on_a_warm_co.mp3', 10);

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Clothing');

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Clothing');

-- ===== City and Travel =====
INSERT INTO topic (name, description) VALUES ('City and Travel', 'Places in the city and transport');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'City and Travel'), 'In the City', 1);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'In the City'), 'street', 'WORD', '/striːt/', 'A1', 'media/audio/street.mp3', 1),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'In the City'), 'park', 'WORD', '/pɑːk/', 'A1', 'media/audio/park.mp3', 2),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'In the City'), 'shop', 'WORD', '/ʃɒp/', 'A1', 'media/audio/shop.mp3', 3),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'In the City'), 'hospital', 'WORD', '/ˈhɒs.pɪ.təl/', 'A1', 'media/audio/hospital.mp3', 4),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'In the City'), 'bank', 'WORD', '/bæŋk/', 'A1', 'media/audio/bank.mp3', 5),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'In the City'), 'library', 'WORD', '/ˈlaɪ.brər.i/', 'A1', 'media/audio/library.mp3', 6),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'In the City'), 'Where is the station?', 'PHRASE', NULL, 'A1', 'media/audio/where_is_the_station.mp3', 7),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'In the City'), 'Turn left.', 'PHRASE', NULL, 'A1', 'media/audio/turn_left.mp3', 8),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'In the City'), 'Doctors work in a hospital.', 'SENTENCE', NULL, 'A1', 'media/audio/doctors_work_in_a_hospital.mp3', 9),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'In the City'), 'You can borrow books from the library.', 'SENTENCE', NULL, 'A1', 'media/audio/you_can_borrow_books_from_the_library.mp3', 10);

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'In the City');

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'In the City');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'City and Travel'), 'Transport', 2);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Transport'), 'car', 'WORD', '/kɑːr/', 'A1', 'media/audio/car.mp3', 1),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Transport'), 'bus', 'WORD', '/bʌs/', 'A1', 'media/audio/bus.mp3', 2),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Transport'), 'train', 'WORD', '/treɪn/', 'A1', 'media/audio/train.mp3', 3),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Transport'), 'plane', 'WORD', '/pleɪn/', 'A1', 'media/audio/plane.mp3', 4),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Transport'), 'bike', 'WORD', '/baɪk/', 'A1', 'media/audio/bike.mp3', 5),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Transport'), 'ship', 'WORD', '/ʃɪp/', 'A1', 'media/audio/ship.mp3', 6),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Transport'), 'I need a ticket.', 'PHRASE', NULL, 'A1', 'media/audio/i_need_a_ticket.mp3', 7),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Transport'), 'Have a nice trip!', 'PHRASE', NULL, 'A1', 'media/audio/have_a_nice_trip.mp3', 8),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Transport'), 'A plane flies high in the sky.', 'SENTENCE', NULL, 'A1', 'media/audio/a_plane_flies_high_in_the_sky.mp3', 9),
                                                                                                                 ((SELECT id FROM lesson WHERE title = 'Transport'), 'A ship sails across the sea.', 'SENTENCE', NULL, 'A1', 'media/audio/a_ship_sails_across_the_sea.mp3', 10);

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Transport');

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
WHERE m.lesson_id = (SELECT id FROM lesson WHERE title = 'Transport');

-- Obrazky pre lekciu Fruit
UPDATE learning_material
SET image_url = 'media/images/apple.jpg'
WHERE text_en = 'apple' AND material_type = 'WORD'
  AND lesson_id = (SELECT id FROM lesson WHERE title = 'Fruit');

UPDATE learning_material
SET image_url = 'media/images/banan.jpg'
WHERE text_en = 'banana' AND material_type = 'WORD'
  AND lesson_id = (SELECT id FROM lesson WHERE title = 'Fruit');

UPDATE learning_material
SET image_url = 'media/images/orange.jpg'
WHERE text_en = 'orange' AND material_type = 'WORD'
  AND lesson_id = (SELECT id FROM lesson WHERE title = 'Fruit');

UPDATE learning_material
SET image_url = 'media/images/grapes.jpg'
WHERE text_en = 'grapes' AND material_type = 'WORD'
  AND lesson_id = (SELECT id FROM lesson WHERE title = 'Fruit');

UPDATE learning_material
SET image_url = 'media/images/lemon.jpg'
WHERE text_en = 'lemon' AND material_type = 'WORD'
  AND lesson_id = (SELECT id FROM lesson WHERE title = 'Fruit');

UPDATE learning_material
SET image_url = 'media/images/strawberry.jpg'
WHERE text_en = 'strawberry' AND material_type = 'WORD'
  AND lesson_id = (SELECT id FROM lesson WHERE title = 'Fruit');

COMMIT;
