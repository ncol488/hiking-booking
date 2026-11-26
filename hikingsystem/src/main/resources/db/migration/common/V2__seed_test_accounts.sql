INSERT INTO hiker (id, email, invitation_code, name, phone_number, address, birth_date,
                   emergency_contact_name, emergency_contact_number, skill_level, membership_status,
                   organizer_level, waiver_accepted, waiver_accepted_date, guardian_name,
                   certification_number, certification_issue_date, certification_expiry_date)
VALUES
    ('00000000-0000-0000-0000-00000000a002', 'organizer@carhms.example', 'SEED-ORGANIZER', 'Olivia Organizer', '613-555-0102',
     '12 Rideau St, Ottawa, K1N 5X8', TIMESTAMP '1988-04-12 00:00:00',
     'Oscar Organizer', '613-555-0112', 'EXPERT', 'ACTIVE',
     'ORGANIZER', TRUE, TIMESTAMP '2026-01-05 10:00:00', NULL,
     'CERT-2026-001', TIMESTAMP '2026-01-01 00:00:00', TIMESTAMP '2028-12-31 23:59:59'),
    ('00000000-0000-0000-0000-00000000a003', 'hiker@carhms.example', 'SEED-HIKER', 'Henry Hiker', '819-555-0103',
     '45 Rue Laurier, Gatineau, J8X 3V8', TIMESTAMP '1995-09-30 00:00:00',
     'Hannah Hiker', '819-555-0113', 'INTERMEDIATE', 'ACTIVE',
     'PARTICIPANT', TRUE, TIMESTAMP '2026-02-10 18:30:00', NULL,
     NULL, NULL, NULL),
    ('00000000-0000-0000-0000-00000000a004', 'hiker2@carhms.example', 'SEED-HIKER2', 'Bea Beginner', '613-555-0104',
     '7 Bank St, Ottawa, K1P 5N2', TIMESTAMP '2000-06-15 00:00:00',
     'Ben Beginner', '613-555-0114', 'BEGINNER', 'ACTIVE',
     'PARTICIPANT', TRUE, TIMESTAMP '2026-03-02 09:15:00', NULL,
     NULL, NULL, NULL);

INSERT INTO user_account (id, email, password_hash, hiker_id, status)
VALUES
    ('00000000-0000-0000-0000-00000000b001', 'admin@carhms.example',
     '$2a$10$61cSlq6RNQE8e9M2iN5Gk.FqFdN2BdK9j.7ywv9kR8xN3uFIDrV2e', NULL, 'ACTIVE'),
    ('00000000-0000-0000-0000-00000000b002', 'organizer@carhms.example',
     '$2a$10$paxAgicSDTAb2ht7IjKpdesa6q469VikmTuFgEgfO5s2Bu8SDkL6G', '00000000-0000-0000-0000-00000000a002', 'ACTIVE'),
    ('00000000-0000-0000-0000-00000000b003', 'hiker@carhms.example',
     '$2a$10$6pU4aJv0EsSq8.kCVaYlG.GWa/3.RdG83mftjY8DFgfIUcDL6Z2XO', '00000000-0000-0000-0000-00000000a003', 'ACTIVE'),
    ('00000000-0000-0000-0000-00000000b004', 'hiker2@carhms.example',
     '$2a$10$6pU4aJv0EsSq8.kCVaYlG.GWa/3.RdG83mftjY8DFgfIUcDL6Z2XO', '00000000-0000-0000-0000-00000000a004', 'ACTIVE');

INSERT INTO user_account_role (user_account_id, role)
VALUES
    ('00000000-0000-0000-0000-00000000b001', 'ADMINISTRATOR'),
    ('00000000-0000-0000-0000-00000000b002', 'HIKER'),
    ('00000000-0000-0000-0000-00000000b002', 'HIKING_ORGANIZER'),
    ('00000000-0000-0000-0000-00000000b003', 'HIKER'),
    ('00000000-0000-0000-0000-00000000b004', 'HIKER');

INSERT INTO invitation_code (code, active, created_at, used_by_hiker_id, used_at)
VALUES
    ('SEED-ORGANIZER', FALSE, TIMESTAMP '2026-01-01 00:00:00', '00000000-0000-0000-0000-00000000a002', TIMESTAMP '2026-01-05 10:00:00'),
    ('SEED-HIKER',     FALSE, TIMESTAMP '2026-01-01 00:00:00', '00000000-0000-0000-0000-00000000a003', TIMESTAMP '2026-02-10 18:30:00'),
    ('SEED-HIKER2',    FALSE, TIMESTAMP '2026-01-01 00:00:00', '00000000-0000-0000-0000-00000000a004', TIMESTAMP '2026-03-02 09:15:00'),
    ('CAIRN-2026-0001', TRUE, TIMESTAMP '2026-11-01 00:00:00', NULL, NULL),
    ('CAIRN-2026-0002', TRUE, TIMESTAMP '2026-11-01 00:00:00', NULL, NULL),
    ('CAIRN-2026-0003', TRUE, TIMESTAMP '2026-11-01 00:00:00', NULL, NULL),
    ('CAIRN-2026-0004', TRUE, TIMESTAMP '2026-11-01 00:00:00', NULL, NULL),
    ('CAIRN-2026-0005', TRUE, TIMESTAMP '2026-11-01 00:00:00', NULL, NULL);
