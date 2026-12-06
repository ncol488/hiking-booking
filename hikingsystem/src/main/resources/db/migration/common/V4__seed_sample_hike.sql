-- Sample hikes for Browse Hikes / Sign Up / Cancel Sign-Up testing.
-- Organizer: Olivia (a002, EXPERT, certified until 2028).
-- Trail ids are looked up by name from the trail seed; if a name doesn't match,
-- the subquery returns NULL and the insert fails on trail_id NOT NULL (on purpose).
-- Every registration deadline is at most 2 weeks before the hike.

INSERT INTO hike (id, title, description, trail_id, organizer_id, start_date_time,
                  duration_seconds, capacity, registration_deadline, status)
VALUES
    -- 1. Beginner, plenty of room: anyone can sign up -> CONFIRMED
    ('00000000-0000-0000-0000-00000000c001', 'Pink Lake Winter Walk',
     'An easy loop around Pink Lake. Bring snowshoes or ice cleats.',
     (SELECT id FROM trail WHERE name = 'Pink Lake Trail'),
     '00000000-0000-0000-0000-00000000a002',
     TIMESTAMP '2027-01-16 09:00:00', 7200, 10, TIMESTAMP '2027-01-14 23:59:00', 'OPEN'),

    -- 2. Intermediate, capacity 1, already taken by Bea -> FULL: next sign-up is WAITLISTED
    ('00000000-0000-0000-0000-00000000c002', 'King Mountain Lookout',
     'Short climb to the lookout over the Ottawa Valley. One spot only.',
     (SELECT id FROM trail WHERE name = 'King Mountain Trail'),
     '00000000-0000-0000-0000-00000000a002',
     TIMESTAMP '2027-01-23 10:00:00', 5400, 1, TIMESTAMP '2027-01-21 23:59:00', 'FULL'),

    -- 3. Intermediate, open
    ('00000000-0000-0000-0000-00000000c003', 'Lauriault Fall Colours (Winter Edition)',
     'Moderate trail through mixed forest past the Mulvihill Lake viewpoint.',
     (SELECT id FROM trail WHERE name = 'Lauriault Trail'),
     '00000000-0000-0000-0000-00000000a002',
     TIMESTAMP '2027-02-06 09:30:00', 10800, 8, TIMESTAMP '2027-02-04 23:59:00', 'OPEN'),

    -- 4. Expert: Henry (INTERMEDIATE) may sign up; Bea (BEGINNER) is two levels below -> rejected
    ('00000000-0000-0000-0000-00000000c004', 'Wolf Trail Challenge',
     'Long, hilly loop with steep sections. Experienced hikers.',
     (SELECT id FROM trail WHERE name = 'Wolf Trail'),
     '00000000-0000-0000-0000-00000000a002',
     TIMESTAMP '2027-02-20 08:00:00', 18000, 6, TIMESTAMP '2027-02-18 23:59:00', 'OPEN'),

    -- 5. Expert, inside Luskville's open season (2027-05-01 to 2027-11-15)
    ('00000000-0000-0000-0000-00000000c005', 'Luskville Falls Spring Climb',
     'Steep climb beside the falls to the escarpment. Season opener.',
     (SELECT id FROM trail WHERE name = 'Luskville Falls Trail'),
     '00000000-0000-0000-0000-00000000a002',
     TIMESTAMP '2027-05-15 09:00:00', 14400, 12, TIMESTAMP '2027-05-10 23:59:00', 'OPEN'),

    -- 6. Deadline passed -> CLOSED: must NOT appear in Browse Hikes, cannot be cancelled
    ('00000000-0000-0000-0000-00000000c006', 'Pink Lake December Stroll',
     'Registration is closed for this one.',
     (SELECT id FROM trail WHERE name = 'Pink Lake Trail'),
     '00000000-0000-0000-0000-00000000a002',
     TIMESTAMP '2026-12-10 10:00:00', 5400, 10, TIMESTAMP '2026-12-01 23:59:00', 'CLOSED');

-- Bea's confirmed spot on the King Mountain hike (what makes it FULL).
-- Written to both tables because the schema stores participants in two places.
INSERT INTO sign_up (id, hike_id, hiker_id, sign_up_time, status)
VALUES ('00000000-0000-0000-0000-00000000d001', '00000000-0000-0000-0000-00000000c002',
        '00000000-0000-0000-0000-00000000a004', TIMESTAMP '2026-11-20 12:00:00', 'CONFIRMED');

INSERT INTO hike_participant (hike_id, position, hiker_id)
VALUES ('00000000-0000-0000-0000-00000000c002', 0, '00000000-0000-0000-0000-00000000a004');