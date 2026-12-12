-- Dalsie testovacie data: zvuky pre lekciu "Ovocie" a dve nove temy so zvukmi.
-- Spusta sa AZ PO demo_data.sql (tema "Jedlo" uz musi existovat).
-- Zvukove subory su v priecinku media/audio (vygenerovane hlasom flite, http://www.festvox.org/flite/).
-- Spustenie (z priecinka projektu):
-- docker cp demo_audio.sql pengoo-postgres:/demo_audio.sql
-- docker exec pengoo-postgres psql -U pengoo -d pengoo -f /demo_audio.sql

-- 1. Zvuky pre existujucu lekciu "Ovocie"
UPDATE learning_material SET audio_url = 'media/audio/apple.mp3'  WHERE text_en = 'apple';
UPDATE learning_material SET audio_url = 'media/audio/pear.mp3'   WHERE text_en = 'pear';
UPDATE learning_material SET audio_url = 'media/audio/banana.mp3' WHERE text_en = 'banana';
UPDATE learning_material SET audio_url = 'media/audio/orange.mp3' WHERE text_en = 'orange';
UPDATE learning_material SET audio_url = 'media/audio/grapes.mp3' WHERE text_en = 'grapes';
UPDATE learning_material SET audio_url = 'media/audio/cherry.mp3' WHERE text_en = 'cherry';
UPDATE learning_material SET audio_url = 'media/audio/i_eat_an_apple_every_day.mp3'
WHERE text_en = 'I eat an apple every day.';
UPDATE learning_material SET audio_url = 'media/audio/my_sister_likes_banana_milkshakes.mp3'
WHERE text_en = 'My sister likes banana milkshakes.';


-- 2. Nova tema "Zvieratá"
INSERT INTO topic (name, description) VALUES ('Zvieratá', 'Domáce zvieratá a zvieratá na farme');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Zvieratá'), 'Domáce zvieratá', 1);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'dog',     'WORD', '/dɒɡ/',      'A1', 'media/audio/dog.mp3', 1),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'cat',     'WORD', '/kæt/',      'A1', 'media/audio/cat.mp3', 2),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'horse',   'WORD', '/hɔːs/',     'A1', 'media/audio/horse.mp3', 3),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'cow',     'WORD', '/kaʊ/',      'A1', 'media/audio/cow.mp3', 4),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'rabbit',  'WORD', '/ˈræb.ɪt/',  'A1', 'media/audio/rabbit.mp3', 5),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'chicken', 'WORD', '/ˈtʃɪk.ɪn/', 'A1', 'media/audio/chicken.mp3', 6),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'My dog likes to play in the garden.', 'SENTENCE', NULL, 'A1',
 'media/audio/my_dog_likes_to_play_in_the_garden.mp3', 7),
((SELECT id FROM lesson WHERE title = 'Domáce zvieratá'), 'The cat is sleeping on the sofa.', 'SENTENCE', NULL, 'A1',
 'media/audio/the_cat_is_sleeping_on_the_sofa.mp3', 8);


-- 3. Nova tema "Farby"
INSERT INTO topic (name, description) VALUES ('Farby', 'Základné farby okolo nás');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Farby'), 'Základné farby', 1);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, audio_url, position) VALUES
((SELECT id FROM lesson WHERE title = 'Základné farby'), 'red',    'WORD', '/red/',      'A1', 'media/audio/red.mp3', 1),
((SELECT id FROM lesson WHERE title = 'Základné farby'), 'blue',   'WORD', '/bluː/',     'A1', 'media/audio/blue.mp3', 2),
((SELECT id FROM lesson WHERE title = 'Základné farby'), 'green',  'WORD', '/ɡriːn/',    'A1', 'media/audio/green.mp3', 3),
((SELECT id FROM lesson WHERE title = 'Základné farby'), 'yellow', 'WORD', '/ˈjel.əʊ/',  'A1', 'media/audio/yellow.mp3', 4),
((SELECT id FROM lesson WHERE title = 'Základné farby'), 'black',  'WORD', '/blæk/',     'A1', 'media/audio/black.mp3', 5),
((SELECT id FROM lesson WHERE title = 'Základné farby'), 'white',  'WORD', '/waɪt/',     'A1', 'media/audio/white.mp3', 6),
((SELECT id FROM lesson WHERE title = 'Základné farby'), 'The sky is blue today.', 'SENTENCE', NULL, 'A1',
 'media/audio/the_sky_is_blue_today.mp3', 7),
((SELECT id FROM lesson WHERE title = 'Základné farby'), 'I have a red car.', 'SENTENCE', NULL, 'A1',
 'media/audio/i_have_a_red_car.mp3', 8);


-- 4. Slovenske preklady pre nove temy
INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'sk'), t.translation
FROM learning_material m
JOIN lesson l ON l.id = m.lesson_id
JOIN (VALUES
    ('dog', 'pes'),
    ('cat', 'mačka'),
    ('horse', 'kôň'),
    ('cow', 'krava'),
    ('rabbit', 'zajac'),
    ('chicken', 'sliepka'),
    ('My dog likes to play in the garden.', 'Môj pes sa rád hrá v záhrade.'),
    ('The cat is sleeping on the sofa.', 'Mačka spí na gauči.'),
    ('red', 'červená'),
    ('blue', 'modrá'),
    ('green', 'zelená'),
    ('yellow', 'žltá'),
    ('black', 'čierna'),
    ('white', 'biela'),
    ('The sky is blue today.', 'Obloha je dnes modrá.'),
    ('I have a red car.', 'Mám červené auto.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE l.title IN ('Domáce zvieratá', 'Základné farby');

-- 5. Ukrajinske preklady pre nove temy
INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'uk'), t.translation
FROM learning_material m
JOIN lesson l ON l.id = m.lesson_id
JOIN (VALUES
    ('dog', 'собака'),
    ('cat', 'кіт'),
    ('horse', 'кінь'),
    ('cow', 'корова'),
    ('rabbit', 'кролик'),
    ('chicken', 'курка'),
    ('My dog likes to play in the garden.', 'Мій собака любить гратися в саду.'),
    ('The cat is sleeping on the sofa.', 'Кіт спить на дивані.'),
    ('red', 'червоний'),
    ('blue', 'синій'),
    ('green', 'зелений'),
    ('yellow', 'жовтий'),
    ('black', 'чорний'),
    ('white', 'білий'),
    ('The sky is blue today.', 'Сьогодні небо синє.'),
    ('I have a red car.', 'У мене червона машина.')
) AS t(text_en, translation) ON m.text_en = t.text_en
WHERE l.title IN ('Domáce zvieratá', 'Základné farby');
