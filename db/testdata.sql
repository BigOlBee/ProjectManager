-- =====================================================================
-- testdata.sql
-- Test data for schema.sql (run schema.sql first; tables must be EMPTY).
-- All companies, people, addresses and email addresses are FICTIONAL
-- (".example" is a domain reserved for examples).
--
-- RUN:
--   psql -U <user> -d <database> -v ON_ERROR_STOP=1 -f testdata.sql
--   (ON_ERROR_STOP = stop at the first error instead of collecting follow-up errors)
--
-- PASSWORD OF ALL TEST USERS: test1234
--
-- ---------------------------------------------------------------------
-- GROUND RULES
-- ---------------------------------------------------------------------
-- 1) NO FIXED IDs
--    The database assigns IDs itself (SERIAL). References are looked up
--    by a unique value, e.g. (SELECT id FROM app_user WHERE username = 'admin').
--    Projects are looked up by their (unique) title.
--
-- 2) RELATIVE DATES
--    CURRENT_DATE (today) and now() (current timestamp) instead of fixed
--    dates, e.g. CURRENT_DATE - 5 or now() - INTERVAL '30 days'.
--    An "overdue" task therefore stays overdue no matter when the data
--    is loaded.
--
-- 3) THE DATA FOLLOWS THE APPLICATION'S RULES
--    Some rules cannot be checked by the database (e.g. "creator is
--    automatically project lead", "responsible users are never guests",
--    "documents are stored in their category subfolder"). The test data
--    follows them anyway. Deliberate exceptions are marked "EDGE CASE".
--
-- 4) ALL OR NOTHING (transaction)
--    BEGIN at the start, COMMIT at the end: if one statement fails,
--    nothing is saved.
--
-- ---------------------------------------------------------------------
-- FOLDER CONVENTION
-- ---------------------------------------------------------------------
--   base_path     = 'projects/' + project title
--   relative_path = category subfolder:
--       email     → 'Emails'
--       drawing   → 'Drawings'
--       contract  → 'Contracts'
--       datasheet → 'Datasheets'
--       other     → 'Other'
--   No "/" at the start or end of either path (CHECK constraints).
--   Full path = documents.root + base_path + relative_path + file_name,
--   assembled with Path.resolve() (never by string concatenation).
--
-- ---------------------------------------------------------------------
-- TEST CASE OVERVIEW
-- ---------------------------------------------------------------------
-- USERS
--   admin           admin, sees all projects, member of P6 only
--   anna.schmidt    can create projects, project lead in several projects
--   ben.krueger     can NOT create projects (no "New project" button),
--                   still project lead in P2 (appointed, not creator)
--   clara.wolf      INACTIVE, but still creator/lead/responsible
--                   → login must fail, orphaned project P5
--   david.yilmaz    can create projects, creator of P2
--   eva.becker      in NO project → empty start page
--   ext.auditor     EXTERNAL, guest in P1 and P4 (guest → read only; external → no customer list)
--   ext_surveyor    EXTERNAL, in no project → sees nothing
--   ext.freelancer  EXTERNAL, contributor in P1 → may work in the project,
--                   but still no customer list
--
-- PROJECTS (all four statuses covered)
--   P1 Rotor Blade Transport Wind Farm Nordfeld     in_progress  main project,
--                                                                 most task cases
--   P2 Tower Segment Handling Port Husum            planned      two project leads
--   P3 Nacelle Transport Repowering Ostfeld         completed    100 % done
--   P4 Foundation Components Offshore Base (Phase 1) archived    read only
--   P5 Cable Drums Substation Süderdeich            in_progress  only lead inactive
--   P6 Feasibility & Quote Blade Storage            planned      completely empty
--                                                                 (0 tasks → progress!)
--
-- CUSTOMERS
--   Musterwind Energie GmbH         several projects and contacts
--   Beispiel Windpark GmbH          one contact without phone
--   Küstenstrom Müller & Söhne KG   umlauts + "&" in the name (search, HTML)
--   Fjordwind A/S                   NO projects, NO contacts, incomplete
--                                   address, "/" in the name, foreign postal code
--   North Sea Lift Ltd              UK address (long postal code, country GB)
-- =====================================================================

BEGIN;


-- ---------------------------------------------------------------------
-- APP_USER
-- Real BCrypt hashes (strength 10) for "test1234". Older ones start with
-- $2b$, newer ones with $2a$: two version tags of the same algorithm,
-- Spring accepts both.
-- ---------------------------------------------------------------------
INSERT INTO app_user (username, pw_hash, last_name, first_name, email, phone,
                      user_role, user_status, can_create) VALUES

    -- Admin: can_create must be true (CHECK constraint admin_must_create).
    -- First name and phone empty (NULL).
    ('admin',         '$2b$10$BBOub3uoHmJ3I1l9s8zoRuJ5.YCxJgB7rQBViYJ0BwvWLWxzKejq.',
     'Administrator', NULL,    'admin@firma.example',        NULL,
     'admin',    'active',   true),

    -- Regular user WITH permission to create projects
    ('anna.schmidt',  '$2b$10$nLMIY6VVSsUT8.S4fg/zMOn7wYzVeaiFG/TVUJJUCXK8fJ2cqOOIO',
     'Schmidt',       'Anna',  'anna.schmidt@firma.example', '040 555-0101',
     'user',     'active',   true),

    -- Regular user WITHOUT permission to create projects
    ('ben.krueger',   '$2b$10$jGBAN4yTwOiyH5s5VRDL8uu7giHa4i5Oj5l1Vhrg7vQrTTmHAHEl.',
     'Krüger',        'Ben',   'ben.krueger@firma.example',  '040 555-0102',
     'user',     'active',   false),

    -- EDGE CASE: inactive user. Can no longer log in, but still appears as
    -- creator, project lead etc. (traceability). Used to be allowed to
    -- create projects (creator of P5).
    ('clara.wolf',    '$2b$10$aZpF/Z5S.gjKiv4JlSpbdOzZPuV35w6sh0G2HsfKHLY9bfHkqw3OS',
     'Wolf',          'Clara', 'clara.wolf@firma.example',   NULL,
     'user',     'inactive', true),

    ('david.yilmaz',  '$2a$10$TipA7f7CsSbMWm9J4yc5PechBSvKEvKhYQjw.QzggLMp.nI5F//Pe',
     'Yilmaz',        'David', 'david.yilmaz@firma.example', '040 555-0104',
     'user',     'active',   true),

    -- EDGE CASE: active user without any project → empty start page.
    -- Checks that the lists handle "no entries" properly.
    ('eva.becker',    '$2a$10$DAh6WQPauWglbf6MqXcvGuIKnZWRcxsa0tEtMco67A6OHOjP2bN7S',
     'Becker',        'Eva',   'eva.becker@firma.example',   '040 555-0105',
     'user',     'active',   false),

    -- External auditor: guest in P1 and P4. can_create MUST be false
    -- (CHECK constraint external_cannot_create).
    ('ext.auditor',   '$2a$10$fwKpWb8XfbPKBq.SHMw.5u9Olbg0PWZNAHCDln5TKw3e9khXjSL6m',
     'Porter',        'Paul',  'p.porter@audit.example',     '0421 555-0301',
     'external', 'active',   false),

    -- EDGE CASE: external user without any project → sees nothing after
    -- login. Username with underscore (allowed by the regex).
    ('ext_surveyor',  '$2a$10$5MQRc5p4caoCKteQX06.yeWoI.p.r0ji5k1N3QPjObVySQfsq3Mmy',
     'Gray',          'Greta', 'g.gray@survey.example',      NULL,
     'external', 'active',   false),

    -- External freelancer brought in for a single project: works like a
    -- regular member there (project role contributor), but the user role
    -- still blocks the customer list and creating projects.
    ('ext.freelancer', '$2a$10$sv.OQgKOk7YMTvcEfXOWiuwBpJK4q2LFusymKPnc1wBslWMLBjBie',
     'Fisher',        'Frank', 'f.fisher@freelance.example', '0471 555-0302',
     'external', 'active',   false);


-- ---------------------------------------------------------------------
-- CUSTOMER
-- ---------------------------------------------------------------------
INSERT INTO customer (name, street, house_nr, postal_code, city, country) VALUES
    ('Musterwind Energie GmbH',       'Hafenstraße', '12',    '27568', 'Bremerhaven', 'DE'),
    ('Beispiel Windpark GmbH',        'Deichweg',    '4a',    '25813', 'Husum',       'DE'),

    -- EDGE CASE: umlauts and "&" in the name. ...
    ('Küstenstrom Müller & Söhne KG', 'Am Siel',     '12-14', '26721', 'Emden',       'DE'),

    -- EDGE CASE: customer without projects and contacts ...
    ('Fjordwind A/S',                 NULL,          NULL,    '6700',  'Esbjerg',     'DK'),

    -- EDGE CASE: UK postal code with a space (8 characters, needs
    -- postal_code VARCHAR(10)). No projects, no contacts.
    ('North Sea Lift Ltd',            'Quay Road',   '7',     'AB12 3CD', 'Aberdeen', 'GB');


-- ---------------------------------------------------------------------
-- CONTACT (each belongs to one customer)
-- Email addresses always lower case (the application saves them that way)
-- and unique (UNIQUE).
-- ---------------------------------------------------------------------
INSERT INTO contact (last_name, first_name, email, phone, customer_id) VALUES
    ('Meier',  'Jonas',   'j.meier@musterwind.example',       '0471 555-0201',
        (SELECT id FROM customer WHERE name = 'Musterwind Energie GmbH')),
    ('Koch',   'Petra',   'p.koch@musterwind.example',        '0471 555-0202',
        (SELECT id FROM customer WHERE name = 'Musterwind Energie GmbH')),

    -- EDGE CASE: same last name as a contact of another customer (below).
    -- Names may repeat, email addresses may not.
    ('Müller', 'Lars',    'l.mueller@musterwind.example',     NULL,
        (SELECT id FROM customer WHERE name = 'Musterwind Energie GmbH')),

    -- Contact without phone number
    ('Lange',  'Torsten', 't.lange@beispielwind.example',     NULL,
        (SELECT id FROM customer WHERE name = 'Beispiel Windpark GmbH')),

    ('Müller', 'Jan',     'j.mueller@kuestenstrom.example',   '04921 555-0401',
        (SELECT id FROM customer WHERE name = 'Küstenstrom Müller & Söhne KG')),

    -- EDGE CASE: contact without first name (first_name is optional)
    ('Wagner', NULL,      'wagner@kuestenstrom.example',      '04921 555-0402',
        (SELECT id FROM customer WHERE name = 'Küstenstrom Müller & Söhne KG')),

    -- EDGE CASE: CHANGE OF EMPLOYER. Frank Schulz used to work for
    -- Musterwind and is linked to the completed project P3 (see
    -- project_contact). He now works for Küstenstrom, so his customer_id
    -- points there. Expected: he stays visible as a contact in P3, but no
    -- longer appears under "Suggestions" for NEW Musterwind projects.
    ('Schulz', 'Frank',   'f.schulz@kuestenstrom.example',    '04921 555-0403',
        (SELECT id FROM customer WHERE name = 'Küstenstrom Müller & Söhne KG'));


-- ---------------------------------------------------------------------
-- PROJECT
-- created_by always has (or had, see Clara) permission to create projects.
-- creation_date lies in the past, so tasks and documents can have been
-- created AFTER the project.
-- ---------------------------------------------------------------------
INSERT INTO project (title, description, customer_id, base_path,
                     creation_date, created_by, project_status) VALUES

    -- P1: main project containing most task cases
    ('Rotor Blade Transport Wind Farm Nordfeld',
     'Heavy transport of 12 rotor blades from the port of Bremerhaven to wind farm Nordfeld, including permits.',
     (SELECT id FROM customer WHERE name = 'Musterwind Energie GmbH'),
     'projects/Rotor Blade Transport Wind Farm Nordfeld',
     now() - INTERVAL '60 days',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     'in_progress'),

    -- P2: planned (members may NOT create tasks here)
    -- EDGE CASE: multi-line description (E'...' with \n), like the task
    -- 'Compile permit documents'. Expected: line breaks stay visible on
    -- the project page (CSS white-space: pre-line).
    ('Tower Segment Handling Port Husum',
     E'Handling and onward transport of tower segments from the port of Husum.\nOpen points:\n- Storage area at the port\n- Crane availability\n- Route to the wind farm',
     (SELECT id FROM customer WHERE name = 'Beispiel Windpark GmbH'),
     'projects/Tower Segment Handling Port Husum',
     now() - INTERVAL '20 days',
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'),
     'planned'),

    -- P3: completed, all tasks done (progress 100 %)
    ('Nacelle Transport Repowering Ostfeld',
     'Transport of two nacelles as part of the repowering. The project is completed.',
     (SELECT id FROM customer WHERE name = 'Musterwind Energie GmbH'),
     'projects/Nacelle Transport Repowering Ostfeld',
     now() - INTERVAL '300 days',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     'completed'),

    -- P4: archived → everything read only, only the status may be reset.
    -- EDGE CASE: title with parentheses (allowed).
    ('Foundation Components Offshore Base (Phase 1)',
     'Delivery of transition pieces to the offshore base in Emden. Archived after project end.',
     (SELECT id FROM customer WHERE name = 'Küstenstrom Müller & Söhne KG'),
     'projects/Foundation Components Offshore Base (Phase 1)',
     now() - INTERVAL '400 days',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     'archived'),

    -- P5: EDGE CASE "ORPHANED PROJECT". Created by Clara, who is now
    -- inactive and was the ONLY project lead. Expected: only an admin can
    -- still manage members or appoint a new project lead.
    -- Title with umlaut (folder name, search).
    ('Cable Drums Substation Süderdeich',
     'Transport of cable drums for the grid connection to substation Süderdeich.',
     (SELECT id FROM customer WHERE name = 'Küstenstrom Müller & Söhne KG'),
     'projects/Cable Drums Substation Süderdeich',
     now() - INTERVAL '45 days',
     (SELECT id FROM app_user WHERE username = 'clara.wolf'),
     'in_progress'),

    -- P6: EDGE CASE "EMPTY PROJECT". No tasks, documents or contacts.
    -- Important for progress: done / total = 0 / 0 → avoid division by zero!
    -- Title with "&" (allowed in Windows folder names).
    -- Created by the admin, who is therefore also project lead.
    ('Feasibility & Quote Blade Storage',
     'Initial request: check whether an interim storage site for rotor blades in Husum is feasible.',
     (SELECT id FROM customer WHERE name = 'Beispiel Windpark GmbH'),
     'projects/Feasibility & Quote Blade Storage',
     now() - INTERVAL '2 days',
     (SELECT id FROM app_user WHERE username = 'admin'),
     'planned');


-- ---------------------------------------------------------------------
-- PROJECT_MEMBER (team lists)
-- Application rule: the creator is automatically project lead.
-- External users get a project role like everyone else (e.g. guest for
-- auditors, contributor for freelancers); their user role only blocks
-- global actions (customer list, creating projects). Each person at
-- most once per project.
-- ---------------------------------------------------------------------
INSERT INTO project_member (project_id, user_id, member_role) VALUES

    -- P1: large team with all three roles
    ((SELECT id FROM project  WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'), 'lead'),
    ((SELECT id FROM project  WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     (SELECT id FROM app_user WHERE username = 'ben.krueger'),  'contributor'),
    ((SELECT id FROM project  WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'), 'contributor'),
    -- EDGE CASE: inactive member still in the team. Expected: she does NOT
    -- appear in the "responsible" / "assigned to" dropdowns.
    ((SELECT id FROM project  WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     (SELECT id FROM app_user WHERE username = 'clara.wolf'),   'contributor'),
    ((SELECT id FROM project  WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     (SELECT id FROM app_user WHERE username = 'ext.auditor'),  'guest'),
    -- External freelancer with a regular project role
    ((SELECT id FROM project  WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     (SELECT id FROM app_user WHERE username = 'ext.freelancer'), 'contributor'),

    -- P2: TWO project leads. Ben was appointed although he cannot create
    -- projects himself (project role ≠ global permission).
    -- Expected: one of them may be removed, the last one may not.
    ((SELECT id FROM project  WHERE title = 'Tower Segment Handling Port Husum'),
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'), 'lead'),
    ((SELECT id FROM project  WHERE title = 'Tower Segment Handling Port Husum'),
     (SELECT id FROM app_user WHERE username = 'ben.krueger'),  'lead'),
    ((SELECT id FROM project  WHERE title = 'Tower Segment Handling Port Husum'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'), 'contributor'),

    -- P3
    ((SELECT id FROM project  WHERE title = 'Nacelle Transport Repowering Ostfeld'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'), 'lead'),
    ((SELECT id FROM project  WHERE title = 'Nacelle Transport Repowering Ostfeld'),
     (SELECT id FROM app_user WHERE username = 'ben.krueger'),  'contributor'),

    -- P4: archived, with a guest (auditor reviews old projects)
    ((SELECT id FROM project  WHERE title = 'Foundation Components Offshore Base (Phase 1)'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'), 'lead'),
    ((SELECT id FROM project  WHERE title = 'Foundation Components Offshore Base (Phase 1)'),
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'), 'contributor'),
    ((SELECT id FROM project  WHERE title = 'Foundation Components Offshore Base (Phase 1)'),
     (SELECT id FROM app_user WHERE username = 'ext.auditor'),  'guest'),

    -- P5: orphaned, the only project lead is inactive
    ((SELECT id FROM project  WHERE title = 'Cable Drums Substation Süderdeich'),
     (SELECT id FROM app_user WHERE username = 'clara.wolf'),   'lead'),
    ((SELECT id FROM project  WHERE title = 'Cable Drums Substation Süderdeich'),
     (SELECT id FROM app_user WHERE username = 'ben.krueger'),  'contributor'),

    -- P6: only the admin as creator / project lead
    ((SELECT id FROM project  WHERE title = 'Feasibility & Quote Blade Storage'),
     (SELECT id FROM app_user WHERE username = 'admin'),        'lead');


-- ---------------------------------------------------------------------
-- PROJECT_CONTACT (relevant customer contacts per project)
-- Application rule: only contacts of the project's customer.
-- Contacts are looked up by their (unique) email address.
-- ---------------------------------------------------------------------
INSERT INTO project_contact (project_id, contact_id) VALUES
    -- P1: two of three Musterwind contacts linked. Expected: Lars Müller
    -- appears under "Suggestions" in form 3.1.
    ((SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     (SELECT id FROM contact WHERE email = 'j.meier@musterwind.example')),
    ((SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     (SELECT id FROM contact WHERE email = 'p.koch@musterwind.example')),

    ((SELECT id FROM project WHERE title = 'Tower Segment Handling Port Husum'),
     (SELECT id FROM contact WHERE email = 't.lange@beispielwind.example')),

    -- P3: Frank Schulz (change of employer, see above). The record is
    -- historically correct even though he now belongs to another customer.
    ((SELECT id FROM project WHERE title = 'Nacelle Transport Repowering Ostfeld'),
     (SELECT id FROM contact WHERE email = 'j.meier@musterwind.example')),
    ((SELECT id FROM project WHERE title = 'Nacelle Transport Repowering Ostfeld'),
     (SELECT id FROM contact WHERE email = 'f.schulz@kuestenstrom.example')),

    ((SELECT id FROM project WHERE title = 'Foundation Components Offshore Base (Phase 1)'),
     (SELECT id FROM contact WHERE email = 'j.mueller@kuestenstrom.example')),

    ((SELECT id FROM project WHERE title = 'Cable Drums Substation Süderdeich'),
     (SELECT id FROM contact WHERE email = 'wagner@kuestenstrom.example'));

    -- P6 deliberately gets NO contacts (empty list on the project page).


-- ---------------------------------------------------------------------
-- TASK
-- Application rules the data follows:
--   - responsible / assigned_to are members of THIS project and not
--     guests (exceptions: the marked inactive cases)
--   - every task has a description
--   - in "planned" projects only project leads create tasks
--
-- Apostrophes: a ' inside an SQL string is doubled: 'customer''s'.
-- ---------------------------------------------------------------------
INSERT INTO task (title, description, project_id, task_status, due_date,
                  creation_date, created_by, responsible, assigned_to) VALUES

    -- ===== P1: Rotor Blade Transport Wind Farm Nordfeld (in_progress) =====

    -- Standard case: Anna responsible, Ben assigned, due in one week
    ('Apply for route permit',
     'Obtain the permit for the heavy transport route from the responsible authority.',
     (SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'in_progress', CURRENT_DATE + 7,
     now() - INTERVAL '50 days',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'ben.krueger')),

    -- EDGE CASE: overdue (date in the past, status open).
    -- Responsible = assigned → appears on Anna's start page in BOTH
    -- sections ("Assigned to me" and "Responsible").
    ('Book escort vehicles',
     'Reserve BF3 escort vehicles for the outbound journey with a service provider.',
     (SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'open', CURRENT_DATE - 5,
     now() - INTERVAL '40 days',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt')),

    -- EDGE CASE: duplicate task title IN THE SAME project (allowed, only
    -- a notice). No due date (NULL), not assigned to anyone.
    ('Book escort vehicles',
     'Reserve escort vehicles for the return journey of the empty transport frames.',
     (SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'open', NULL,
     now() - INTERVAL '10 days',
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'),
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'),
     NULL),

    -- EDGE CASE: done AND date in the past. Expected: NOT marked as
    -- overdue (done is done).
    ('Coordinate load securing',
     'Agree the load securing concept with the customer and get it approved.',
     (SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'done', CURRENT_DATE - 20,
     now() - INTERVAL '55 days',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     NULL),

    -- EDGE CASE: AWAITING REVIEW with assignee ≠ responsible.
    -- Ben created the task (allowed for members while the project is in
    -- progress), chose Anna as responsible and himself as assignee.
    -- Expected: highlighted in Anna's "Responsible" section; Ben may NOT
    -- set it to "done", Anna may.
    ('Register police escort',
     'Request a police escort for the passages through towns. Request has been submitted, please review.',
     (SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'awaiting_review', CURRENT_DATE + 3,
     now() - INTERVAL '25 days',
     (SELECT id FROM app_user WHERE username = 'ben.krueger'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'ben.krueger')),

    -- EDGE CASE: due today. Boundary case for "overdue": today is NOT yet
    -- overdue (compare with < instead of <=).
    ('Check interim storage area',
     'Check whether the area at the port is large enough for the interim storage of 4 blades.',
     (SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'in_progress', CURRENT_DATE,
     now() - INTERVAL '15 days',
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'),
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'),
     (SELECT id FROM app_user WHERE username = 'david.yilmaz')),

    -- EDGE CASE: assignee is INACTIVE. Expected: the application shows
    -- this, and the responsible user can reassign the task.
    ('Photo documentation of loading',
     'Document the loading of the rotor blades at the port with photos.',
     (SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'open', CURRENT_DATE + 14,
     now() - INTERVAL '30 days',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'clara.wolf')),

    -- EDGE CASE: special character "<" and apostrophe in title/description.
    -- Thymeleaf must display "<" as text, not interpret it as HTML
    -- (th:text does this automatically, th:utext does NOT).
    ('Check clearance height < 4.50 m',
     'According to the customer''s route survey, the ''North Bridge'' is critical. Measure the height on site.',
     (SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'open', CURRENT_DATE + 1,
     now() - INTERVAL '5 days',
     (SELECT id FROM app_user WHERE username = 'ben.krueger'),
     (SELECT id FROM app_user WHERE username = 'ben.krueger'),
     (SELECT id FROM app_user WHERE username = 'ben.krueger')),

    -- EDGE CASE: multi-line description. E'...' allows escape sequences
    -- like \n (line break). Expected: the page does not swallow the line
    -- breaks (HTML ignores \n, needs e.g. CSS white-space: pre-line).
    ('Compile permit documents',
     E'The following documents are required:\n- Vehicle papers\n- Axle load calculation\n- Route report',
     (SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'in_progress', CURRENT_DATE + 21,
     now() - INTERVAL '45 days',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'),
     (SELECT id FROM app_user WHERE username = 'ben.krueger')),


    -- ===== P2: Tower Segment Handling Port Husum (planned) =====
    -- All created by project leads (only they may in "planned").

    ('Reserve port area',
     'Request a storage area for 8 tower segments from the port operator.',
     (SELECT id FROM project WHERE title = 'Tower Segment Handling Port Husum'),
     'open', NULL,
     now() - INTERVAL '18 days',
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'),
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'),
     (SELECT id FROM app_user WHERE username = 'ben.krueger')),

    ('Clarify crane requirements',
     'Ask the operator about availability and lifting capacity of the port cranes.',
     (SELECT id FROM project WHERE title = 'Tower Segment Handling Port Husum'),
     'open', CURRENT_DATE + 30,
     now() - INTERVAL '12 days',
     (SELECT id FROM app_user WHERE username = 'ben.krueger'),
     (SELECT id FROM app_user WHERE username = 'ben.krueger'),
     NULL),

    -- EDGE CASE: same title as a task in P1 (different project).
    -- Expected: NO notice, the check only applies within one project.
    -- Anna is only a member here, but the assignee.
    ('Coordinate load securing',
     'Plan the load securing of the tower segments for road transport.',
     (SELECT id FROM project WHERE title = 'Tower Segment Handling Port Husum'),
     'in_progress', CURRENT_DATE + 10,
     now() - INTERVAL '8 days',
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'),
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt')),


    -- ===== P3: Nacelle Transport Repowering Ostfeld (completed) =====
    -- All tasks done → progress 100 %.

    ('Collect nacelles',
     'Coordinate the collection of both nacelles from the manufacturer.',
     (SELECT id FROM project WHERE title = 'Nacelle Transport Repowering Ostfeld'),
     'done', CURRENT_DATE - 250,
     now() - INTERVAL '290 days',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'ben.krueger')),

    ('On-site acceptance',
     'Carry out the acceptance of the delivery with the customer on site.',
     (SELECT id FROM project WHERE title = 'Nacelle Transport Repowering Ostfeld'),
     'done', CURRENT_DATE - 220,
     now() - INTERVAL '260 days',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt')),

    ('Prepare final documentation',
     'Merge the transport reports and the acceptance report and file them.',
     (SELECT id FROM project WHERE title = 'Nacelle Transport Repowering Ostfeld'),
     'done', CURRENT_DATE - 200,
     now() - INTERVAL '230 days',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     NULL),


    -- ===== P4: Foundation Components Offshore Base (Phase 1) (archived) =====

    ('Delivery of transition pieces',
     'Coordinate the delivery of the transition pieces at the quay.',
     (SELECT id FROM project WHERE title = 'Foundation Components Offshore Base (Phase 1)'),
     'done', CURRENT_DATE - 350,
     now() - INTERVAL '390 days',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'david.yilmaz')),

    -- EDGE CASE: open, overdue task in an ARCHIVED project.
    -- Expected: status cannot be changed (project is read only), and the
    -- task is hidden on David's start page (decision Oct. 2026).
    ('Check remaining invoice items',
     'Check the subcontractor''s final invoice for remaining items.',
     (SELECT id FROM project WHERE title = 'Foundation Components Offshore Base (Phase 1)'),
     'open', CURRENT_DATE - 300,
     now() - INTERVAL '320 days',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'),
     (SELECT id FROM app_user WHERE username = 'david.yilmaz')),


    -- ===== P5: Cable Drums Substation Süderdeich (orphaned) =====

    -- EDGE CASE: responsible user is INACTIVE. Expected: a project lead or
    -- admin appoints a new responsible user. As there is no active project
    -- lead here, only the admin can do it.
    ('Determine drum weights',
     'Request weights and dimensions of all cable drums from the manufacturer.',
     (SELECT id FROM project WHERE title = 'Cable Drums Substation Süderdeich'),
     'in_progress', CURRENT_DATE + 10,
     now() - INTERVAL '40 days',
     (SELECT id FROM app_user WHERE username = 'clara.wolf'),
     (SELECT id FROM app_user WHERE username = 'clara.wolf'),
     (SELECT id FROM app_user WHERE username = 'ben.krueger')),

    -- Ben assigned and responsible, overdue
    ('Agree delivery window',
     'Agree the delivery time window with the substation.',
     (SELECT id FROM project WHERE title = 'Cable Drums Substation Süderdeich'),
     'in_progress', CURRENT_DATE - 2,
     now() - INTERVAL '20 days',
     (SELECT id FROM app_user WHERE username = 'ben.krueger'),
     (SELECT id FROM app_user WHERE username = 'ben.krueger'),
     (SELECT id FROM app_user WHERE username = 'ben.krueger'));

    -- P6 deliberately gets NO tasks (progress 0 / 0).


-- ---------------------------------------------------------------------
-- DOCUMENT
-- relative_path = category subfolder (see convention above).
-- file_type = extension after the LAST dot, lower case, without the dot;
--             file without extension → NULL.
-- upload_date lies after the project's creation_date.
-- ---------------------------------------------------------------------
INSERT INTO document (project_id, file_name, relative_path, file_type,
                      uploaded_by, upload_date, category) VALUES

    -- ===== P1: all five categories present =====
    ((SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'TransportPlan_Nordfeld_v2.dwg', 'Drawings', 'dwg',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     now() - INTERVAL '50 days', 'drawing'),

    ((SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'Quote_Nordfeld.pdf', 'Contracts', 'pdf',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     now() - INTERVAL '58 days', 'contract'),

    ((SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'Permit_Query.eml', 'Emails', 'eml',
     (SELECT id FROM app_user WHERE username = 'ben.krueger'),
     now() - INTERVAL '20 days', 'email'),

    ((SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'Datasheet_RotorBlade_B68.pdf', 'Datasheets', 'pdf',
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'),
     now() - INTERVAL '35 days', 'datasheet'),

    -- EDGE CASE: spaces and umlaut in the file name; the original file was
    -- called "...01.JPG" (upper case), the type is stored in lower case.
    ((SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'Photo Loading Port Süd 01.JPG', 'Other', 'jpg',
     (SELECT id FROM app_user WHERE username = 'ben.krueger'),
     now() - INTERVAL '3 days', 'other'),

    -- EDGE CASE: file without extension → file_type NULL
    ((SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'Notes', 'Other', NULL,
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     now() - INTERVAL '1 day', 'other'),

    -- EDGE CASE: uploaded by a user who is now INACTIVE.
    -- Expected: the name is still displayed (traceability).
    ((SELECT id FROM project WHERE title = 'Rotor Blade Transport Wind Farm Nordfeld'),
     'Police_Escort_Coordination.msg', 'Emails', 'msg',
     (SELECT id FROM app_user WHERE username = 'clara.wolf'),
     now() - INTERVAL '48 days', 'email'),

    -- ===== P2 =====
    ((SELECT id FROM project WHERE title = 'Tower Segment Handling Port Husum'),
     'Datasheet_TowerSegment_T3.pdf', 'Datasheets', 'pdf',
     (SELECT id FROM app_user WHERE username = 'ben.krueger'),
     now() - INTERVAL '15 days', 'datasheet'),

    ((SELECT id FROM project WHERE title = 'Tower Segment Handling Port Husum'),
     'RouteSketch_Husum.dwg', 'Drawings', 'dwg',
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'),
     now() - INTERVAL '10 days', 'drawing'),

    -- EDGE CASE: file name "Quote.pdf" also exists in P3. Allowed, because
    -- UNIQUE (project_id, file_name) only applies within one project.
    ((SELECT id FROM project WHERE title = 'Tower Segment Handling Port Husum'),
     'Quote.pdf', 'Contracts', 'pdf',
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'),
     now() - INTERVAL '19 days', 'contract'),

    -- ===== P3 =====
    ((SELECT id FROM project WHERE title = 'Nacelle Transport Repowering Ostfeld'),
     'Quote.pdf', 'Contracts', 'pdf',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     now() - INTERVAL '295 days', 'contract'),

    ((SELECT id FROM project WHERE title = 'Nacelle Transport Repowering Ostfeld'),
     'Acceptance_Report.pdf', 'Other', 'pdf',
     (SELECT id FROM app_user WHERE username = 'anna.schmidt'),
     now() - INTERVAL '215 days', 'other'),

    -- ===== P4 (archived: upload/delete blocked, viewing allowed) =====
    ((SELECT id FROM project WHERE title = 'Foundation Components Offshore Base (Phase 1)'),
     'Delivery_Notes_2025.xlsx', 'Other', 'xlsx',
     (SELECT id FROM app_user WHERE username = 'david.yilmaz'),
     now() - INTERVAL '340 days', 'other'),

    -- ===== P5 =====
    ((SELECT id FROM project WHERE title = 'Cable Drums Substation Süderdeich'),
     'CableDrum_Datasheet.pdf', 'Datasheets', 'pdf',
     (SELECT id FROM app_user WHERE username = 'clara.wolf'),
     now() - INTERVAL '42 days', 'datasheet'),

    -- EDGE CASE: double extension. Only the LAST one counts as type ("gz").
    ((SELECT id FROM project WHERE title = 'Cable Drums Substation Süderdeich'),
     'Photos_Substation.tar.gz', 'Other', 'gz',
     (SELECT id FROM app_user WHERE username = 'ben.krueger'),
     now() - INTERVAL '6 days', 'other');

    -- P6 deliberately gets NO documents.


COMMIT;


-- =====================================================================
-- CHECK QUERIES (optional, to verify the data after loading)
-- Copy them into psql one at a time.
-- =====================================================================
--
-- Number of rows per table:
--   SELECT 'app_user' AS table_name, count(*) FROM app_user
--   UNION ALL SELECT 'customer', count(*) FROM customer
--   UNION ALL SELECT 'project',  count(*) FROM project
--   UNION ALL SELECT 'task',     count(*) FROM task
--   UNION ALL SELECT 'document', count(*) FROM document;
--
-- All overdue tasks that are not done:
--   SELECT title, due_date, task_status FROM task
--   WHERE due_date < CURRENT_DATE AND task_status <> 'done';
--
-- Progress per project (NULLIF prevents division by zero for P6):
--   SELECT p.title,
--          count(t.id) FILTER (WHERE t.task_status = 'done') AS done,
--          count(t.id) AS total,
--          round(100.0 * count(t.id) FILTER (WHERE t.task_status = 'done')
--                / NULLIF(count(t.id), 0)) AS percent
--   FROM project p LEFT JOIN task t ON t.project_id = p.id
--   GROUP BY p.title ORDER BY p.title;