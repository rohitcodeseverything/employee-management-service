-- Runs once, on the first start of an empty MySQL volume.
-- Spring Security's JdbcUserDetailsManager reads these two tables;
-- Hibernate (ddl-auto=update) creates the employee tables itself.

CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(50)  NOT NULL PRIMARY KEY,
    password VARCHAR(500) NOT NULL,
    enabled  BOOLEAN      NOT NULL
);

CREATE TABLE IF NOT EXISTS authorities (
    username  VARCHAR(50) NOT NULL,
    authority VARCHAR(50) NOT NULL,
    CONSTRAINT fk_authorities_users FOREIGN KEY (username) REFERENCES users (username),
    UNIQUE KEY ix_auth_username (username, authority)
);

-- Sample users for local development only. {noop} = plain-text password.
INSERT INTO users (username, password, enabled) VALUES
    ('john',  '{noop}test123', TRUE),
    ('mary',  '{noop}test123', TRUE),
    ('susan', '{noop}test123', TRUE);

INSERT INTO authorities (username, authority) VALUES
    ('john',  'ROLE_EMPLOYEE'),
    ('mary',  'ROLE_EMPLOYEE'),
    ('mary',  'ROLE_MANAGER'),
    ('susan', 'ROLE_EMPLOYEE'),
    ('susan', 'ROLE_MANAGER'),
    ('susan', 'ROLE_ADMIN');
