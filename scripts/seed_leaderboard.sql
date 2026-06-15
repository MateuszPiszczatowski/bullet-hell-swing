-- Seeds the arcade leaderboard with fictional data for testing/demo.
-- Self-contained: creates the database and table if they do not exist, so it
-- can be run straight against the MySQL server (e.g. `mysql -u root -p < seed_leaderboard.sql`).
-- Re-running it simply adds more rows.

CREATE DATABASE IF NOT EXISTS arcade
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE arcade;

CREATE TABLE IF NOT EXISTS scores (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    code        CHAR(8)  NOT NULL,
    score       INT      NOT NULL,
    achieved_at DATETIME NOT NULL
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 50 random rows: 8 uppercase letters, score in [60, 12564], a random recent time.
DELIMITER //
DROP PROCEDURE IF EXISTS seed_leaderboard //
CREATE PROCEDURE seed_leaderboard()
BEGIN
    DECLARE i INT DEFAULT 0;
    WHILE i < 50 DO
        INSERT INTO scores (code, score, achieved_at) VALUES (
            CONCAT(
                CHAR(FLOOR(65 + RAND() * 26) USING ascii),
                CHAR(FLOOR(65 + RAND() * 26) USING ascii),
                CHAR(FLOOR(65 + RAND() * 26) USING ascii),
                CHAR(FLOOR(65 + RAND() * 26) USING ascii),
                CHAR(FLOOR(65 + RAND() * 26) USING ascii),
                CHAR(FLOOR(65 + RAND() * 26) USING ascii),
                CHAR(FLOOR(65 + RAND() * 26) USING ascii),
                CHAR(FLOOR(65 + RAND() * 26) USING ascii)
            ),
            FLOOR(60 + RAND() * (12564 - 60 + 1)),
            NOW() - INTERVAL FLOOR(RAND() * 2592000) SECOND  -- within the last ~30 days
        );
        SET i = i + 1;
    END WHILE;
END //
DELIMITER ;

CALL seed_leaderboard();
DROP PROCEDURE seed_leaderboard;

-- Two fixed showcase entries.
INSERT INTO scores (code, score, achieved_at) VALUES
    ('VALIDATE', 15000, NOW()),
    ('RETROBIT', 99999, NOW());
