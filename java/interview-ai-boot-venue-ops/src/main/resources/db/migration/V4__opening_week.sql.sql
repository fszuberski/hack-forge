INSERT INTO performance VALUES ('fri', 'Friday Revue', true), ('sat', 'Saturday Revue', false);
INSERT INTO auditorium_section VALUES
    ('fri', 'floor', 20, 2500), ('fri', 'box', 8, 3200),
    ('sat', 'floor', 14, 2800), ('sat', 'box', 6, 3500);
INSERT INTO guest_pass VALUES ('R1', 'fri', 'west'), ('G2', 'sat', 'east');
INSERT INTO reservation VALUES
    ('R1', 'fri', 3, 'CONFIRMED'), ('R2', 'fri', 1, 'CONFIRMED'),
    ('R3', 'sat', 2, 'CONFIRMED'), ('R4', 'fri', 1, 'CANCELLED'),
    ('R5', 'fri', 2, 'CONFIRMED'), ('R6', 'fri', 1, 'CONFIRMED');
INSERT INTO seat_assignment VALUES
    ('fri', 'floor', 3, 'R1'), ('fri', 'floor', 4, 'R1'), ('fri', 'floor', 5, 'R1'),
    ('fri', 'box', 6, 'R2'), ('sat', 'floor', 3, 'R3'), ('sat', 'floor', 4, 'R3'),
    ('fri', 'floor', 11, 'R5'), ('fri', 'floor', 12, 'R5'), ('fri', 'box', 1, 'R6');
INSERT INTO admission VALUES ('R6', 'north');
INSERT INTO menu_item VALUES ('tea', 'Tea', 250), ('corn', 'Popcorn', 450), ('water', 'Water', 150);
