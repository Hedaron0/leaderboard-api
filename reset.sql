-- run before api.http and before gradlew test: same starting data every time
-- run points to level and app_user, so it is dropped first and created last
DROP TABLE IF EXISTS run;
DROP TABLE IF EXISTS level;
DROP TABLE IF EXISTS app_user;

-- passwords are stored as BCrypt hashes only (admin1234, mina1234, omar1234)
CREATE TABLE app_user (
    id             BIGINT       AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(20)  NOT NULL,
    password_hash  VARCHAR(100) NOT NULL,
    role           VARCHAR(20)  NOT NULL,
    CONSTRAINT uq_app_user_username UNIQUE (username)
);

CREATE TABLE level (
    id         BIGINT      AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(50) NOT NULL,
    max_score  INT         NOT NULL,
    is_open    BOOLEAN     NOT NULL,
    CONSTRAINT uq_level_name UNIQUE (name),
    CONSTRAINT chk_level_max_score CHECK (max_score BETWEEN 100 AND 100000)
);

CREATE TABLE run (
    id            BIGINT    AUTO_INCREMENT PRIMARY KEY,
    level_id      BIGINT    NOT NULL,
    owner_id      BIGINT    NOT NULL,
    created_at    DATETIME  NOT NULL,
    score         INT       NOT NULL,
    time_seconds  INT       NOT NULL,
    CONSTRAINT fk_run_level FOREIGN KEY (level_id) REFERENCES level (id),
    CONSTRAINT fk_run_owner FOREIGN KEY (owner_id) REFERENCES app_user (id),
    CONSTRAINT chk_run_score CHECK (score >= 0),
    CONSTRAINT chk_run_time CHECK (time_seconds >= 1)
);

INSERT INTO app_user (username, password_hash, role) VALUES ('admin', '$2a$10$mCpNC5Iqu8BDrdNmJZ5kheSEd1K/4dw8tMfjxGXvYWlMTIdJMmrAK', 'ADMIN');
INSERT INTO app_user (username, password_hash, role) VALUES ('mina',  '$2a$10$ix/.xals1cT5fBy84xYGd./rBgU.YjsOFZ0hS649iIxeUqTiiOLzK', 'USER');
INSERT INTO app_user (username, password_hash, role) VALUES ('omar',  '$2a$10$wKPmNgJdGIimjGdC/QTYyOo8W0nouVsL9uxUtO06dCTBEaJ9QO92u', 'USER');

-- Boss Rush (4) is closed: rule A and P5 409 can be shown on it
INSERT INTO level (name, max_score, is_open) VALUES ('Forest 1-1', 5000, TRUE);
INSERT INTO level (name, max_score, is_open) VALUES ('Cave 1-2', 8000, TRUE);
INSERT INTO level (name, max_score, is_open) VALUES ('Sky Tower', 12000, TRUE);
INSERT INTO level (name, max_score, is_open) VALUES ('Boss Rush', 20000, FALSE);

-- mina (2) owns runs 1, 3, 5 and omar (3) owns 2, 4, 6
-- runs 3 and 4 have the same score: omar is faster, so he is first on the Cave 1-2 leaderboard
INSERT INTO run (level_id, owner_id, created_at, score, time_seconds) VALUES (1, 2, '2026-11-20 10:00:00', 4200, 95);
INSERT INTO run (level_id, owner_id, created_at, score, time_seconds) VALUES (1, 3, '2026-11-20 11:30:00', 4800, 110);
INSERT INTO run (level_id, owner_id, created_at, score, time_seconds) VALUES (2, 2, '2026-11-21 09:15:00', 6100, 140);
INSERT INTO run (level_id, owner_id, created_at, score, time_seconds) VALUES (2, 3, '2026-11-21 14:00:00', 6100, 128);
INSERT INTO run (level_id, owner_id, created_at, score, time_seconds) VALUES (3, 2, '2026-11-22 16:45:00', 9000, 210);
INSERT INTO run (level_id, owner_id, created_at, score, time_seconds) VALUES (4, 3, '2026-11-15 20:00:00', 15000, 300);
