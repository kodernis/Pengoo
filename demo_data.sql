-- Testovacie data: tema "Jedlo", lekcia "Ovocie" - 6 slov a 2 vety s prekladmi do SK a UK.
-- Spustenie (z priecinka projektu):
-- docker cp demo_data.sql pengoo-postgres:/demo_data.sql
-- docker exec pengoo-postgres psql -U pengoo -d pengoo -f /demo_data.sql

INSERT INTO topic (name, description) VALUES ('Jedlo', 'Ovocie, zelenina a jedlo na každý deň');

INSERT INTO lesson (topic_id, title, position)
VALUES ((SELECT id FROM topic WHERE name = 'Jedlo'), 'Ovocie', 1);

INSERT INTO learning_material (lesson_id, text_en, material_type, transcription, level, position) VALUES
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'apple',  'WORD', '/ˈæp.əl/',  'A1', 1),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'pear',   'WORD', '/peər/',    'A1', 2),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'banana', 'WORD', '/bəˈnɑː.nə/', 'A1', 3),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'orange', 'WORD', '/ˈɒr.ɪndʒ/', 'A1', 4),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'grapes', 'WORD', '/ɡreɪps/',  'A1', 5),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'cherry', 'WORD', '/ˈtʃer.i/', 'A1', 6),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'I eat an apple every day.', 'SENTENCE', NULL, 'A1', 7),
((SELECT id FROM lesson WHERE title = 'Ovocie'), 'My sister likes banana milkshakes.', 'SENTENCE', NULL, 'A2', 8);

-- slovenske preklady
INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'sk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('apple', 'jablko'),
    ('pear', 'hruška'),
    ('banana', 'banán'),
    ('orange', 'pomaranč'),
    ('grapes', 'hrozno'),
    ('cherry', 'čerešňa'),
    ('I eat an apple every day.', 'Každý deň jem jablko.'),
    ('My sister likes banana milkshakes.', 'Moja sestra má rada banánové kokteily.')
) AS t(text_en, translation) ON m.text_en = t.text_en;

-- ukrajinske preklady
INSERT INTO material_translation (material_id, language_id, translation)
SELECT m.id, (SELECT id FROM language WHERE code = 'uk'), t.translation
FROM learning_material m
JOIN (VALUES
    ('apple', 'яблуко'),
    ('pear', 'груша'),
    ('banana', 'банан'),
    ('orange', 'апельсин'),
    ('grapes', 'виноград'),
    ('cherry', 'вишня'),
    ('I eat an apple every day.', 'Я щодня їм яблуко.'),
    ('My sister likes banana milkshakes.', 'Моя сестра любить бананові коктейлі.')
) AS t(text_en, translation) ON m.text_en = t.text_en;