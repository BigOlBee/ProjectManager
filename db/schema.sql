-- =====================================================================
-- schema.sql
-- Database schema for the project management application.
-- Run on an EMPTY database, then run testdata.sql.
-- =====================================================================


CREATE TABLE app_user (

    id SERIAL PRIMARY KEY,

    -- Allowed characters: a-z, 0-9, dot, underscore, hyphen; length 3-30.
    -- The application converts usernames to lower case before saving.
    username VARCHAR(30) NOT NULL UNIQUE
        CHECK (username ~ '^[a-z0-9._-]{3,30}$'),

    pw_hash VARCHAR(255) NOT NULL,

    last_name  VARCHAR(100) NOT NULL,
    first_name VARCHAR(50),
    email      VARCHAR(100),
    phone      VARCHAR(20),

    user_role VARCHAR(20) NOT NULL DEFAULT 'user'
        CHECK (user_role IN ('admin', 'user', 'external')),
    user_status VARCHAR(20) NOT NULL DEFAULT 'active'
        CHECK (user_status IN ('active', 'inactive')),

    can_create BOOLEAN NOT NULL DEFAULT false,

    -- External users must never be allowed to create projects
    CONSTRAINT external_cannot_create
        CHECK (user_role <> 'external' OR can_create = false),

    -- Admins must always be allowed to create projects
    CONSTRAINT admin_must_create
        CHECK (user_role <> 'admin' OR can_create = true)
);


CREATE TABLE customer (

    id SERIAL PRIMARY KEY,

    name VARCHAR(200) NOT NULL UNIQUE,

    street      VARCHAR(50),
    -- Long enough for ranges and suffixes, e.g. '12-14' or '112a-114b'
    house_nr    VARCHAR(10),
    -- International formats, e.g. 'SW1A 1AA' (UK) or '12345-6789' (US)
    postal_code VARCHAR(10),
    city        VARCHAR(30),

    -- ISO 3166-1 alpha-2 code in upper case, e.g. 'DE', 'DK', 'GB'.
    -- VARCHAR instead of CHAR: Hibernate's schema validation expects
    -- varchar for String fields.
    country VARCHAR(2)
        CHECK (country ~ '^[A-Z]{2}$')
);


CREATE TABLE contact (

    id SERIAL PRIMARY KEY,

    last_name  VARCHAR(100) NOT NULL,
    first_name VARCHAR(50),

    -- The application converts the email address to lower case before saving
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20),

    customer_id INTEGER NOT NULL REFERENCES customer(id) ON DELETE CASCADE
);


CREATE TABLE project (

    id SERIAL PRIMARY KEY,

    -- The title becomes the folder name, so characters that Windows
    -- does not allow in folder names are rejected: \ / : * ? " < > |
    title VARCHAR(100) NOT NULL UNIQUE
        CONSTRAINT project_title_no_special_chars
            CHECK (title ~ '^[^\\/:*?"<>|]+$')
        CONSTRAINT project_title_no_trailing_dot
            CHECK (title !~ '\.$'),

    description VARCHAR(500) NOT NULL,

    customer_id INTEGER NOT NULL REFERENCES customer(id) ON DELETE RESTRICT,

    -- Path relative to documents.root, e.g. 'projects/<title>'.
    -- No "/" at the start or end: a leading "/" would make Path.resolve()
    -- discard the root folder. Separators are added by the application.
    base_path VARCHAR(500) NOT NULL UNIQUE
        CONSTRAINT base_path_no_slash_at_edges
            CHECK (base_path !~ '^/|/$'),

    creation_date TIMESTAMP NOT NULL DEFAULT now(),
    created_by    INTEGER   NOT NULL REFERENCES app_user(id) ON DELETE RESTRICT,

    project_status VARCHAR(20) NOT NULL DEFAULT 'planned'
        CHECK (project_status IN ('planned', 'in_progress', 'completed', 'archived'))
);


CREATE TABLE project_member (

    id SERIAL PRIMARY KEY,

    project_id INTEGER NOT NULL REFERENCES project(id)  ON DELETE CASCADE,
    user_id    INTEGER NOT NULL REFERENCES app_user(id) ON DELETE RESTRICT,

    member_role VARCHAR(20) NOT NULL DEFAULT 'contributor'
        CHECK (member_role IN ('lead', 'contributor', 'guest')),

    UNIQUE (project_id, user_id)
);


CREATE TABLE project_contact (

    id SERIAL PRIMARY KEY,

    contact_id INTEGER NOT NULL REFERENCES contact(id) ON DELETE CASCADE,
    project_id INTEGER NOT NULL REFERENCES project(id) ON DELETE CASCADE,

    UNIQUE (project_id, contact_id)
);


CREATE TABLE task (

    id SERIAL PRIMARY KEY,

    title       VARCHAR(100) NOT NULL,
    description VARCHAR(500) NOT NULL,

    project_id INTEGER NOT NULL REFERENCES project(id) ON DELETE CASCADE,

    task_status VARCHAR(20) NOT NULL DEFAULT 'open'
        CHECK (task_status IN ('open', 'in_progress', 'awaiting_review', 'done')),

    due_date DATE,

    creation_date TIMESTAMP NOT NULL DEFAULT now(),
    created_by    INTEGER   NOT NULL REFERENCES app_user(id) ON DELETE RESTRICT,

    -- Checked by the application: only active project leads/members of
    -- THIS project, never guests
    responsible INTEGER NOT NULL REFERENCES app_user(id) ON DELETE RESTRICT,
    assigned_to INTEGER          REFERENCES app_user(id) ON DELETE SET NULL
);


CREATE TABLE document (

    id SERIAL PRIMARY KEY,

    project_id INTEGER NOT NULL REFERENCES project(id) ON DELETE CASCADE,

    file_name VARCHAR(255) NOT NULL,

    -- Category subfolder relative to the project folder, e.g. 'Drawings'.
    -- No "/" at the start or end. '' = project folder itself.
    relative_path VARCHAR(500) NOT NULL DEFAULT ''
        CONSTRAINT relative_path_no_slash_at_edges
            CHECK (relative_path !~ '^/|/$'),

    -- Set by the application from the file extension (after the last dot,
    -- lower case); NULL if the file has no extension
    file_type VARCHAR(20)
        CHECK (file_type ~ '^[a-z0-9]{1,20}$'),

    uploaded_by INTEGER   NOT NULL REFERENCES app_user(id) ON DELETE RESTRICT,
    upload_date TIMESTAMP NOT NULL DEFAULT now(),

    category VARCHAR(20) NOT NULL DEFAULT 'other'
        CHECK (category IN ('email', 'drawing', 'contract', 'datasheet', 'other')),

    UNIQUE (project_id, file_name)
);
