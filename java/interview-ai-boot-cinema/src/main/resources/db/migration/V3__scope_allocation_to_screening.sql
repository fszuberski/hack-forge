-- Suspend writes throughout the upgrade. MySQL commits DDL independently.
-- Stage one mapping per byte-exact original; allow room for expansion before checking length.
CREATE TEMPORARY TABLE screening_map (
    original VARBINARY(200) PRIMARY KEY,
    slug VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
    CONSTRAINT uq_screening_slug UNIQUE (slug),
    CONSTRAINT valid_screening_slug CHECK (
        CHAR_LENGTH(slug) BETWEEN 1 AND 50 AND REGEXP_LIKE(slug, '^[a-z0-9]+(-[a-z0-9]+)*$', 'c')
    )
);

INSERT INTO screening_map (original, slug)
WITH originals AS (
    SELECT DISTINCT CAST(show_code AS BINARY) AS original FROM seat_booking
), lowercase_codes AS (
    SELECT original, LOWER(CONVERT(original USING utf8mb4)) AS code FROM originals
), latin_codes AS (
    SELECT original,
           REGEXP_REPLACE(REGEXP_REPLACE(REGEXP_REPLACE(
               REPLACE(code, 'ß', 'ss'),
               '[àáâãäå]', 'a'), '[èéêë]', 'e'), '[ìíîï]', 'i') AS code
    FROM lowercase_codes
), folded_codes AS (
    SELECT original,
           REGEXP_REPLACE(REGEXP_REPLACE(
               REPLACE(REPLACE(code, 'ç', 'c'), 'ñ', 'n'),
               '[òóôõöø]', 'o'), '[ùúûü]', 'u') AS code
    FROM latin_codes
)
SELECT original, TRIM(BOTH '-' FROM REGEXP_REPLACE(code, '[^[:alnum:]]+', '-'))
FROM folded_codes;

ALTER TABLE seat_booking ADD COLUMN show_code_slug VARCHAR(50);

UPDATE seat_booking b
JOIN screening_map m ON m.original = CAST(b.show_code AS BINARY)
SET b.show_code_slug = m.slug;

ALTER TABLE seat_booking
    MODIFY COLUMN show_code_slug VARCHAR(50) NOT NULL,
    DROP INDEX uq_allocation,
    ADD CONSTRAINT uq_show_seat UNIQUE (show_code_slug, seat_row, seat_number);

DROP TEMPORARY TABLE screening_map;
