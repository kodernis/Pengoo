-- Oprava viet v testovacich datach.
-- Povodne vety boli nejednoznacne: do medzery sa hodilo viac moznosti
-- (napr. "My _____ likes to play in the garden." - pes, macka aj kon).
-- Nove vety maju napovedu, ku ktorej sedi iba jedno slovo z lekcie.
-- Spusta sa AZ PO demo_data.sql a demo_audio.sql.
-- docker cp demo_fix_sentences.sql pengoo-postgres:/demo_fix_sentences.sql
-- docker exec pengoo-postgres psql -U pengoo -d pengoo -f /demo_fix_sentences.sql

-- Najprv zmenime preklady (hladame material podla stareho anglickeho textu).
UPDATE material_translation SET translation = 'Jedno jablko denne a lekára nepotrebuješ.'
WHERE language_id = (SELECT id FROM language WHERE code = 'sk')
  AND material_id = (SELECT id FROM learning_material WHERE text_en = 'I eat an apple every day.');
UPDATE material_translation SET translation = 'Одне яблуко на день - і лікар не потрібен.'
WHERE language_id = (SELECT id FROM language WHERE code = 'uk')
  AND material_id = (SELECT id FROM learning_material WHERE text_en = 'I eat an apple every day.');

UPDATE material_translation SET translation = 'Banán je dlhý a žltý.'
WHERE language_id = (SELECT id FROM language WHERE code = 'sk')
  AND material_id = (SELECT id FROM learning_material WHERE text_en = 'My sister likes banana milkshakes.');
UPDATE material_translation SET translation = 'Банан довгий і жовтий.'
WHERE language_id = (SELECT id FROM language WHERE code = 'uk')
  AND material_id = (SELECT id FROM learning_material WHERE text_en = 'My sister likes banana milkshakes.');

UPDATE material_translation SET translation = 'Pes robí hav.'
WHERE language_id = (SELECT id FROM language WHERE code = 'sk')
  AND material_id = (SELECT id FROM learning_material WHERE text_en = 'My dog likes to play in the garden.');
UPDATE material_translation SET translation = 'Собака каже гав.'
WHERE language_id = (SELECT id FROM language WHERE code = 'uk')
  AND material_id = (SELECT id FROM learning_material WHERE text_en = 'My dog likes to play in the garden.');

UPDATE material_translation SET translation = 'Mačka robí mňau.'
WHERE language_id = (SELECT id FROM language WHERE code = 'sk')
  AND material_id = (SELECT id FROM learning_material WHERE text_en = 'The cat is sleeping on the sofa.');
UPDATE material_translation SET translation = 'Кіт каже няв.'
WHERE language_id = (SELECT id FROM language WHERE code = 'uk')
  AND material_id = (SELECT id FROM learning_material WHERE text_en = 'The cat is sleeping on the sofa.');

UPDATE material_translation SET translation = 'Tráva je zelená.'
WHERE language_id = (SELECT id FROM language WHERE code = 'sk')
  AND material_id = (SELECT id FROM learning_material WHERE text_en = 'The sky is blue today.');
UPDATE material_translation SET translation = 'Трава зелена.'
WHERE language_id = (SELECT id FROM language WHERE code = 'uk')
  AND material_id = (SELECT id FROM learning_material WHERE text_en = 'The sky is blue today.');

UPDATE material_translation SET translation = 'Sneh je biely.'
WHERE language_id = (SELECT id FROM language WHERE code = 'sk')
  AND material_id = (SELECT id FROM learning_material WHERE text_en = 'I have a red car.');
UPDATE material_translation SET translation = 'Сніг білий.'
WHERE language_id = (SELECT id FROM language WHERE code = 'uk')
  AND material_id = (SELECT id FROM learning_material WHERE text_en = 'I have a red car.');

-- Potom zmenime samotne vety a zvuky.
UPDATE learning_material
SET text_en = 'An apple a day keeps the doctor away.', audio_url = 'media/audio/an_apple_a_day.mp3'
WHERE text_en = 'I eat an apple every day.';

UPDATE learning_material
SET text_en = 'A banana is long and yellow.', audio_url = 'media/audio/a_banana_is_long_and_yellow.mp3'
WHERE text_en = 'My sister likes banana milkshakes.';

UPDATE learning_material
SET text_en = 'The dog says woof.', audio_url = 'media/audio/the_dog_says_woof.mp3'
WHERE text_en = 'My dog likes to play in the garden.';

UPDATE learning_material
SET text_en = 'The cat says meow.', audio_url = 'media/audio/the_cat_says_meow.mp3'
WHERE text_en = 'The cat is sleeping on the sofa.';

UPDATE learning_material
SET text_en = 'The grass is green.', audio_url = 'media/audio/the_grass_is_green.mp3'
WHERE text_en = 'The sky is blue today.';

UPDATE learning_material
SET text_en = 'Snow is white.', audio_url = 'media/audio/snow_is_white.mp3'
WHERE text_en = 'I have a red car.';
