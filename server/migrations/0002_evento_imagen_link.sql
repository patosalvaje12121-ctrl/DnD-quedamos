-- Migration number: 0002 	 2026-12-09T00:00:00.000Z

ALTER TABLE eventos ADD COLUMN imagen_link TEXT;
UPDATE eventos SET imagen_link = 'https://picsum.photos/id/' || id_image || '/1800/1200';
ALTER TABLE eventos DROP COLUMN id_image;
