-- Sample trails until the NCC trail import is in place; the import can update or remove these rows by id.
INSERT INTO trail (id, name, difficulty, hiking_permitted, open_season_start, open_season_end, starting_point)
VALUES
    ('00000000-0000-0000-0000-00000000c001', 'Pink Lake Trail', 'BEGINNER', TRUE, NULL, NULL,
     'Pink Lake parking lot, Gatineau Parkway'),
    ('00000000-0000-0000-0000-00000000c002', 'Lauriault Trail', 'INTERMEDIATE', TRUE, NULL, NULL,
     'Mackenzie King Estate parking lot'),
    ('00000000-0000-0000-0000-00000000c003', 'King Mountain Trail', 'INTERMEDIATE', TRUE, NULL, NULL,
     'Black Lake parking lot, Champlain Parkway'),
    ('00000000-0000-0000-0000-00000000c004', 'Wolf Trail', 'EXPERT', TRUE, NULL, NULL,
     'Meech Lake area parking lot'),
    ('00000000-0000-0000-0000-00000000c005', 'Luskville Falls Trail', 'EXPERT', TRUE,
     TIMESTAMP '2027-05-01 00:00:00', TIMESTAMP '2027-11-15 23:59:59',
     'Luskville Falls picnic area parking lot, Chemin Hôtte'),
    ('00000000-0000-0000-0000-00000000c006', 'Ski Trail 1 (skiing only)', 'BEGINNER', FALSE, NULL, NULL,
     'Visitor Centre, Chelsea');

